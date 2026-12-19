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
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
        appIconStyle = AppIconStyle.fromKey(p.getString(KEY_ICON_STYLE, AppIconStyle.OBSIDIAN.key))
    )
}

private fun saveSettings(ctx: Context, s: AppSettings) {
    ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putString(KEY_THEME, s.themeId.key)
        .putBoolean(KEY_ANIM, s.animations)
        .putString(KEY_ANIM_STYLE, s.animationStyle.key)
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

    fun updateSettings(next: AppSettings) {
        val iconChanged = next.appIconStyle != settings.appIconStyle
        settings = next
        saveSettings(context, next)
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
        if (tokens.size < PredictionEngine.MIN_SESSIONS) {
            prediction = null
            errorText = "Cần ít nhất ${PredictionEngine.MIN_SESSIONS} phiên."
            resultKey += 1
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
                resultKey += 1
                isThinking = false
            }
        } else {
            prediction = PredictionEngine.predict(tokens.map { it.name })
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
                                stats = stats,
                                resultStyle = settings.resultStyle,
                                resultHeight = settings.resultHeight,
                                resultKey = resultKey,
                                animStyle = settings.animationStyle,
                                animate = effectiveAnimations,
                                isTablet = isTablet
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
            .background(palette.bg)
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

private fun resultStageHeight(style: ResultStyle, height: ResultHeight, isTablet: Boolean): Dp {
    return when (height) {
        ResultHeight.COMPACT -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 66.dp else 62.dp
            ResultStyle.SPLIT -> if (isTablet) 102.dp else 94.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 108.dp else 98.dp
        }
        ResultHeight.NORMAL -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 78.dp else 72.dp
            ResultStyle.SPLIT -> if (isTablet) 118.dp else 108.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 126.dp else 114.dp
        }
        ResultHeight.TALL -> when (style) {
            ResultStyle.COMPACT -> if (isTablet) 94.dp else 86.dp
            ResultStyle.SPLIT -> if (isTablet) 140.dp else 126.dp
            ResultStyle.HERO, ResultStyle.CARDS -> if (isTablet) 150.dp else 136.dp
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
    stats: HistoryStats,
    resultStyle: ResultStyle,
    resultHeight: ResultHeight,
    resultKey: Int,
    animStyle: AnimationStyle,
    animate: Boolean,
    isTablet: Boolean
) {
    val cardShape = RoundedCornerShape(palette.cardRadius)
    val boxHeight = resultStageHeight(resultStyle, resultHeight, isTablet)
    val progressTarget = min(1f, stats.total.toFloat() / PredictionEngine.MIN_SESSIONS.toFloat())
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

    val isReady = stats.total >= PredictionEngine.MIN_SESSIONS
    val statusText = when {
        isThinking -> THINKING_STEPS[thinkingStep]
        errorText != null -> errorText
        prediction != null -> "Tỷ lệ dự đoán tiếp theo"
        isReady -> "Đủ 10 phiên · Nhấn Dự đoán"
        else -> "Cần thêm ${PredictionEngine.MIN_SESSIONS - stats.total} phiên nữa"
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tổng ${stats.total}  ·  ${stats.lowCount}L/${stats.highCount}H  ·  Bệt ${stats.maxLowStreak}/${stats.maxHighStreak}",
                color = palette.textMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(boxHeight)
            .clip(cardShape)
            .background(palette.surface)
            .border(1.dp, palette.border, cardShape)
    ) {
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
                        text = if (prediction != null && !isThinking) "L ${prediction.firstText}" else "L --%",
                        color = if (prediction != null && !isThinking) palette.lowTop else palette.textSubtle,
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
                            text = statusText,
                            color = if (isThinking) palette.accent else if (errorText != null) palette.highTop else palette.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = palette.fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ResultGaugeBar(palette, prediction, isThinking, thinkingStep, isReady, lowRatio, progress, 10.dp)
                    }
                    Text(
                        text = if (prediction != null && !isThinking) "${prediction.secondText} H" else "--% H",
                        color = if (prediction != null && !isThinking) palette.highTop else palette.textSubtle,
                        fontSize = if (isTablet) 28.sp else 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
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
                        Text("L · Thấp", color = palette.lowTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                        Text(
                            text = statusText,
                            color = if (isThinking) palette.accent else if (errorText != null) palette.highTop else palette.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = palette.fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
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
                        if (isThinking) {
                            val barFrac = 0.42f
                            val barOffset = (thinkingStep % 3) * 0.29f
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(barFrac)
                                    .offset(x = (barOffset * 180).dp)
                                    .background(palette.accent)
                            )
                        } else if (prediction != null) {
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
                                Text("${(progressRatioInt(stats.total))}% sẵn sàng", color = palette.textMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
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
                val lLeads = prediction != null && !isThinking && prediction.firstPercent > prediction.secondPercent
                val hLeads = prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent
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
                                text = if (isThinking) "Đang tính..." else if (lLeads) "Cao hơn" else " ",
                                color = palette.textMuted,
                                fontSize = 10.sp,
                                fontFamily = palette.fontFamily
                            )
                        }
                        Text(
                            text = if (prediction != null && !isThinking) prediction.firstText else "--%",
                            color = if (prediction != null && !isThinking) palette.lowTop else palette.textSubtle,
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
                            text = if (prediction != null && !isThinking) prediction.secondText else "--%",
                            color = if (prediction != null && !isThinking) palette.highTop else palette.textSubtle,
                            fontSize = if (isTablet) 36.sp else 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text("H · Cao", color = palette.highTop, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = palette.fontFamily)
                            Text(
                                text = if (errorText != null) "Thiếu phiên" else if (hLeads) "Cao hơn" else " ",
                                color = palette.textMuted,
                                fontSize = 10.sp,
                                fontFamily = palette.fontFamily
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
                        ResultGaugeBar(
                            palette = palette,
                            prediction = prediction,
                            isThinking = isThinking,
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
                                text = if (isTablet && prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent)
                                    "Cao hơn · H" else "H · Cao",
                                color = if (prediction != null && !isThinking && prediction.secondPercent > prediction.firstPercent)
                                    palette.highTop else palette.textMuted,
                                fontSize = if (isTablet) 12.sp else 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = palette.fontFamily,
                                maxLines = 1
                            )
                            Box(Modifier.size(8.dp).clip(CircleShape).background(palette.high))
                        }
                        Text(
                            text = if (prediction != null && !isThinking) prediction.secondText else "--%",
                            color = if (prediction != null && !isThinking) palette.highTop else palette.textSubtle,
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

private fun progressRatioInt(total: Int): Int =
    min(100, ((total.toFloat() / PredictionEngine.MIN_SESSIONS.toFloat()) * 100f).roundToInt())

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
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .align(Alignment.Center)
                .background(Color(0x99000000))
        )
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
                .height(beadSize + 10.dp)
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
                        val isLow = token == Token.L
                        val isSelected = selectedGlobalIdx == globalIdx
                        Box(
                            modifier = Modifier
                                .size(beadSize)
                                .clip(CircleShape)
                                .then(
                                    if (palette.forceNoMotion) {
                                        Modifier.background(if (isLow) palette.low else palette.high)
                                    } else {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                listOf(
                                                    if (isLow) palette.lowTop else palette.highTop,
                                                    if (isLow) palette.low else palette.high,
                                                    if (isLow) palette.lowLip else palette.highLip
                                                )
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
                                    selectedGlobalIdx = if (selectedGlobalIdx == globalIdx) null else globalIdx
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
                                        text = "${globalIdx + 1}",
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
                                color = color.copy(alpha = if (isDragon) 0.72f else 0.34f),
                                start = Offset(prev.col * cellPx + cellPx / 2f, prev.row * cellPx + cellPx / 2f),
                                end = Offset(curr.col * cellPx + cellPx / 2f, curr.row * cellPx + cellPx / 2f),
                                strokeWidth = if (isDragon) max(4f, cellPx * 0.1f) else 2.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                val ringDp = cellDp * 0.72f
                data.cells.forEach { cell ->
                    val isLow = cell.token == Token.L
                    val isFilled = boardStyle == BoardStyle.FILLED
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
                                .background(
                                    when {
                                        isFilled -> if (isLow) palette.low else palette.high
                                        isLow -> palette.lowSoft
                                        else -> palette.highSoft
                                    }
                                )
                                .border(
                                    width = if (boardStyle == BoardStyle.BORDERED) 2.6.dp else if (cellDp < 24.dp) 1.8.dp else 2.2.dp,
                                    color = if (isLow) palette.low else palette.high,
                                    shape = CircleShape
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
                data.cells.forEach { cell ->
                    val isLow = cell.token == Token.L
                    val isOutline = boardStyle == BoardStyle.MINIMAL || boardStyle == BoardStyle.BORDERED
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
                                .then(
                                    if (boardStyle == BoardStyle.FILLED || palette.forceNoMotion) {
                                        Modifier.background(if (isLow) palette.low else palette.high)
                                    } else {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                listOf(
                                                    if (isLow) palette.lowTop else palette.highTop,
                                                    if (isLow) palette.low else palette.high,
                                                    if (isLow) palette.lowLip else palette.highLip
                                                )
                                            )
                                        )
                                    }
                                )
                                .then(
                                    if (isOutline) {
                                        Modifier.border(1.8.dp, Color(0x66FFFFFF), CircleShape)
                                    } else {
                                        Modifier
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
                    bg = palette.low, lip = palette.lowLip, textColor = palette.lowText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onAddLow, modifier = Modifier.weight(2.8f)
                )
                StyledButton(
                    label = "Hoàn tác", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = hasTokens && !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onUndo, modifier = Modifier.weight(1.8f)
                )
                StyledButton(
                    label = if (isThinking) "Đang nghĩ" else "Dự đoán", subLabel = null,
                    bg = palette.accent, lip = palette.accentLip, textColor = palette.accentText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onPredict, modifier = Modifier.weight(2.3f)
                )
                StyledButton(
                    label = "Xóa", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.tabletDp, buttonStyle = settings.buttonStyle,
                    enabled = hasClearable, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onClear, modifier = Modifier.weight(1.5f)
                )
                StyledButton(
                    label = "Thêm H", subLabel = "Cao",
                    bg = palette.high, lip = palette.highLip, textColor = palette.highText,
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
                        bg = palette.low, lip = palette.lowLip, textColor = palette.lowText,
                        height = settings.buttonHeight.primaryDp, buttonStyle = settings.buttonStyle,
                        enabled = !isThinking, animate = animate, fontFamily = palette.fontFamily,
                        onClick = onAddLow, modifier = m
                    )
                }
                val highBtn: @Composable (Modifier) -> Unit = { m ->
                    StyledButton(
                        label = "Thêm H", subLabel = "Cao",
                        bg = palette.high, lip = palette.highLip, textColor = palette.highText,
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
                    label = "Hoàn tác", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = hasTokens && !isThinking, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onUndo, modifier = Modifier.weight(1.2f)
                )
                StyledButton(
                    label = "Xóa", subLabel = null,
                    bg = palette.neutralBtn, lip = palette.neutralLip, textColor = palette.neutralText,
                    height = settings.buttonHeight.secondaryDp, buttonStyle = settings.buttonStyle,
                    enabled = hasClearable, animate = animate, fontFamily = palette.fontFamily,
                    onClick = onClear, modifier = Modifier.weight(0.9f)
                )
                StyledButton(
                    label = if (isThinking) "Đang nghĩ..." else "Dự đoán", subLabel = null,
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
    val faceBg = if (isOutline) bg.copy(alpha = 0.14f) else bg.copy(alpha = alpha)
    val faceText = if (isOutline) bg.copy(alpha = alpha) else textColor.copy(alpha = alpha)
    val faceBorder = if (isOutline) bg.copy(alpha = alpha) else Color(0x28FFFFFF)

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
                .background(faceBg)
                .border(if (isOutline) 2.dp else 1.dp, faceBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    color = faceText,
                    fontSize = if (subLabel != null) 16.sp else 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        color = faceText.copy(alpha = 0.78f),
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
            listOf("Theme (9)", "Bố cục", "Style", "Mở app & Icon").forEachIndexed { idx, label ->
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
                        0 -> "Chọn giao diện (9 theme)"
                        1 -> "Bố cục & Kích thước"
                        2 -> "Style hiển thị"
                        else -> "Mở app & Icon APK"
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
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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
                                    Text(p.name, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = p.fontFamily)
                                    Text(
                                        text = if (active) "· Đang dùng" else "· ${p.subtitle}",
                                        color = if (active) p.accent else p.textMuted,
                                        fontSize = 11.sp,
                                        fontFamily = p.fontFamily
                                    )
                                }
                                Text(p.description, color = p.textMuted, fontSize = 11.sp, fontFamily = p.fontFamily)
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
                        OptionRow(palette, "Style tỷ lệ dự đoán", ResultStyle.entries, settings.resultStyle, { it.label }) {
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
