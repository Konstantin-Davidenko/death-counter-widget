"""Builds the vector drawables of the widget from the source SVGs in assets-src/.

Every picture is an existing asset (see ASSETS.md for sources and licences). Some drawables are
one asset converted as it is; the flower cluster is a collage of several assets placed side by
side. Nothing is drawn here; the script only positions, scales, rotates and simplifies.

Usage: python compose_assets.py <path to app/src/main/res/drawable>
"""

import math
import re
import sys
from pathlib import Path

import svg2vd
from svg2vd import load_svg, mul, place, write_vector

ROOT = Path(__file__).resolve().parent.parent
FLUENT = ROOT / "assets-src" / "fluent-emoji"
OPENCLIPART = ROOT / "assets-src" / "openclipart"
EMOJI_SIZE = 32.0  # Fluent Emoji SVGs have a 32x32 view box

FLUENT_NOTE = "Microsoft Fluent Emoji (flat style), MIT licence. Built by tools/compose_assets.py."
SKULL_NOTE = ("Calavera (sugar skull): \"Floral Skull\", openclipart.org/detail/221795, CC0 1.0.\n"
              "Converted by tools/compose_assets.py (coordinates rounded, hairline strokes dropped).")
FLAG_NOTE = ("One sheet of papel picado: \"Papel Pikado Byoleta\" by LeonardoelRojo,\n"
             "openclipart.org/detail/27950, CC0 1.0. The source draws the cut-outs as violet shapes on\n"
             "a white page; here the same shapes are holes in the sheet, so an ImageView tint gives\n"
             "the paper its colour. Cut-outs too small to see at flag size are left out.\n"
             "Built by tools/compose_assets.py.")

# Papel picado: cut-outs smaller than this (in source units, the sheet is 540 wide) are dropped.
MIN_CUTOUT = 9.0
CUTOUT_FILL = "#D744FC"


def emoji(name, cx, cy, size, rotate=0.0, flip=False):
    """Paths of one Fluent emoji, centred on (cx, cy), `size` units wide, rotated in degrees."""
    _, _, paths = load_svg(FLUENT / f"{name}_flat.svg")
    s = size / EMOJI_SIZE
    r = math.radians(rotate)
    m = (1, 0, 0, 1, cx, cy)
    m = mul(m, (math.cos(r), math.sin(r), -math.sin(r), math.cos(r), 0, 0))
    m = mul(m, (-s if flip else s, 0, 0, s, 0, 0))
    m = mul(m, (1, 0, 0, 1, -EMOJI_SIZE / 2, -EMOJI_SIZE / 2))
    return place(paths, m)


def single(out, drawable, name, what):
    paths = emoji(name, 16, 16, 32)
    write_vector(out / f"{drawable}.xml", 32, 32, paths, f"{what}: {FLUENT_NOTE}")


def bounds(d):
    """Bounding box of absolute path data (control points included, which is close enough)."""
    v = [float(t) for t in re.findall(r"-?\d+(?:\.\d+)?", d)]
    xs, ys = v[0::2], v[1::2]
    return min(xs), min(ys), max(xs), max(ys)


def calavera(out):
    """The sugar skull, one asset as it is."""
    w, h, paths = load_svg(OPENCLIPART / "221795_floral-skull.svg")
    for p in paths:
        if p["stroke"] and p["width"] < 0.5:
            p["stroke"] = None
    svg2vd.DIGITS = 0  # the view box is 777 x 1037, whole units are fine
    paths = place([p for p in paths if p["fill"] or p["stroke"]], (1, 0, 0, 1, 0, 0))
    write_vector(out / "calavera.xml", w, h, paths, SKULL_NOTE)
    svg2vd.DIGITS = 3


def papel_flag(out):
    """A paper sheet with the cut-outs of the source drawing as real holes (even-odd fill)."""
    w, h, paths = load_svg(OPENCLIPART / "27950_papel-pikado-byoleta.svg")
    svg2vd.DIGITS = 0  # the view box is 540 x 385
    holes = []
    for p in place(paths, (1, 0, 0, 1, 0, 0)):
        if p["fill"] != CUTOUT_FILL:
            continue
        x0, y0, x1, y1 = bounds(p["d"])
        if max(x1 - x0, y1 - y0) >= MIN_CUTOUT:
            holes.append(p["d"] if p["d"].endswith("Z") else p["d"] + "Z")
    svg2vd.DIGITS = 3
    sheet = f"M0,0L{w:.0f},0L{w:.0f},{h:.0f}L0,{h:.0f}Z"
    flag = {"d": sheet + "".join(holes), "fill": "#FFFFFF", "stroke": None, "width": 0,
            "evenodd": True, "cap": None, "join": None}
    write_vector(out / "papel_flag.xml", w, h, [flag], FLAG_NOTE)
    print(f"  {len(holes)} cut-outs, {len(flag['d'])} characters")


def flowers_corner(out):
    """Marigolds and blossoms for a bottom corner of the widget (drawn for the start corner)."""
    paths = []
    paths += emoji("herb", 33, 20, 22, rotate=35)
    paths += emoji("herb", 12, 12, 18, rotate=-30)
    paths += emoji("cherry_blossom", 36, 36, 19)
    paths += emoji("rosette", 30, 17, 15)
    paths += emoji("rosette", 15, 31, 29)
    write_vector(out / "flowers_corner.xml", 48, 48, paths,
                 "Marigolds and blossoms for a bottom corner: a collage of rosette, cherry "
                 "blossom and herb.\n" + FLUENT_NOTE)


def ofrenda_corner(out):
    """The same with a candle; tall at the outer edge, low towards the middle of the widget."""
    paths = []
    paths += emoji("herb", 25, 27, 18, rotate=50)
    paths += emoji("candle", 9, 18, 25)
    paths += emoji("cherry_blossom", 35, 39, 16)
    paths += emoji("rosette", 30, 29, 12)
    paths += emoji("rosette", 15, 34, 26)
    write_vector(out / "ofrenda_corner.xml", 48, 48, paths,
                 "Candle among marigolds for a bottom corner: a collage of candle, rosette, "
                 "cherry blossom and herb.\n" + FLUENT_NOTE)


def main():
    out = Path(sys.argv[1])
    calavera(out)
    papel_flag(out)
    flowers_corner(out)
    ofrenda_corner(out)
    single(out, "marigold", "rosette", "Marigold (cempasuchil)")
    single(out, "candle", "candle", "Candle")
    single(out, "butterfly", "butterfly", "Monarch butterfly")
    single(out, "sparkles", "sparkles", "Sparkles")


if __name__ == "__main__":
    main()
