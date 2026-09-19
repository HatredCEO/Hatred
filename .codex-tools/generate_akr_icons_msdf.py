import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

sys.path.insert(0, os.path.join(os.getcwd(), ".codex-tools", "pydeps"))

from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from svgpathtools import Line, parse_path


EM_SIZE = 1000
OUT_NAME = "akr_icons"
OUT_DIR = os.path.join("src", "main", "resources", "assets", "mre", "fonts")
BUILD_DIR = os.path.join(".codex-tools", "generated")
MSDF_ATLAS_GEN = os.path.join(
    ".codex-tools", "msdf-atlas-gen", "msdf-atlas-gen", "msdf-atlas-gen.exe"
)
ICONS = [
    (0xE100, "heart", os.path.join("C:\\", "Users", "marde", "Downloads", "heart.svg")),
    (0xE101, "shield", os.path.join("C:\\", "Users", "marde", "Downloads", "shield-filled.svg")),
]


def empty_glyph():
    return TTGlyphPen(None).glyph()


def view_box(root):
    value = root.get("viewBox")
    if value:
        numbers = [float(part) for part in re.split(r"[\s,]+", value.strip()) if part]
        if len(numbers) == 4:
            return numbers
    return [0.0, 0.0, 24.0, 24.0]


def segment_points(segment):
    if isinstance(segment, Line):
        return [segment.end]
    steps = max(16, min(96, int(segment.length(error=1e-4) / 1.5) + 1))
    return [segment.point(index / steps) for index in range(1, steps + 1)]


def svg_glyph(filename):
    root = ET.parse(filename).getroot()
    min_x, min_y, width, height = view_box(root)
    scale = EM_SIZE * 0.88 / max(width, height)
    offset_x = (EM_SIZE - width * scale) / 2.0
    offset_y = (EM_SIZE - height * scale) / 2.0
    pen = TTGlyphPen(None)

    namespace = "{http://www.w3.org/2000/svg}"
    paths = root.findall(f".//{namespace}path") + root.findall(".//path")
    for node in paths:
        data = node.get("d")
        if not data:
            continue
        for subpath in parse_path(data).continuous_subpaths():
            if not subpath:
                continue
            start = subpath[0].start
            pen.moveTo((
                round(offset_x + (start.real - min_x) * scale),
                round(offset_y + (height - (start.imag - min_y)) * scale),
            ))
            previous = start
            for segment in subpath:
                for point in segment_points(segment):
                    if abs(point - previous) < 1e-7:
                        continue
                    pen.lineTo((
                        round(offset_x + (point.real - min_x) * scale),
                        round(offset_y + (height - (point.imag - min_y)) * scale),
                    ))
                    previous = point
            pen.closePath()
    return pen.glyph()


def build_font(filename):
    glyph_order = [".notdef"] + [name for _, name, _ in ICONS]
    glyphs = {".notdef": empty_glyph()}
    metrics = {".notdef": (EM_SIZE, 0)}
    cmap = {}

    for codepoint, name, source in ICONS:
        glyphs[name] = svg_glyph(source)
        metrics[name] = (EM_SIZE, 0)
        cmap[codepoint] = name

    builder = FontBuilder(EM_SIZE, isTTF=True)
    builder.setupGlyphOrder(glyph_order)
    builder.setupCharacterMap(cmap)
    builder.setupGlyf(glyphs)
    builder.setupHorizontalMetrics(metrics)
    builder.setupHorizontalHeader(ascent=EM_SIZE, descent=0)
    builder.setupOS2(
        sTypoAscender=EM_SIZE,
        sTypoDescender=0,
        usWinAscent=EM_SIZE,
        usWinDescent=0,
    )
    builder.setupNameTable({
        "familyName": "Hatred Akr Icons",
        "styleName": "Regular",
        "uniqueFontIdentifier": "HatredAkrIconsRegular",
        "fullName": "Hatred Akr Icons Regular",
        "psName": "HatredAkrIcons-Regular",
    })
    builder.setupPost()
    builder.setupMaxp()
    builder.save(filename)


def normalize_json(filename):
    with open(filename, "r", encoding="utf-8") as source:
        data = json.load(source)
    data["metrics"] = {
        "emSize": 1,
        "lineHeight": 1,
        "ascender": 1,
        "descender": 0,
        "underlineY": 0,
        "underlineThickness": 0,
    }
    with open(filename, "w", encoding="utf-8") as target:
        json.dump(data, target, separators=(",", ":"))


def main():
    os.makedirs(BUILD_DIR, exist_ok=True)
    os.makedirs(OUT_DIR, exist_ok=True)
    ttf = os.path.join(BUILD_DIR, f"{OUT_NAME}.ttf")
    charset = os.path.join(BUILD_DIR, f"{OUT_NAME}_charset.txt")
    atlas = os.path.join(OUT_DIR, f"{OUT_NAME}.png")
    metadata = os.path.join(OUT_DIR, f"{OUT_NAME}.json")

    build_font(ttf)
    with open(charset, "w", encoding="utf-8") as output:
        output.write("0xE100, 0xE101\n")

    subprocess.run([
        MSDF_ATLAS_GEN,
        "-font", ttf,
        "-charset", charset,
        "-type", "msdf",
        "-format", "png",
        "-size", "72",
        "-pxrange", "6",
        "-dimensions", "128", "64",
        "-yorigin", "bottom",
        "-imageout", atlas,
        "-json", metadata,
    ], check=True)
    normalize_json(metadata)
    print(atlas)
    print(metadata)


if __name__ == "__main__":
    main()
