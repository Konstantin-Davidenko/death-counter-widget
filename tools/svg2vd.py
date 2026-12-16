"""Converts a simple flat SVG into an Android vector drawable.

Usage: python svg2vd.py input.svg output.xml [--header "comment text"]

Supported: <path>, <circle>, <ellipse>, <rect>, <polygon> with solid fills and strokes, nested <g>
with fill/stroke/opacity inheritance and translate()/scale()/rotate()/matrix() transforms (applied
to the path data, so the output needs no <group>). Not supported: gradients, masks, clip paths,
filters, text, <use>; the script stops with an error when it meets one of them.
"""

import math
import re
import sys
import xml.etree.ElementTree as ET

SVG = "{http://www.w3.org/2000/svg}"
UNSUPPORTED = {"linearGradient", "radialGradient", "mask", "clipPath", "filter", "text", "use",
               "image", "pattern"}
NAMED = {"black": "#000000", "white": "#FFFFFF", "red": "#FF0000", "none": None}

# aapt2 stores path data as UTF-8 strings, which are limited to 32767 characters.
MAX_PATH_CHARS = 32000

# Decimal places kept in the path data. Traced art with a large view box needs none.
DIGITS = 3


def num(v, default=0.0):
    if v is None:
        return default
    return float(re.sub(r"[a-z%]+$", "", v.strip()))


def identity():
    return (1.0, 0.0, 0.0, 1.0, 0.0, 0.0)


def mul(m, n):
    a, b, c, d, e, f = m
    a2, b2, c2, d2, e2, f2 = n
    return (a * a2 + c * b2, b * a2 + d * b2, a * c2 + c * d2, b * c2 + d * d2,
            a * e2 + c * f2 + e, b * e2 + d * f2 + f)


def parse_transform(text):
    m = identity()
    for name, args in re.findall(r"(\w+)\s*\(([^)]*)\)", text or ""):
        v = [float(x) for x in re.split(r"[\s,]+", args.strip()) if x]
        if name == "matrix":
            t = tuple(v)
        elif name == "translate":
            t = (1, 0, 0, 1, v[0], v[1] if len(v) > 1 else 0)
        elif name == "scale":
            t = (v[0], 0, 0, v[1] if len(v) > 1 else v[0], 0, 0)
        elif name == "rotate":
            r = math.radians(v[0])
            t = (math.cos(r), math.sin(r), -math.sin(r), math.cos(r), 0, 0)
            if len(v) == 3:
                t = mul(mul((1, 0, 0, 1, v[1], v[2]), t), (1, 0, 0, 1, -v[1], -v[2]))
        else:
            raise SystemExit(f"unsupported transform: {name}")
        m = mul(m, t)
    return m


def apply(m, x, y):
    a, b, c, d, e, f = m
    return a * x + c * y + e, b * x + d * y + f


def number(v):
    text = f"{v:.{DIGITS}f}"
    if "." in text:
        text = text.rstrip("0").rstrip(".")
    return "0" if text == "-0" else text


def tokenize(d):
    return re.findall(r"[MmLlHhVvCcSsQqTtAaZz]|[-+]?(?:\d*\.\d+|\d+\.?)(?:[eE][-+]?\d+)?", d)


ARGS = {"M": 2, "L": 2, "H": 1, "V": 1, "C": 6, "S": 4, "Q": 4, "T": 2, "A": 7, "Z": 0}


def arc_to_cubics(x1, y1, rx, ry, phi, large, sweep, x2, y2):
    """Endpoint arc -> list of cubic segments (W3C implementation notes)."""
    if rx == 0 or ry == 0:
        return [(x1, y1, x2, y2, x2, y2)]
    rx, ry = abs(rx), abs(ry)
    p = math.radians(phi)
    cp, sp = math.cos(p), math.sin(p)
    dx, dy = (x1 - x2) / 2, (y1 - y2) / 2
    x1p, y1p = cp * dx + sp * dy, -sp * dx + cp * dy
    lam = x1p ** 2 / rx ** 2 + y1p ** 2 / ry ** 2
    if lam > 1:
        rx, ry = rx * math.sqrt(lam), ry * math.sqrt(lam)
    sq = max(0.0, (rx ** 2 * ry ** 2 - rx ** 2 * y1p ** 2 - ry ** 2 * x1p ** 2)
             / (rx ** 2 * y1p ** 2 + ry ** 2 * x1p ** 2))
    co = math.sqrt(sq) * (-1 if large == sweep else 1)
    cxp, cyp = co * rx * y1p / ry, -co * ry * x1p / rx
    cx, cy = cp * cxp - sp * cyp + (x1 + x2) / 2, sp * cxp + cp * cyp + (y1 + y2) / 2

    def angle(ux, uy, vx, vy):
        a = math.atan2(ux * vy - uy * vx, ux * vx + uy * vy)
        return a

    t1 = angle(1, 0, (x1p - cxp) / rx, (y1p - cyp) / ry)
    dt = angle((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry)
    if not sweep and dt > 0:
        dt -= 2 * math.pi
    elif sweep and dt < 0:
        dt += 2 * math.pi
    n = max(1, int(math.ceil(abs(dt) / (math.pi / 2) - 1e-9)))
    step = dt / n
    k = 4 / 3 * math.tan(step / 4)
    out = []
    for i in range(n):
        a1, a2 = t1 + i * step, t1 + (i + 1) * step

        def pt(a):
            return (cx + rx * math.cos(a) * cp - ry * math.sin(a) * sp,
                    cy + rx * math.cos(a) * sp + ry * math.sin(a) * cp)

        def der(a):
            return (-rx * math.sin(a) * cp - ry * math.cos(a) * sp,
                    -rx * math.sin(a) * sp + ry * math.cos(a) * cp)

        p1, p2 = pt(a1), pt(a2)
        d1, d2 = der(a1), der(a2)
        out.append((p1[0] + k * d1[0], p1[1] + k * d1[1], p2[0] - k * d2[0], p2[1] - k * d2[1],
                    p2[0], p2[1]))
    return out


def transform_path(d, m):
    """Rewrites path data as absolute M/L/C/Q/Z commands with the matrix applied."""
    tok = tokenize(d)
    i, out = 0, []
    x = y = sx = sy = 0.0
    px = py = None  # previous control point for S/T
    cmd = None
    last = ""       # previous command, upper case

    def fmt(*pts):
        return ",".join(number(v) for v in pts)

    while i < len(tok):
        if re.match(r"[A-Za-z]", tok[i]):
            cmd = tok[i]
            i += 1
        elif cmd in ("M", "m"):
            cmd = "L" if cmd == "M" else "l"
        up = cmd.upper()
        rel = cmd != up
        n = ARGS[up]
        a = [float(t) for t in tok[i:i + n]]
        i += n
        if up == "Z":
            out.append("Z")
            x, y = sx, sy
            px = py = None
            continue
        if up == "H":
            nx, ny = (x + a[0] if rel else a[0]), y
            out.append("L" + fmt(*apply(m, nx, ny)))
            x, y, px, py = nx, ny, None, None
            continue
        if up == "V":
            nx, ny = x, (y + a[0] if rel else a[0])
            out.append("L" + fmt(*apply(m, nx, ny)))
            x, y, px, py = nx, ny, None, None
            continue
        if up == "A":
            nx, ny = (x + a[5], y + a[6]) if rel else (a[5], a[6])
            for c in arc_to_cubics(x, y, a[0], a[1], a[2], bool(a[3]), bool(a[4]), nx, ny):
                out.append("C" + fmt(*apply(m, c[0], c[1]), *apply(m, c[2], c[3]),
                                     *apply(m, c[4], c[5])))
            x, y, px, py = nx, ny, None, None
            continue
        if rel:
            a = [v + (x if k % 2 == 0 else y) for k, v in enumerate(a)]
        if up == "M":
            x, y = a
            sx, sy = x, y
            out.append("M" + fmt(*apply(m, x, y)))
            px = py = None
        elif up == "L":
            x, y = a
            out.append("L" + fmt(*apply(m, x, y)))
            px = py = None
        elif up in ("C", "S"):
            if up == "S":
                c1 = (2 * x - px, 2 * y - py) if px is not None and last in "CS" else (x, y)
                a = [c1[0], c1[1]] + a
            out.append("C" + fmt(*apply(m, a[0], a[1]), *apply(m, a[2], a[3]),
                                 *apply(m, a[4], a[5])))
            px, py, x, y = a[2], a[3], a[4], a[5]
        elif up in ("Q", "T"):
            if up == "T":
                c1 = (2 * x - px, 2 * y - py) if px is not None and last in "QT" else (x, y)
                a = [c1[0], c1[1]] + a
            out.append("Q" + fmt(*apply(m, a[0], a[1]), *apply(m, a[2], a[3])))
            px, py, x, y = a[0], a[1], a[2], a[3]
        last = up
    return "".join(out)


def shape_to_path(el):
    tag = el.tag.replace(SVG, "")
    g = el.get
    if tag == "path":
        return g("d")
    if tag == "circle":
        cx, cy, r = num(g("cx")), num(g("cy")), num(g("r"))
        return f"M{cx - r},{cy}A{r},{r} 0 1 0 {cx + r},{cy}A{r},{r} 0 1 0 {cx - r},{cy}Z"
    if tag == "ellipse":
        cx, cy, rx, ry = num(g("cx")), num(g("cy")), num(g("rx")), num(g("ry"))
        return f"M{cx - rx},{cy}A{rx},{ry} 0 1 0 {cx + rx},{cy}A{rx},{ry} 0 1 0 {cx - rx},{cy}Z"
    if tag == "rect":
        x, y, w, h = num(g("x")), num(g("y")), num(g("width")), num(g("height"))
        rx = num(g("rx"), num(g("ry")))
        ry = num(g("ry"), rx)
        if rx == 0 and ry == 0:
            return f"M{x},{y}H{x + w}V{y + h}H{x}Z"
        rx, ry = min(rx, w / 2), min(ry, h / 2)
        return (f"M{x + rx},{y}H{x + w - rx}A{rx},{ry} 0 0 1 {x + w},{y + ry}V{y + h - ry}"
                f"A{rx},{ry} 0 0 1 {x + w - rx},{y + h}H{x + rx}A{rx},{ry} 0 0 1 {x},{y + h - ry}"
                f"V{y + ry}A{rx},{ry} 0 0 1 {x + rx},{y}Z")
    if tag in ("polygon", "polyline"):
        pts = re.split(r"[\s,]+", g("points").strip())
        pairs = [f"{pts[k]},{pts[k + 1]}" for k in range(0, len(pts) - 1, 2)]
        return "M" + "L".join(pairs) + ("Z" if tag == "polygon" else "")
    return None


def style_of(el, inherited):
    st = dict(inherited)
    props = {}
    for key in ("fill", "stroke", "stroke-width", "opacity", "fill-opacity", "stroke-opacity",
                "fill-rule", "stroke-linecap", "stroke-linejoin", "display"):
        if el.get(key) is not None:
            props[key] = el.get(key)
    for part in (el.get("style") or "").split(";"):
        if ":" in part:
            k, v = part.split(":", 1)
            props[k.strip()] = v.strip()
    for k, v in props.items():
        if k == "opacity":
            st["opacity"] = st.get("opacity", 1.0) * float(v)
        else:
            st[k] = v
    return st


def color(value, alpha):
    if value is None or value == "none":
        return None
    value = NAMED.get(value, value)
    if value is None:
        return None
    if value.startswith("url("):
        raise SystemExit("unsupported paint server (gradient/pattern): " + value)
    m = re.match(r"rgb\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*\)", value)
    if m:
        value = "#%02X%02X%02X" % tuple(int(x) for x in m.groups())
    if not value.startswith("#"):
        raise SystemExit("unsupported colour: " + value)
    h = value[1:]
    if len(h) == 3:
        h = "".join(ch * 2 for ch in h)
    a = max(0, min(255, round(alpha * 255)))
    return f"#{a:02X}{h.upper()}" if a < 255 else f"#{h.upper()}"


def walk(el, matrix, style, out):
    tag = el.tag.replace(SVG, "")
    if tag in UNSUPPORTED:
        raise SystemExit(f"unsupported element <{tag}>")
    if tag in ("defs", "metadata", "title", "desc", "namedview", "style") or ":" in tag or "}" in tag:
        return
    st = style_of(el, style)
    if st.get("display") == "none":
        return
    m = mul(matrix, parse_transform(el.get("transform")))
    d = shape_to_path(el)
    if d:
        op = st.get("opacity", 1.0)
        fill = color(st.get("fill", "#000000"), op * float(st.get("fill-opacity", 1)))
        stroke = color(st.get("stroke"), op * float(st.get("stroke-opacity", 1)))
        if fill or stroke:
            scale = math.sqrt(abs(m[0] * m[3] - m[1] * m[2]))
            out.append({
                "d": transform_path(d, m), "fill": fill, "stroke": stroke,
                "width": num(st.get("stroke-width"), 1.0) * scale,
                "evenodd": st.get("fill-rule") == "evenodd",
                "cap": st.get("stroke-linecap"), "join": st.get("stroke-linejoin"),
            })
    for child in el:
        walk(child, m, st, out)


def load_svg(src):
    """Returns (width, height, paths) of an SVG; path data is absolute M/L/C/Q/Z."""
    root = ET.parse(src).getroot()
    vb = root.get("viewBox")
    if vb:
        minx, miny, w, h = [float(v) for v in re.split(r"[\s,]+", vb.strip())]
    else:
        minx = miny = 0.0
        w, h = num(root.get("width")), num(root.get("height"))
    paths = []
    walk(root, (1, 0, 0, 1, -minx, -miny), {}, paths)
    return w, h, paths


def place(paths, matrix):
    """Copies paths with an extra matrix applied (used to compose several SVGs)."""
    scale = math.sqrt(abs(matrix[0] * matrix[3] - matrix[1] * matrix[2]))
    return [dict(p, d=transform_path(p["d"], matrix), width=p["width"] * scale) for p in paths]


def write_vector(dst, w, h, paths, header=None):
    def n(v):
        return f"{v:.3f}".rstrip("0").rstrip(".")

    lines = ['<?xml version="1.0" encoding="utf-8"?>']
    if header:
        lines.append(f"<!--\n{header}\n-->" if "\n" in header else f"<!-- {header} -->")
    # The size in dp only sets the default size; the drawable scales to any view size.
    lines += ['<vector xmlns:android="http://schemas.android.com/apk/res/android"',
              f'    android:width="{n(48 * w / max(w, h))}dp"',
              f'    android:height="{n(48 * h / max(w, h))}dp"',
              f'    android:viewportWidth="{n(w)}"',
              f'    android:viewportHeight="{n(h)}">']
    for p in paths:
        if len(p["d"]) > MAX_PATH_CHARS:
            raise SystemExit(f"{dst}: a path of {len(p['d'])} characters is too long for aapt2")
        lines.append("    <path")
        if p["fill"]:
            lines.append(f'        android:fillColor="{p["fill"]}"')
            if p["evenodd"]:
                lines.append('        android:fillType="evenOdd"')
        if p["stroke"]:
            lines.append(f'        android:strokeColor="{p["stroke"]}"')
            lines.append(f'        android:strokeWidth="{n(p["width"])}"')
            if p["cap"] in ("round", "square"):
                lines.append(f'        android:strokeLineCap="{p["cap"]}"')
            if p["join"] in ("round", "bevel"):
                lines.append(f'        android:strokeLineJoin="{p["join"]}"')
        lines.append(f'        android:pathData="{p["d"]}" />')
    lines.append("</vector>")
    with open(dst, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")
    print(f"{dst}: {len(paths)} paths, viewport {n(w)}x{n(h)}")


def main():
    src, dst = sys.argv[1], sys.argv[2]
    header = sys.argv[4] if len(sys.argv) > 4 and sys.argv[3] == "--header" else None
    w, h, paths = load_svg(src)
    write_vector(dst, w, h, paths, header)


if __name__ == "__main__":
    main()
