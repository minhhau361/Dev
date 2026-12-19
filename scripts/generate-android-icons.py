#!/usr/bin/env python3
"""Generate crisp Android launcher icons (legacy, round, and adaptive) from public/app-icon.jpg."""

from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SRC_ICON = ROOT / "public" / "app-icon.jpg"
NATIVE_RES_DIR = ROOT / "android-native" / "app" / "src" / "main" / "res"
FALLBACK_RES_DIR = ROOT / "android" / "app" / "src" / "main" / "res"
RES_DIR = NATIVE_RES_DIR if NATIVE_RES_DIR.exists() else FALLBACK_RES_DIR
BG_COLOR = "#0b0e14"

DENSITIES = {
    "mipmap-mdpi": (48, 108),
    "mipmap-hdpi": (72, 162),
    "mipmap-xhdpi": (96, 216),
    "mipmap-xxhdpi": (144, 324),
    "mipmap-xxxhdpi": (192, 432),
}


def make_square_icon(img: Image.Image, size: int) -> Image.Image:
    return img.resize((size, size), Image.Resampling.LANCZOS)


def make_round_icon(img: Image.Image, size: int) -> Image.Image:
    base = make_square_icon(img, size).convert("RGBA")
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    draw.ellipse((0, 0, size - 1, size - 1), fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(base, (0, 0), mask)
    return out


def make_adaptive_foreground(img: Image.Image, size: int) -> Image.Image:
    # Adaptive icons display the center 66% inside launcher masks, so scale the artwork to 88%
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    inner = int(round(size * 0.88))
    resized = img.resize((inner, inner), Image.Resampling.LANCZOS).convert("RGBA")
    offset = (size - inner) // 2
    canvas.paste(resized, (offset, offset), resized)
    return canvas


def main() -> None:
    if not SRC_ICON.exists():
        raise FileNotFoundError(f"Source icon not found: {SRC_ICON}")
    if not RES_DIR.exists():
        raise FileNotFoundError(f"Android res directory not found: {RES_DIR}")

    img = Image.open(SRC_ICON).convert("RGBA")

    for folder, (legacy_px, fg_px) in DENSITIES.items():
        out_dir = RES_DIR / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        make_square_icon(img, legacy_px).save(out_dir / "ic_launcher.png", "PNG")
        make_round_icon(img, legacy_px).save(out_dir / "ic_launcher_round.png", "PNG")
        make_adaptive_foreground(img, fg_px).save(out_dir / "ic_launcher_foreground.png", "PNG")

    values_dir = RES_DIR / "values"
    values_dir.mkdir(parents=True, exist_ok=True)
    bg_xml = values_dir / "ic_launcher_background.xml"
    bg_xml.write_text(
        f'<?xml version="1.0" encoding="utf-8"?>\n'
        f'<resources>\n'
        f'    <color name="ic_launcher_background">{BG_COLOR}</color>\n'
        f'</resources>\n',
        encoding="utf-8",
    )

    anydpi_dir = RES_DIR / "mipmap-anydpi-v26"
    anydpi_dir.mkdir(parents=True, exist_ok=True)
    adaptive_xml = (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
        '    <background android:drawable="@color/ic_launcher_background" />\n'
        '    <foreground android:drawable="@mipmap/ic_launcher_foreground" />\n'
        '</adaptive-icon>\n'
    )
    (anydpi_dir / "ic_launcher.xml").write_text(adaptive_xml, encoding="utf-8")
    (anydpi_dir / "ic_launcher_round.xml").write_text(adaptive_xml, encoding="utf-8")

    print("Generated all Android launcher & adaptive icons successfully.")


if __name__ == "__main__":
    main()
