"""Cuts the Codex sheets in art/sheets into drawables (#2).

    python tools/cut.py

dog.png (3×2): dog_0..5.webp – puppy, helper, sniffer, keeper, digging, asleep.
items.png (4×3): kit_<id>.webp – the things Argo digs up.
The magenta background is keyed out; each frame is cropped to what is drawn in it.
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SHEETS = ROOT / "art" / "sheets"
OUT = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"
ITEMS = ["bone", "bandana", "brush", "trowel", "hat", "flask", "satchel", "lantern", "glass", "compass", "map", "scarab"]


def key(im):
    im = im.convert("RGBA")
    px = im.load()
    w, h = im.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            m = min(r, b) - g
            if m > 90:
                px[x, y] = (0, 0, 0, 0)
            elif m > 40:
                k = (m - 40) / 50
                px[x, y] = (int(r - (r - g) * k), g, int(b - (b - g) * k), int(255 * (1 - k)))
    return im


def frames(sheet, cols, rows, size):
    im = key(Image.open(sheet))
    w, h = im.size
    cw, ch = w / cols, h / rows
    out = []
    for j in range(rows):
        for i in range(cols):
            cell = im.crop((int(i * cw), int(j * ch), int((i + 1) * cw), int((j + 1) * ch)))
            box = cell.getchannel("A").point(lambda v: 255 if v > 30 else 0).getbbox()
            cell = cell.crop(box) if box else cell
            s = size / max(cell.size)
            if s < 1:
                cell = cell.resize((max(1, round(cell.width * s)), max(1, round(cell.height * s))), Image.LANCZOS)
            out.append(cell)
    return out


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for i, f in enumerate(frames(SHEETS / "dog.png", 3, 2, 420)):
        f.save(OUT / f"dog_{i}.webp", "WEBP", quality=90)
    for name, f in zip(ITEMS, frames(SHEETS / "items.png", 4, 3, 200)):
        f.save(OUT / f"kit_{name}.webp", "WEBP", quality=90)
    print("ok")


if __name__ == "__main__":
    main()
