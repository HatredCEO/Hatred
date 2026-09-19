import os
import re
import sys
import xml.etree.ElementTree as ET

sys.path.insert(0, os.path.join(os.getcwd(), ".codex-tools", "pydeps"))

from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from svgpathtools import Line, parse_path


EM_SIZE = 1000
OUT_DIR = os.path.join(".codex-tools", "generated")
OUT_FONT = os.path.join(OUT_DIR, "category_icons.ttf")

ICONS = [
    ("a", "combat", os.path.join("C:\\", "Users", "marde", "Downloads", "Combat.svg")),
    ("b", "movement", os.path.join("C:\\", "Users", "marde", "Downloads", "Movement.svg")),
    ("c", "render", os.path.join("C:\\", "Users", "marde", "Downloads", "Render.svg")),
    ("d", "player", os.path.join("C:\\", "Users", "marde", "Downloads", "Player.svg")),
]


def empty_glyph():
    return TTGlyphPen(None).glyph()


def parse_view_box(root):
    view_box = root.get("viewBox")
    if view_box:
        values = [float(value) for value in re.split(r"[\s,]+", view_box.strip()) if value]
        if len(values) == 4:
            return values

    width = float(re.sub(r"[^0-9.]", "", root.get("width", "24")) or 24)
    height = float(re.sub(r"[^0-9.]", "", root.get("height", "24")) or 24)
    return [0.0, 0.0, width, height]


def segment_points(segment):
    if isinstance(segment, Line):
        return [segment.end]

    steps = max(8, min(48, int(segment.length(error=1e-3) / 3) + 1))
    return [segment.point(i / steps) for i in range(1, steps + 1)]


def svg_to_glyph(filename):
    root = ET.parse(filename).getroot()
    min_x, min_y, width, height = parse_view_box(root)
    scale = EM_SIZE * 0.82 / max(width, height)
    x_offset = (EM_SIZE - width * scale) / 2.0
    y_offset = (EM_SIZE - height * scale) / 2.0

    pen = TTGlyphPen(None)
    namespace = "{http://www.w3.org/2000/svg}"
    paths = root.findall(f".//{namespace}path") + root.findall(".//path")

    for path_node in paths:
        d = path_node.get("d")
        if not d:
            continue

        path = parse_path(d)
        for subpath in path.continuous_subpaths():
            if not subpath:
                continue

            start = subpath[0].start
            start_x = x_offset + (start.real - min_x) * scale
            start_y = y_offset + (height - (start.imag - min_y)) * scale
            pen.moveTo((round(start_x), round(start_y)))

            previous = start
            for segment in subpath:
                for point in segment_points(segment):
                    if abs(point - previous) < 1e-6:
                        continue
                    x = x_offset + (point.real - min_x) * scale
                    y = y_offset + (height - (point.imag - min_y)) * scale
                    pen.lineTo((round(x), round(y)))
                    previous = point
            pen.closePath()

    return pen.glyph()


def main():
    os.makedirs(OUT_DIR, exist_ok=True)

    glyph_order = [".notdef"] + [glyph_name for _, glyph_name, _ in ICONS]
    glyphs = {".notdef": empty_glyph()}
    cmap = {}
    metrics = {".notdef": (EM_SIZE, 0)}

    for char, glyph_name, filename in ICONS:
        glyphs[glyph_name] = svg_to_glyph(filename)
        cmap[ord(char)] = glyph_name
        metrics[glyph_name] = (EM_SIZE, 0)

    fb = FontBuilder(EM_SIZE, isTTF=True)
    fb.setupGlyphOrder(glyph_order)
    fb.setupCharacterMap(cmap)
    fb.setupGlyf(glyphs)
    fb.setupHorizontalMetrics(metrics)
    fb.setupHorizontalHeader(ascent=EM_SIZE, descent=0)
    fb.setupOS2(sTypoAscender=EM_SIZE, sTypoDescender=0, usWinAscent=EM_SIZE, usWinDescent=0)
    fb.setupNameTable(
        {
            "familyName": "Hatred Category Icons",
            "styleName": "Regular",
            "uniqueFontIdentifier": "HatredCategoryIconsRegular",
            "fullName": "Hatred Category Icons Regular",
            "psName": "HatredCategoryIcons-Regular",
        }
    )
    fb.setupPost()
    fb.setupMaxp()
    fb.save(OUT_FONT)
    print(OUT_FONT)


if __name__ == "__main__":
    main()
