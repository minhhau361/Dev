package com.duyundz.testlogic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ThemeId(val key: String) {
    ATELIER("atelier"),
    CODEX("codex"),
    CLAUDE("claude"),
    LITE("lite"),
    ARCTIC("arctic"),
    TOKYO("tokyo"),
    NORD("nord"),
    FOREST("forest"),
    AMBER("amber"),
    DRACULA("dracula"),
    OCEAN("ocean"),
    ROSEWOOD("rosewood"),
    PAPER("paper"),
    CYBER("cyber");

    companion object {
        fun fromKey(key: String?): ThemeId = entries.firstOrNull { it.key == key } ?: ATELIER
    }
}

enum class BoardSize(val key: String, val label: String, val cellDp: Dp) {
    AUTO("auto", "Tự động", 30.dp),
    COMPACT("compact", "Gọn", 24.dp),
    REGULAR("regular", "Chuẩn", 32.dp),
    LARGE("large", "Lớn", 40.dp);

    companion object {
        fun fromKey(key: String?): BoardSize = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class BoardStyle(val key: String, val label: String) {
    CLASSIC("classic", "Cổ điển"),
    FILLED("filled", "Đặc màu"),
    MINIMAL("minimal", "Tối giản"),
    BORDERED("bordered", "Viền rõ");

    companion object {
        fun fromKey(key: String?): BoardStyle = entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

enum class BoardRatio(val key: String, val label: String, val dragonWeight: Float, val beadWeight: Float) {
    BALANCED("balanced", "Cân bằng", 1f, 1f),
    DRAGON("dragon", "Ưu tiên Rồng", 1.65f, 0.85f),
    BEAD("bead", "Ưu tiên Hạt", 0.85f, 1.65f);

    companion object {
        fun fromKey(key: String?): BoardRatio = entries.firstOrNull { it.key == key } ?: BALANCED
    }
}

enum class ResultStyle(val key: String, val label: String) {
    HERO("hero", "Hero"),
    SPOTLIGHT("spotlight", "Spotlight"),
    DASHBOARD("dashboard", "Dashboard"),
    RING("ring", "Vòng tròn"),
    EDITORIAL("editorial", "Tối giản"),
    CARDS("cards", "Hai thẻ"),
    SPLIT("split", "Thanh đôi"),
    COMPACT("compact", "Thu gọn");

    companion object {
        fun fromKey(key: String?): ResultStyle = entries.firstOrNull { it.key == key } ?: HERO
    }
}

enum class ThinkingAnimStyle(val key: String, val label: String) {
    SCANNER("scanner", "Quét tia"),
    PULSE("pulse", "Sóng radar"),
    MATRIX("matrix", "Sóng cột"),
    ORBIT("orbit", "Quỹ đạo L/H"),
    TYPEWRITER("typewriter", "Terminal"),
    SHIMMER("shimmer", "Ánh quét");

    companion object {
        fun fromKey(key: String?): ThinkingAnimStyle =
            entries.firstOrNull { it.key == key } ?: SCANNER
    }
}

enum class ResultHeight(val key: String, val label: String) {
    COMPACT("compact", "Gọn"),
    NORMAL("normal", "Chuẩn"),
    TALL("tall", "Cao");

    companion object {
        fun fromKey(key: String?): ResultHeight = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class ButtonStyle(val key: String, val label: String) {
    THREED("3d", "Nổi 3D"),
    FLAT("flat", "Phẳng"),
    OUTLINE("outline", "Viền nét"),
    PILL("pill", "Bo tròn");

    companion object {
        fun fromKey(key: String?): ButtonStyle = entries.firstOrNull { it.key == key } ?: THREED
    }
}

enum class ButtonPosition(val key: String, val label: String) {
    BOTTOM("bottom", "Dưới cùng"),
    TOP("top", "Phía trên");

    companion object {
        fun fromKey(key: String?): ButtonPosition = entries.firstOrNull { it.key == key } ?: BOTTOM
    }
}

enum class ButtonLayout(val key: String, val label: String) {
    AUTO("auto", "Tự động"),
    PHONE("phone", "2 hàng dọc"),
    TABLET("tablet", "1 hàng ngang"),
    REVERSE("reverse", "Đảo H↔L");

    companion object {
        fun fromKey(key: String?): ButtonLayout = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

enum class ButtonHeight(val key: String, val label: String, val primaryDp: Dp, val secondaryDp: Dp, val tabletDp: Dp) {
    COMPACT("compact", "Gọn", 48.dp, 40.dp, 50.dp),
    NORMAL("normal", "Chuẩn", 58.dp, 46.dp, 62.dp),
    TALL("tall", "Lớn", 68.dp, 54.dp, 72.dp);

    companion object {
        fun fromKey(key: String?): ButtonHeight = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class AnimationStyle(val key: String, val label: String) {
    SPRING("spring", "Đàn hồi"),
    SMOOTH("smooth", "Mượt"),
    ZOOM("zoom", "Thu phóng"),
    INSTANT("instant", "Tức thì");

    companion object {
        fun fromKey(key: String?): AnimationStyle = entries.firstOrNull { it.key == key } ?: SPRING
    }
}

enum class LaunchAnimStyle(val key: String, val label: String) {
    RING("ring", "Vòng cầu"),
    PULSE("pulse", "Nhịp icon"),
    CURTAIN("curtain", "Rèm mở"),
    NONE("none", "Tắt");

    companion object {
        fun fromKey(key: String?): LaunchAnimStyle = entries.firstOrNull { it.key == key } ?: RING
    }
}

enum class SpacingDensity(val key: String, val label: String, val gapDp: Dp, val padDp: Dp) {
    TIGHT("tight", "Khít", 5.dp, 8.dp),
    NORMAL("normal", "Chuẩn", 8.dp, 12.dp),
    SPACIOUS("spacious", "Thoáng", 11.dp, 15.dp);

    companion object {
        fun fromKey(key: String?): SpacingDensity = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class AppIconStyle(
    val key: String,
    val label: String,
    val aliasName: String,
    val bg: Color,
    val ring: Color,
    val dot: Color,
    val accent: Color
) {
    OBSIDIAN(
        "obsidian",
        "Obsidian",
        ".IconObsidian",
        Color(0xFF0B0E14),
        Color(0xFF10B981),
        Color(0xFFF43F5E),
        Color(0xFFF59E0B)
    ),
    EMERALD(
        "emerald",
        "Ngọc lục",
        ".IconEmerald",
        Color(0xFF062018),
        Color(0xFF34D399),
        Color(0xFFFBBF24),
        Color(0xFF10B981)
    ),
    CRIMSON(
        "crimson",
        "Hồng ngọc",
        ".IconCrimson",
        Color(0xFF230B12),
        Color(0xFFFB7185),
        Color(0xFF38BDF8),
        Color(0xFFF43F5E)
    ),
    MONO(
        "mono",
        "Tối giản Mono",
        ".IconMono",
        Color(0xFF16181D),
        Color(0xFFF1F5F9),
        Color(0xFF94A3B8),
        Color(0xFFCBD5E1)
    );

    companion object {
        fun fromKey(key: String?): AppIconStyle = entries.firstOrNull { it.key == key } ?: OBSIDIAN
    }
}

data class AppSettings(
    val themeId: ThemeId = ThemeId.ATELIER,
    val animations: Boolean = true,
    val animationStyle: AnimationStyle = AnimationStyle.SPRING,
    val thinkingAnimStyle: ThinkingAnimStyle = ThinkingAnimStyle.SCANNER,
    val showBeadIndex: Boolean = true,
    val showBigRoad: Boolean = true,
    val showBeadPlate: Boolean = true,
    val simulateThinking: Boolean = false,
    val boardSize: BoardSize = BoardSize.AUTO,
    val boardStyle: BoardStyle = BoardStyle.CLASSIC,
    val boardRatio: BoardRatio = BoardRatio.BALANCED,
    val resultStyle: ResultStyle = ResultStyle.HERO,
    val resultHeight: ResultHeight = ResultHeight.NORMAL,
    val buttonStyle: ButtonStyle = ButtonStyle.THREED,
    val buttonPosition: ButtonPosition = ButtonPosition.BOTTOM,
    val buttonLayout: ButtonLayout = ButtonLayout.AUTO,
    val buttonHeight: ButtonHeight = ButtonHeight.NORMAL,
    val uiScale: Float = 1f,
    val spacingDensity: SpacingDensity = SpacingDensity.NORMAL,
    val launchAnimStyle: LaunchAnimStyle = LaunchAnimStyle.RING,
    val appIconStyle: AppIconStyle = AppIconStyle.OBSIDIAN,
    val logicMode: LogicMode = LogicMode.LEGACY,
    val logicWindow: LogicWindow = LogicWindow.SLIDING,
    val logicMinSessions: Int = 10,
    val logicDeterministicTie: Boolean = true
)

data class AppPalette(
    val id: ThemeId,
    val name: String,
    val subtitle: String,
    val description: String,
    val promptLabel: String?,
    val forceNoMotion: Boolean,
    val isLight: Boolean,
    val bg: Color,
    val surface: Color,
    val border: Color,
    val text: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val accent: Color,
    val accentLip: Color,
    val accentText: Color,
    val low: Color,
    val lowTop: Color,
    val lowLip: Color,
    val lowSoft: Color,
    val lowText: Color,
    val high: Color,
    val highTop: Color,
    val highLip: Color,
    val highSoft: Color,
    val highText: Color,
    val neutralBtn: Color,
    val neutralLip: Color,
    val neutralText: Color,
    val gridBg: Color,
    val gridLine: Color,
    val fontFamily: FontFamily,
    val cardRadius: Dp
)

val AtelierPalette = AppPalette(
    id = ThemeId.ATELIER,
    name = "Atelier Obsidian",
    subtitle = "Đề xuất",
    description = "Tối sâu obsidian, ngọc lục bảo (L), hồng ngọc (H) và vàng hổ phách.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF0B0E14),
    surface = Color(0xFF131822),
    border = Color(0x1FFFFFFF),
    text = Color(0xFFF3F6FB),
    textMuted = Color(0xFF93A0B8),
    textSubtle = Color(0xFF647189),
    accent = Color(0xFFF59E0B),
    accentLip = Color(0xFFB45309),
    accentText = Color(0xFF161103),
    low = Color(0xFF10B981),
    lowTop = Color(0xFF34D399),
    lowLip = Color(0xFF047857),
    lowSoft = Color(0x2410B981),
    lowText = Color(0xFFFFFFFF),
    high = Color(0xFFF43F5E),
    highTop = Color(0xFFFB7185),
    highLip = Color(0xFFBE123C),
    highSoft = Color(0x24F43F5E),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFF242D3E),
    neutralLip = Color(0xFF0F141E),
    neutralText = Color(0xFFE5EBF5),
    gridBg = Color(0xFF0F141D),
    gridLine = Color(0x14FFFFFF),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 14.dp
)

val CodexPalette = AppPalette(
    id = ThemeId.CODEX,
    name = "Codex CLI",
    subtitle = "OpenAI Codex",
    description = "Terminal sắc nét monospace, nền đen slate, cyan (L) và mint (H).",
    promptLabel = "codex>",
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF0A0D12),
    surface = Color(0xFF11161D),
    border = Color(0xFF263142),
    text = Color(0xFFE6EDF3),
    textMuted = Color(0xFF8B9BB0),
    textSubtle = Color(0xFF5C6C82),
    accent = Color(0xFF38BDF8),
    accentLip = Color(0xFF0369A1),
    accentText = Color(0xFF061824),
    low = Color(0xFF38BDF8),
    lowTop = Color(0xFF7DD3FC),
    lowLip = Color(0xFF0284C7),
    lowSoft = Color(0x2438BDF8),
    lowText = Color(0xFF051621),
    high = Color(0xFF4ADE80),
    highTop = Color(0xFF86EFAC),
    highLip = Color(0xFF15803D),
    highSoft = Color(0x244ADE80),
    highText = Color(0xFF052010),
    neutralBtn = Color(0xFF1C2430),
    neutralLip = Color(0xFF0A0E14),
    neutralText = Color(0xFFDCE6F2),
    gridBg = Color(0xFF0C1016),
    gridLine = Color(0x147DD3FC),
    fontFamily = FontFamily.Monospace,
    cardRadius = 10.dp
)

val ClaudePalette = AppPalette(
    id = ThemeId.CLAUDE,
    name = "Claude Code CLI",
    subtitle = "Anthropic Claude",
    description = "Than ấm dịu mắt với đất nung terracotta (L) và xanh sage kem (H).",
    promptLabel = "claude>",
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF151210),
    surface = Color(0xFF1D1916),
    border = Color(0x28F5E2CE),
    text = Color(0xFFF6EFE6),
    textMuted = Color(0xFFB5A697),
    textSubtle = Color(0xFF827467),
    accent = Color(0xFFD97757),
    accentLip = Color(0xFF96452B),
    accentText = Color(0xFF1C0F0A),
    low = Color(0xFFD97757),
    lowTop = Color(0xFFE89476),
    lowLip = Color(0xFF9C492E),
    lowSoft = Color(0x28D97757),
    lowText = Color(0xFFFFFFFF),
    high = Color(0xFF7EB2A1),
    highTop = Color(0xFF9FCEC0),
    highLip = Color(0xFF487568),
    highSoft = Color(0x267EB2A1),
    highText = Color(0xFF0F1D18),
    neutralBtn = Color(0xFF2A241F),
    neutralLip = Color(0xFF110E0C),
    neutralText = Color(0xFFF0E6DB),
    gridBg = Color(0xFF171411),
    gridLine = Color(0x16F5E2CE),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 12.dp
)

val LitePalette = AppPalette(
    id = ThemeId.LITE,
    name = "Lite 60fps",
    subtitle = "Không animation",
    description = "Phẳng siêu nhẹ 60fps: tắt blur, glow, animation; giữ nút 3D rõ nét.",
    promptLabel = null,
    forceNoMotion = true,
    isLight = false,
    bg = Color(0xFF101418),
    surface = Color(0xFF181E24),
    border = Color(0xFF2C3642),
    text = Color(0xFFF1F5F9),
    textMuted = Color(0xFF94A3B8),
    textSubtle = Color(0xFF64748B),
    accent = Color(0xFFEAB308),
    accentLip = Color(0xFFA16207),
    accentText = Color(0xFF111315),
    low = Color(0xFF22C55E),
    lowTop = Color(0xFF22C55E),
    lowLip = Color(0xFF15803D),
    lowSoft = Color(0xFF13281D),
    lowText = Color(0xFF061B0E),
    high = Color(0xFFEF4444),
    highTop = Color(0xFFEF4444),
    highLip = Color(0xFFB91C1C),
    highSoft = Color(0xFF2E1518),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFF252F3B),
    neutralLip = Color(0xFF0F1318),
    neutralText = Color(0xFFE2E8F0),
    gridBg = Color(0xFF12171C),
    gridLine = Color(0xFF232C36),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 10.dp
)

val ArcticPalette = AppPalette(
    id = ThemeId.ARCTIC,
    name = "Arctic Daylight",
    subtitle = "Sáng rõ ban ngày",
    description = "Nền trắng băng thanh lịch, xanh sapphire (L) và đỏ san hô (H).",
    promptLabel = null,
    forceNoMotion = false,
    isLight = true,
    bg = Color(0xFFF2F5F9),
    surface = Color(0xFFFFFFFF),
    border = Color(0xFFD6DDE8),
    text = Color(0xFF0F172A),
    textMuted = Color(0xFF475569),
    textSubtle = Color(0xFF64748B),
    accent = Color(0xFF2563EB),
    accentLip = Color(0xFF1D4ED8),
    accentText = Color(0xFFFFFFFF),
    low = Color(0xFF0284C7),
    lowTop = Color(0xFF0369A1),
    lowLip = Color(0xFF075985),
    lowSoft = Color(0x1E0284C7),
    lowText = Color(0xFFFFFFFF),
    high = Color(0xFFE11D48),
    highTop = Color(0xFFBE123C),
    highLip = Color(0xFF9F1239),
    highSoft = Color(0x1CE11D48),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFFE2E8F0),
    neutralLip = Color(0xFF94A3B8),
    neutralText = Color(0xFF0F172A),
    gridBg = Color(0xFFF8FAFC),
    gridLine = Color(0xFFE2E8F0),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 14.dp
)

val TokyoPalette = AppPalette(
    id = ThemeId.TOKYO,
    name = "Tokyo Midnight",
    subtitle = "Chàm đêm sâu",
    description = "Tông xanh chàm Tokyo Night: xanh điện (L), hồng cánh sen (H) và tím dịu.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF1A1B26),
    surface = Color(0xFF24283B),
    border = Color(0xFF3B4261),
    text = Color(0xFFC0CAF5),
    textMuted = Color(0xFF8992B8),
    textSubtle = Color(0xFF5D6689),
    accent = Color(0xFFBB9AF7),
    accentLip = Color(0xFF7C5CBF),
    accentText = Color(0xFF14111E),
    low = Color(0xFF7AA2F7),
    lowTop = Color(0xFF9EBEFF),
    lowLip = Color(0xFF3D5EA8),
    lowSoft = Color(0x287AA2F7),
    lowText = Color(0xFF0D1426),
    high = Color(0xFFF7768E),
    highTop = Color(0xFFFF99AC),
    highLip = Color(0xFFB53F58),
    highSoft = Color(0x28F7768E),
    highText = Color(0xFF24090F),
    neutralBtn = Color(0xFF2F354D),
    neutralLip = Color(0xFF161824),
    neutralText = Color(0xFFC0CAF5),
    gridBg = Color(0xFF1D202F),
    gridLine = Color(0x227AA2F7),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 13.dp
)

val NordPalette = AppPalette(
    id = ThemeId.NORD,
    name = "Nord Frost",
    subtitle = "Bắc Âu dịu mắt",
    description = "Bảng màu Nord cân bằng: xanh băng tuyết (L), đỏ cực quang (H) và xám xanh.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF242933),
    surface = Color(0xFF2E3440),
    border = Color(0xFF434C5E),
    text = Color(0xFFECEFF4),
    textMuted = Color(0xFFA3B4C9),
    textSubtle = Color(0xFF75859B),
    accent = Color(0xFF88C0D0),
    accentLip = Color(0xFF4C8698),
    accentText = Color(0xFF111C21),
    low = Color(0xFF81A1C1),
    lowTop = Color(0xFFA5C2DD),
    lowLip = Color(0xFF4C6A88),
    lowSoft = Color(0x2B81A1C1),
    lowText = Color(0xFF0D1721),
    high = Color(0xFFBF616A),
    highTop = Color(0xFFD9878F),
    highLip = Color(0xFF8B3942),
    highSoft = Color(0x2BBF616A),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFF3B4252),
    neutralLip = Color(0xFF1E222B),
    neutralText = Color(0xFFECEFF4),
    gridBg = Color(0xFF272C36),
    gridLine = Color(0x30434C5E),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 12.dp
)

val ForestPalette = AppPalette(
    id = ThemeId.FOREST,
    name = "Emerald Forest",
    subtitle = "Rừng thông sâu",
    description = "Nền xanh thông thẫm thư thái, ngọc bích sáng (L) và hổ phách ấm (H).",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF0C1613),
    surface = Color(0xFF13221D),
    border = Color(0xFF233B33),
    text = Color(0xFFECF7F2),
    textMuted = Color(0xFF8AB0A2),
    textSubtle = Color(0xFF56786B),
    accent = Color(0xFF34D399),
    accentLip = Color(0xFF059669),
    accentText = Color(0xFF052017),
    low = Color(0xFF14B8A6),
    lowTop = Color(0xFF5EEAD4),
    lowLip = Color(0xFF0F766E),
    lowSoft = Color(0x2614B8A6),
    lowText = Color(0xFF04211D),
    high = Color(0xFFF59E0B),
    highTop = Color(0xFFFCD34D),
    highLip = Color(0xFFB45309),
    highSoft = Color(0x26F59E0B),
    highText = Color(0xFF211402),
    neutralBtn = Color(0xFF1C3029),
    neutralLip = Color(0xFF0A1411),
    neutralText = Color(0xFFDEF0E8),
    gridBg = Color(0xFF0F1B17),
    gridLine = Color(0x2434D399),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 13.dp
)

val AmberPalette = AppPalette(
    id = ThemeId.AMBER,
    name = "Retro Amber",
    subtitle = "CRT hổ phách",
    description = "Cảm hứng màn hình terminal cổ điển với sắc hổ phách (L) và đồng đỏ (H).",
    promptLabel = "crt>",
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF140F0A),
    surface = Color(0xFF1E160E),
    border = Color(0xFF3A2B1D),
    text = Color(0xFFFDE68A),
    textMuted = Color(0xFFC29B61),
    textSubtle = Color(0xFF8C6B3C),
    accent = Color(0xFFF59E0B),
    accentLip = Color(0xFFB45309),
    accentText = Color(0xFF1C1002),
    low = Color(0xFFFBBF24),
    lowTop = Color(0xFFFDE68A),
    lowLip = Color(0xFFB45309),
    lowSoft = Color(0x28FBBF24),
    lowText = Color(0xFF1F1202),
    high = Color(0xFFEA580C),
    highTop = Color(0xFFFB923C),
    highLip = Color(0xFF9A3412),
    highSoft = Color(0x2AEA580C),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFF2E2216),
    neutralLip = Color(0xFF120C06),
    neutralText = Color(0xFFFDE68A),
    gridBg = Color(0xFF17110B),
    gridLine = Color(0x20F59E0B),
    fontFamily = FontFamily.Monospace,
    cardRadius = 10.dp
)

val DraculaPalette = AppPalette(
    id = ThemeId.DRACULA,
    name = "Dracula Velvet",
    subtitle = "Tím đêm cổ điển",
    description = "Tông mận tối Dracula: xanh băng (L), hồng neon (H) và tím oải hương.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF1E1F29),
    surface = Color(0xFF282A36),
    border = Color(0xFF44475A),
    text = Color(0xFFF8F8F2),
    textMuted = Color(0xFFA4A9C6),
    textSubtle = Color(0xFF6F7496),
    accent = Color(0xFFBD93F9),
    accentLip = Color(0xFF7C5CBF),
    accentText = Color(0xFF14111E),
    low = Color(0xFF8BE9FD),
    lowTop = Color(0xFFB3F2FF),
    lowLip = Color(0xFF22A3C2),
    lowSoft = Color(0x288BE9FD),
    lowText = Color(0xFF0A1B21),
    high = Color(0xFFFF79C6),
    highTop = Color(0xFFFFA3D8),
    highLip = Color(0xFFBE3B88),
    highSoft = Color(0x28FF79C6),
    highText = Color(0xFF240919),
    neutralBtn = Color(0xFF343746),
    neutralLip = Color(0xFF15161F),
    neutralText = Color(0xFFF8F8F2),
    gridBg = Color(0xFF21222C),
    gridLine = Color(0x24BD93F9),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 14.dp
)

val OceanPalette = AppPalette(
    id = ThemeId.OCEAN,
    name = "Deep Ocean",
    subtitle = "Đại dương sâu",
    description = "Xanh hải vực mát mắt với aqua sáng (L), san hô (H) và xanh biển trời.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF071521),
    surface = Color(0xFF0D2234),
    border = Color(0xFF1D3C56),
    text = Color(0xFFEAF6FF),
    textMuted = Color(0xFF82ADC9),
    textSubtle = Color(0xFF4F7694),
    accent = Color(0xFF38BDF8),
    accentLip = Color(0xFF0284C7),
    accentText = Color(0xFF061A28),
    low = Color(0xFF22D3EE),
    lowTop = Color(0xFF67E8F9),
    lowLip = Color(0xFF0E7490),
    lowSoft = Color(0x2622D3EE),
    lowText = Color(0xFF042026),
    high = Color(0xFFFB7185),
    highTop = Color(0xFFFDA4AF),
    highLip = Color(0xFFBE123C),
    highSoft = Color(0x26FB7185),
    highText = Color(0xFF25070C),
    neutralBtn = Color(0xFF153147),
    neutralLip = Color(0xFF081420),
    neutralText = Color(0xFFE1F2FF),
    gridBg = Color(0xFF0A1B2A),
    gridLine = Color(0x2438BDF8),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 14.dp
)

val RosewoodPalette = AppPalette(
    id = ThemeId.ROSEWOOD,
    name = "Rosewood Luxe",
    subtitle = "Rượu vang & Vàng",
    description = "Nền gỗ hồng trầm sang trọng: ngọc bích (L), hồng vàng (H) và champagne.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF1A0E13),
    surface = Color(0xFF26151C),
    border = Color(0xFF452834),
    text = Color(0xFFFBF1F4),
    textMuted = Color(0xFFC49AA7),
    textSubtle = Color(0xFF8B6370),
    accent = Color(0xFFF5C26B),
    accentLip = Color(0xFFB8832B),
    accentText = Color(0xFF221604),
    low = Color(0xFF34D399),
    lowTop = Color(0xFF6EE7B7),
    lowLip = Color(0xFF047857),
    lowSoft = Color(0x2634D399),
    lowText = Color(0xFF041E15),
    high = Color(0xFFFB7185),
    highTop = Color(0xFFFDA4AF),
    highLip = Color(0xFFBE123C),
    highSoft = Color(0x26FB7185),
    highText = Color(0xFF25070C),
    neutralBtn = Color(0xFF351E28),
    neutralLip = Color(0xFF140B0F),
    neutralText = Color(0xFFF6E7EC),
    gridBg = Color(0xFF201218),
    gridLine = Color(0x24F5C26B),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 14.dp
)

val PaperPalette = AppPalette(
    id = ThemeId.PAPER,
    name = "Warm Paper",
    subtitle = "Giấy sáng dịu",
    description = "Nền giấy kem ấm áp ban ngày, xanh mòng két (L) và đất nung đậm (H).",
    promptLabel = null,
    forceNoMotion = false,
    isLight = true,
    bg = Color(0xFFF8F4EC),
    surface = Color(0xFFFFFCF6),
    border = Color(0xFFE2D9C8),
    text = Color(0xFF221D16),
    textMuted = Color(0xFF6B6050),
    textSubtle = Color(0xFF948773),
    accent = Color(0xFFB45309),
    accentLip = Color(0xFF78350F),
    accentText = Color(0xFFFFFFFF),
    low = Color(0xFF0F766E),
    lowTop = Color(0xFF115E59),
    lowLip = Color(0xFF134E4A),
    lowSoft = Color(0x1E0F766E),
    lowText = Color(0xFFFFFFFF),
    high = Color(0xFFC2410C),
    highTop = Color(0xFF9A3412),
    highLip = Color(0xFF7C2D12),
    highSoft = Color(0x1EC2410C),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFFEAE2D3),
    neutralLip = Color(0xFFBBAE96),
    neutralText = Color(0xFF221D16),
    gridBg = Color(0xFFFDF9F1),
    gridLine = Color(0xFFE6DEC9),
    fontFamily = FontFamily.SansSerif,
    cardRadius = 13.dp
)

val CyberPalette = AppPalette(
    id = ThemeId.CYBER,
    name = "Synthwave Grid",
    subtitle = "Tím điện neon",
    description = "Vibe retro-futuristic với mint điện (L), magenta neon (H) và tím sáng.",
    promptLabel = null,
    forceNoMotion = false,
    isLight = false,
    bg = Color(0xFF0D0821),
    surface = Color(0xFF181036),
    border = Color(0xFF352269),
    text = Color(0xFFF5F0FF),
    textMuted = Color(0xFFA494CF),
    textSubtle = Color(0xFF7260A3),
    accent = Color(0xFFA855F7),
    accentLip = Color(0xFF6B21A8),
    accentText = Color(0xFFFFFFFF),
    low = Color(0xFF2DD4BF),
    lowTop = Color(0xFF5EEAD4),
    lowLip = Color(0xFF0F766E),
    lowSoft = Color(0x282DD4BF),
    lowText = Color(0xFF04211D),
    high = Color(0xFFF43F8E),
    highTop = Color(0xFFFB71A8),
    highLip = Color(0xFFBE123C),
    highSoft = Color(0x28F43F8E),
    highText = Color(0xFFFFFFFF),
    neutralBtn = Color(0xFF251A4D),
    neutralLip = Color(0xFF0B061C),
    neutralText = Color(0xFFF0E8FF),
    gridBg = Color(0xFF120C29),
    gridLine = Color(0x26A855F7),
    fontFamily = FontFamily.Monospace,
    cardRadius = 12.dp
)

val ALL_PALETTES = listOf(
    AtelierPalette,
    CodexPalette,
    ClaudePalette,
    LitePalette,
    ArcticPalette,
    TokyoPalette,
    NordPalette,
    ForestPalette,
    AmberPalette,
    DraculaPalette,
    OceanPalette,
    RosewoodPalette,
    PaperPalette,
    CyberPalette
)

fun paletteFor(id: ThemeId): AppPalette =
    ALL_PALETTES.firstOrNull { it.id == id } ?: AtelierPalette
