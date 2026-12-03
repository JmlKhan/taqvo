#!/usr/bin/env python3
"""Every app and site icon from the Tazkir mark, in one place.

The mark is a calendar with a domed mosque and crescent inside and a bell over its corner: a daily
reminder of the Quran. It is built from filled shapes only (no strokes), and the bell sits in a real gap
cut out of the frame, so the one-colour versions (notification, themed icon) keep it apart. Run:

    python tools/app-icons.py

It writes the Android adaptive layers and notification icon as vector drawables, the path data the app
draws in-app (LogoPaths.kt), the brand masters, and every raster icon (rendered from SVG by headless
Chrome through the logo-design skill's render_png.py, or any renderer you point RENDER at). Needs Pillow.
"""
import math
import os
import subprocess
import sys
import tempfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "androidApp", "src", "main", "res")
RENDER = os.environ.get("RENDER", os.path.expanduser(
    "~/.claude/plugins/cache/logo-design-skill/logo-design/1.4.5/skills/logo-design/scripts/render_png.py"))

INK = "#003A27"    # the mark on light backgrounds
TILE = "#005536"   # the app icon's tile
GOLD = "#E8A71A"   # the bell
WHITE = "#FFFFFF"


def F(v):
    return f"{v:.2f}".rstrip("0").rstrip(".")


def capsule(p, q, r):
    dx, dy = q[0] - p[0], q[1] - p[1]
    L = math.hypot(dx, dy)
    nx, ny = -dy / L * r, dx / L * r
    return (f"M{F(p[0] + nx)},{F(p[1] + ny)} L{F(q[0] + nx)},{F(q[1] + ny)} "
            f"A{F(r)},{F(r)} 0 0 0 {F(q[0] - nx)},{F(q[1] - ny)} L{F(p[0] - nx)},{F(p[1] - ny)} "
            f"A{F(r)},{F(r)} 0 0 0 {F(p[0] + nx)},{F(p[1] + ny)} Z")


def dot(cx, cy, r):
    return f"M{F(cx - r)},{F(cy)} A{F(r)},{F(r)} 0 1 0 {F(cx + r)},{F(cy)} A{F(r)},{F(r)} 0 1 0 {F(cx - r)},{F(cy)} Z"


def crescent(c1, r1, c2, r2):
    """Disc (c1, r1) with disc (c2, r2) taken out of it."""
    (x1, y1), (x2, y2) = c1, c2
    d = math.hypot(x2 - x1, y2 - y1)
    a = (r1 * r1 - r2 * r2 + d * d) / (2 * d)
    h = math.sqrt(r1 * r1 - a * a)
    mx, my = x1 + a * (x2 - x1) / d, y1 + a * (y2 - y1) / d
    p = (mx + h * (y2 - y1) / d, my - h * (x2 - x1) / d)
    q = (mx - h * (y2 - y1) / d, my + h * (x2 - x1) / d)
    return (f"M{F(p[0])},{F(p[1])} A{F(r1)},{F(r1)} 0 1 0 {F(q[0])},{F(q[1])} "
            f"A{F(r2)},{F(r2)} 0 1 1 {F(p[0])},{F(p[1])} Z")


# ---- the mark, in a 256-unit space --------------------------------------------------------------------
# Calendar: outer 26..214 x 31..215 (corner 34), opening 47..193 x 67..194 (corner 14): a 21-unit frame
# with a 36-unit header. Rings at x 80 and 160, each in a notch with a 6-unit gap. The bell sits over the
# bottom-right corner in a circular gap (BX, BY, BR) cut out of the frame and the dome's shoulder.
BS = 0.9                     # the bell's scale; its own drawing spans about 44 units from its centre
BX, BY = 189, 190
BR = 50 * BS + 7             # the gap: the bell's reach plus 7 units


def cut_x(y):
    """Where the gap's circle crosses the horizontal line y, on its left."""
    return BX - math.sqrt(BR ** 2 - (y - BY) ** 2)


def cut_y(x):
    """Where the gap's circle crosses the vertical line x, at its top."""
    return BY - math.sqrt(BR ** 2 - (x - BX) ** 2)


def frame():
    ya, yi = cut_y(214), cut_y(193)        # outer and inner right edges meet the cut
    xb, xi = cut_x(215), cut_x(194)        # outer and inner bottom edges
    notch = lambda tx: (f"L{F(tx + 13.5)},31 L{F(tx + 13.5)},38.5 A13.5,13.5 0 0 1 {F(tx - 13.5)},38.5 "
                        f"L{F(tx - 13.5)},31 ")
    return (f"M214,{F(ya)} L214,65 A34,34 0 0 0 180,31 " + notch(160) + notch(80) +
            f"L60,31 A34,34 0 0 0 26,65 L26,181 A34,34 0 0 0 60,215 L{F(xb)},215 "
            f"A{F(BR)},{F(BR)} 0 0 1 {F(xi)},194 L61,194 A14,14 0 0 1 47,180 L47,81 A14,14 0 0 1 61,67 "
            f"L179,67 A14,14 0 0 1 193,81 L193,{F(yi)} A{F(BR)},{F(BR)} 0 0 1 214,{F(ya)} Z")


def bezier(p0, p1, p2, p3, t):
    u = 1 - t
    return tuple(u ** 3 * a + 3 * u * u * t * b + 3 * u * t * t * c + t ** 3 * d for a, b, c, d in zip(p0, p1, p2, p3))


def split(p0, p1, p2, p3, t):
    """The first part (0..t) of a cubic, as its control points."""
    lerp = lambda a, b: (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)
    a, b, c = lerp(p0, p1), lerp(p1, p2), lerp(p2, p3)
    d, e = lerp(a, b), lerp(b, c)
    return p0, a, d, lerp(d, e)


# The dome: a broad onion on the frame's bottom edge, its right shoulder taken by the bell's gap.
DX = 107


def dome():
    top, right = (DX, 121), [(DX, 121), (DX + 26, 128), (DX + 50, 148), (DX + 50, 184)]
    inside = lambda pt: math.hypot(pt[0] - BX, pt[1] - BY) < BR
    t = next(i / 2000 for i in range(2001) if inside(bezier(*right, i / 2000)))
    _, c1, c2, end = split(*right, t)
    return (f"M{DX - 50},196 L{DX - 50},184 C{DX - 50},148 {DX - 26},128 {DX},121 "
            f"C{F(c1[0])},{F(c1[1])} {F(c2[0])},{F(c2[1])} {F(end[0])},{F(end[1])} "
            f"A{F(BR)},{F(BR)} 0 0 0 {F(cut_x(196))},196 Z")


def bell():
    """The bell in its own units around (0, 0), scaled by BS and set at (BX, BY)."""
    X = lambda x: BX + x * BS
    Y = lambda y: BY + y * BS
    P = lambda x, y: f"{F(X(x))},{F(Y(y))}"
    r = lambda v: F(v * BS)
    body = (f"M{P(0, -36)} C{P(-17, -36)} {P(-26, -23)} {P(-26, -6)} L{P(-26, 6)} C{P(-26, 13)} {P(-30, 17)} "
            f"{P(-36, 19)} L{P(36, 19)} C{P(30, 17)} {P(26, 13)} {P(26, 6)} L{P(26, -6)} C{P(26, -23)} {P(17, -36)} "
            f"{P(0, -36)} Z")
    return " ".join([body, capsule((X(-38), Y(23)), (X(38), Y(23)), 5.5 * BS), dot(X(0), Y(-40), 6 * BS),
                     dot(X(0), Y(33), 7 * BS)])


RINGS = capsule((80, 19.5), (80, 38.5), 7.5) + " " + capsule((160, 19.5), (160, 38.5), 7.5)
DOME = dome()
FINIAL = capsule((DX, 125), (DX, 108), 2.5) + " " + dot(DX, 117, 4.5)
MOON = crescent((DX, 91), 14, (DX + 6, 85), 12)
BELL = bell()

BOX = (26, 12, round(BX + 43.5 * BS - 26), round(BY + 40 * BS - 12))  # x, y, w, h of the whole mark


def ink_paths(small=False):
    """The frame, rings and mosque (one colour). The small version, for 24 dp and less, drops the
    crescent and finial, which would be under a pixel wide."""
    return [frame(), RINGS, DOME] + ([] if small else [FINIAL, MOON])


def placement(canvas, glyph, box=BOX):
    """Scale and offset that centre the mark, its longer side [glyph] units, in a [canvas] square."""
    x, y, w, h = box
    k = glyph / max(w, h)
    return k, canvas / 2 - (x + w / 2) * k, canvas / 2 - (y + h / 2) * k


# How big the mark sits on the app icon's tile, as a share of the tile (its longer side).
ICON_RATIO = 0.64


# ---- SVG ----------------------------------------------------------------------------------------------
def mark_g(ink, accent, k=1.0, tx=0.0, ty=0.0, small=False):
    body = "".join(f'<path fill="{ink}" d="{d}"/>' for d in ink_paths(small)) + f'<path fill="{accent}" d="{BELL}"/>'
    return f'<g transform="translate({tx:.3f} {ty:.3f}) scale({k:.5f})">{body}</g>'


def svg_mark(ink, accent, small=False, pad=0.0):
    x, y, w, h = BOX
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{F(x - pad)} {F(y - pad)} {F(w + 2 * pad)} '
            f'{F(h + 2 * pad)}"><title>Tazkir</title>{mark_g(ink, accent, small=small)}</svg>\n')


def svg_icon(size, shape="square", radius=0.0, inset=0.0):
    """The app icon as SVG: white mark and gold bell on the green tile."""
    m = inset * size
    tile = size - 2 * m
    bg = (f'<circle cx="{size / 2}" cy="{size / 2}" r="{tile / 2}" fill="{TILE}"/>' if shape == "circle" else
          f'<rect x="{F(m)}" y="{F(m)}" width="{F(tile)}" height="{F(tile)}" rx="{F(radius * tile)}" fill="{TILE}"/>')
    k, tx, ty = placement(size, ICON_RATIO * tile)
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {size} {size}" width="{size}" height="{size}">'
            f'<title>Tazkir</title>{bg}{mark_g(WHITE, GOLD, k, tx, ty, small=size < 64)}</svg>\n')


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


# ---- Android vector drawables ----------------------------------------------------------------------
def vector(name, size_dp, glyph, ink, accent, comment, small=False):
    k, tx, ty = placement(size_dp, glyph)
    paths = "".join(f"""
        <path
            android:fillColor="{ink}"
            android:pathData="{d}" />""" for d in ink_paths(small))
    paths += f"""
        <path
            android:fillColor="{accent}"
            android:pathData="{BELL}" />"""
    write(os.path.join(RES, "drawable", name), f"""<?xml version="1.0" encoding="utf-8"?>
<!-- {comment} Generated by tools/app-icons.py. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="{size_dp}dp"
    android:height="{size_dp}dp"
    android:viewportWidth="{size_dp}"
    android:viewportHeight="{size_dp}">
    <group
        android:scaleX="{k:.5f}"
        android:scaleY="{k:.5f}"
        android:translateX="{tx:.4f}"
        android:translateY="{ty:.4f}">{paths}
    </group>
</vector>
""")


# ---- rasters ---------------------------------------------------------------------------------------
def render(svg_text, size, out, opaque=False):
    with tempfile.TemporaryDirectory() as tmp:
        src = os.path.join(tmp, "icon.svg")
        png = os.path.join(tmp, "icon.png")
        write(src, svg_text)
        subprocess.run([sys.executable, RENDER, src, "-o", png, "--size", str(size)], check=True,
                       stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL)
        img = Image.open(png).convert("RGBA")
        if img.size != (size, size):
            img = img.resize((size, size), Image.LANCZOS)
        if opaque:
            flat = Image.new("RGB", img.size, tuple(int(TILE[i:i + 2], 16) for i in (1, 3, 5)))
            flat.paste(img, mask=img.split()[3])
            img = flat
        os.makedirs(os.path.dirname(out), exist_ok=True)
        img.save(out, optimize=True)


def kotlin_paths():
    body = "\n".join(f'internal const val {n} =\n    "{d}"\n' for n, d in (
        ("LOGO_FRAME", frame()), ("LOGO_RINGS", RINGS), ("LOGO_DOME", DOME), ("LOGO_FINIAL", FINIAL),
        ("LOGO_MOON", MOON), ("LOGO_BELL", BELL)))
    x, y, w, h = BOX
    return f"""// Generated by tools/app-icons.py: the Tazkir mark's path data, in its 256-unit space. Don't edit.
package com.taqvo.app.design.components

internal const val LOGO_BOX_X = {x}f
internal const val LOGO_BOX_Y = {y}f
internal const val LOGO_BOX_W = {w}f
internal const val LOGO_BOX_H = {h}f

{body}"""


def main():
    # Adaptive icon: 108 dp canvas, a mask shows the middle 72 dp; the mark stays inside the 66 dp safe circle.
    glyph = ICON_RATIO * 72
    vector("ic_launcher_foreground.xml", 108, glyph, WHITE, GOLD, "The launcher icon's mark, on the green background layer.")
    vector("ic_launcher_monochrome.xml", 108, glyph, WHITE, WHITE, "The themed-icon layer: the mark in one colour, tinted by the system.")
    # Status-bar icons are white silhouettes in 24 dp with 2 dp of padding.
    vector("ic_stat_taqvo.xml", 24, 20, WHITE, WHITE, "The notification small icon: a white silhouette the system tints.", small=True)
    write(os.path.join(RES, "values", "ic_launcher_background.xml"),
          f'<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <color name="ic_launcher_background">{TILE}</color>\n</resources>\n')

    write(os.path.join(ROOT, "shared", "src", "commonMain", "kotlin", "com", "taqvo", "app", "design", "components",
                       "LogoPaths.kt"), kotlin_paths())

    mipmap = lambda d, n: os.path.join(RES, f"mipmap-{d}", n)
    for density, px in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        render(svg_icon(px, "square", radius=0.2, inset=2 / 48), px, mipmap(density, "ic_launcher.png"))
        render(svg_icon(px, "circle", inset=2 / 48), px, mipmap(density, "ic_launcher_round.png"))
    render(svg_icon(512), 512, os.path.join(ROOT, "androidApp", "src", "main", "ic_launcher-playstore.png"), opaque=True)
    render(svg_icon(1024), 1024, os.path.join(ROOT, "iosApp", "iosApp", "Assets.xcassets", "AppIcon.appiconset",
                                              "app-icon-1024.png"), opaque=True)
    # iOS lock screen and Now Playing artwork during recitation (Android draws its own from the launcher icon).
    render(svg_icon(512), 512, os.path.join(ROOT, "iosApp", "iosApp", "Resources", "recitation-artwork.png"), opaque=True)
    site = lambda n: os.path.join(ROOT, "site", "assets", n)
    render(svg_icon(192, radius=0.225), 192, site("favicon-192.png"))
    render(svg_icon(512, radius=0.225), 512, site("icon-512.png"))
    render(svg_icon(180), 180, site("apple-touch-icon.png"), opaque=True)
    write(site("favicon.svg"), svg_icon(64, radius=0.225))

    # Brand masters.
    brand = lambda n: os.path.join(ROOT, "docs", "brand", "logo", n)
    write(brand("tazkir-symbol.svg"), svg_mark(INK, GOLD))
    write(brand("tazkir-symbol-black.svg"), svg_mark("#000000", "#000000"))
    write(brand("tazkir-symbol-white.svg"), svg_mark(WHITE, WHITE))
    write(brand("tazkir-symbol-reversed.svg"), svg_mark(WHITE, GOLD))
    write(brand("tazkir-symbol-small.svg"), svg_mark(INK, GOLD, small=True))
    write(brand("tazkir-app-icon.svg"), svg_icon(1024, radius=0.225))
    render(svg_icon(1024, radius=0.225), 1024, brand("tazkir-app-icon-1024.png"))
    render(svg_mark(INK, GOLD, pad=12), 1024, brand("tazkir-symbol-1024.png"))


if __name__ == "__main__":
    main()
