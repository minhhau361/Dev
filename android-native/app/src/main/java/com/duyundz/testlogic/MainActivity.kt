package com.duyundz.testlogic

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val PREFS_NAME = "testlogic_prefs_v3"
private const val MAX_HISTORY_BEADS = 15

private const val KEY_THEME = "theme"
private const val KEY_ANIM = "animations"
private const val KEY_ANIM_STYLE = "animation_style"
private const val KEY_BEAD_INDEX = "bead_index"
private const val KEY_BIG_ROAD = "big_road"
private const val KEY_BEAD_PLATE = "bead_plate"
private const val KEY_THINKING = "thinking"
private const val KEY_THINKING_STYLE = "thinking_anim_style"
private const val KEY_BOARD_SIZE = "board_size"
private const val KEY_BOARD_STYLE = "board_style"
private const val KEY_BOARD_RATIO = "board_ratio"
private const val KEY_RESULT_STYLE = "result_style"
private const val KEY_RESULT_HEIGHT = "result_height"
private const val KEY_BTN_STYLE = "button_style"
private const val KEY_BTN_POS = "button_position"
private const val KEY_BTN_LAYOUT = "button_layout"
private const val KEY_BTN_HEIGHT = "button_height"
private const val KEY_UI_SCALE = "ui_scale"
private const val KEY_SPACING = "spacing_density"
private const val KEY_LAUNCH_ANIM = "launch_anim_style"
private const val KEY_ICON_STYLE = "app_icon_style"
private const val KEY_LOGIC_MODE = "logic_mode"
private const val KEY_LOGIC_WINDOW = "logic_window"
private const val KEY_LOGIC_MIN_SESSIONS = "logic_min_sessions"
private const val KEY_LOGIC_DET_TIE = "logic_deterministic_tie"
private const val KEY_HISTORY = "history"

private val THINKING_STEPS = listOf(
    "Đang quét chuỗi phiên L/H...",
    "Đang đối chiếu bệt & đuôi rồng...",
    "Đang tính tỷ lệ chia nguyên..."
)

private val THINKING_STEPS_FIXED = listOf(
    "Đang quét cửa sổ dữ liệu L/H...",
    "Đang so sánh nguyên l×2 − n...",
    "Đang làm tròn Banker & phá hòa..."
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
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
        animationStyle = AnimationStyle.fromKey(p.getString(KEY_ANIM_STYLE, AnimationStyle.SPRING.key)),
        thinkingAnimStyle = ThinkingAnimStyle.fromKey(p.getString(KEY_THINKING_STYLE, ThinkingAnimStyle.SCANNER.key)),
        showBeadIndex = p.getBoolean(KEY_BEAD_INDEX, true),
        showBigRoad = p.getBoolean(KEY_BIG_ROAD, true),
        showBeadPlate = p.getBoolean(KEY_BEAD_PLATE, true),
        simulateThinking = p.getBoolean(KEY_THINKING, false),
        boardSize = BoardSize.fromKey(p.getString(KEY_BOARD_SIZE, BoardSize.AUTO.key)),
        boardStyle = BoardStyle.fromKey(p.getString(KEY_BOARD_STYLE, BoardStyle.CLASSIC.key)),
        boardRatio = BoardRatio.fromKey(p.getString(KEY_BOARD_RATIO, BoardRatio.BALANCED.key)),
        resultStyle = ResultStyle.fromKey(p.getString(KEY_RESULT_STYLE, ResultStyle.HERO.key)),
        resultHeight = ResultHeight.fromKey(p.getString(KEY_RESULT_HEIGHT, ResultHeight.NORMAL.key)),
        buttonStyle = ButtonStyle.fromKey(p.getString(KEY_BTN_STYLE, ButtonStyle.THREED.key)),
        buttonPosition = ButtonPosition.fromKey(p.getString(KEY_BTN_POS, ButtonPosition.BOTTOM.key)),
        buttonLayout = ButtonLayout.fromKey(p.getString(KEY_BTN_LAYOUT, ButtonLayout.AUTO.key)),
        buttonHeight = ButtonHeight.fromKey(p.getString(KEY_BTN_HEIGHT, ButtonHeight.NORMAL.key)),
        uiScale = p.getFloat(KEY_UI_SCALE, 1f).coerceIn(0.85f, 1.15f),
        spacingDensity = SpacingDensity.fromKey(p.getString(KEY_SPACING, SpacingDensity.NORMAL.key)),
        launchAnimStyle = LaunchAnimStyle.fromKey(p.getString(KEY_LAUNCH_ANIM, LaunchAnimStyle.RING.key)),
        appIconStyle = AppIconStyle.fromKey(p.getString(KEY_ICON_STYLE, AppIconStyle.OBSIDIAN.key)),
        logicMode = LogicMode.fromKey(p.getString(KEY_LOGIC_MODE, LogicMode.LEGACY.key)),
        logicWindow = LogicWindow.fromKey(p.getString(KEY_LOGIC_WINDOW, LogicWindow.SLIDING.key)),
        logicMinSessions = if (p.getInt(KEY_LOGIC_MIN_SESSIONS, 10) == 15) 15 else 10,
        logicDeterministicTie = p.getBoolean(KEY_LOGIC_DET_TIE, true)
    )
}

private fun saveSettings(ctx: Context, s: AppSettings) {
    ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_THEME, s.themeId.key)
        .putBoolean(KEY_ANIM, s.animations)
        .putString(KEY_ANIM_STYLE, s.animationStyle.key)
        .putString(KEY_THINKING_STYLE, s.thinkingAnimStyle.key)
        .putBoolean(KEY_BEAD_INDEX, s.showBeadIndex)
        .putBoolean(KEY_BIG_ROAD, s.showBigRoad)
        .putBoolean(KEY_BEAD_PLATE, s.showBeadPlate)
        .putBoolean(KEY_THINKING, s.simulateThinking)
        .putString(KEY_BOARD_SIZE, s.boardSize.key)
        .putString(KEY_BOARD_STYLE, s.boardStyle.key)
        .putString(KEY_BOARD_RATIO, s.boardRatio.key)
        .putString(KEY_RESULT_STYLE, s.resultStyle.key)
        .putString(KEY_RESULT_HEIGHT, s.resultHeight.key)
        .putString(KEY_BTN_STYLE, s.buttonStyle.key)
        .putString(KEY_BTN_POS, s.buttonPosition.key)
        .putString(KEY_BTN_LAYOUT, s.buttonLayout.key)
        .putString(KEY_BTN_HEIGHT, s.buttonHeight.key)
        .putFloat(KEY_UI_SCALE, s.uiScale.coerceIn(0.85f, 1.15f))
        .putString(KEY_SPACING, s.spacingDensity.key)
        .putString(KEY_LAUNCH_ANIM, s.launchAnimStyle.key)
        .putString(KEY_ICON_STYLE, s.appIconStyle.key)
        .putString(KEY_LOGIC_MODE, s.logicMode.key)
        .putString(KEY_LOGIC_WINDOW, s.logicWindow.key)
        .putInt(KEY_LOGIC_MIN_SESSIONS, if (s.logicMinSessions == 15) 15 else 10)
        .putBoolean(KEY_LOGIC_DET_TIE, s.logicDeterministicTie)
        .apply()
}

private fun applyAppIconAlias(ctx: Context, target: AppIconStyle) {
    try {
        val pm = ctx.packageManager
        val pkg = ctx.packageName
        // Enable target alias first so launcher always sees an enabled entry
        pm.setComponentEnabledSetting(
            ComponentName(pkg, "$pkg${target.aliasName}"),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        AppIconStyle.entries.forEach { opt ->
            if (opt != target) {
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, "$pkg${opt.aliasName}"),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    } catch (_: Exception) {
        // Ignore on restricted launchers/emulators
    }
}

private fun loadTokens(ctx: Context): List<Token> {
    val raw = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_HISTORY, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(",").mapNotNull {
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
    val view = LocalView.current
    val baseDensity = LocalDensity.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(loadSettings(context)) }
    var tokens by remember { mutableStateOf(loadTokens(context)) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Board, 1 = Settings
    var prediction by remember { mutableStateOf<Prediction?>(null) }
    var resultKey by remember { mutableIntStateOf(0) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isThinking by remember { mutableStateOf(false) }
    var thinkingStep by remember { mutableIntStateOf(0) }
    var showSplash by remember { mutableStateOf(settings.launchAnimStyle != LaunchAnimStyle.NONE) }
    var splashNonce by remember { mutableIntStateOf(0) }

    val palette = paletteFor(settings.themeId)
    val effectiveAnimations = settings.animations &&
        !palette.forceNoMotion &&
        settings.animationStyle != AnimationStyle.INSTANT
    val stats = remember(tokens) { RoadLogic.computeStats(tokens) }

    // Adapt status & navigation bar icon color for light/dark themes
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = palette.isLight
        controller.isAppearanceLightNavigationBars = palette.isLight
    }

    val logicConfig = remember(
        settings.logicMode,
        settings.logicWindow,
        settings.logicMinSessions,
        settings.logicDeterministicTie
    ) {
        LogicConfig(
            mode = settings.logicMode,
            window = settings.logicWindow,
            minSessions = settings.logicMinSessions,
            deterministicTie = settings.logicDeterministicTie
        )
    }

    fun updateSettings(next: AppSettings) {
        val iconChanged = next.appIconStyle != settings.appIconStyle
        val logicChanged = next.logicMode != settings.logicMode ||
            next.logicWindow != settings.logicWindow ||
            next.logicMinSessions != settings.logicMinSessions ||
            next.logicDeterministicTie != settings.logicDeterministicTie
        settings = next
        saveSettings(context, next)
        if (logicChanged) {
            isThinking = false
            prediction = null
            errorText = null
            resultKey += 1
        }
        if (iconChanged) {
            applyAppIconAlias(context, next.appIconStyle)
        }
    }

    fun triggerSplashPreview() {
        if (settings.launchAnimStyle == LaunchAnimStyle.NONE) {
            updateSettings(settings.copy(launchAnimStyle = LaunchAnimStyle.RING))
        }
        splashNonce += 1
        showSplash = true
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
        val minRequired = PredictionEngine.effectiveMinSessions(logicConfig)
        if (tokens.size < minRequired) {
            prediction = null
            errorText = "Cần ít nhất $minRequired phiên."
            resultKey += 1
            return
        }
        val activeSteps = if (logicConfig.mode == LogicMode.FIXED) THINKING_STEPS_FIXED else THINKING_STEPS
        errorText = null
        if (settings.simulateThinking) {
            isThinking = true
            thinkingStep = 0
            scope.launch {
                repeat(activeSteps.size) { idx ->
                    thinkingStep = idx
                    delay(500L)
                }
                prediction = PredictionEngine.predictWithConfig(tokens.map { it.name }, logicConfig)
                resultKey += 1
                isThinking = false
            }
        } else {
            prediction = PredictionEngine.predictWithConfig(tokens.map { it.name }, logicConfig)
            resultKey += 1
        }
    }

    val scaledDensity = remember(baseDensity, settings.uiScale) {
        Density(
            density = baseDensity.density * settings.uiScale,
            fontScale = baseDensity.fontScale * settings.uiScale
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        if (!palette.forceNoMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.low.copy(alpha = if (palette.isLight) 0.08f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * -0.05f),
                        radius = max(size.width, size.height) * 0.62f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.high.copy(alpha = if (palette.isLight) 0.05f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.95f),
                        radius = max(size.width, size.height) * 0.48f
                    )
                )
            }
        }
        CompositionLocalProvider(LocalDensity provides scaledDensity) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                TopHeaderBar(
                    palette = palette,
                    iconStyle = settings.appIconStyle,
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it }
                )

                if (activeTab == 1) {
                    SettingsScreen(
                        palette = palette,
                        settings = settings,
                        effectiveAnimations = effectiveAnimations,
                        onChange = { updateSettings(it) },
                        onPreviewSplash = { triggerSplashPreview() },
                        onResetDefaults = {
                            val prevIcon = settings.appIconStyle
                            val def = AppSettings()
                            updateSettings(def)
                            if (prevIcon != def.appIconStyle) {
                                applyAppIconAlias(context, def.appIconStyle)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(
                                horizontal = settings.spacingDensity.padDp,
                                vertical = settings.spacingDensity.gapDp
                            )
                    ) {
                        val isTablet = maxWidth >= 600.dp
                        val bothHidden = !settings.showBigRoad && !settings.showBeadPlate
                        val gap = settings.spacingDensity.gapDp

                        val controlDock: @Composable () -> Unit = {
                            ControlDock(
                                palette = palette,
                                settings = settings,
                                isTablet = isTablet,
                                hasTokens = tokens.isNotEmpty(),
                                hasClearable = tokens.isNotEmpty() || prediction != null || errorText != null,
                                isThinking = isThinking,
                                animate = effectiveAnimations,
                                onAddLow = { appendToken(Token.L) },
                                onAddHigh = { appendToken(Token.H) },
                                onUndo = { undoToken() },
                                onClear = { clearAll() },
                                onPredict = { runPredict() }
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            ResultStageView(
                                palette = palette,
                                prediction = prediction,
                                errorText = errorText,
                                isThinking = isThinking,
                                thinkingStep = thinkingStep,
                                thinkingAnimStyle = settings.thinkingAnimStyle,
                                stats = stats,
                                resultStyle = settings.resultStyle,
                                resultHeight = settings.resultHeight,
                                resultKey = resultKey,
                                animStyle = settings.animationStyle,
                                animate = effectiveAnimations,
                                isTablet = isTablet,
                                logicConfig = logicConfig
                            )

                            if (settings.buttonPosition == ButtonPosition.TOP) {
                                controlDock()
                            }

                            HistoryBeadStrip(
                                palette = palette,
                                tokens = tokens,
                                showIndex = settings.showBeadIndex,
                                animate = effectiveAnimations,
                                compact = !bothHidden && settings.showBigRoad && settings.showBeadPlate
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(gap)
                            ) {
                                if (settings.showBigRoad) {
                                    val w = if (settings.showBeadPlate) settings.boardRatio.dragonWeight else 1f
                                    BigRoadBoard(
                                        palette = palette,
                                        tokens = tokens,
                                        boardSize = settings.boardSize,
                                        boardStyle = settings.boardStyle,
                                        animate = effectiveAnimations,
                                        modifier = Modifier
                                            .weight(w)
                                            .fillMaxWidth()
                                    )
                                }
                                if (settings.showBeadPlate) {
                                    val w = if (settings.showBigRoad) settings.boardRatio.beadWeight else 1f
                                    BeadPlateBoard(
                                        palette = palette,
                                        tokens = tokens,
                                        boardSize = settings.boardSize,
                                        boardStyle = settings.boardStyle,
                                        showIndex = settings.showBeadIndex,
                                        animate = effectiveAnimations,
                                        modifier = Modifier
                                            .weight(w)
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
                                            StyledButton(
                                                label = "Mở Cài đặt",
                                                subLabel = null,
                                                bg = palette.neutralBtn,
                                                lip = palette.neutralLip,
                                                textColor = palette.neutralText,
                                                height = 42.dp,
                                                buttonStyle = settings.buttonStyle,
                                                animate = effectiveAnimations,
                                                fontFamily = palette.fontFamily,
                                                onClick = { activeTab = 1 },
                                                modifier = Modifier.width(140.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (settings.buttonPosition == ButtonPosition.BOTTOM) {
                                controlDock()
                            }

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

        if (showSplash && settings.launchAnimStyle != LaunchAnimStyle.NONE) {
            LaunchSplashOverlay(
                key = splashNonce,
                palette = palette,
                launchStyle = settings.launchAnimStyle,
                iconStyle = settings.appIconStyle,
                onDone = { showSplash = false }
            )
        }
    }
}

@Composable
private fun AppIconMark(
    iconStyle: AppIconStyle,
    size: Dp,
    cornerRadius: Dp = 7.dp,
    borderColor: Color = Color(0x28FFFFFF)
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(1.dp, borderColor, shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            drawRect(color = iconStyle.bg)

            if (iconStyle == AppIconStyle.OBSIDIAN) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3310B981), Color.Transparent),
                        center = Offset(w * 0.35f, h * 0.4f),
                        radius = w * 0.7f
                    )
                )
            }

            val k = w / 64f
            // Left ring
            drawCircle(
                color = iconStyle.ring,
                radius = 11.5f * k,
                center = Offset(25f * k, 32f * k),
                style = Stroke(width = 6.5f * k)
            )
            // Right sphere with accent border
            drawCircle(
                color = iconStyle.accent,
                radius = 12f * k,
                center = Offset(41f * k, 32f * k),
                style = Stroke(width = 4f * k)
            )
            drawCircle(
                color = iconStyle.dot,
                radius = 8.5f * k,
                center = Offset(41f * k, 32f * k)
            )
        }
    }
}

@Composable
private fun LaunchSplashOverlay(
    key: Int,
    palette: AppPalette,
    launchStyle: LaunchAnimStyle,
    iconStyle: AppIconStyle,
    onDone: () -> Unit
) {
    val progress = remember(key, launchStyle) { Animatable(0f) }

    LaunchedEffect(key, launchStyle) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200)
        )
        onDone()
    }

    val p = progress.value
    val fadeAlpha = if (p < 0.72f) 1f else (1f - (p - 0.72f) / 0.28f).coerceIn(0f, 1f)

    if (launchStyle == LaunchAnimStyle.CURTAIN) {
        val openProgress = if (p < 0.42f) 0f else ((p - 0.42f) / 0.58f).coerceIn(0f, 1f)
        val easedOpen = 1f - (1f - openProgress) * (1f - openProgress) * (1f - openProgress)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val halfH = maxHeight / 2f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(halfH)
                    .align(Alignment.TopCenter)
                    .offset(y = -halfH * easedOpen)
                    .background(palette.bg)
            ) {
                HorizontalDivider(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    thickness = 1.dp,
                    color = palette.border
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(halfH)
                    .align(Alignment.BottomCenter)
                    .offset(y = halfH * easedOpen)
                    .background(palette.bg)
            ) {
                HorizontalDivider(
                    modifier = Modifier.align(Alignment.TopCenter),
                    thickness = 1.dp,
                    color = palette.border
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .alpha(fadeAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIconMark(iconStyle = iconStyle, size = 68.dp, cornerRadius = 18.dp, borderColor = palette.border)
                Text(
                    text = "TestLogic",
                    color = palette.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = palette.fontFamily
                )
            }
        }
    } else {
        val enterScale = when {
            p < 0.45f -> 0.72f + (p / 0.45f) * 0.34f
            p < 0.72f -> 1.06f - ((p - 0.45f) / 0.27f) * 0.06f
            else -> 1f + ((p - 0.72f) / 0.28f) * 0.05f
        }
        val slideOffset = if (p < 0.52f) (1f - p / 0.52f) * 26f else 0f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(fadeAlpha)
                .background(palette.bg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (launchStyle == LaunchAnimStyle.RING) {
                    Box(
                        modifier = Modifier
                            .width(128.dp)
                            .height(74.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = (-18f - slideOffset).dp)
                                .size(54.dp)
                                .graphicsLayer {
                                    scaleX = enterScale
                                    scaleY = enterScale
                                }
                                .border(8.dp, palette.low, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = (18f + slideOffset).dp)
                                .size(54.dp)
                                .graphicsLayer {
                                    scaleX = enterScale
                                    scaleY = enterScale
                                }
                                .clip(CircleShape)
                                .background(palette.high)
                                .border(3.dp, palette.accent, CircleShape)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = enterScale
                            scaleY = enterScale
                        }
                    ) {
                        AppIconMark(
                            iconStyle = iconStyle,
                            size = 76.dp,
                            cornerRadius = 18.dp,
                            borderColor = palette.border
                        )
                    }
                }

                Text(
                    text = "TestLogic",
                    color = palette.text,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = palette.fontFamily
                )
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    palette: AppPalette,
    iconStyle: AppIconStyle,
    activeTab: Int,
    onSelectTab: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(palette.surface.copy(alpha = if (palette.forceNoMotion) 1f else 0.88f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppIconMark(
                iconStyle = iconStyle,
                size = 26.dp,
                cornerRadius = 7.dp,
                borderColor = palette.border
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (palette.promptLabel != null) {
                    Text(
                        text = "${palette.promptLabel} ",
                        color = palette.accent,
                        fontSize = 15.sp,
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
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(palette.gridBg)
                .border(1.dp, palette.border, RoundedCornerShape(9.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            listOf(0 to "Bảng cầu", 1 to "Cài đặt").forEach { (idx, label) ->
                val active = activeTab == idx
                val fg = if (active) palette.accentText else palette.textMuted
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) palette.accent else Color.Transparent)
                        .clickable { onSelectTab(idx) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        if (idx == 0) {
                            val cell = size.width * 0.42f
                            val gap = size.width * 0.16f
                            drawRoundRect(fg, Offset(0f, 0f), Size(cell, cell), CornerRadius(2f, 2f))
                            drawRoundRect(fg, Offset(cell + gap, 0f), Size(cell, cell), CornerRadius(2f, 2f))
                            drawRoundRect(fg, Offset(0f, cell + gap), Size(cell, cell), CornerRadius(2f, 2f))
                            drawRoundRect(fg, Offset(cell + gap, cell + gap), Size(cell, cell), CornerRadius(2f, 2f))
                        } else {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            drawCircle(fg, radius = size.minDimension * 0.34f, center = Offset(cx, cy), style = Stroke(width = 2f))
                            drawCircle(fg, radius = size.minDimension * 0.13f, center = Offset(cx, cy))
                            for (i in 0 until 4) {
                                val angle = i * (kotlin.math.PI / 2.0)
                                val sx = cx + (kotlin.math.cos(angle) * size.minDimension * 0.34f).toFloat()
                                val sy = cy + (kotlin.math.sin(angle) * size.minDimension * 0.34f).toFloat()
                                val ex = cx + (kotlin.math.cos(angle) * size.minDimension * 0.48f).toFloat()
                                val ey = cy + (kotlin.math.sin(angle) * size.minDimension * 0.48f).toFloat()
                                drawLine(fg, Offset(sx, sy), Offset(ex, ey), strokeWidth = 2f, cap = StrokeCap.Round)
                            }
                        }
                    }
                    Text(
                        text = label,
                        color = fg,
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

private fun resultStageHeight(style: ResultStyle, height: ResultHeight, isTablet: Boolean): Dp {
    return when (height) {
        ResultHeight.COMPACT -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 66.dp else 62.dp
            ResultStyle.SPLIT -> if (isTablet) 104.dp else 96.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 110.dp else 102.dp
            ResultStyle.EDITORIAL -> if (isTablet) 118.dp else 108.dp
            ResultStyle.RING -> if (isTablet) 122.dp else 114.dp
            ResultStyle.DASHBOARD -> if (isTablet) 128.dp else 118.dp
            ResultStyle.SPOTLIGHT -> if (isTablet) 132.dp else 122.dp
        }
        ResultHeight.NORMAL -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 78.dp else 72.dp
            ResultStyle.SPLIT -> if (isTablet) 122.dp else 112.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 132.dp else 120.dp
            ResultStyle.EDITORIAL -> if (isTablet) 138.dp else 128.dp
            ResultStyle.RING -> if (isTablet) 144.dp else 134.dp
            ResultStyle.DASHBOARD -> if (isTablet) 150.dp else 138.dp
            ResultStyle.SPOTLIGHT -> if (isTablet) 154.dp else 142.dp
        }
        ResultHeight.TALL -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 94.dp else 86.dp
            ResultStyle.SPLIT -> if (isTablet) 144.dp else 130.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 156.dp else 144.dp
            ResultStyle.EDITORIAL -> if (isTablet) 164.dp else 152.dp
            ResultStyle.RING -> if (isTablet) 168.dp else 156.dp
            ResultStyle.DASHBOARD -> if (isTablet) 174.dp else 160.dp
            ResultStyle.SPOTLIGHT -> if (isTablet) 180.dp else 166.dp
        }
    }
}

@Composable
private fun ThinkingVisualView(
    palette: AppPalette,
    style: ThinkingAnimStyle,
    stepText: String,
    stepIndex: Int,
    animate: Boolean,
    compact: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "thinking")
    val phaseLinear by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "linear"
    )
    val phaseWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )
    val tLin = if (animate) phaseLinear else 0.45f
    val tWave = if (animate) phaseWave else 0.6f

    when (style) {
        ThinkingAnimStyle.PULSE -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                Canvas(modifier = Modifier.size(if (compact) 32.dp else 40.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension / 2f
                    val colors = listOf(palette.low, palette.high, palette.accent)
                    colors.forEachIndexed { idx, col ->
                        val p = ((tLin + idx * 0.33f) % 1f)
                        drawCircle(
                            color = col.copy(alpha = (1f - p) * 0.85f),
                            radius = maxR * (0.28f + 0.72f * p),
                            center = center,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                    drawCircle(color = palette.accent, radius = maxR * 0.22f, center = center)
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compact) {
                        Text(
                            text = "Đang đồng bộ chuỗi phiên & bệt hiện tại",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = palette.fontFamily,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.MATRIX -> {
            val baseHeights = listOf(0.45f, 0.82f, 0.58f, 1f, 0.72f, 0.9f, 0.54f, 0.85f, 0.42f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.height(if (compact) 24.dp else 34.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    baseHeights.forEachIndexed { i, base ->
                        val localPhase = ((tLin + i * 0.11f) % 1f)
                        val pulse = if (localPhase < 0.5f) localPhase * 2f else (1f - localPhase) * 2f
                        val frac = (0.28f + base * 0.72f * (0.4f + 0.6f * pulse)).coerceIn(0.25f, 1f)
                        val col = when (i % 3) {
                            0 -> palette.low
                            1 -> palette.accent
                            else -> palette.high
                        }
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .fillMaxHeight(frac)
                                .clip(CircleShape)
                                .background(col)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compact) {
                        Text(
                            text = "Quét mẫu L/H theo tần suất",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.ORBIT -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                val shiftDp = ((tWave * 2f - 1f) * 18f).dp
                Box(
                    modifier = Modifier
                        .width(62.dp)
                        .height(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(20.dp)
                            .clip(CircleShape)
                            .border(1.dp, palette.border, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = shiftDp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(palette.low),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "L",
                            color = palette.lowText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = -shiftDp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(palette.high),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "H",
                            color = palette.highText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!compact) {
                        Text(
                            text = "Cân bằng hai nhánh L · H",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = palette.fontFamily,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.TYPEWRITER -> {
            val filled = (((stepIndex % 3) + 1) * 3).coerceAtMost(10)
            val bar = "█".repeat(filled) + "░".repeat(10 - filled)
            val cursorVisible = !animate || tLin < 0.55f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.gridBg)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ">",
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .width(7.dp)
                            .height(13.dp)
                            .background(if (cursorVisible) palette.accent else Color.Transparent)
                    )
                }
                if (!compact) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "[$bar]",
                            color = palette.lowTop,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${min(99, (stepIndex + 1) * 31)}%",
                            color = palette.textMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.SHIMMER -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.gridBg)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "L --%",
                        color = palette.lowTop.copy(alpha = 0.65f),
                        fontSize = if (compact) 13.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "--% H",
                        color = palette.highTop.copy(alpha = 0.65f),
                        fontSize = if (compact) 13.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                if (!compact) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(palette.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.45f)
                                .offset(x = ((tWave * 130f).dp))
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.low, palette.accent, palette.high)
                                    )
                                )
                        )
                    }
                }
            }
        }

        ThinkingAnimStyle.SCANNER -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(3) { i ->
                        val p = ((tLin + i * 0.22f) % 1f)
                        val dotAlpha = if (animate) (0.3f + 0.7f * (1f - kotlin.math.abs(p - 0.5f) * 2f)) else 0.85f
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                    }
                    Text(
                        text = stepText,
                        color = palette.text,
                        fontSize = if (compact) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(if (compact) 7.dp else 11.dp)
                        .clip(CircleShape)
                        .background(palette.gridBg)
                        .border(1.dp, palette.border, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.42f)
                            .offset(x = (tWave * 140f).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        palette.accent,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStageView(
    palette: AppPalette,
    prediction: Prediction?,
    errorText: String?,
    isThinking: Boolean,
    thinkingStep: Int,
    thinkingAnimStyle: ThinkingAnimStyle,
    stats: HistoryStats,
    resultStyle: ResultStyle,
    resultHeight: ResultHeight,
    resultKey: Int,
    animStyle: AnimationStyle,
    animate: Boolean,
    isTablet: Boolean,
    logicConfig: LogicConfig = LogicConfig()
) {
    val cardShape = RoundedCornerShape(palette.cardRadius)
    val boxHeight = resultStageHeight(resultStyle, resultHeight, isTablet)
    val minSessions = PredictionEngine.effectiveMinSessions(logicConfig)
    val isFixedMode = logicConfig.mode == LogicMode.FIXED
    val activeConfigKey = PredictionEngine.activeConfigKey(logicConfig)
    val progressTarget = min(1f, stats.total.toFloat() / minSessions.toFloat())
    val animSpecFloat: FiniteAnimationSpec<Float> = when (animStyle) {
        AnimationStyle.SPRING -> spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
        AnimationStyle.ZOOM -> tween(240)
        AnimationStyle.SMOOTH -> tween(280)
        AnimationStyle.INSTANT -> tween(0)
    }
    val animatedProgress by animateFloatAsState(progressTarget, animSpecFloat, label = "prog")
    val progress = if (animate) animatedProgress else progressTarget

    val lowRatioTarget = if (prediction != null) prediction.firstPercent / 100f else progressTarget
    val animatedLowRatio by animateFloatAsState(lowRatioTarget, animSpecFloat, label = "ratio")
    val lowRatio = if (animate) animatedLowRatio else lowRatioTarget

    val popScale = remember { Animatable(1f) }
    LaunchedEffect(resultKey, animate, animStyle) {
        if (animate && resultKey > 0 && !isThinking) {
            val startScale = if (animStyle == AnimationStyle.ZOOM) 0.90f else 0.96f
            popScale.snapTo(startScale)
            popScale.animateTo(1f, animSpecFloat)
        } else {
            popScale.snapTo(1f)
        }
    }

    val isReady = stats.total >= minSessions
    val lLeads = prediction != null && !isThinking && prediction.firstPercent > prediction.secondPercent
    val hLeads = prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent
    val delta = if (prediction != null) kotlin.math.abs(prediction.firstPercent - prediction.secondPercent) else 0
    val activeSteps = if (isFixedMode) THINKING_STEPS_FIXED else THINKING_STEPS
    val stepText = activeSteps[thinkingStep % activeSteps.size]

    val verdictLabel = when {
        isThinking -> stepText
        errorText != null -> errorText
        prediction != null -> when {
            lLeads -> "Ưu tiên L · chênh +$delta%"
            hLeads -> "Ưu tiên H · chênh +$delta%"
            else -> "Cân bằng 50 / 50"
        }
        isReady -> "Đủ $minSessions phiên · Nhấn Dự đoán"
        else -> "Cần thêm ${minSessions - stats.total} phiên"
    }

    val statusText = when {
        isThinking -> stepText
        errorText != null -> errorText
        prediction != null -> "Tỷ lệ dự đoán tiếp theo"
        isReady -> "Đủ $minSessions phiên · Nhấn Dự đoán"
        else -> "Cần thêm ${minSessions - stats.total} phiên nữa"
    }

    val streakText = if (stats.currentStreakToken != null && stats.currentStreakLength >= 2) {
        "${if (stats.currentStreakLength >= 4) "Rồng " else "Chuỗi "}${stats.currentStreakToken.name}×${stats.currentStreakLength}"
    } else "—"

    val footerStrip: @Composable () -> Unit = {
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(palette.gridBg.copy(alpha = 0.65f))
                .padding(horizontal = if (isTablet) 22.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tổng ${stats.total}  ·  ${stats.lowCount}L/${stats.highCount}H  ·  Bệt ${stats.maxLowStreak}/${stats.maxHighStreak}  ·  Rồng ${stats.dragonRuns}",
                color = palette.textMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isFixedMode) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.surface)
                        .border(1.dp, palette.accent, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "EXP · $activeConfigKey",
                        color = palette.accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
            }
            Text(
                text = streakText,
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(boxHeight)
            .clip(cardShape)
            .background(palette.surface)
            .border(
                width = 1.dp,
                color = when {
                    errorText != null -> palette.high.copy(alpha = 0.7f)
                    lLeads && !palette.forceNoMotion -> palette.low.copy(alpha = 0.45f)
                    hLeads && !palette.forceNoMotion -> palette.high.copy(alpha = 0.45f)
                    else -> palette.border
                },
                shape = cardShape
            )
    ) {
        if (!palette.forceNoMotion && prediction != null && !isThinking) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowColor = when {
                    lLeads -> palette.low
                    hLeads -> palette.high
                    else -> palette.accent
                }
                val cx = when {
                    lLeads -> size.width * 0.18f
                    hLeads -> size.width * 0.82f
                    else -> size.width * 0.5f
                }
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = if (palette.isLight) 0.10f else 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(cx, size.height * 0.4f),
                        radius = size.width * 0.55f
                    )
                )
            }
        }
        Column(modifier = Modifier.fillMaxSize()) {
        if (isThinking) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = if (isTablet) 22.dp else 12.dp),
                contentAlignment = Alignment.Center
            ) {
                ThinkingVisualView(
                    palette = palette,
                    style = thinkingAnimStyle,
                    stepText = stepText,
                    stepIndex = thinkingStep,
                    animate = animate,
                    compact = resultStyle == ResultStyle.COMPACT
                )
            }
            if (resultStyle != ResultStyle.COMPACT) footerStrip()
        } else {
            when (resultStyle) {
                ResultStyle.COMPACT -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 22.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (prediction != null) "L ${prediction.firstText}" else "L --%",
                            color = if (prediction != null) palette.lowTop else palette.textSubtle,
                            fontSize = if (isTablet) 28.sp else 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ResultGaugeBar(palette, prediction, false, thinkingStep, isReady, lowRatio, progress, 10.dp)
                        }
                        Text(
                            text = if (prediction != null) "${prediction.secondText} H" else "--% H",
                            color = if (prediction != null) palette.highTop else palette.textSubtle,
                            fontSize = if (isTablet) 28.sp else 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                }

                ResultStyle.SPOTLIGHT -> {
                    val leadColor = when {
                        lLeads -> palette.low
                        hLeads -> palette.high
                        else -> palette.accent
                    }
                    val leadSoft = when {
                        lLeads -> palette.lowSoft
                        hLeads -> palette.highSoft
                        else -> palette.gridBg
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 24.dp else 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = prediction?.firstText ?: "--%",
                                    color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Column {
                                    Text("L · THẤP", color = palette.lowTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                                    Text("${stats.lowCount} lần · bệt ${stats.maxLowStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            if (isTablet) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(leadSoft)
                                        .border(1.dp, if (prediction != null || errorText != null) leadColor else palette.border, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = verdictLabel,
                                        color = if (errorText != null) palette.highTop else if (prediction != null) leadColor else palette.text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = palette.fontFamily
                                    )
                                    Text(
                                        text = if (prediction != null) "Tính từ ${stats.total} phiên" else "Sẵn sàng ${progressRatioInt(stats.total, minSessions)}%",
                                        color = palette.textMuted,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("H · CAO", color = palette.highTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                                    Text("${stats.highCount} lần · bệt ${stats.maxHighStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                Text(
                                    text = prediction?.secondText ?: "--%",
                                    color = if (prediction != null) palette.highTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        if (!isTablet) {
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else if (prediction != null) leadColor else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        ResultGaugeBar(palette, prediction, false, thinkingStep, isReady, lowRatio, progress, if (isTablet) 20.dp else 16.dp)
                    }
                    footerStrip()
                }

                ResultStyle.DASHBOARD -> {
                    val lowShare = if (stats.total > 0) ((stats.lowCount * 100f) / stats.total).roundToInt() else 0
                    val highShare = if (stats.total > 0) 100 - lowShare else 0
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 16.dp else 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.lowSoft)
                                .border(if (lLeads) 2.dp else 1.dp, if (lLeads) palette.low else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("L · THẤP", color = palette.lowTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                                Text("${stats.lowCount}/${stats.total}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 34.sp else 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.gridBg)
                            ) {
                                val fill = (if (prediction != null) prediction.firstPercent else lowShare) / 100f
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(palette.low)
                                )
                            }
                        }

                        if (isTablet) {
                            Column(
                                modifier = Modifier
                                    .width(176.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.gridBg)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text("TRẠNG THÁI", color = palette.textSubtle, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = verdictLabel,
                                    color = if (errorText != null) palette.highTop else if (lLeads) palette.lowTop else if (hLeads) palette.highTop else palette.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = palette.fontFamily,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Text(
                                    text = "Bệt ${stats.maxLowStreak}/${stats.maxHighStreak} · Rồng ${stats.dragonRuns}",
                                    color = palette.textMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.highSoft)
                                .border(if (hLeads) 2.dp else 1.dp, if (hLeads) palette.high else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${stats.highCount}/${stats.total}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                Text("H · CAO", color = palette.highTop, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = palette.fontFamily)
                            }
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 34.sp else 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.gridBg),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                val fill = (if (prediction != null) prediction.secondPercent else highShare) / 100f
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(palette.high)
                                )
                            }
                        }
                    }
                    footerStrip()
                }

                ResultStyle.RING -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 24.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.low))
                                Text("L · Thấp", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 40.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text("${stats.lowCount} phiên · bệt ${stats.maxLowStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }

                        Box(
                            modifier = Modifier.size(if (isTablet) 90.dp else 78.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val sweepColor = if (prediction != null) palette.low else if (isReady) palette.accent else palette.textSubtle
                            val trackColor = if (prediction != null) palette.high else palette.border
                            val sweepDeg = 360f * lowRatio.coerceIn(0f, 1f)
                            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                val strokePx = 9.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = sweepColor,
                                    startAngle = -90f,
                                    sweepAngle = sweepDeg,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when {
                                        errorText != null -> "!"
                                        prediction != null -> if (delta == 0) "50/50" else "+$delta%"
                                        else -> "${stats.total}/$minSessions"
                                    },
                                    color = when {
                                        errorText != null -> palette.highTop
                                        lLeads -> palette.lowTop
                                        hLeads -> palette.highTop
                                        prediction != null -> palette.accent
                                        else -> palette.text
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = when {
                                        prediction == null -> "Tiến độ"
                                        lLeads -> "L dẫn"
                                        hLeads -> "H dẫn"
                                        else -> "Bằng"
                                    },
                                    color = palette.textSubtle,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = palette.fontFamily
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.high))
                            }
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 40.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text("${stats.highCount} phiên · bệt ${stats.maxHighStreak}", color = palette.textMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    footerStrip()
                }

                ResultStyle.EDITORIAL -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 26.dp else 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "THÔNG BÁO DỰ ĐOÁN",
                                color = palette.textSubtle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = palette.fontFamily
                            )
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else if (lLeads) palette.lowTop else if (hLeads) palette.highTop else palette.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Thấp (L)", color = palette.lowTop, fontSize = if (isTablet) 13.sp else 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = prediction?.firstText ?: "--%",
                                    color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(38.dp)
                                    .background(palette.border)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = prediction?.secondText ?: "--%",
                                    color = if (prediction != null) palette.highTop else palette.textSubtle,
                                    fontSize = if (isTablet) 42.sp else 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text("Cao (H)", color = palette.highTop, fontSize = if (isTablet) 13.sp else 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            }
                        }
                    }
                    footerStrip()
                }

                ResultStyle.SPLIT -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 22.dp else 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("L · Thấp (${stats.lowCount})", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            Text(
                                text = verdictLabel,
                                color = if (errorText != null) palette.highTop else palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("(${stats.highCount}) H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.gridBg)
                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        ) {
                            if (prediction != null) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(max(0.05f, lowRatio))
                                            .background(palette.low)
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = prediction.firstText,
                                            color = palette.lowText,
                                            fontSize = if (isTablet) 24.sp else 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(max(0.05f, 1f - lowRatio))
                                            .background(palette.high)
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = prediction.secondText,
                                            color = palette.highText,
                                            fontSize = if (isTablet) 24.sp else 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("L --%", color = palette.textSubtle, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("${progressRatioInt(stats.total, minSessions)}% sẵn sàng", color = palette.textMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text("--% H", color = palette.textSubtle, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(2.dp)
                                    .align(Alignment.Center)
                                    .background(Color(0x70000000))
                            )
                        }
                    }
                    footerStrip()
                }

                ResultStyle.CARDS -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 18.dp else 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.lowSoft)
                                .border(if (lLeads) 2.dp else 1.dp, if (lLeads) palette.low else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = if (isTablet) 18.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("L · Thấp", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = if (lLeads) "Cao hơn +$delta%" else "${stats.lowCount} phiên",
                                    color = palette.textMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 36.sp else 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.highSoft)
                                .border(if (hLeads) 2.dp else 1.dp, if (hLeads) palette.high else palette.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = if (isTablet) 18.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 36.sp else 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text("H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                                Text(
                                    text = if (errorText != null) "Thiếu phiên" else if (hLeads) "Cao hơn +$delta%" else "${stats.highCount} phiên",
                                    color = palette.textMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                    footerStrip()
                }

                ResultStyle.HERO -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = popScale.value
                                scaleY = popScale.value
                            }
                            .padding(horizontal = if (isTablet) 24.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isTablet) 20.dp else 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.width(if (isTablet) 144.dp else 86.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.low))
                                Text(
                                    text = if (isTablet && lLeads) "L · Cao hơn" else "L · Thấp",
                                    color = if (lLeads) palette.lowTop else palette.textMuted,
                                    fontSize = if (isTablet) 12.sp else 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = palette.fontFamily,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = prediction?.firstText ?: "--%",
                                color = if (prediction != null) palette.lowTop else palette.textSubtle,
                                fontSize = if (isTablet) 42.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = statusText,
                                color = if (errorText != null) palette.highTop else palette.textMuted,
                                fontSize = if (isTablet) 12.sp else 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ResultGaugeBar(
                                palette = palette,
                                prediction = prediction,
                                isThinking = false,
                                thinkingStep = thinkingStep,
                                isReady = isReady,
                                lowRatio = lowRatio,
                                progress = progress,
                                barHeight = if (isTablet) 18.dp else 14.dp
                            )
                        }

                        Column(
                            modifier = Modifier.width(if (isTablet) 144.dp else 86.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = if (isTablet && hLeads) "Cao hơn · H" else "H · Cao",
                                    color = if (hLeads) palette.highTop else palette.textMuted,
                                    fontSize = if (isTablet) 12.sp else 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = palette.fontFamily,
                                    maxLines = 1
                                )
                                Box(Modifier.size(8.dp).clip(CircleShape).background(palette.high))
                            }
                            Text(
                                text = prediction?.secondText ?: "--%",
                                color = if (prediction != null) palette.highTop else palette.textSubtle,
                                fontSize = if (isTablet) 42.sp else 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }
                    footerStrip()
                }
            }
        }
        }
    }
}

private fun progressRatioInt(total: Int, minSessions: Int = PredictionEngine.MIN_SESSIONS): Int =
    min(100, ((total.toFloat() / minSessions.toFloat()) * 100f).roundToInt())

@Composable
private fun ResultGaugeBar(
    palette: AppPalette,
    prediction: Prediction?,
    isThinking: Boolean,
    thinkingStep: Int,
    isReady: Boolean,
    lowRatio: Float,
    progress: Float,
    barHeight: Dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight)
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
                        .then(
                            if (palette.forceNoMotion) {
                                Modifier.background(palette.low)
                            } else {
                                Modifier.background(
                                    Brush.horizontalGradient(
                                        listOf(palette.lowTop, palette.low)
                                    )
                                )
                            }
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(max(0.01f, 1f - lowRatio))
                        .then(
                            if (palette.forceNoMotion) {
                                Modifier.background(palette.high)
                            } else {
                                Modifier.background(
                                    Brush.horizontalGradient(
                                        listOf(palette.high, palette.highTop)
                                    )
                                )
                            }
                        )
                )
            }
            if (!palette.forceNoMotion) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.36f)
                        .align(Alignment.TopCenter)
                        .background(Color.White.copy(alpha = 0.22f))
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
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .align(Alignment.Center)
                .background(Color(0xBB000000))
        )
    }
}

@Composable
private fun BeadSphere(
    palette: AppPalette,
    token: Token,
    size: Dp,
    roundedSquare: Boolean = false,
    isSelected: Boolean = false,
    isLatest: Boolean = false,
    showOutline: Boolean = false,
    showIndex: Boolean = false,
    indexNumber: Int = 0,
    animate: Boolean = true,
    fontSizeSp: Float = 11f,
    onClick: (() -> Unit)? = null
) {
    val isLow = token == Token.L
    val topColor = if (isLow) palette.lowTop else palette.highTop
    val midColor = if (isLow) palette.low else palette.high
    val lipColor = if (isLow) palette.lowLip else palette.highLip
    val fgColor = if (isLow) palette.lowText else palette.highText
    val shape = if (roundedSquare) RoundedCornerShape(6.dp) else CircleShape

    val popScale = remember { Animatable(if (isLatest && animate) 0.55f else 1f) }
    LaunchedEffect(isLatest, animate, indexNumber) {
        if (isLatest && animate) {
            popScale.snapTo(0.55f)
            popScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        } else {
            popScale.snapTo(1f)
        }
    }

    val pulseAlpha = if (isLatest && animate && !palette.forceNoMotion) {
        val inf = rememberInfiniteTransition(label = "beadPulse")
        val a by inf.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "beadPulseA"
        )
        a
    } else 0f

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (pulseAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.18f
                        scaleY = 1.18f
                    }
                    .clip(shape)
                    .border(2.dp, midColor.copy(alpha = pulseAlpha * 0.7f), shape)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(
                    if (palette.forceNoMotion) {
                        Modifier.background(midColor)
                    } else {
                        Modifier.background(Color.Transparent)
                    }
                )
                .then(
                    when {
                        isSelected -> Modifier.border(2.dp, palette.accent, shape)
                        showOutline -> Modifier.border(1.8.dp, Color(0x88FFFFFF), shape)
                        else -> Modifier.border(1.dp, Color(0x36000000), shape)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!palette.forceNoMotion) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radialCenter = Offset(this.size.width * 0.32f, this.size.height * 0.28f)
                    val radius = max(this.size.width, this.size.height) * 0.88f
                    val brush = Brush.radialGradient(
                        colors = listOf(topColor, midColor, lipColor),
                        center = radialCenter,
                        radius = radius
                    )
                    if (roundedSquare) {
                        drawRoundRect(
                            brush = brush,
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    } else {
                        drawCircle(brush = brush)
                    }
                    // Soft specular shine bubble top-left matching React glossy beads
                    drawOval(
                        color = Color.White.copy(alpha = if (palette.isLight) 0.42f else 0.36f),
                        topLeft = Offset(this.size.width * 0.18f, this.size.height * 0.11f),
                        size = Size(this.size.width * 0.38f, this.size.height * 0.22f)
                    )
                    // Subtle lower rim shadow
                    drawOval(
                        color = Color.Black.copy(alpha = 0.16f),
                        topLeft = Offset(this.size.width * 0.20f, this.size.height * 0.80f),
                        size = Size(this.size.width * 0.60f, this.size.height * 0.16f)
                    )
                }
            }
            Text(
                text = token.name,
                color = fgColor,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = palette.fontFamily
            )
            if (showIndex) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(palette.surface)
                        .border(0.5.dp, palette.border, CircleShape)
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "$indexNumber",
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

@Composable
private fun HistoryBeadStrip(
    palette: AppPalette,
    tokens: List<Token>,
    showIndex: Boolean,
    animate: Boolean,
    compact: Boolean
) {
    val visibleTokens = remember(tokens) { tokens.takeLast(MAX_HISTORY_BEADS) }
    val startIdx = max(0, tokens.size - visibleTokens.size)
    val listState = rememberLazyListState()
    var selectedGlobalIdx by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(visibleTokens.size) {
        if (visibleTokens.isNotEmpty()) {
            if (animate) listState.animateScrollToItem(visibleTokens.lastIndex)
            else listState.scrollToItem(visibleTokens.lastIndex)
        }
    }

    val activeGlobalIdx = selectedGlobalIdx?.takeIf { it in startIdx until tokens.size }
        ?: tokens.lastIndex.takeIf { it >= 0 }
    val beadSize = if (compact) 30.dp else 34.dp
    val shape = RoundedCornerShape(palette.cardRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (tokens.size > MAX_HISTORY_BEADS)
                        "Lịch sử hạt · ${MAX_HISTORY_BEADS} gần nhất / ${tokens.size}"
                    else "Lịch sử hạt · ${tokens.size} phiên",
                    color = palette.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = palette.fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (activeGlobalIdx != null) "#${activeGlobalIdx + 1} ${tokens[activeGlobalIdx].name}" else "—",
                color = when (activeGlobalIdx?.let { tokens[it] }) {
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
            if (visibleTokens.isEmpty()) {
                Text(
                    text = "Nhấn Thêm L hoặc Thêm H để ghi tối đa 15 hạt gần nhất",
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
                    itemsIndexed(visibleTokens) { idx, token ->
                        val globalIdx = startIdx + idx
                        val isLatest = globalIdx == tokens.lastIndex
                        BeadSphere(
                            palette = palette,
                            token = token,
                            size = beadSize,
                            roundedSquare = false,
                            isSelected = selectedGlobalIdx == globalIdx,
                            isLatest = isLatest,
                            showIndex = showIndex,
                            indexNumber = globalIdx + 1,
                            animate = animate,
                            fontSizeSp = if (compact) 11f else 12f,
                            onClick = {
                                selectedGlobalIdx = if (selectedGlobalIdx == globalIdx) null else globalIdx
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun boardGridColor(palette: AppPalette, boardStyle: BoardStyle): Color = when (boardStyle) {
    BoardStyle.MINIMAL -> palette.gridLine.copy(alpha = 0.35f)
    BoardStyle.BORDERED -> palette.border.copy(alpha = 0.85f)
    else -> palette.gridLine
}

@Composable
private fun BigRoadBoard(
    palette: AppPalette,
    tokens: List<Token>,
    boardSize: BoardSize,
    boardStyle: BoardStyle,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val data = remember(tokens) { RoadLogic.buildBigRoad(tokens) }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val shape = RoundedCornerShape(palette.cardRadius)
    val latest = data.cells.lastOrNull()
    var selectedSession by remember { mutableStateOf<Int?>(null) }
    val inspected = selectedSession?.let { s -> data.cells.firstOrNull { it.sessionIndex == s } } ?: latest
    val lineColor = boardGridColor(palette, boardStyle)

    val latestPulseAlpha = if (animate && !palette.forceNoMotion && latest != null) {
        val inf = rememberInfiniteTransition(label = "roadPulse")
        val a by inf.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "roadPulseA"
        )
        a
    } else 0f

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surface)
            .border(if (boardStyle == BoardStyle.BORDERED) 1.5.dp else 1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Bảng Đường Rồng · Big Road",
                    color = palette.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = palette.fontFamily,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).border(1.8.dp, palette.low, CircleShape))
                        Text("L", color = palette.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).border(1.8.dp, palette.high, CircleShape))
                        Text("H", color = palette.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
            Text(
                text = if (inspected != null)
                    "#${inspected.sessionIndex} ${inspected.token.name} · ×${inspected.streakLength}${if (inspected.isTurn) " ↳" else ""}"
                else "Chờ phiên",
                color = if (inspected == null) palette.textSubtle
                else if (inspected.token == Token.L) palette.lowTop else palette.highTop,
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
                .background(if (boardStyle == BoardStyle.MINIMAL) Color.Transparent else palette.gridBg)
                .then(
                    if (boardStyle == BoardStyle.MINIMAL) {
                        Modifier
                    } else {
                        Modifier.border(1.dp, palette.border, RoundedCornerShape(8.dp))
                    }
                ),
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
                    if (boardStyle != BoardStyle.MINIMAL) {
                        val strokeW = if (boardStyle == BoardStyle.BORDERED) 1.6f else 1f
                        for (c in 0..totalCols) {
                            val x = c * cellPx
                            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeW)
                        }
                        for (r in 0..RoadLogic.ROAD_ROWS) {
                            val y = r * cellPx
                            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeW)
                        }
                    }
                    for (i in 1 until data.cells.size) {
                        val prev = data.cells[i - 1]
                        val curr = data.cells[i]
                        if (curr.token == prev.token && curr.streakLength > 1) {
                            val color = if (curr.token == Token.L) palette.low else palette.high
                            val isDragon = curr.streakLength >= 4
                            drawLine(
                                color = color.copy(alpha = if (isDragon) 0.78f else 0.36f),
                                start = Offset(prev.col * cellPx + cellPx / 2f, prev.row * cellPx + cellPx / 2f),
                                end = Offset(curr.col * cellPx + cellPx / 2f, curr.row * cellPx + cellPx / 2f),
                                strokeWidth = if (isDragon) max(4f, cellPx * 0.11f) else 2.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                val ringDp = cellDp * 0.74f
                val isFilled = boardStyle == BoardStyle.FILLED
                val nodeShape = if (isFilled) RoundedCornerShape(6.dp) else CircleShape
                data.cells.forEach { cell ->
                    val isLow = cell.token == Token.L
                    val isLatest = latest != null && cell.sessionIndex == latest.sessionIndex
                    val isSelected = selectedSession == cell.sessionIndex
                    val nodeColor = if (isLow) palette.low else palette.high
                    Box(
                        modifier = Modifier
                            .offset(x = cellDp * cell.col, y = cellDp * cell.row)
                            .size(cellDp)
                            .clickable {
                                selectedSession = if (selectedSession == cell.sessionIndex) null else cell.sessionIndex
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLatest && latestPulseAlpha > 0f) {
                            Box(
                                modifier = Modifier
                                    .size(ringDp)
                                    .graphicsLayer {
                                        scaleX = 1.24f
                                        scaleY = 1.24f
                                    }
                                    .clip(nodeShape)
                                    .border(1.8.dp, nodeColor.copy(alpha = latestPulseAlpha * 0.7f), nodeShape)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(ringDp)
                                .clip(nodeShape)
                                .background(
                                    when {
                                        isFilled -> nodeColor
                                        isLow -> palette.lowSoft
                                        else -> palette.highSoft
                                    }
                                )
                                .border(
                                    width = when {
                                        isSelected -> 2.4.dp
                                        boardStyle == BoardStyle.BORDERED -> 2.6.dp
                                        cellDp < 24.dp -> 1.8.dp
                                        else -> 2.2.dp
                                    },
                                    color = if (isSelected) palette.accent else nodeColor,
                                    shape = nodeShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.token.name,
                                color = when {
                                    isFilled -> if (isLow) palette.lowText else palette.highText
                                    isLow -> palette.lowTop
                                    else -> palette.highTop
                                },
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
    boardStyle: BoardStyle,
    showIndex: Boolean,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val data = remember(tokens) { RoadLogic.buildBeadPlate(tokens) }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val shape = RoundedCornerShape(palette.cardRadius)
    val latest = data.cells.lastOrNull()
    var selectedSession by remember { mutableStateOf<Int?>(null) }
    val inspected = selectedSession?.let { s -> data.cells.firstOrNull { it.sessionIndex == s } } ?: latest
    val lineColor = boardGridColor(palette, boardStyle)

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surface)
            .border(if (boardStyle == BoardStyle.BORDERED) 1.5.dp else 1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Bảng Hạt · Bead Plate",
                    color = palette.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = palette.fontFamily,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(palette.low))
                        Text("L", color = palette.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(palette.high))
                        Text("H", color = palette.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
            Text(
                text = if (inspected != null) "#${inspected.sessionIndex} ${inspected.token.name}" else "0 phiên",
                color = if (inspected == null) palette.textSubtle
                else if (inspected.token == Token.L) palette.lowTop else palette.highTop,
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
                .background(if (boardStyle == BoardStyle.MINIMAL) Color.Transparent else palette.gridBg)
                .then(
                    if (boardStyle == BoardStyle.MINIMAL) {
                        Modifier
                    } else {
                        Modifier.border(1.dp, palette.border, RoundedCornerShape(8.dp))
                    }
                ),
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
                    if (boardStyle != BoardStyle.MINIMAL) {
                        val strokeW = if (boardStyle == BoardStyle.BORDERED) 1.6f else 1f
                        for (c in 0..totalCols) {
                            val x = c * cellPx
                            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeW)
                        }
                        for (r in 0..RoadLogic.ROAD_ROWS) {
                            val y = r * cellPx
                            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeW)
                        }
                    }
                }

                val beadDp = cellDp * 0.78f
                val showBadge = showIndex && cellDp >= 26.dp
                val isOutline = boardStyle == BoardStyle.MINIMAL || boardStyle == BoardStyle.BORDERED
                val isSquare = boardStyle == BoardStyle.FILLED
                data.cells.forEach { cell ->
                    val isLatest = latest != null && cell.sessionIndex == latest.sessionIndex
                    Box(
                        modifier = Modifier
                            .offset(x = cellDp * cell.col, y = cellDp * cell.row)
                            .size(cellDp),
                        contentAlignment = Alignment.Center
                    ) {
                        BeadSphere(
                            palette = palette,
                            token = cell.token,
                            size = beadDp,
                            roundedSquare = isSquare,
                            isSelected = selectedSession == cell.sessionIndex,
                            isLatest = isLatest,
                            showOutline = isOutline,
                            showIndex = showBadge,
                            indexNumber = cell.sessionIndex,
                            animate = animate,
                            fontSizeSp = max(9f, cellDp.value * 0.36f),
                            onClick = {
                                selectedSession = if (selectedSession == cell.sessionIndex) null else cell.sessionIndex
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlDock(
    palette: AppPalette,
    settings: AppSettings,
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
    val useTabletRow = when (settings.buttonLayout) {
        ButtonLayout.TABLET -> true
        ButtonLayout.PHONE, ButtonLayout.REVERSE -> false
        ButtonLayout.AUTO -> isTablet
    }
    val reversed = settings.buttonLayout == ButtonLayout.REVERSE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        if (useTabletRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StyledButton(
                    label = "Thêm L", subLabel = "Thấp",
                    bg = palette.low, topColor = palette.lowTop, lip = palette.lowLip, textColor = palette.lowText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onAddLow, modifier = Modifier.weight(2.8f)
                )
                StyledButton(
                    label = "Hoàn tác", subLabel = null, iconKind = "undo",
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = hasTokens && !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onUndo, modifier = Modifier.weight(1.8f)
                )
                StyledButton(
                    label = if (isThinking) "Đang nghĩ" else "Dự đoán", subLabel = null, iconKind = "dice",
                    bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onPredict, modifier = Modifier.weight(2.3f)
                )
                StyledButton(
                    label = "Xóa", subLabel = null, iconKind = "trash",
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = hasClearable, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onClear, modifier = Modifier.weight(1.5f)
                )
                StyledButton(
                    label = "Thêm H", subLabel = "Cao",
                    bg = palette.high, topColor = palette.highTop, lip = palette.highLip, textColor = palette.highText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onAddHigh, modifier = Modifier.weight(2.8f)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val lowBtn: @Composable (Modifier) -> Unit = { m ->
                    StyledButton(
                        label = "Thêm L", subLabel = "Thấp",
                        bg = palette.low, topColor = palette.lowTop, lip = palette.lowLip, textColor = palette.lowText,
                        height = settings.buttonHeight.primaryDp, buttonStyle = settings.buttonStyle,
                        enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                        onClick = onAddLow, modifier = m
                    )
                }
                val highBtn: @Composable (Modifier) -> Unit = { m ->
                    StyledButton(
                        label = "Thêm H", subLabel = "Cao",
                        bg = palette.high, topColor = palette.highTop, lip = palette.highLip, textColor = palette.highText,
                        height = settings.buttonHeight.primaryDp, buttonStyle = settings.buttonStyle,
                        enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                        onClick = onAddHigh, modifier = m
                    )
                }
                if (reversed) {
                    highBtn(Modifier.weight(1f))
                    lowBtn(Modifier.weight(1f))
                } else {
                    lowBtn(Modifier.weight(1f))
                    highBtn(Modifier.weight(1f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StyledButton(
                    label = "Hoàn tác", subLabel = null, iconKind = "undo",
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = hasTokens && !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onUndo, modifier = Modifier.weight(1.2f)
                )
                StyledButton(
                    label = "Xóa", subLabel = null, iconKind = "trash",
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = hasClearable, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onClear, modifier = Modifier.weight(0.9f)
                )
                StyledButton(
                    label = if (isThinking) "Đang nghĩ..." else "Dự đoán", subLabel = null, iconKind = "dice",
                    bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onPredict, modifier = Modifier.weight(1.5f)
                )
            }
        }
    }
}

@Composable
private fun StyledButtonIcon(kind: String, tint: Color, size: Dp = 13.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = max(1.6f, w * 0.13f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            "undo" -> {
                val p = Path().apply {
                    moveTo(w * 0.34f, h * 0.22f)
                    lineTo(w * 0.14f, h * 0.42f)
                    lineTo(w * 0.34f, h * 0.62f)
                }
                drawPath(p, color = tint, style = stroke)
                val arcPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.42f)
                    lineTo(w * 0.66f, h * 0.42f)
                    cubicTo(w * 0.88f, h * 0.42f, w * 0.88f, h * 0.78f, w * 0.62f, h * 0.78f)
                    lineTo(w * 0.40f, h * 0.78f)
                }
                drawPath(arcPath, color = tint, style = stroke)
            }
            "trash" -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.26f), Offset(w * 0.84f, h * 0.26f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.36f, h * 0.12f),
                    size = Size(w * 0.28f, h * 0.14f),
                    cornerRadius = CornerRadius(2f, 2f),
                    style = stroke
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.24f, h * 0.26f),
                    size = Size(w * 0.52f, h * 0.62f),
                    cornerRadius = CornerRadius(2f, 2f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.42f, h * 0.44f), Offset(w * 0.42f, h * 0.70f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.44f), Offset(w * 0.58f, h * 0.70f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
            }
            "dice" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = stroke
                )
                val dotR = w * 0.075f
                drawCircle(tint, radius = dotR, center = Offset(w * 0.34f, h * 0.34f))
                drawCircle(tint, radius = dotR, center = Offset(w * 0.66f, h * 0.34f))
                drawCircle(tint, radius = dotR, center = Offset(w * 0.50f, h * 0.50f))
                drawCircle(tint, radius = dotR, center = Offset(w * 0.34f, h * 0.66f))
                drawCircle(tint, radius = dotR, center = Offset(w * 0.66f, h * 0.66f))
            }
        }
    }
}

@Composable
private fun StyledButton(
    label: String,
    subLabel: String?,
    bg: Color,
    lip: Color,
    textColor: Color,
    height: Dp,
    buttonStyle: ButtonStyle,
    enabled: Boolean = true,
    animate: Boolean = true,
    fontFamily: FontFamily = FontFamily.SansSerif,
    topColor: Color? = null,
    iconKind: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hasLip = buttonStyle == ButtonStyle.THREED || buttonStyle == ButtonStyle.PILL
    val lipHeight = if (hasLip) 5.dp else 0.dp
    val pressOffsetTarget = if (pressed && enabled && hasLip) 4.dp else 0.dp
    val animatedPressOffset by animateDpAsState(pressOffsetTarget, tween(60), label = "btnPress")
    val pressOffset = if (animate) animatedPressOffset else pressOffsetTarget

    val shape = when (buttonStyle) {
        ButtonStyle.PILL -> CircleShape
        else -> RoundedCornerShape(11.dp)
    }
    val alpha = if (enabled) 1f else 0.48f
    val isOutline = buttonStyle == ButtonStyle.OUTLINE
    val glossyTop = topColor ?: lerp(bg, Color.White, 0.22f)
    val useGloss = hasLip && !isOutline && animate
    val faceBg = if (isOutline) bg.copy(alpha = 0.14f) else bg.copy(alpha = alpha)
    val faceText = if (isOutline) bg.copy(alpha = alpha) else textColor.copy(alpha = alpha)
    val faceBorder = if (isOutline) bg.copy(alpha = alpha) else Color(0x36FFFFFF)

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
        if (hasLip) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .align(Alignment.BottomCenter)
                    .clip(shape)
                    .background(lip.copy(alpha = alpha))
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .then(
                    if (useGloss) {
                        Modifier.background(
                            Brush.verticalGradient(
                                listOf(glossyTop.copy(alpha = alpha), bg.copy(alpha = alpha))
                            )
                        )
                    } else {
                        Modifier.background(faceBg)
                    }
                )
                .border(if (isOutline) 2.dp else 1.dp, faceBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            if (useGloss) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = 1.dp)
                        .background(Color.White.copy(alpha = 0.35f * alpha))
                )
            }
            if (subLabel != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = label,
                        color = faceText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
                    Text(
                        text = subLabel,
                        color = faceText.copy(alpha = 0.80f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (iconKind != null) {
                        StyledButtonIcon(kind = iconKind, tint = faceText, size = 13.dp)
                    }
                    Text(
                        text = label,
                        color = faceText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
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
    effectiveAnimations: Boolean,
    onChange: (AppSettings) -> Unit,
    onPreviewSplash: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()

    Column(modifier = modifier) {
        // Sub-tabs bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Theme (14)", "Bố cục", "Style", "Mở app & Icon", "Logic (Thử nghiệm)").forEachIndexed { idx, label ->
                val active = subTab == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) palette.accent else palette.surface)
                        .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(8.dp))
                        .clickable { subTab = idx }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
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
        HorizontalDivider(thickness = 1.dp, color = palette.border)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (subTab) {
                        0 -> "Chọn giao diện (14 theme)"
                        1 -> "Bố cục & Kích thước"
                        2 -> "Style hiển thị"
                        3 -> "Mở app & Icon APK"
                        else -> "Logic dự đoán & Benchmark"
                    },
                    color = palette.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = palette.fontFamily
                )
                StyledButton(
                    label = "Mặc định", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = 32.dp, buttonStyle = settings.buttonStyle,
                    animate = effectiveAnimations, fontFamily = palette.fontFamily,
                    onClick = onResetDefaults, modifier = Modifier.width(96.dp)
                )
            }

            when (subTab) {
                0 -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val useTwoCols = maxWidth >= 560.dp
                        if (useTwoCols) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ALL_PALETTES.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { p ->
                                            ThemePreviewCard(
                                                p = p,
                                                active = settings.themeId == p.id,
                                                onClick = { onChange(settings.copy(themeId = p.id)) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ALL_PALETTES.forEach { p ->
                                    ThemePreviewCard(
                                        p = p,
                                        active = settings.themeId == p.id,
                                        onClick = { onChange(settings.copy(themeId = p.id)) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    SettingsCard(palette) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tỉ lệ giao diện UI/UX", color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = palette.fontFamily)
                                Text("${(settings.uiScale * 100).roundToInt()}%", color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = settings.uiScale,
                                onValueChange = { onChange(settings.copy(uiScale = (it * 20f).roundToInt() / 20f)) },
                                valueRange = 0.85f..1.15f,
                                steps = 5,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.accent,
                                    activeTrackColor = palette.accent,
                                    inactiveTrackColor = palette.gridBg
                                )
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Mật độ khoảng cách", SpacingDensity.entries, settings.spacingDensity, { it.label }) {
                            onChange(settings.copy(spacingDensity = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Vị trí cụm nút", ButtonPosition.entries, settings.buttonPosition, { it.label }) {
                            onChange(settings.copy(buttonPosition = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Bố cục nút", ButtonLayout.entries, settings.buttonLayout, { it.label }) {
                            onChange(settings.copy(buttonLayout = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Chiều cao nút", ButtonHeight.entries, settings.buttonHeight, { it.label }) {
                            onChange(settings.copy(buttonHeight = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Chiều cao vùng Kết quả", ResultHeight.entries, settings.resultHeight, { it.label }) {
                            onChange(settings.copy(resultHeight = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Tỷ lệ 2 bảng cầu", BoardRatio.entries, settings.boardRatio, { it.label }) {
                            onChange(settings.copy(boardRatio = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Kích thước ô bảng", BoardSize.entries, settings.boardSize, { it.label }) {
                            onChange(settings.copy(boardSize = it))
                        }
                    }

                    SettingsCard(palette) {
                        ToggleItem(palette, "Hiển thị Bảng Đường Rồng", settings.showBigRoad) {
                            onChange(settings.copy(showBigRoad = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        ToggleItem(palette, "Hiển thị Bảng Hạt", settings.showBeadPlate) {
                            onChange(settings.copy(showBeadPlate = it))
                        }
                    }
                }

                2 -> {
                    SettingsCard(palette) {
                        OptionGrid(palette, "Style tỷ lệ dự đoán (8 kiểu)", ResultStyle.entries, settings.resultStyle, 4, { it.label }) {
                            onChange(settings.copy(resultStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Style nút bấm", ButtonStyle.entries, settings.buttonStyle, { it.label }) {
                            onChange(settings.copy(buttonStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Style bảng cầu", BoardStyle.entries, settings.boardStyle, { it.label }) {
                            onChange(settings.copy(boardStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionRow(palette, "Style animation", AnimationStyle.entries, settings.animationStyle, { it.label }) {
                            onChange(settings.copy(animationStyle = it))
                        }
                    }

                    SettingsCard(palette) {
                        ToggleItem(palette, "Bật hiệu ứng chuyển động", settings.animations) {
                            onChange(settings.copy(animations = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        ToggleItem(palette, "Giả lập thinking (mô phỏng suy nghĩ)", settings.simulateThinking) {
                            onChange(settings.copy(simulateThinking = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        OptionGrid(palette, "Style animation thinking (6 kiểu)", ThinkingAnimStyle.entries, settings.thinkingAnimStyle, 3, { it.label }) {
                            onChange(settings.copy(thinkingAnimStyle = it))
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Xem trước animation thinking đang chọn",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                fontFamily = palette.fontFamily
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.gridBg)
                                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ThinkingVisualView(
                                    palette = palette,
                                    style = settings.thinkingAnimStyle,
                                    stepText = "Đang đối chiếu bệt & đuôi rồng...",
                                    stepIndex = 1,
                                    animate = effectiveAnimations
                                )
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        ToggleItem(palette, "Hiển thị số thứ tự trên hạt", settings.showBeadIndex) {
                            onChange(settings.copy(showBeadIndex = it))
                        }
                    }
                }

                else -> {
                    SettingsCard(palette) {
                        OptionRow(palette, "Animation lúc mở app", LaunchAnimStyle.entries, settings.launchAnimStyle, { it.label }) {
                            onChange(settings.copy(launchAnimStyle = it))
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Chạy thử animation mở app",
                                color = palette.textMuted,
                                fontSize = 12.sp,
                                fontFamily = palette.fontFamily
                            )
                            StyledButton(
                                label = "Xem thử", subLabel = null,
                                bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                                height = 34.dp, buttonStyle = settings.buttonStyle,
                                animate = effectiveAnimations, fontFamily = palette.fontFamily,
                                onClick = onPreviewSplash, modifier = Modifier.width(102.dp)
                            )
                        }
                    }

                    SettingsCard(palette) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Style icon APK (màn hình chính Android)",
                                color = palette.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily
                            )
                            Text(
                                text = "Chuyển icon thật qua activity-alias trên Android; launcher có thể mất vài giây để cập nhật.",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                fontFamily = palette.fontFamily
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppIconStyle.entries.forEach { iconOpt ->
                                    val active = settings.appIconStyle == iconOpt
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (active) palette.accent.copy(alpha = 0.14f) else palette.gridBg)
                                            .border(if (active) 2.dp else 1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(10.dp))
                                            .clickable { onChange(settings.copy(appIconStyle = iconOpt)) }
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppIconMark(
                                            iconStyle = iconOpt,
                                            size = 40.dp,
                                            cornerRadius = 10.dp,
                                            borderColor = if (active) palette.accent else palette.border
                                        )
                                        Text(
                                            text = iconOpt.label,
                                            color = if (active) palette.accent else palette.textMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = palette.fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    val cfg = LogicConfig(
                        mode = settings.logicMode,
                        window = settings.logicWindow,
                        minSessions = settings.logicMinSessions,
                        deterministicTie = settings.logicDeterministicTie
                    )
                    val activeKey = PredictionEngine.activeConfigKey(cfg)
                    val activeRow = PredictionEngine.findBenchmarkRow(cfg)
                    val isOddSliding = settings.logicMode == LogicMode.FIXED &&
                        settings.logicWindow == LogicWindow.SLIDING &&
                        settings.logicMinSessions == 15

                    // Mode 1: Legacy (Default / Recommended)
                    val legacyActive = settings.logicMode == LogicMode.LEGACY
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(palette.cardRadius))
                            .background(if (legacyActive) palette.surface else palette.gridBg)
                            .border(
                                width = if (legacyActive) 2.dp else 1.dp,
                                color = if (legacyActive) palette.accent else palette.border,
                                shape = RoundedCornerShape(palette.cardRadius)
                            )
                            .clickable { onChange(settings.copy(logicMode = LogicMode.LEGACY)) }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Logic gốc (Exp-10)",
                                color = palette.text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(palette.lowSoft)
                                    .border(1.dp, palette.low, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "KHUYÊN DÙNG",
                                    color = palette.lowTop,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Mặc định · Chia nguyên (L×100)/n, nếu ra 50 sẽ tung đồng xu 53/47. Khớp 100% logic cũ.",
                            color = palette.textMuted,
                            fontSize = 11.5.sp,
                            fontFamily = palette.fontFamily
                        )
                        Text(
                            text = "Gãy ≥6: 2,17%  ·  Chọn L: 44,69%  ·  ${if (legacyActive) "Đang dùng" else "Chạm để chọn"}",
                            color = if (legacyActive) palette.accent else palette.textSubtle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Mode 2: Expert Fixed (Experiment)
                    val fixedActive = settings.logicMode == LogicMode.FIXED
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(palette.cardRadius))
                            .background(if (fixedActive) palette.surface else palette.gridBg)
                            .border(
                                width = if (fixedActive) 2.dp else 1.dp,
                                color = if (fixedActive) palette.accent else palette.border,
                                shape = RoundedCornerShape(palette.cardRadius)
                            )
                            .clickable { onChange(settings.copy(logicMode = LogicMode.FIXED)) }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Logic chuyên gia đã fix",
                                color = palette.text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = palette.fontFamily
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(palette.highSoft)
                                    .border(1.dp, palette.accent, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "EXPERIMENT",
                                    color = palette.accent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "So sánh nguyên chính xác L×2 − n (xóa 143 lỗi lệch −5,6% Tài), làm tròn Banker's và tùy chọn phá hòa tất định.",
                            color = palette.textMuted,
                            fontSize = 11.5.sp,
                            fontFamily = palette.fontFamily
                        )
                        Text(
                            text = "$activeKey  ·  S10 Full: 1,16% gãy  ·  ${if (fixedActive) "Đang dùng" else "Chạm để thử"}",
                            color = if (fixedActive) palette.accent else palette.textSubtle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    if (fixedActive) {
                        SettingsCard(palette = palette) {
                            OptionRow(
                                palette = palette,
                                title = "Preset nhanh theo benchmark",
                                options = listOf("s10", "exp10", "s15"),
                                selected = when {
                                    settings.logicWindow == LogicWindow.SLIDING && settings.logicMinSessions == 10 && settings.logicDeterministicTie -> "s10"
                                    settings.logicWindow == LogicWindow.EXPANDING && settings.logicMinSessions == 10 && !settings.logicDeterministicTie -> "exp10"
                                    settings.logicWindow == LogicWindow.SLIDING && settings.logicMinSessions == 15 -> "s15"
                                    else -> ""
                                },
                                labelOf = { key ->
                                    when (key) {
                                        "s10" -> "S10 Full"
                                        "exp10" -> "Exp-10 //"
                                        else -> "S15 Sạch"
                                    }
                                },
                                onSelect = { key ->
                                    when (key) {
                                        "s10" -> onChange(settings.copy(logicWindow = LogicWindow.SLIDING, logicMinSessions = 10, logicDeterministicTie = true))
                                        "exp10" -> onChange(settings.copy(logicWindow = LogicWindow.EXPANDING, logicMinSessions = 10, logicDeterministicTie = false))
                                        "s15" -> onChange(settings.copy(logicWindow = LogicWindow.SLIDING, logicMinSessions = 15, logicDeterministicTie = true))
                                    }
                                }
                            )
                            HorizontalDivider(thickness = 1.dp, color = palette.border)
                            OptionRow(
                                palette = palette,
                                title = "Cửa sổ dữ liệu",
                                options = LogicWindow.entries,
                                selected = settings.logicWindow,
                                labelOf = { it.label },
                                onSelect = { onChange(settings.copy(logicWindow = it)) }
                            )
                            HorizontalDivider(thickness = 1.dp, color = palette.border)
                            OptionRow(
                                palette = palette,
                                title = "Số phiên tối thiểu (MIN_SESSIONS)",
                                options = listOf(10, 15),
                                selected = if (settings.logicMinSessions == 15) 15 else 10,
                                labelOf = { "$it phiên" },
                                onSelect = { onChange(settings.copy(logicMinSessions = it)) }
                            )
                            HorizontalDivider(thickness = 1.dp, color = palette.border)
                            ToggleItem(
                                palette = palette,
                                label = if (isOddSliding) {
                                    "Phá hòa tất định (S15 lẻ = 0% hòa)"
                                } else {
                                    "Phá hòa tất định (Fix Full)"
                                },
                                checked = settings.logicDeterministicTie && !isOddSliding,
                                onCheckedChange = { checked ->
                                    if (!isOddSliding) {
                                        onChange(settings.copy(logicDeterministicTie = checked))
                                    }
                                }
                            )
                        }
                    }

                    if (activeRow != null) {
                        SettingsCard(palette = palette) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Chỉ số thực tế: ${activeRow.label} (p=${activeRow.pValue})",
                                    color = palette.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = palette.fontFamily
                                )
                                Text(
                                    text = "Hòa ${activeRow.tiesPct}  ·  Lỗi // ${activeRow.asymBugs}  ·  Chọn L ${activeRow.predLPct}",
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Gãy ≥6: ${activeRow.fail6Pct}  ·  MaxL TB: ${activeRow.maxLoseAvg}  ·  Gãy 28: ${activeRow.bust28Pct}",
                                    color = palette.text,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    SettingsCard(palette = palette) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Benchmark taixiu_300k.csv (6 bàn × 316 phiên)",
                                color = palette.text,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = palette.fontFamily
                            )
                            PredictionEngine.BENCHMARK_ROWS.forEach { row ->
                                val selected = activeRow?.id == row.id
                                val clickable = row.targetMode != null
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) palette.accent.copy(alpha = 0.14f) else palette.gridBg)
                                        .border(
                                            width = if (selected) 1.dp else 0.5.dp,
                                            color = if (selected) palette.accent else palette.border,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable(enabled = clickable) {
                                            if (row.targetMode == LogicMode.LEGACY) {
                                                onChange(settings.copy(logicMode = LogicMode.LEGACY))
                                            } else if (row.targetMode == LogicMode.FIXED) {
                                                onChange(
                                                    settings.copy(
                                                        logicMode = LogicMode.FIXED,
                                                        logicWindow = row.targetWindow ?: settings.logicWindow,
                                                        logicMinSessions = row.targetMinSessions ?: settings.logicMinSessions,
                                                        logicDeterministicTie = row.targetDeterministicTie ?: settings.logicDeterministicTie
                                                    )
                                                )
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = row.label,
                                        color = if (selected) palette.accent else palette.text,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (selected || row.isBestFail || row.isRecommended) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.35f)
                                    )
                                    Text(
                                        text = "L ${row.predLPct}",
                                        color = palette.textMuted,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.weight(0.85f)
                                    )
                                    Text(
                                        text = "Gãy ${row.fail6Pct}",
                                        color = when {
                                            row.isBestFail -> palette.lowTop
                                            row.isBaseline -> palette.accent
                                            else -> palette.text
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.weight(0.85f)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Lưu ý thống kê: Tất cả 9 cấu hình đều có p-value 0,11–0,98 so với 50/50. Sửa lỗi chia nguyên xóa lệch cấu trúc (−5,6% Tài) và nhiễu hòa, không tạo lợi thế thắng chắc chắn dài hạn.",
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        fontFamily = palette.fontFamily,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsCard(
    palette: AppPalette,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(palette.cardRadius))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(palette.cardRadius))
    ) {
        content()
    }
}

@Composable
private fun <T> OptionRow(
    palette: AppPalette,
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = title,
            color = palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = palette.fontFamily
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                val active = opt == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) palette.accent else palette.gridBg)
                        .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(8.dp))
                        .clickable { onSelect(opt) }
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelOf(opt),
                        color = if (active) palette.accentText else palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = palette.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> OptionGrid(
    palette: AppPalette,
    title: String,
    options: List<T>,
    selected: T,
    columns: Int,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = title,
            color = palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = palette.fontFamily
        )
        options.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { opt ->
                    val active = opt == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) palette.accent else palette.gridBg)
                            .border(1.dp, if (active) palette.accent else palette.border, RoundedCornerShape(8.dp))
                            .clickable { onSelect(opt) }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(opt),
                            color = if (active) palette.accentText else palette.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = palette.fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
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

@Composable
private fun ThemePreviewCard(
    p: AppPalette,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val previewShape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(p.surface)
            .border(if (active) 2.dp else 1.dp, if (active) p.accent else p.border, shape)
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mini mock app preview matching React theme card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(previewShape)
                .background(p.bg)
                .border(1.dp, p.border, previewShape)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Mock top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (p.promptLabel != null) {
                        Text(
                            text = p.promptLabel,
                            color = p.accent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "testlogic",
                        color = p.text,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = p.fontFamily
                    )
                }
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(p.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(9.dp)) {
                            val check = Path().apply {
                                moveTo(size.width * 0.16f, size.height * 0.54f)
                                lineTo(size.width * 0.40f, size.height * 0.78f)
                                lineTo(size.width * 0.84f, size.height * 0.24f)
                            }
                            drawPath(
                                check,
                                color = p.accentText,
                                style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(p.low))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(p.high))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(p.accent))
                    }
                }
            }

            // Mock BigRoad rings + Bead spheres row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(p.gridBg)
                    .border(0.8.dp, p.border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(Token.L, Token.L, Token.L, Token.H, Token.H, Token.L).forEach { tk ->
                        val isLow = tk == Token.L
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(if (isLow) p.lowSoft else p.highSoft)
                                .border(1.6.dp, if (isLow) p.low else p.high, CircleShape)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    BeadSphere(palette = p, token = Token.L, size = 15.dp, animate = false, fontSizeSp = 7f)
                    BeadSphere(palette = p, token = Token.H, size = 15.dp, animate = false, fontSizeSp = 7f)
                }
            }

            // Mock 3 mini 3D buttons (L / H / Dự đoán)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf(
                    Triple("L", p.low, p.lowLip to p.lowText),
                    Triple("H", p.high, p.highLip to p.highText),
                    Triple("Dự đoán", p.accent, p.accentLip to p.accentText)
                ).forEach { (label, face, lipAndText) ->
                    val (lip, fg) = lipAndText
                    val btnWeight = if (label == "Dự đoán") 1.3f else 1f
                    Box(
                        modifier = Modifier
                            .weight(btnWeight)
                            .height(21.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .align(Alignment.BottomCenter)
                                .clip(RoundedCornerShape(5.dp))
                                .background(lip)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(face),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = fg,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = p.fontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = p.name,
                    color = p.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = p.fontFamily
                )
                Text(
                    text = if (active) "· Đang dùng" else "· ${p.subtitle}",
                    color = if (active) p.accent else p.textMuted,
                    fontSize = 10.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = p.fontFamily
                )
            }
            Text(
                text = p.description,
                color = p.textMuted,
                fontSize = 10.sp,
                fontFamily = p.fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

