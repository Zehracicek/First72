from pathlib import Path
from PIL import Image
import numpy as np

SRC = Path(
    r"C:\Users\90536\AppData\Local\Cursor\AgentStores\cursor_agent_stores"
    r"\bc-7ced9abd-f1f0-4863-b8d7-a8ff55dbbb5d\files\docs\media\first72-logo-v3.png"
)
MARK = Path(r"c:\Users\90536\Desktop\First72\app\src\main\res\drawable\first72_logo_v3_mark.png")
FG = Path(r"c:\Users\90536\Desktop\First72\app\src\main\res\drawable-xxxhdpi\ic_launcher_foreground.png")

for path in (SRC, MARK, FG):
    img = Image.open(path).convert("RGBA")
    arr = np.array(img)
    a = arr[:, :, 3]
    rgb = arr[:, :, :3]
    # saturated / non-near-white content
    near_white = (rgb[:, :, 0] > 240) & (rgb[:, :, 1] > 240) & (rgb[:, :, 2] > 240)
    content = (a > 10) & (~near_white)
    ys, xs = np.where(content)
    print(path.name, img.size, "content pixels", len(xs))
    if len(xs):
        print(
            "  bbox",
            xs.min(),
            ys.min(),
            xs.max(),
            ys.max(),
            "pad%",
            round(100 * xs.min() / img.size[0], 1),
            round(100 * ys.min() / img.size[1], 1),
            round(100 * (img.size[0] - 1 - xs.max()) / img.size[0], 1),
            round(100 * (img.size[1] - 1 - ys.max()) / img.size[1], 1),
        )
    # sample a few non-white pixels
    if len(xs):
        for i in (0, len(xs) // 2, -1):
            x, y = int(xs[i]), int(ys[i])
            print("  sample", x, y, tuple(arr[y, x]))
