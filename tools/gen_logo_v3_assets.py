"""Generate First72 logo v3 adaptive / splash / BrandMark density assets."""
from __future__ import annotations

from collections import deque
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(r"c:\Users\90536\Desktop\First72")
SRC = Path(
    r"C:\Users\90536\AppData\Local\Cursor\AgentStores\cursor_agent_stores"
    r"\bc-7ced9abd-f1f0-4863-b8d7-a8ff55dbbb5d\files\docs\media\first72-logo-v3.png"
)
RES = ROOT / "app" / "src" / "main" / "res"

FG_SIZES = {
    "drawable-mdpi": 108,
    "drawable-hdpi": 162,
    "drawable-xhdpi": 216,
    "drawable-xxhdpi": 324,
    "drawable-xxxhdpi": 432,
}

BRAND_SIZES = {
    "drawable-mdpi": 40,
    "drawable-hdpi": 60,
    "drawable-xhdpi": 80,
    "drawable-xxhdpi": 120,
    "drawable-xxxhdpi": 160,
}

MIPMAP_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

PAD_FG = 0.22  # ~22% within requested 18–22% adaptive safe padding
PAD_SPLASH = 0.22


def is_bg_pixel(r: int, g: int, b: int, a: int) -> bool:
    """Soft white / cool off-white background (not navy/red mark ink)."""
    if a < 8:
        return True
    mx = max(r, g, b)
    mn = min(r, g, b)
    sat = mx - mn
    # bright + low saturation = background paper / soft vignette
    if mx >= 220 and sat <= 40:
        return True
    if mx >= 200 and sat <= 28 and (b >= r - 5):
        return True
    return False


def flood_transparent(src: Image.Image) -> Image.Image:
    """Flood-fill from image edges to clear background; keep full mark uncropped."""
    rgba = src.convert("RGBA")
    arr = np.array(rgba)
    h, w = arr.shape[:2]
    bg = np.zeros((h, w), dtype=bool)
    q: deque[tuple[int, int]] = deque()

    def try_seed(x: int, y: int) -> None:
        r, g, b, a = map(int, arr[y, x])
        if is_bg_pixel(r, g, b, a) and not bg[y, x]:
            bg[y, x] = True
            q.append((x, y))

    for x in range(w):
        try_seed(x, 0)
        try_seed(x, h - 1)
    for y in range(h):
        try_seed(0, y)
        try_seed(w - 1, y)

    while q:
        x, y = q.popleft()
        for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
            if 0 <= nx < w and 0 <= ny < h and not bg[ny, nx]:
                r, g, b, a = map(int, arr[ny, nx])
                if is_bg_pixel(r, g, b, a):
                    bg[ny, nx] = True
                    q.append((nx, ny))

    arr[bg, 3] = 0
    # Also clear any remaining isolated near-white crumbs inside bbox? Skip — keep mark intact.
    return Image.fromarray(arr, "RGBA")


def fit_centered(mark: Image.Image, canvas: int, pad_frac: float) -> Image.Image:
    out = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    usable = max(1, int(round(canvas * (1.0 - 2.0 * pad_frac))))
    mw, mh = mark.size
    scale = min(usable / mw, usable / mh)
    nw = max(1, int(round(mw * scale)))
    nh = max(1, int(round(mh * scale)))
    resized = mark.resize((nw, nh), Image.Resampling.LANCZOS)
    x = (canvas - nw) // 2
    y = (canvas - nh) // 2
    out.paste(resized, (x, y), resized)
    return out


def content_pad_pct(img: Image.Image) -> tuple[float, float, float, float]:
    arr = np.array(img.convert("RGBA"))
    a = arr[:, :, 3]
    ys, xs = np.where(a > 12)
    if len(xs) == 0:
        return (0.0, 0.0, 0.0, 0.0)
    w, h = img.size
    return (
        round(100 * float(xs.min()) / w, 1),
        round(100 * float(ys.min()) / h, 1),
        round(100 * float(w - 1 - xs.max()) / w, 1),
        round(100 * float(h - 1 - ys.max()) / h, 1),
    )


def white_bg_square(mark: Image.Image, size: int, pad_frac: float = 0.12) -> Image.Image:
    layer = fit_centered(mark, size, pad_frac)
    bg = Image.new("RGBA", (size, size), (255, 255, 255, 255))
    bg.alpha_composite(layer)
    return bg.convert("RGB")


def main() -> None:
    src = Image.open(SRC)
    print("source", src.mode, src.size)
    mark = flood_transparent(src)
    pads_src = content_pad_pct(mark)
    print("transparent mark alpha-pad% LTRB", pads_src, "corner", mark.getpixel((0, 0)))

    drawable = RES / "drawable"
    drawable.mkdir(parents=True, exist_ok=True)

    src.convert("RGBA").save(drawable / "first72_logo_v3.png", "PNG")
    mw, mh = mark.size
    max_edge = 1024
    if max(mw, mh) > max_edge:
        s = max_edge / max(mw, mh)
        mark_master = mark.resize(
            (max(1, int(mw * s)), max(1, int(mh * s))), Image.Resampling.LANCZOS
        )
    else:
        mark_master = mark
    mark_master.save(drawable / "first72_logo_v3_mark.png", "PNG")
    print("wrote mark", mark_master.size)

    for folder, size in FG_SIZES.items():
        out_dir = RES / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        fg = fit_centered(mark, size, PAD_FG)
        fg.save(out_dir / "ic_launcher_foreground.png", "PNG")
        print(f"fg {folder} {size} pad%={content_pad_pct(fg)}")
        Image.new("RGB", (size, size), (255, 255, 255)).save(
            out_dir / "ic_launcher_background.png", "PNG"
        )

    for folder, size in BRAND_SIZES.items():
        out_dir = RES / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        fit_centered(mark, size, 0.04).save(out_dir / "ic_brand_mark.png", "PNG")

    splash = fit_centered(mark, 288, PAD_SPLASH)
    splash_dir = RES / "drawable-xxhdpi"
    splash_dir.mkdir(parents=True, exist_ok=True)
    splash.save(splash_dir / "ic_splash_logo.png", "PNG")
    print(f"splash pad%={content_pad_pct(splash)}")

    for folder, size in MIPMAP_SIZES.items():
        out_dir = RES / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        square = white_bg_square(mark, size, pad_frac=0.12)
        square.save(out_dir / "ic_launcher.webp", "WEBP", quality=90, method=6)
        square.save(out_dir / "ic_launcher_round.webp", "WEBP", quality=90, method=6)

    print("DONE")


if __name__ == "__main__":
    main()
