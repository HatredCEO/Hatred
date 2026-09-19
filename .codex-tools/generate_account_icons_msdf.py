import json
import math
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
OUT_NAME = "account_icons"
OUT_DIR = os.path.join("src", "main", "resources", "assets", "mre", "fonts")
BUILD_DIR = os.path.join(".codex-tools", "generated")
MSDF_ATLAS_GEN = os.path.join(
    ".codex-tools", "msdf-atlas-gen", "msdf-atlas-gen", "msdf-atlas-gen.exe"
)
ICONS = [
    (0xE210, "pin", r"C:\Users\marde\Downloads\pin.svg"),
    (0xE211, "plus", os.path.join(".codex-tools", "svg", "account_plus.svg")),
    (0xE212, "grid", r"C:\Users\marde\Downloads\grid_icon.svg"),
    (0xE213, "trash", r"C:\Users\marde\Downloads\trash.svg"),
    (0xE214, "copy", os.path.join(".codex-tools", "svg", "account_copy.svg")),
    (0xE215, "user", r"C:\Users\marde\Downloads\user.svg"),
    (0xE217, "cross", r"C:\Users\marde\Downloads\cross.svg"),
]


def view_box(root):
    value = root.get("viewBox", "0 0 24 24")
    numbers = [float(part) for part in re.split(r"[\s,]+", value.strip()) if part]
    return numbers if len(numbers) == 4 else [0.0, 0.0, 24.0, 24.0]


def segment_points(segment):
    if isinstance(segment, Line):
        return [segment.end]
    steps = max(20, min(128, int(segment.length(error=1e-4) / 1.2) + 1))
    return [segment.point(index / steps) for index in range(1, steps + 1)]


def svg_glyph(filename):
    root = ET.parse(filename).getroot()
    min_x, min_y, width, height = view_box(root)
    scale = EM_SIZE * 0.82 / max(width, height)
    offset_x = (EM_SIZE - width * scale) / 2.0
    offset_y = (EM_SIZE - height * scale) / 2.0
    pen = TTGlyphPen(None)

    def mapped(x, y):
        return (
            round(offset_x + (x - min_x) * scale),
            round(offset_y + (height - (y - min_y)) * scale),
        )

    def contour(points):
        if len(points) < 3:
            return
        pen.moveTo(mapped(*points[0]))
        for point in points[1:]:
            pen.lineTo(mapped(*point))
        pen.closePath()

    basename = os.path.basename(filename).lower()
    if basename == "trash.svg":
        contour([(5, 5), (19, 5), (19, 7.5), (5, 7.5)])
        contour([(9, 2), (15, 2), (15, 5), (9, 5)])
        contour([(7, 8.5), (9.5, 8.5), (9.5, 18), (7, 18)])
        contour([(14.5, 8.5), (17, 8.5), (17, 18), (14.5, 18)])
        contour([(7, 17.5), (17, 17.5), (17, 20), (7, 20)])
        return pen.glyph()

    for node in root.iter():
        tag = node.tag.rsplit("}", 1)[-1]
        if tag == "path" and node.get("d"):
            for subpath in parse_path(node.get("d")).continuous_subpaths():
                start = subpath[0].start
                pen.moveTo(mapped(start.real, start.imag))
                previous = start
                for segment in subpath:
                    for point in segment_points(segment):
                        if abs(point - previous) < 1e-7:
                            continue
                        pen.lineTo(mapped(point.real, point.imag))
                        previous = point
                pen.closePath()
        elif tag == "rect":
            x = float(node.get("x", 0))
            y = float(node.get("y", 0))
            w = float(node.get("width", 0))
            h = float(node.get("height", 0))
            if basename == "cross.svg" and x == 0 and y == 0 and w == width and h == height:
                continue
            contour([(x, y), (x + w, y), (x + w, y + h), (x, y + h)])
        elif tag == "circle":
            cx = float(node.get("cx", 0))
            cy = float(node.get("cy", 0))
            radius = float(node.get("r", 0))
            contour([
                (
                    cx + math.cos(index * math.tau / 48) * radius,
                    cy + math.sin(index * math.tau / 48) * radius,
                )
                for index in range(48)
            ])
    return pen.glyph()


def build_font(filename):
    order = [".notdef"] + [name for _, name, _ in ICONS]
    glyphs = {".notdef": TTGlyphPen(None).glyph()}
    metrics = {".notdef": (EM_SIZE, 0)}
    cmap = {}
    for codepoint, name, source in ICONS:
        glyphs[name] = svg_glyph(source)
        metrics[name] = (EM_SIZE, 0)
        cmap[codepoint] = name

    builder = FontBuilder(EM_SIZE, isTTF=True)
    builder.setupGlyphOrder(order)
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
        "familyName": "Hatred Account Icons",
        "styleName": "Regular",
        "uniqueFontIdentifier": "HatredAccountIconsRegular",
        "fullName": "Hatred Account Icons Regular",
        "psName": "HatredAccountIcons-Regular",
    })
    builder.setupPost()
    builder.setupMaxp()
    builder.save(filename)


def main():
    os.makedirs(BUILD_DIR, exist_ok=True)
    os.makedirs(OUT_DIR, exist_ok=True)
    ttf = os.path.join(BUILD_DIR, f"{OUT_NAME}.ttf")
    charset = os.path.join(BUILD_DIR, f"{OUT_NAME}_charset.txt")
    atlas = os.path.join(OUT_DIR, f"{OUT_NAME}.png")
    metadata = os.path.join(OUT_DIR, f"{OUT_NAME}.json")
    build_font(ttf)
    with open(charset, "w", encoding="utf-8") as output:
        output.write(", ".join(f"0x{codepoint:X}" for codepoint, _, _ in ICONS) + "\n")

    subprocess.run([
        MSDF_ATLAS_GEN,
        "-font", ttf,
        "-charset", charset,
        "-type", "msdf",
        "-format", "png",
        "-size", "72",
        "-pxrange", "6",
        "-dimensions", "512", "128",
        "-yorigin", "bottom",
        "-imageout", atlas,
        "-json", metadata,
    ], check=True)

    with open(metadata, "r", encoding="utf-8") as source:
        data = json.load(source)
    data["metrics"] = {
        "emSize": 1,
        "lineHeight": 1,
        "ascender": 1,
        "descender": 0,
        "underlineY": 0,
        "underlineThickness": 0,
    }
    with open(metadata, "w", encoding="utf-8") as target:
        json.dump(data, target, separators=(",", ":"))


if __name__ == "__main__":
    main()
