"""Regenerate First72 launcher/splash icons with adaptive safe-zone padding.

Uses the shield-only crop from the official logo (excludes wordmark).
"""
from __future__ import annotations

import os

import numpy as np
from PIL import Image, ImageDraw

OFFICIAL = (
    r"C:\Users\90536\AppData\Local\Cursor\AgentStores\cursor_agent_stores"
    r"\bc-7ced9abd-f1f0-4863-b8d7-a8ff55dbbb5d\files\docs\media\first72-logo-official.png"
)
RES = r"c:\Users\90536\Desktop\First72\app\src\main\res"

# Adaptive foreground: ~22% inset each side (content ~56% of 108dp canvas)
ADAPTIVE_INSET = 0.22
# Legacy mipmaps already masked by the system; keep comfortable inner pad
LEGACY_INSET = 0.18
# Splash Screen API circle mask — keep generous padding
SPLASH_INSET = 0.26


def extract_shield(src: Image.Image) -> Image.Image:
    """Crop shield mark only (drop wordmark below the gap)."""
    a = np.array(src.convert("RGBA"))
    rgb = a[:, :, :3].astype(int)
    alpha = a[:, :, 3]
    is_ink = (alpha > 20) & (
        (rgb[:, :, 0] < 240) | (rgb[:, :, 1] < 240) | (rgb[:, :, 2] < 240)
    )
    row_counts = is_ink.sum(axis=1)
    # Gap between shield tip and wordmark (~y 490–510 on official asset)
    gap_rows = [y for y in range(len(row_counts)) if row_counts[y] < 5]
    # Prefer the first substantial gap after the shield body (after y~400)
    gap_start = None
    run = 0
    run_start = None
    for y in gap_rows:
        if y < 400:
            continue
        if run_start is None or y != run_start + run:
            run_start = y
            run = 1
        else:
            run += 1
        if run >= 8:
            gap_start = run_start
            break
    if gap_start is None:
        raise RuntimeError("Could not locate shield/wordmark gap in official logo")

    shield_full = src.crop((0, 0, src.width, gap_start))
    sa = np.array(shield_full)
    ink = (sa[:, :, 3] > 8) & (
        (sa[:, :, 0] < 250) | (sa[:, :, 1] < 250) | (sa[:, :, 2] < 250)
    )
    ys, xs = np.where(ink)
    left, right, top, bottom = xs.min(), xs.max(), ys.min(), ys.max()
    # Small transparent margin so LANCZOS resize doesn't clip antialias
    pad = 2
    left = max(0, left - pad)
    top = max(0, top - pad)
    right = min(shield_full.width - 1, right + pad)
    bottom = min(shield_full.height - 1, bottom + pad)
    cropped = shield_full.crop((left, top, right + 1, bottom + 1)).convert("RGBA")
    # Make near-white background fully transparent for adaptive foreground
    arr = np.array(cropped)
    near_white = (
        (arr[:, :, 0] > 245) & (arr[:, :, 1] > 245) & (arr[:, :, 2] > 245)
    )
    arr[near_white, 3] = 0
    return Image.fromarray(arr)


src = Image.open(OFFICIAL).convert("RGBA")
logo = extract_shield(src)
print("shield crop", logo.size)

densities = {
    "mdpi": 1.0,
    "hdpi": 1.5,
    "xhdpi": 2.0,
    "xxhdpi": 3.0,
    "xxxhdpi": 4.0,
}


def place_logo_on_canvas(canvas_size: int, inset: float, bg=None) -> Image.Image:
    if bg is None:
        canvas = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    else:
        canvas = Image.new("RGBA", (canvas_size, canvas_size), bg)
    content = int(round(canvas_size * (1 - 2 * inset)))
    lw, lh = logo.size
    scale = min(content / lw, content / lh)
    nw = max(1, int(round(lw * scale)))
    nh = max(1, int(round(lh * scale)))
    resized = logo.resize((nw, nh), Image.Resampling.LANCZOS)
    x = (canvas_size - nw) // 2
    y = (canvas_size - nh) // 2
    canvas.paste(resized, (x, y), resized)
    return canvas


def analyze(im: Image.Image, label: str) -> None:
    a = np.array(im)
    ys_, xs_ = np.where(a[:, :, 3] > 10)
    w, h = im.size
    l_, r_, t_, b_ = xs_.min(), xs_.max(), ys_.min(), ys_.max()
    pads = [l_ / w, (w - 1 - r_) / w, t_ / h, (h - 1 - b_) / h]
    print(
        f"  {label}: {w}x{h} content={(r_ - l_ + 1) / w:.3f}x{(b_ - t_ + 1) / h:.3f} "
        f"min_pad={min(pads):.3f}"
    )


def circle_mask(size: int) -> Image.Image:
    big = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(big).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
    return big.resize((size, size), Image.Resampling.LANCZOS)


print("=== Adaptive foreground ===")
for dens, scale in densities.items():
    size = int(round(108 * scale))
    out = place_logo_on_canvas(size, ADAPTIVE_INSET)
    analyze(out, dens)
    folder = os.path.join(RES, f"drawable-{dens}")
    os.makedirs(folder, exist_ok=True)
    path = os.path.join(folder, "ic_launcher_foreground.png")
    out.save(path, "PNG")
    print(f"  wrote {path}")

print("=== Legacy mipmaps ===")
mip_sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for dens, size in mip_sizes.items():
    folder = os.path.join(RES, f"mipmap-{dens}")
    os.makedirs(folder, exist_ok=True)
    sq = place_logo_on_canvas(size, LEGACY_INSET, bg=(255, 255, 255, 255))
    bg = Image.new("RGBA", (size, size), (255, 255, 255, 255))
    bg.alpha_composite(sq)
    sq_path = os.path.join(folder, "ic_launcher.webp")
    bg.convert("RGB").save(sq_path, "WEBP", quality=90)
    analyze(bg, f"{dens} square-ink")

    # Re-analyze ink padding ignoring white fill
    rgb = np.array(bg)
    ink = (rgb[:, :, 0] < 250) | (rgb[:, :, 1] < 250) | (rgb[:, :, 2] < 250)
    ys_i, xs_i = np.where(ink)
    w, h = bg.size
    pads = [
        xs_i.min() / w,
        (w - 1 - xs_i.max()) / w,
        ys_i.min() / h,
        (h - 1 - ys_i.max()) / h,
    ]
    print(f"  {dens} square ink_min_pad={min(pads):.3f}")

    mask = circle_mask(size)
    out_r = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out_r.paste(bg, (0, 0), mask)
    rnd_path = os.path.join(folder, "ic_launcher_round.webp")
    out_r.save(rnd_path, "WEBP", quality=90)
    print(f"  wrote {sq_path} + round")

print("=== Splash logo xxhdpi ===")
splash_size = 576
splash = place_logo_on_canvas(splash_size, SPLASH_INSET)
analyze(splash, "splash")
splash_path = os.path.join(RES, "drawable-xxhdpi", "ic_splash_logo.png")
splash.save(splash_path, "PNG")
print(f"  wrote {splash_path}")
print("DONE")
