package com.duyundz.testlogic

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val PREFS_NAME = "testlogic_prefs_v2"
private const val KEY_THEME = "theme"
private const val KEY_ANIM = "animations"
private const val KEY_BEAD_INDEX = "bead_index"
private const val KEY_BIG_ROAD = "big_road"
private const val KEY_BEAD_PLATE = "bead_plate"
private const val KEY_THINKING = "thinking"
private const val KEY_BOARD_SIZE = "board_size"
private const val KEY_HISTORY = "history"

private val THINKING_STEPS = listOf(
    "Đang quét chuỗi phiên L/H...",
    "Đang đối chiếu bệt & đuôi rồng...",
    "Đang tính tỷ lệ chia nguyên..."
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TestLogicRoot()
        }
    }
}

private fun loadSettings(ctx: Context): AppSettings {
    val p = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return AppSettings(
        themeId = ThemeId.fromKey(p.getString(KEY_THEME, ThemeId.ATELIER.key)),
        animations = p.getBoolean(KEY_ANIM, true),
        showBeadIndex = p.getBoolean(KEY_BEAD_INDEX, true),
        showBigRoad = p.getBoolean(KEY_BIG_ROAD, true),
        showBeadPlate = p.getBoolean(KEY_BEAD_PLATE, true),
        simulateThinking = p.getBoolean(KEY_THINKING, false),
        boardSize = BoardSize.fromKey(p.getString(KEY_BOARD_SIZE, BoardSize.AUTO.key))
    )
}

private fun saveSettings(ctx: Context, s: AppSettings) {
    ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_THEME, s.themeId.key)
        .putBoolean(KEY_ANIM, s.animations)
        .putBoolean(KEY_BEAD_INDEX, s.showBeadIndex)
        .putBoolean(KEY_BIG_ROAD, s.showBigRoad)
        .putBoolean(KEY_BEAD_PLATE, s.showBeadPlate)
        .putBoolean(KEY_THINKING, s.simulateThinking)
        .putString(KEY_BOARD_SIZE, s.boardSize.key)
        .apply()
}

private fun loadTokens(ctx: Context): List<Token> {
    val raw = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_HISTORY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(",")
        .mapNotNull {
            when (it.trim().uppercase()) {
                "L" -> Token.L
                "H" -> Token.H
                else -> null
            }
        }
}

private fun saveTokens(ctx: Context, tokens: List<Token>) {
    ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_HISTORY, tokens.joinToString(",") { it.name })
        .apply()
}

@Composable
private fun TestLogicRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(loadSettings(context)) }
    var tokens by remember { mutableStateOf(loadTokens(context)) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Board, 1 = Settings
    var prediction by remember { mutableStateOf<Prediction?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isThinking by remember { mutableStateOf(false) }
    var thinkingStep by remember { mutableIntStateOf(0) }

    val palette = paletteFor(settings.themeId)
    val effectiveAnimations = settings.animations && !palette.forceNoMotion
    val stats = remember(tokens) { RoadLogic.computeStats(tokens) }

    fun updateSettings(next: AppSettings) {
        settings = next
        saveSettings(context, next)
    }

    fun appendToken(token: Token) {
        if (isThinking) return
        val next = tokens + token
        tokens = next
        errorText = null
        saveTokens(context, next)
    }

    fun undoToken() {
        if (isThinking || tokens.isEmpty()) return
        val next = tokens.dropLast(1)
        tokens = next
        errorText = null
        saveTokens(context, next)
    }

    fun clearAll() {
        isThinking = false
        tokens = emptyList()
        prediction = null
        errorText = null
        saveTokens(context, emptyList())
    }

    fun runPredict() {
        if (isThinking) return
        if (tokens.size < PredictionEngine.MIN_SESSIONS) {
            prediction = null
            errorText = "Cần ít nhất ${PredictionEngine.MIN_SESSIONS} phiên."
            return
        }
        errorText = null
        if (settings.simulateThinking) {
            isThinking = true
            thinkingStep = 0
            scope.launch {
                repeat(THINKING_STEPS.size) { idx ->
                    thinkingStep = idx
                    delay(460L)
                }
                prediction = PredictionEngine.predict(tokens.map { it.name })
                isThinking = false
            }
        } else {
            prediction = PredictionEngine.predict(tokens.map { it.name })
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Fixed Top Bar
            TopHeaderBar(
                palette = palette,
                activeTab = activeTab,
                onSelectTab = { activeTab = it }
            )

            if (activeTab == 1) {
                SettingsScreen(
                    palette = palette,
                    settings = settings,
                    onChange = ::updateSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                // Single-viewport Board Screen (zero vertical scroll!)
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val isTablet = maxWidth >= 600.dp
                    val bothHidden = !settings.showBigRoad && !settings.showBeadPlate

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Prominent Fixed-Height Hero Result Stage
                        HeroResultStage(
                            palette = palette,
                            prediction = prediction,
                            errorText = errorText,
                            isThinking = isThinking,
                            thinkingStep = thinkingStep,
                            stats = stats,
                            animate = effectiveAnimations,
                            isTablet = isTablet
                        )

                        // Fixed-Height Horizontal Bead History Strip
                        HistoryBeadStrip(
                            palette = palette,
                            tokens = tokens,
                            showIndex = settings.showBeadIndex,
                            animate = effectiveAnimations,
                            compact = !bothHidden && settings.showBigRoad && settings.showBeadPlate
                        )

                        // Auto-Scaling Boards Stage
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (settings.showBigRoad) {
                                BigRoadBoard(
                                    palette = palette,
                                    tokens = tokens,
                                    boardSize = settings.boardSize,
                                    animate = effectiveAnimations,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }
                            if (settings.showBeadPlate) {
                                BeadPlateBoard(
                                    palette = palette,
                                    tokens = tokens,
                                    boardSize = settings.boardSize,
                                    showIndex = settings.showBeadIndex,
                                    animate = effectiveAnimations,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }
                            if (bothHidden) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(palette.cardRadius))
                                        .background(palette.surface)
                                        .border(1.dp, palette.border, RoundedCornerShape(palette.cardRadius)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Cả Bảng Đường Rồng và Bảng Hạt đang tắt.",
                                            color = palette.textMuted,
                                            fontSize = 13.sp,
                                            fontFamily = palette.fontFamily
                                        )
                                        Button3D(
                                            label = "Mở Cài đặt",
                                            subLabel = null,
                                            bg = palette.neutralBtn,
                                            lip = palette.neutralLip,
                                            textColor = palette.neutralText,
                                            height = 42.dp,
                                            animate = effectiveAnimations,
                                            fontFamily = palette.fontFamily,
                                            onClick = { activeTab = 1 },
                                            modifier = Modifier.width(140.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Ergonomic 3D Control Dock (Phone & Tablet layouts)
                        ControlDock3D(
                            palette = palette,
                            isTablet = isTablet,
                            hasTokens = tokens.isNotEmpty(),
                            hasClearable = tokens.isNotEmpty() || prediction != null || errorText != null,
                            isThinking = isThinking,
                            animate = effectiveAnimations,
                            onAddLow = { appendToken(Token.L) },
                            onAddHigh = { appendToken(Token.H) },
                            onUndo = ::undoToken,
                            onClear = ::clearAll,
                            onPredict = ::runPredict
                        )

                        // Single-line disclaimer
                        Text(
                            text = "Chỉ dùng để kiểm chứng logic · Không phải AI · Không đảm bảo thắng cược",
                            color = palette.textSubtle,
                            fontSize = 10.sp,
                            fontFamily = palette.fontFamily,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    palette: AppPalette,
    activeTab: Int,
    onSelectTab: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(palette.bg)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (palette.promptLabel != null) {
                Text(
                    text = "${palette.promptLabel} ",
                    color = palette.accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = "TestLogic",
                color = palette.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = palette.fontFamily
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(0 to "Bảng cầu", 1 to "Cài đặt").forEach { (idx, label) ->
                val active = activeTab == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) palette.accent else Color.Transparent)
                        .clickable { onSelectTab(idx) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) palette.accentText else palette.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1
                    )
                }
            }
        }
    }
    HorizontalDivider(thickness = 1.dp, color = palette.border)
}

@Composable
private fun HeroResultStage(
    palette: AppPalette,
    prediction: Prediction?,
    errorText: String?,
    isThinking: Boolean,
    thinkingStep: Int,
    stats: HistoryStats,
    animate: Boolean,
    isTablet: Boolean
) {
    val cardShape = RoundedCornerShape(palette.cardRadius)
    val progressTarget = min(1f, stats.total.toFloat() / PredictionEngine.MIN_SESSIONS.toFloat())
    val animatedProgress by animateFloatAsState(progressTarget, tween(260), label = "prog")
    val progress = if (animate) animatedProgress else progressTarget

    val lowRatioTarget = if (prediction != null) prediction.firstPercent / 100f else progressTarget
    val animatedLowRatio by animateFloatAsState(lowRatioTarget, tween(280), label = "ratio")
    val lowRatio = if (animate) animatedLowRatio else lowRatioTarget

    val isReady = stats.total >= PredictionEngine.MIN_SESSIONS
    val statusText = when {
        isThinking -> THINKING_STEPS[thinkingStep]
        errorText != null -> errorText
        prediction != null -> "Tỷ lệ dự đoán tiếp theo"
        isReady -> "Đủ 10 phiên · Nhấn Dự đoán"
        else -> "Cần thêm ${PredictionEngine.MIN_SESSIONS - stats.total} phiên nữa"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isTablet) 124.dp else 112.dp)
            .clip(cardShape)
            .background(palette.surface)
            .border(1.dp, palette.border, cardShape)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = if (isTablet) 24.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isTablet) 20.dp else 12.dp)
        ) {
            // Left Hero L Readout
            Column(
                modifier = Modifier.width(if (isTablet) 144.dp else 86.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(palette.low)
                    )
                    Text(
                        text = if (isTablet && prediction != null && !isThinking && prediction.firstPercent > prediction.secondPercent)
                            "L · Cao hơn" else "L · Thấp",
                        color = if (prediction != null && !isThinking && prediction.firstPercent > prediction.secondPercent)
                            palette.lowTop else palette.textMuted,
                        fontSize = if (isTablet) 12.sp else 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1
                    )
                }
                Text(
                    text = if (prediction != null && !isThinking) prediction.firstText else "--%",
                    color = if (prediction != null && !isThinking) palette.lowTop else palette.textSubtle,
                    fontSize = if (isTablet) 44.sp else 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }

            // Center Wide Split Gauge
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = statusText,
                    color = when {
                        isThinking -> palette.accent
                        errorText != null -> palette.highTop
                        else -> palette.textMuted
                    },
                    fontSize = if (isTablet) 12.sp else 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = palette.fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTablet) 18.dp else 14.dp)
                        .clip(CircleShape)
                        .background(palette.gridBg)
                        .border(1.dp, palette.border, CircleShape)
                ) {
                    if (isThinking) {
                        val barPos = (thinkingStep % 3) * 0.35f
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.35f)
                                .align(Alignment.CenterStart)
                                .offset(x = (barPos * 120).dp)
                                .background(palette.accent)
                        )
                    } else if (prediction != null) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(max(0.01f, lowRatio))
                                    .background(palette.low)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(max(0.01f, 1f - lowRatio))
                                    .background(palette.high)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .background(if (isReady) palette.accent else palette.textSubtle)
                        )
                    }
                    // Center 50% notch
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(2.dp)
                            .align(Alignment.Center)
                            .background(Color(0x99000000))
                    )
                }
            }

            // Right Hero H Readout
            Column(
                modifier = Modifier.width(if (isTablet) 144.dp else 86.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isTablet && prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent)
                            "Cao hơn · H" else "H · Cao",
                        color = if (prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent)
                            palette.highTop else palette.textMuted,
                        fontSize = if (isTablet) 12.sp else 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(palette.high)
                    )
                }
                Text(
                    text = if (prediction != null && !isThinking) prediction.secondText else "--%",
                    color = if (prediction != null && !isThinking) palette.highTop else palette.textSubtle,
                    fontSize = if (isTablet) 44.sp else 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = palette.border)

        // Bottom hairline stats strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(palette.gridBg.copy(alpha = 0.65f))
                .padding(horizontal = if (isTablet) 24.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tổng ${stats.total}  ·  ${stats.lowCount}L / ${stats.highCount}H  ·  Bệt ${stats.maxLowStreak}/${stats.maxHighStreak}",
                color = palette.textMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val streakLabel = if (stats.currentStreakToken != null && stats.currentStreakLength >= 2) {
                val prefix = if (stats.currentStreakLength >= 4) "Rồng " else "Chuỗi "
                "$prefix${stats.currentStreakToken.name}×${stats.currentStreakLength}"
            } else {
                "—"
            }
            Text(
                text = streakLabel,
                color = when (stats.currentStreakToken) {
                    Token.L -> palette.lowTop
                    Token.H -> palette.highTop
                    null -> palette.textSubtle
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HistoryBeadStrip(
    palette: AppPalette,
    tokens: List<Token>,
    showIndex: Boolean,
    animate: Boolean,
    compact: Boolean
) {
    val listState = rememberLazyListState()
    var selectedIdx by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(tokens.size) {
        if (tokens.isNotEmpty()) {
            if (animate) listState.animateScrollToItem(tokens.lastIndex)
            else listState.scrollToItem(tokens.lastIndex)
        }
    }

    val activeIdx = selectedIdx?.takeIf { it < tokens.size } ?: tokens.lastIndex.takeIf { it >= 0 }
    val beadSize = if (compact) 30.dp else 34.dp
    val shape = RoundedCornerShape(palette.cardRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Lịch sử hạt · ${tokens.size} phiên",
                color = palette.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = palette.fontFamily,
                maxLines = 1
            )
            Text(
                text = if (activeIdx != null) "#${activeIdx + 1} ${tokens[activeIdx].name}" else "—",
                color = when (activeIdx?.let { tokens[it] }) {
                    Token.L -> palette.lowTop
                    Token.H -> palette.highTop
                    null -> palette.textSubtle
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(beadSize + 12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.gridBg)
                .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (tokens.isEmpty()) {
                Text(
                    text = "Nhấn Thêm L hoặc Thêm H bên dưới để ghi hạt theo chiều ngang",
                    color = palette.textSubtle,
                    fontSize = 11.sp,
                    fontFamily = palette.fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyRow(
                    state = listState,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(tokens) { idx, token ->
                        val isLow = token == Token.L
                        val isSelected = selectedIdx == idx
                        Box(
                            modifier = Modifier
                                .size(beadSize)
                                .clip(CircleShape)
                                .background(
                                    if (palette.forceNoMotion) {
                                        if (isLow) palette.low else palette.high
                                    } else {
                                        Brush.radialGradient(
                                            listOf(
                                                if (isLow) palette.lowTop else palette.highTop,
                                                if (isLow) palette.low else palette.high,
                                                if (isLow) palette.lowLip else palette.highLip
                                            )
                                        )
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) palette.accent else Color(0x33000000),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedIdx = if (selectedIdx == idx) null else idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = token.name,
                                color = if (isLow) palette.lowText else palette.highText,
                                fontSize = if (compact) 11.sp else 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily
                            )
                            if (showIndex) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = palette.text,
                                        fontSize = 6.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BigRoadBoard(
    palette: AppPalette,
    tokens: List<Token>,
    boardSize: BoardSize,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val data = remember(tokens) { RoadLogic.buildBigRoad(tokens) }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val shape = RoundedCornerShape(palette.cardRadius)

    val latest = data.cells.lastOrNull()

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Bảng Đường Rồng · Big Road",
                color = palette.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = palette.fontFamily,
                maxLines = 1
            )
            Text(
                text = if (latest != null)
                    "#${latest.sessionIndex} ${latest.token.name} · ×${latest.streakLength}${if (latest.isTurn) " ↳" else ""}"
                else "Chờ phiên",
                color = if (latest == null) palette.textSubtle
                else if (latest.token == Token.L) palette.lowTop else palette.highTop,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(palette.gridBg)
                .border(1.dp, palette.border, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            val cellDp = if (boardSize == BoardSize.AUTO) {
                val h = floor((maxHeight.value - 4f) / RoadLogic.ROAD_ROWS)
                max(18f, min(46f, h)).dp
            } else {
                boardSize.cellDp
            }
            val cellPx = with(density) { cellDp.toPx() }
            val minCols = max(16, floor(maxWidth.value / cellDp.value).toInt())
            val totalCols = max(minCols, data.columns + 3)
            val totalW = cellDp * totalCols
            val totalH = cellDp * RoadLogic.ROAD_ROWS

            LaunchedEffect(data.cells.size, cellPx) {
                if (latest != null) {
                    val targetPx = ((latest.col + 2) * cellPx - with(density) { maxWidth.toPx() }).toInt()
                    if (targetPx > scrollState.value) {
                        if (animate) scrollState.animateScrollTo(targetPx)
                        else scrollState.scrollTo(targetPx)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .horizontalScroll(scrollState)
                    .width(totalW)
                    .height(totalH)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (c in 0..totalCols) {
                        val x = c * cellPx
                        drawLine(palette.gridLine, Offset(x, 0f), Offset(x, size.height), 1f)
                    }
                    for (r in 0..RoadLogic.ROAD_ROWS) {
                        val y = r * cellPx
                        drawLine(palette.gridLine, Offset(0f, y), Offset(size.width, y), 1f)
                    }
                    // Dragon-tail spine connectors
                    for (i in 1 until data.cells.size) {
                        val prev = data.cells[i - 1]
                        val curr = data.cells[i]
                        if (curr.token == prev.token && curr.streakLength > 1) {
                            val color = if (curr.token == Token.L) palette.low else palette.high
                            val isDragon = curr.streakLength >= 4
                            drawLine(
                                color = color.copy(alpha = if (isDragon) 0.72f else 0.34f),
                                start = Offset(prev.col * cellPx + cellPx / 2f, prev.row * cellPx + cellPx / 2f),
                                end = Offset(curr.col * cellPx + cellPx / 2f, curr.row * cellPx + cellPx / 2f),
                                strokeWidth = if (isDragon) max(4f, cellPx * 0.1f) else 2.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Crisp ring nodes
                val ringDp = cellDp * 0.72f
                data.cells.forEach { cell ->
                    val isLow = cell.token == Token.L
                    Box(
                        modifier = Modifier
                            .offset(x = cellDp * cell.col, y = cellDp * cell.row)
                            .size(cellDp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(ringDp)
                                .clip(CircleShape)
                                .background(if (isLow) palette.lowSoft else palette.highSoft)
                                .border(
                                    width = if (cellDp < 24.dp) 1.8.dp else 2.2.dp,
                                    color = if (isLow) palette.low else palette.high,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.token.name,
                                color = if (isLow) palette.lowTop else palette.highTop,
                                fontSize = max(8f, cellDp.value * 0.32f).sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeadPlateBoard(
    palette: AppPalette,
    tokens: List<Token>,
    boardSize: BoardSize,
    showIndex: Boolean,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val data = remember(tokens) { RoadLogic.buildBeadPlate(tokens) }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val shape = RoundedCornerShape(palette.cardRadius)

    val latest = data.cells.lastOrNull()

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Bảng Hạt · Bead Plate",
                color = palette.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = palette.fontFamily,
                maxLines = 1
            )
            Text(
                text = if (latest != null) "#${latest.sessionIndex} ${latest.token.name}" else "0 phiên",
                color = if (latest == null) palette.textSubtle
                else if (latest.token == Token.L) palette.lowTop else palette.highTop,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(palette.gridBg)
                .border(1.dp, palette.border, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            val cellDp = if (boardSize == BoardSize.AUTO) {
                val h = floor((maxHeight.value - 4f) / RoadLogic.ROAD_ROWS)
                max(18f, min(46f, h)).dp
            } else {
                boardSize.cellDp
            }
            val cellPx = with(density) { cellDp.toPx() }
            val minCols = max(16, floor(maxWidth.value / cellDp.value).toInt())
            val totalCols = max(minCols, data.columns + 2)
            val totalW = cellDp * totalCols
            val totalH = cellDp * RoadLogic.ROAD_ROWS

            LaunchedEffect(data.cells.size, cellPx) {
                if (latest != null) {
                    val targetPx = ((latest.col + 2) * cellPx - with(density) { maxWidth.toPx() }).toInt()
                    if (targetPx > scrollState.value) {
                        if (animate) scrollState.animateScrollTo(targetPx)
                        else scrollState.scrollTo(targetPx)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .horizontalScroll(scrollState)
                    .width(totalW)
                    .height(totalH)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (c in 0..totalCols) {
                        val x = c * cellPx
                        drawLine(palette.gridLine, Offset(x, 0f), Offset(x, size.height), 1f)
                    }
                    for (r in 0..RoadLogic.ROAD_ROWS) {
                        val y = r * cellPx
                        drawLine(palette.gridLine, Offset(0f, y), Offset(size.width, y), 1f)
                    }
                }

                val beadDp = cellDp * 0.78f
                val showBadge = showIndex && cellDp >= 26.dp
                data.cells.forEach { cell ->
                    val isLow = cell.token == Token.L
                    Box(
                        modifier = Modifier
                            .offset(x = cellDp * cell.col, y = cellDp * cell.row)
                            .size(cellDp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(beadDp)
                                .clip(CircleShape)
                                .background(
                                    if (palette.forceNoMotion) {
                                        if (isLow) palette.low else palette.high
                                    } else {
                                        Brush.radialGradient(
                                            listOf(
                                                if (isLow) palette.lowTop else palette.highTop,
                                                if (isLow) palette.low else palette.high,
                                                if (isLow) palette.lowLip else palette.highLip
                                            )
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.token.name,
                                color = if (isLow) palette.lowText else palette.highText,
                                fontSize = max(9f, cellDp.value * 0.36f).sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily
                            )
                            if (showBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = "${cell.sessionIndex}",
                                        color = palette.text,
                                        fontSize = 6.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlDock3D(
    palette: AppPalette,
    isTablet: Boolean,
    hasTokens: Boolean,
    hasClearable: Boolean,
    isThinking: Boolean,
    animate: Boolean,
    onAddLow: () -> Unit,
    onAddHigh: () -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onPredict: () -> Unit
) {
    val shape = RoundedCornerShape(palette.cardRadius)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isTablet) {
            // Ergonomic tablet two-thumb cockpit: L left edge, H right edge, actions centered
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button3D(
                    label = "Thêm L",
                    subLabel = "Thấp",
                    bg = palette.low,
                    lip = palette.lowLip,
                    textColor = palette.lowText,
                    height = 64.dp,
                    enabled = !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onAddLow,
                    modifier = Modifier.weight(3f)
                )
                Button3D(
                    label = "Hoàn tác",
                    subLabel = null,
                    bg = palette.neutralBtn,
                    lip = palette.neutralLip,
                    textColor = palette.neutralText,
                    height = 64.dp,
                    enabled = hasTokens && !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onUndo,
                    modifier = Modifier.weight(1.8f)
                )
                Button3D(
                    label = if (isThinking) "Đang nghĩ" else "Dự đoán",
                    subLabel = null,
                    bg = palette.accent,
                    lip = palette.accentLip,
                    textColor = palette.accentText,
                    height = 64.dp,
                    enabled = !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onPredict,
                    modifier = Modifier.weight(2.4f)
                )
                Button3D(
                    label = "Xóa",
                    subLabel = null,
                    bg = palette.neutralBtn,
                    lip = palette.neutralLip,
                    textColor = palette.neutralText,
                    height = 64.dp,
                    enabled = hasClearable,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onClear,
                    modifier = Modifier.weight(1.8f)
                )
                Button3D(
                    label = "Thêm H",
                    subLabel = "Cao",
                    bg = palette.high,
                    lip = palette.highLip,
                    textColor = palette.highText,
                    height = 64.dp,
                    enabled = !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onAddHigh,
                    modifier = Modifier.weight(3f)
                )
            }
        } else {
            // Mobile thumb layout: tall L | H row + Undo | Clear | Predict bottom row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button3D(
                    label = "Thêm L",
                    subLabel = "Thấp",
                    bg = palette.low,
                    lip = palette.lowLip,
                    textColor = palette.lowText,
                    height = 60.dp,
                    enabled = !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onAddLow,
                    modifier = Modifier.weight(1f)
                )
                Button3D(
                    label = "Thêm H",
                    subLabel = "Cao",
                    bg = palette.high,
                    lip = palette.highLip,
                    textColor = palette.highText,
                    height = 60.dp,
                    enabled = !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onAddHigh,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button3D(
                    label = "Hoàn tác",
                    subLabel = null,
                    bg = palette.neutralBtn,
                    lip = palette.neutralLip,
                    textColor = palette.neutralText,
                    height = 48.dp,
                    enabled = hasTokens && !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onUndo,
                    modifier = Modifier.weight(1.2f)
                )
                Button3D(
                    label = "Xóa",
                    subLabel = null,
                    bg = palette.neutralBtn,
                    lip = palette.neutralLip,
                    textColor = palette.neutralText,
                    height = 48.dp,
                    enabled = hasClearable,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onClear,
                    modifier = Modifier.weight(0.9f)
                )
                Button3D(
                    label = if (isThinking) "Đang nghĩ..." else "Dự đoán",
                    subLabel = null,
                    bg = palette.accent,
                    lip = palette.accentLip,
                    textColor = palette.accentText,
                    height = 48.dp,
                    enabled = !isThinking,
                    animate = animate,
                    fontFamily = palette.fontFamily,
                    onClick = onPredict,
                    modifier = Modifier.weight(1.5f)
                )
            }
        }
    }
}

/**
 * Tactile 3D extruded push button drawn purely in native Compose (works at solid 60/120fps even in Lite theme).
 */
@Composable
private fun Button3D(
    label: String,
    subLabel: String?,
    bg: Color,
    lip: Color,
    textColor: Color,
    height: Dp,
    enabled: Boolean = true,
    animate: Boolean = true,
    fontFamily: FontFamily = FontFamily.SansSerif,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 5.dp
    val pressOffsetTarget = if (pressed && enabled) 4.dp else 0.dp
    val animatedPressOffset by animateDpAsState(pressOffsetTarget, tween(65), label = "btn3d")
    val pressOffset = if (animate) animatedPressOffset else pressOffsetTarget

    val shape = RoundedCornerShape(11.dp)
    val alpha = if (enabled) 1f else 0.48f

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        // Bottom 3D extruded base lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(lip.copy(alpha = alpha))
        )
        // Top keycap face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(bg.copy(alpha = alpha))
                .border(1.dp, Color(0x28FFFFFF), shape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    color = textColor.copy(alpha = alpha),
                    fontSize = if (subLabel != null) 17.sp else 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        color = textColor.copy(alpha = alpha * 0.78f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    palette: AppPalette,
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    Column(
        modifier = modifier
            .verticalScroll(scroll)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Cài đặt giao diện",
                color = palette.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = palette.fontFamily
            )
            Button3D(
                label = "Mặc định",
                subLabel = null,
                bg = palette.neutralBtn,
                lip = palette.neutralLip,
                textColor = palette.neutralText,
                height = 36.dp,
                animate = settings.animations && !palette.forceNoMotion,
                fontFamily = palette.fontFamily,
                onClick = { onChange(AppSettings()) },
                modifier = Modifier.width(104.dp)
            )
        }

        Text(
            text = "Giao diện (4 theme)",
            color = palette.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = palette.fontFamily
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ALL_PALETTES.forEach { p ->
                val active = settings.themeId == p.id
                val shape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(p.surface)
                        .border(if (active) 2.dp else 1.dp, if (active) p.accent else p.border, shape)
                        .clickable { onChange(settings.copy(themeId = p.id)) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Color swatches preview
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(16.dp).clip(CircleShape).background(p.low))
                        Box(Modifier.size(16.dp).clip(CircleShape).background(p.high))
                        Box(Modifier.size(16.dp).clip(CircleShape).background(p.accent))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = p.name,
                                color = p.text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = p.fontFamily
                            )
                            Text(
                                text = if (active) "· Đang dùng" else "· ${p.subtitle}",
                                color = if (active) p.accent else p.textMuted,
                                fontSize = 11.sp,
                                fontFamily = p.fontFamily
                            )
                        }
                        Text(
                            text = p.description,
                            color = p.textMuted,
                            fontSize = 11.sp,
                            fontFamily = p.fontFamily
                        )
                    }
                }
            }
        }

        // Toggles card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(palette.cardRadius))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(palette.cardRadius))
        ) {
            ToggleItem(palette, "Hiển thị Bảng Đường Rồng", settings.showBigRoad) {
                onChange(settings.copy(showBigRoad = it))
            }
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            ToggleItem(palette, "Hiển thị Bảng Hạt", settings.showBeadPlate) {
                onChange(settings.copy(showBeadPlate = it))
            }
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            ToggleItem(palette, "Giả lập thinking (mô phỏng suy nghĩ)", settings.simulateThinking) {
                onChange(settings.copy(simulateThinking = it))
            }
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            ToggleItem(palette, "Hiệu ứng chuyển động", settings.animations) {
                onChange(settings.copy(animations = it))
            }
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            ToggleItem(palette, "Hiển thị số thứ tự trên hạt", settings.showBeadIndex) {
                onChange(settings.copy(showBeadIndex = it))
            }
            HorizontalDivider(thickness = 1.dp, color = palette.border)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kích thước ô bảng",
                    color = palette.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = palette.fontFamily
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoardSize.entries.forEach { sizeOpt ->
                        val active = settings.boardSize == sizeOpt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) palette.accent else palette.gridBg)
                                .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(8.dp))
                                .clickable { onChange(settings.copy(boardSize = sizeOpt)) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sizeOpt.label,
                                color = if (active) palette.accentText else palette.textMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ToggleItem(
    palette: AppPalette,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = palette.fontFamily,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.accentText,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.textMuted,
                uncheckedTrackColor = palette.gridBg,
                uncheckedBorderColor = palette.border
            )
        )
    }
}
