package com.duyundz.testlogic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ThemeId(val key: String) {
    ATELIER("atelier"),
    CODEX("codex"),
    CLAUDE("claude"),
    LITE("lite");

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

data class AppSettings(
    val themeId: ThemeId = ThemeId.ATELIER,
    val animations: Boolean = true,
    val showBeadIndex: Boolean = true,
    val showBigRoad: Boolean = true,
    val showBeadPlate: Boolean = true,
    val simulateThinking: Boolean = false,
    val boardSize: BoardSize = BoardSize.AUTO
)

data class AppPalette(
    val id: ThemeId,
    val name: String,
    val subtitle: String,
    val description: String,
    val promptLabel: String?,
    val forceNoMotion: Boolean,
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
    subtitle = "Theme đề xuất",
    description = "Tối sâu obsidian với ngọc lục bảo (L), đỏ hồng ngọc (H) và vàng hổ phách.",
    promptLabel = null,
    forceNoMotion = false,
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
    subtitle = "Vibe OpenAI Codex",
    description = "Dòng lệnh sắc nét font monospace, nền đen slate, xanh cyan và mint.",
    promptLabel = "codex>",
    forceNoMotion = false,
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
    subtitle = "Vibe Anthropic Claude",
    description = "Than ấm dịu mắt với đất nung terracotta (L) và xanh sage kem (H).",
    promptLabel = "claude>",
    forceNoMotion = false,
    bg = Color(0xFF151210),
    surface = Color(0xFF1D1916),
    border = Color(0x1FF5E2CE),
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
    subtitle = "Siêu nhẹ · Không animation",
    description = "Tối ưu mượt 60fps: không glow, không animation, giữ nguyên nút 3D.",
    promptLabel = null,
    forceNoMotion = true,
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

val ALL_PALETTES = listOf(AtelierPalette, CodexPalette, ClaudePalette, LitePalette)

fun paletteFor(id: ThemeId): AppPalette =
    ALL_PALETTES.firstOrNull { it.id == id } ?: AtelierPalette
