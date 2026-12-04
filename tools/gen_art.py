"""Draws the expedition dog (#2) and his finds with the Codex CLI image tool.

Each sheet goes to art/sheets/<name>.png; sheets already there are skipped.

    python tools/gen_art.py            # everything missing
    python tools/gen_art.py dog        # only these
"""
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "art" / "sheets"
GEN = Path.home() / ".codex" / "generated_images"

STYLE = (
    "Style: a calm flat vector illustration like an old museum guidebook or a faded travel poster: soft flat shapes, "
    "gentle two-tone shading, thin warm brown outlines, muted palette of sand, parchment cream, terracotta, ochre, "
    "warm grey and a little sage green. Not glossy, not saturated, no neon, no gradients, no sparkles, no decorative swirls."
)

DOG = """Use your image generation tool to create ONE image. Do nothing else (no file copying).

Image: a sprite sheet of one character for a calm archaeology learning app: Argo, a scruffy friendly expedition dog,
a medium-sized wire-haired terrier mix with a sandy-fawn coat, a cream muzzle and chest, darker brown ears that flop at the tips,
a short tail and kind dark eyes. Exactly four legs and one tail in every cell.
""" + STYLE + """
Layout: 3 columns x 2 rows of equal square cells on a flat solid pure magenta (#FF00FF) background. One dog per cell, centered,
whole body visible, with clear margin; nothing touches the cell borders. No text, no grid lines, no ground, no shadows on the background,
no other objects except those listed.
Cells, left to right, top to bottom:
1) a small round puppy, sitting, head tilted, nothing worn
2) a young dog standing, a faded terracotta bandana around the neck
3) a grown dog sniffing the ground nose-down, the terracotta bandana and a small sand-coloured canvas sun hat (panama) on its head
4) a grown dog sitting proudly, the panama hat, the bandana, a small leather satchel strap across its chest and a little brass lantern hanging from the satchel
5) the grown dog with the bandana digging eagerly with its front paws, a little spray of sand flying behind
6) the grown dog with the bandana asleep, curled up in a ring, peaceful
The same dog, same proportions and palette in every cell, facing three-quarters right."""

ITEMS = """Use your image generation tool to create ONE image. Do nothing else (no file copying).

Image: a sprite sheet of 12 small objects from an archaeological expedition, for a calm archaeology learning app.
""" + STYLE + """
Layout: 4 columns x 3 rows of equal square cells on a flat solid pure magenta (#FF00FF) background. One object per cell, centered,
with clear margin, each the same visual size; no text, no letters, no grid lines, no shadows on the background.
Objects in order (left to right, top to bottom):
1 a dog's chew bone, 2 a folded faded terracotta bandana, 3 a soft archaeologist's brush with a wooden handle,
4 a pointed archaeologist's trowel with a wooden handle, 5 a sand-coloured canvas panama sun hat, 6 a dented tin water flask with a leather strap,
7 a small worn leather satchel, 8 a little brass oil lantern, 9 a brass magnifying glass,
10 an old brass pocket compass, 11 a rolled parchment map tied with string, 12 a small faded turquoise-and-gold scarab amulet."""

JOBS = {"dog": DOG, "items": ITEMS}


def image_of(output):
    m = re.search(r"session id:\s*([0-9a-f-]+)", output)
    if not m:
        return None
    pngs = sorted((GEN / m.group(1)).glob("*.png"), key=lambda p: p.stat().st_mtime)
    return pngs[-1] if pngs else None


def run(name, prompt):
    dst = OUT / f"{name}.png"
    if dst.exists():
        print("skip", name)
        return
    r = subprocess.run([shutil.which("codex.cmd") or "codex", "exec", "--skip-git-repo-check", "--sandbox", "read-only", "-"],
                       input=prompt, text=True, encoding="utf-8", capture_output=True, cwd=str(ROOT))
    p = image_of(r.stdout + r.stderr)
    if p is None:
        print("FAIL", name, r.stdout[-400:], r.stderr[-400:], flush=True)
        return
    shutil.copy(p, dst)
    print("ok", name, p, flush=True)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    want = sys.argv[1:]
    for name, prompt in JOBS.items():
        if not want or name in want:
            run(name, prompt)


if __name__ == "__main__":
    main()
