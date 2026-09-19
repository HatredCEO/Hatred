import json
import os
import subprocess
import sys
from collections import defaultdict, deque

from PIL import Image

sys.path.insert(0, os.path.join(os.getcwd(), ".codex-tools", "pydeps"))

from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen


EM_SIZE = 1000
UNICODE = ord("a")
GLYPH_NAME = "hatred_logo"
OUT_NAME = "hatred_logo"
OUT_DIR = os.path.join("src", "main", "resources", "assets", "mre", "fonts")
BUILD_DIR = os.path.join(".codex-tools", "generated")
MSDF_ATLAS_GEN = os.path.join(
    ".codex-tools", "msdf-atlas-gen", "msdf-atlas-gen", "msdf-atlas-gen.exe"
)


def trace_boundaries(mask):
    height = len(mask)
    width = len(mask[0])
    edges = defaultdict(list)

    def solid(x, y):
        return 0 <= x < width and 0 <= y < height and mask[y][x]

    for y in range(height):
        for x in range(width):
            if not mask[y][x]:
                continue
            if not solid(x, y - 1):
                edges[(x, y)].append((x + 1, y))
            if not solid(x + 1, y):
                edges[(x + 1, y)].append((x + 1, y + 1))
            if not solid(x, y + 1):
                edges[(x + 1, y + 1)].append((x, y + 1))
            if not solid(x - 1, y):
                edges[(x, y + 1)].append((x, y))

    contours = []
    while edges:
        start = next(iter(edges))
        contour = [start]
        point = start

        while True:
            next_point = edges[point].pop()
            if not edges[point]:
                del edges[point]
            point = next_point

            if point == start:
                break
            contour.append(point)

            if point not in edges:
                break

        if len(contour) > 3 and point == start:
            contours.append(contour)

    return contours


def remove_collinear(points):
    if len(points) < 3:
        return points

    result = []
    count = len(points)
    for i, point in enumerate(points):
        prev_point = points[(i - 1) % count]
        next_point = points[(i + 1) % count]
        dx1 = point[0] - prev_point[0]
        dy1 = point[1] - prev_point[1]
        dx2 = next_point[0] - point[0]
        dy2 = next_point[1] - point[1]
        if dx1 * dy2 != dy1 * dx2:
            result.append(point)
    return result


def perpendicular_distance(point, start, end):
    sx, sy = start
    ex, ey = end
    px, py = point
    dx = ex - sx
    dy = ey - sy
    if dx == 0 and dy == 0:
        return ((px - sx) ** 2 + (py - sy) ** 2) ** 0.5
    return abs(dy * px - dx * py + ex * sy - ey * sx) / (dx * dx + dy * dy) ** 0.5


def rdp(points, epsilon):
    if len(points) < 3:
        return points

    best_distance = 0
    best_index = 0
    for i in range(1, len(points) - 1):
        distance = perpendicular_distance(points[i], points[0], points[-1])
        if distance > best_distance:
            best_distance = distance
            best_index = i

    if best_distance > epsilon:
        left = rdp(points[: best_index + 1], epsilon)
        right = rdp(points[best_index:], epsilon)
        return left[:-1] + right

    return [points[0], points[-1]]


def simplify_closed(points, epsilon):
    points = remove_collinear(points)
    if len(points) < 4:
        return points

    split = min(range(len(points)), key=lambda i: (points[i][0], points[i][1]))
    opened = points[split:] + points[:split] + [points[split]]
    simplified = rdp(opened, epsilon)[:-1]
    return remove_collinear(simplified)


def contour_area(points):
    total = 0
    for i, (x0, y0) in enumerate(points):
        x1, y1 = points[(i + 1) % len(points)]
        total += x0 * y1 - x1 * y0
    return total / 2


def make_font(input_png, output_ttf):
    image = Image.open(input_png).convert("RGBA")
    alpha = image.getchannel("A")
    bbox = alpha.getbbox()
    if bbox is None:
        raise ValueError("Input image has an empty alpha channel")

    alpha = alpha.crop(bbox)
    max_side = max(alpha.size)
    if max_side > 512:
        scale = 512 / max_side
        alpha = alpha.resize(
            (round(alpha.width * scale), round(alpha.height * scale)),
            Image.Resampling.LANCZOS,
        )

    mask = [[value > 24 for value in row] for row in alpha_to_rows(alpha)]
    contours = [simplify_closed(contour, 1.25) for contour in trace_boundaries(mask)]
    contours = [contour for contour in contours if len(contour) >= 3 and abs(contour_area(contour)) > 16]
    if not contours:
        raise ValueError("No contours were detected")

    width, height = alpha.size
    scale = EM_SIZE * 0.82 / max(width, height)
    x_offset = (EM_SIZE - width * scale) / 2
    y_offset = (EM_SIZE - height * scale) / 2

    pen = TTGlyphPen(None)
    for contour in contours:
        if contour_area(contour) > 0:
            contour = list(reversed(contour))

        first_x, first_y = contour[0]
        pen.moveTo((round(x_offset + first_x * scale), round(y_offset + (height - first_y) * scale)))
        for x, y in contour[1:]:
            pen.lineTo((round(x_offset + x * scale), round(y_offset + (height - y) * scale)))
        pen.closePath()

    glyphs = {".notdef": TTGlyphPen(None).glyph(), GLYPH_NAME: pen.glyph()}
    metrics = {".notdef": (EM_SIZE, 0), GLYPH_NAME: (EM_SIZE, 0)}

    fb = FontBuilder(EM_SIZE, isTTF=True)
    fb.setupGlyphOrder([".notdef", GLYPH_NAME])
    fb.setupCharacterMap({UNICODE: GLYPH_NAME})
    fb.setupGlyf(glyphs)
    fb.setupHorizontalMetrics(metrics)
    fb.setupHorizontalHeader(ascent=EM_SIZE, descent=0)
    fb.setupOS2(sTypoAscender=EM_SIZE, sTypoDescender=0, usWinAscent=EM_SIZE, usWinDescent=0)
    fb.setupNameTable(
        {
            "familyName": "Hatred Logo",
            "styleName": "Regular",
            "uniqueFontIdentifier": "HatredLogoRegular",
            "fullName": "Hatred Logo Regular",
            "psName": "HatredLogo-Regular",
        }
    )
    fb.setupPost()
    fb.setupMaxp()
    fb.save(output_ttf)


def alpha_to_rows(alpha):
    pixels = alpha.tobytes()
    for y in range(alpha.height):
        yield pixels[y * alpha.width : (y + 1) * alpha.width]


def normalize_json(filename):
    with open(filename, "r", encoding="utf-8") as file:
        data = json.load(file)

    data["metrics"] = {
        "emSize": 1,
        "lineHeight": 1,
        "ascender": 1,
        "descender": 0,
        "underlineY": 0,
        "underlineThickness": 0,
    }

    with open(filename, "w", encoding="utf-8") as file:
        json.dump(data, file, separators=(",", ":"))


def main():
    if len(sys.argv) != 2:
        print("usage: generate_hatred_logo_msdf.py <input.png>", file=sys.stderr)
        return 2

    os.makedirs(BUILD_DIR, exist_ok=True)
    os.makedirs(OUT_DIR, exist_ok=True)

    ttf_path = os.path.join(BUILD_DIR, f"{OUT_NAME}.ttf")
    png_path = os.path.join(OUT_DIR, f"{OUT_NAME}.png")
    json_path = os.path.join(OUT_DIR, f"{OUT_NAME}.json")
    charset_path = os.path.join(BUILD_DIR, f"{OUT_NAME}_charset.txt")

    with open(charset_path, "w", encoding="utf-8") as file:
        file.write("0x61\n")

    make_font(sys.argv[1], ttf_path)
    subprocess.run(
        [
            MSDF_ATLAS_GEN,
            "-font",
            ttf_path,
            "-charset",
            charset_path,
            "-type",
            "msdf",
            "-format",
            "png",
            "-size",
            "72",
            "-pxrange",
            "6",
            "-dimensions",
            "128",
            "128",
            "-yorigin",
            "bottom",
            "-imageout",
            png_path,
            "-json",
            json_path,
        ],
        check=True,
    )
    normalize_json(json_path)
    print(png_path)
    print(json_path)


if __name__ == "__main__":
    raise SystemExit(main())
