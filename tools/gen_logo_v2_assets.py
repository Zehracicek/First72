"""Generate First72 logo v2 adaptive / splash / brand assets with ~20% safe padding."""
from __future__ import annotations

import collections
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(r"c:\Users\90536\Desktop\First72")
SRC = Path(
    r"C:\Users\90536\AppData\Local\Cursor\AgentStores\cursor_agent_stores"
    r"\bc-7ced9abd-f1f0-4863-b8d7-a8ff55dbbb5d\files\docs\media\first72-logo-v2.png"
)
RES = ROOT / "app" / "src" / "main" / "res"

# Adaptive icon densities (foreground full canvas = 108dp)
FG_SIZES = {
    "drawable-mdpi": 108,
    "drawable-hdpi": 162,
    "drawable-xhdpi": 216,
    "drawable-xxhdpi": 324,
    "drawable-xxxhdpi": 432,
}

# Legacy launcher mipmaps (48dp base)
MIPMAP_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

BRAND_SIZES = {
    "drawable-mdpi": 48,
    "drawable-hdpi": 72,
    "drawable-xhdpi": 96,
    "drawable-xxhdpi": 144,
    "drawable-xxxhdpi": 192,
}

# Splash animated icon recommended ~288dp @ xxhdpi = 864px; keep one xxhdpi PNG
SPLASH_SIZE = 864  # xxhdpi for 288dp


def content_bbox(im: Image.Image, white_thresh: int = 245) -> tuple[int, int, int, int]:
    px = im.load()
    w, h = im.size
    minx, miny, maxx, maxy = w, h, -1, -1
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 200:
                continue
            if r >= white_thresh and g >= white_thresh and b >= white_thresh:
                continue
            if x < minx:
                minx = x
            if y < miny:
                miny = y
            if x > maxx:
                maxx = x
            if y > maxy:
                maxy = y
    if maxx < 0:
        return 0, 0, w - 1, h - 1
    return minx, miny, maxx, maxy


def dominant_colors(im: Image.Image) -> tuple[tuple[int, int, int], tuple[int, int, int]]:
    px = im.load()
    w, h = im.size
    reds: list[tuple[int, int, int]] = []
    navys: list[tuple[int, int, int]] = []
    for y in range(0, h, 3):
        for x in range(0, w, 3):
            r, g, b, a = px[x, y]
            if a < 200:
                continue
            if r > 240 and g > 240 and b > 240:
                continue
            if r > 150 and r > g + 35 and r > b + 35:
                reds.append((r, g, b))
            elif b >= r and r < 90 and g < 110:
                navys.append((r, g, b))
    red = collections.Counter(reds).most_common(1)[0][0] if reds else (217, 39, 32)
    navy = collections.Counter(navys).most_common(1)[0][0] if navys else (13, 33, 55)
    return red, navy


def place_on_canvas(
    artwork: Image.Image,
    canvas_size: int,
    safe_pad_frac: float = 0.20,
    background=(255, 255, 255, 255),
) -> Image.Image:
    """Place artwork centered with ~safe_pad_frac margin on each side."""
    canvas = Image.new("RGBA", (canvas_size, canvas_size), background)
    inner = int(round(canvas_size * (1.0 - 2.0 * safe_pad_frac)))
    # Fit artwork into square inner box preserving aspect
    aw, ah = artwork.size
    scale = min(inner / aw, inner / ah)
    nw, nh = max(1, int(round(aw * scale))), max(1, int(round(ah * scale)))
    resized = artwork.resize((nw, nh), Image.Resampling.LANCZOS)
    ox = (canvas_size - nw) // 2
    oy = (canvas_size - nh) // 2
    canvas.alpha_composite(resized, (ox, oy))
    return canvas


def rounded_icon(src: Image.Image, size: int, radius_frac: float = 0.22) -> Image.Image:
    """Legacy round / squircle mipmap helper — square with soft round corners."""
    base = src.resize((size, size), Image.Resampling.LANCZOS).convert("RGBA")
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    r = int(round(size * radius_frac))
    draw.rounded_rectangle((0, 0, size - 1, size - 1), radius=r, fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(base, (0, 0), mask)
    return out


def circle_icon(src: Image.Image, size: int) -> Image.Image:
    base = src.resize((size, size), Image.Resampling.LANCZOS).convert("RGBA")
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    draw.ellipse((0, 0, size - 1, size - 1), fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(base, (0, 0), mask)
    return out


def main() -> None:
    src = Image.open(SRC).convert("RGBA")
    print("source", src.size, SRC)
    bbox = content_bbox(src)
    print("content bbox", bbox)
    crop = src.crop((bbox[0], bbox[1], bbox[2] + 1, bbox[3] + 1))
    # Drop near-white to transparent so padding compositing is clean
    px = crop.load()
    cw, ch = crop.size
    for y in range(ch):
        for x in range(cw):
            r, g, b, a = px[x, y]
            if a < 10:
                continue
            if r >= 250 and g >= 250 and b >= 250:
                px[x, y] = (255, 255, 255, 0)

    red, navy = dominant_colors(src)
    print(f"sampled red=#{red[0]:02X}{red[1]:02X}{red[2]:02X} navy=#{navy[0]:02X}{navy[1]:02X}{navy[2]:02X}")

    # Master padded adaptive foreground @ xxxhdpi
    master_fg = place_on_canvas(crop, 432, safe_pad_frac=0.20)
    # Brand mark: less padding (in-app, no adaptive mask) — ~8%
    master_brand = place_on_canvas(crop, 192, safe_pad_frac=0.06, background=(0, 0, 0, 0))
    # Splash: Android 12 mask is aggressive — keep ~22% pad on white then we'll use as icon
    master_splash = place_on_canvas(crop, SPLASH_SIZE, safe_pad_frac=0.22)

    # Save source copy into drawable
    src_out = RES / "drawable" / "first72_logo_v2.png"
    Image.open(SRC).convert("RGBA").save(src_out, "PNG")
    print("wrote", src_out)

    # Also keep/update first72_logo_official.png pointing to v2 for any leftover refs
    # Prefer dedicated v2 name; leave official file as copy of v2 for continuity
    Image.open(SRC).convert("RGBA").save(RES / "drawable" / "first72_logo_official.png", "PNG")

    for folder, size in FG_SIZES.items():
        out_dir = RES / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        img = place_on_canvas(crop, size, safe_pad_frac=0.20)
        path = out_dir / "ic_launcher_foreground.png"
        img.save(path, "PNG")
        print("wrote", path, img.size)

        # White background PNGs for densities that already had them
        bg = Image.new("RGBA", (size, size), (255, 255, 255, 255))
        bg_path = out_dir / "ic_launcher_background.png"
        bg.save(bg_path, "PNG")

    for folder, size in MIPMAP_SIZES.items():
        out_dir = RES / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        full = place_on_canvas(crop, size, safe_pad_frac=0.18)
        # Square launcher
        full.convert("RGBA").save(out_dir / "ic_launcher.webp", "WEBP", quality=92)
        # Round launcher
        circle_icon(full, size).save(out_dir / "ic_launcher_round.webp", "WEBP", quality=92)
        print("wrote mipmaps", folder, size)

    for folder, size in BRAND_SIZES.items():
        out_dir = RES / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        img = place_on_canvas(crop, size, safe_pad_frac=0.06, background=(0, 0, 0, 0))
        path = out_dir / "ic_brand_mark.png"
        img.save(path, "PNG")
        print("wrote", path)

    # Full-res brand mark official crop (no density)
    brand_full = place_on_canvas(crop, 512, safe_pad_frac=0.04, background=(0, 0, 0, 0))
    brand_full.save(RES / "drawable" / "ic_brand_mark_official.png", "PNG")

    splash_dir = RES / "drawable-xxhdpi"
    splash_dir.mkdir(parents=True, exist_ok=True)
    master_splash.save(splash_dir / "ic_splash_logo.png", "PNG")
    print("wrote splash", splash_dir / "ic_splash_logo.png")

    # Preview for QA
    preview = place_on_canvas(crop, 512, safe_pad_frac=0.20)
    preview_path = ROOT / "tools" / "logo_v2_adaptive_preview.png"
    preview.save(preview_path, "PNG")
    print("preview", preview_path)
    print("DONE", f"red=#{red[0]:02X}{red[1]:02X}{red[2]:02X}", f"navy=#{navy[0]:02X}{navy[1]:02X}{navy[2]:02X}")


if __name__ == "__main__":
    main()
