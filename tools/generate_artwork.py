#!/usr/bin/env python3
"""Draws the fixture product images, Android icons, and app icon for both apps.

Run from the repository root: python3 tools/generate_artwork.py
Android gets VectorDrawables. iOS gets SVG image sets. The names match `imageKey` in the catalog fixture.
"""
import json
import os
import subprocess
import tempfile

RES = "android/designsystem/src/main/res/drawable"
APP_RES = "androidApp/src/main/res"
ASSETS = "iosApp/iosApp/Assets.xcassets"

COLORS = {
    "sage": "#8FA58A", "clay": "#C4694A", "brass": "#C79A4B", "speckle": "#EFE8DC", "forest": "#2F5D4A",
    "ink": "#2E3136", "sand": "#D8C09A", "terracotta": "#BF6A48", "amber": "#D98E3F", "natural": "#EADFC8",
    "oak": "#C0925E", "mustard": "#D9A334",
}
BACKDROPS = {
    "sage": "#EBDFD0", "clay": "#E3E4DA", "brass": "#D9E0DA", "speckle": "#C9D3C8", "forest": "#EADCC6",
    "ink": "#DCD8D0", "sand": "#CBD5D3", "terracotta": "#DDE3DC", "amber": "#E8DCCB", "natural": "#C7D0C4",
    "oak": "#DDE2DD", "mustard": "#D5DDE0",
}
WOOD, WOOD_DARK, CREAM, STEEL = "#B98A57", "#8F6539", "#F6EEDF", "#A9ACAC"
BLACK, WHITE = "#000000", "#FFFFFF"


def ellipse(cx, cy, rx, ry):
    return f"M{cx - rx},{cy}a{rx},{ry} 0 1,0 {2 * rx},0a{rx},{ry} 0 1,0 {-2 * rx},0z"


def rrect(x, y, w, h, r):
    return (f"M{x + r},{y}h{w - 2 * r}a{r},{r} 0 0,1 {r},{r}v{h - 2 * r}a{r},{r} 0 0,1 {-r},{r}"
            f"h{-(w - 2 * r)}a{r},{r} 0 0,1 {-r},{-r}v{-(h - 2 * r)}a{r},{r} 0 0,1 {r},{-r}z")


def fill(d, color, alpha=1.0):
    return {"d": d, "fill": color, "alpha": alpha}


def line(d, color, width, alpha=1.0):
    return {"d": d, "stroke": color, "width": width, "alpha": alpha}


def shade(d, alpha=0.14):
    return fill(d, BLACK, alpha)


def light(d, alpha=0.22):
    return fill(d, WHITE, alpha)


def chair(c):
    return [
        line("M128,322L108,402M272,322L292,402", WOOD, 11), line("M158,326L150,392M242,326L250,392", WOOD_DARK, 9),
        fill("M112,150C112,112 146,96 200,96C254,96 288,112 288,150L278,276H122z", c),
        light("M134,152C134,126 160,114 200,114C216,114 230,116 240,120C190,122 160,136 158,176L160,276H142z", 0.16),
        fill(rrect(104, 262, 192, 62, 26), c), shade(rrect(104, 292, 192, 32, 16), 0.12),
        fill("M92,212C78,212 74,226 78,242L96,318C99,328 122,328 122,314L118,232C117,218 106,212 92,212z", c),
        fill("M308,212C322,212 326,226 322,242L304,318C301,328 278,328 278,314L282,232C283,218 294,212 308,212z", c),
        shade("M308,212C322,212 326,226 322,242L304,318C301,328 278,328 278,314L282,232C283,218 294,212 308,212z", 0.1),
    ]


def stool(c):
    return [
        line("M146,214L112,402M254,214L288,402", c, 15), line("M200,214V390", c, 14), shade("M193,214h14v176h-14z", 0.2),
        line("M130,316H270", c, 9), shade("M130,312h140v9h-140z", 0.15),
        fill(rrect(102, 190, 196, 34, 16), c), shade(rrect(102, 206, 196, 18, 9)), fill(ellipse(200, 190, 98, 22), c),
        light(ellipse(200, 190, 98, 22), 0.18), line("M140,188C170,180 230,180 262,190", BLACK, 2, 0.14),
    ]


def vase(c):
    return [
        line("M200,170C196,130 176,104 160,74M202,170C206,128 226,108 244,84M200,170C201,130 200,92 204,52", "#6F7F5C", 4),
        *[fill(ellipse(x, y, rx, ry), "#8C9C74") for x, y, rx, ry in
          [(160, 74, 11, 17), (178, 106, 10, 14), (244, 84, 12, 16), (222, 116, 10, 13), (204, 52, 11, 18), (188, 84, 8, 13)]],
        fill("M178,164H222V204C222,222 284,244 284,316C284,370 250,402 200,402C150,402 116,370 116,316C116,244 178,222 178,204z", c),
        shade("M222,164V204C222,222 284,244 284,316C284,370 250,402 200,402C250,380 262,330 244,280C232,246 208,232 208,204V164z"),
        light("M150,268C134,290 130,326 142,352C132,320 142,290 164,266z", 0.35),
        fill(ellipse(200, 164, 24, 7), c), shade(ellipse(200, 164, 18, 4.5), 0.35),
    ]


def candle(c):
    return [
        fill("M200,118C216,142 218,158 200,170C182,158 184,142 200,118z", "#F2B03D"),
        fill("M200,140C208,152 208,162 200,169C192,162 192,152 200,140z", "#FFF0BF"),
        line("M200,168V204", "#4A4038", 4),
        fill(rrect(118, 190, 164, 206, 24), c), fill(ellipse(200, 204, 72, 13), CREAM),
        shade("M248,190h10a24,24 0 0,1 24,24v158a24,24 0 0,1 -24,24h-10z", 0.12), light(rrect(132, 226, 12, 140, 6), 0.3),
        fill(rrect(152, 262, 96, 82, 5), CREAM), line("M170,288H230M178,304H222M186,320H214", "#6B5D4E", 3.5),
    ]


def lamp(c):
    return [
        fill(ellipse(200, 398, 66, 13), c), shade(ellipse(200, 400, 66, 11), 0.18), fill(ellipse(200, 393, 62, 10), c),
        fill(rrect(193, 238, 14, 156, 6), c), shade(rrect(201, 238, 6, 156, 3), 0.2), fill(ellipse(200, 318, 17, 17), c),
        light(ellipse(194, 312, 6, 6), 0.4),
        fill("M152,104H248L292,246H108z", CREAM), shade("M214,104H248L292,246H232z", 0.07),
        fill("M150,104H250L252,112H148z", c), fill("M110,238H290L292,246H108z", c),
        fill("M108,246H292L326,398H74z", "#FFE9A8", 0.26),
    ]


def pendant(c):
    return [
        line("M200,0V150", "#4A4038", 5), fill(rrect(184, 140, 32, 36, 8), STEEL),
        fill("M92,290C92,214 140,170 200,170C260,170 308,214 308,290z", c),
        shade("M214,171C268,176 308,218 308,290H262C262,230 244,190 214,171z", 0.13),
        light("M116,272C120,226 144,198 176,188C150,206 136,234 134,272z", 0.32),
        fill(ellipse(200, 290, 108, 15), "#FFF1C9"), fill(ellipse(200, 292, 30, 9), WHITE),
        fill("M94,294H306L356,500H44z", "#FFE9A8", 0.28),
    ]


def mug(c):
    dots = [(150, 250), (176, 300), (140, 330), (210, 262), (236, 318), (196, 352), (228, 372), (160, 372), (246, 246)]
    return [
        line("M260,236C322,224 334,330 256,334", c, 24), shade("M258,322C300,322 310,290 306,268C322,300 306,346 256,346z", 0.12),
        fill("M118,196H272V346C272,384 250,398 224,398H166C140,398 118,384 118,346z", c),
        shade("M240,196H272V346C272,384 250,398 224,398H200C230,392 240,374 240,346z", 0.1),
        *[fill(ellipse(x, y, 3.2, 3.2), "#6B5D4E", 0.4) for x, y in dots],
        fill(ellipse(195, 196, 77, 17), c), light(ellipse(195, 196, 77, 17), 0.25), fill(ellipse(195, 198, 65, 12), "#5A3D2B"),
        line("M176,160C164,140 188,130 176,108M212,160C200,140 224,130 212,108", WHITE, 6, 0.6),
    ]


def kettle(c):
    return [
        line("M136,318C82,318 96,214 52,200", c, 17), line("M264,216C340,208 336,330 280,346", WOOD_DARK, 17),
        fill("M146,206H254L292,362C296,384 282,396 262,396H138C118,396 104,384 108,362z", c),
        shade("M226,206H254L292,362C296,384 282,396 262,396H226C248,390 252,376 248,356z", 0.16),
        light("M152,228L128,360C126,370 134,372 138,364L166,228z", 0.24),
        fill(rrect(140, 190, 120, 22, 9), c), shade(rrect(140, 202, 120, 10, 5), 0.2),
        fill(ellipse(200, 190, 48, 11), c), fill(ellipse(200, 172, 14, 14), WOOD_DARK), light(ellipse(196, 168, 5, 5), 0.3),
    ]


def tote(c):
    return [
        line("M150,214C146,92 254,92 250,214", c, 14), shade("M243,150C248,170 250,190 250,214H257V196z", 0.12),
        fill("M100,206H300L318,388C319,396 312,402 304,402H96C88,402 81,396 82,388z", c),
        shade("M268,206H300L318,388C319,396 312,402 304,402H268C284,398 282,386 280,376z", 0.09),
        line("M104,224H296", BLACK, 2.5, 0.2), line("M142,206V246M154,206V246M246,206V246M258,206V246", BLACK, 2.5, 0.25),
        line("M130,262C126,310 122,350 122,384", BLACK, 3, 0.08),
        fill(ellipse(200, 312, 34, 34), "#C4694A"), fill("M200,292C216,304 216,322 200,334C184,322 184,304 200,292z", CREAM),
    ]


def backpack(c):
    return [
        line("M172,112C172,76 228,76 228,112", WOOD_DARK, 12),
        fill(rrect(78, 252, 40, 106, 18), c), shade(rrect(78, 252, 40, 106, 18), 0.2),
        fill(rrect(282, 252, 40, 106, 18), c), shade(rrect(282, 252, 40, 106, 18), 0.26),
        fill("M200,98C262,98 296,134 296,196V366C296,390 282,402 260,402H140C118,402 104,390 104,366V196C104,134 138,98 200,98z", c),
        shade("M240,104C278,116 296,146 296,196V366C296,390 282,402 260,402H236C262,396 268,380 268,356V196C268,150 258,122 240,104z", 0.13),
        fill(rrect(128, 262, 144, 118, 20), c), shade(rrect(128, 262, 144, 118, 20), 0.12), line("M142,288H258", CREAM, 4, 0.75),
        line("M126,190C132,146 160,128 200,128C240,128 268,146 274,190", CREAM, 4, 0.55),
        fill(rrect(172, 196, 56, 34, 5), WOOD), fill(rrect(190, 280, 20, 32, 5), WOOD), light("M126,204V250C118,250 116,240 116,204z", 0.2),
    ]


def headphones(c):
    return [
        line("M112,268C104,60 296,60 288,268", c, 24), line("M130,226C136,96 264,96 270,226", BLACK, 7, 0.16),
        line("M106,226V262M294,226V262", STEEL, 11),
        fill(rrect(126, 240, 38, 126, 19), WOOD), shade(rrect(142, 240, 22, 126, 11), 0.18),
        fill(rrect(236, 240, 38, 126, 19), WOOD), shade(rrect(236, 240, 22, 126, 11), 0.18),
        fill(rrect(82, 246, 58, 114, 28), c), light(rrect(92, 262, 10, 78, 5), 0.24),
        fill(rrect(260, 246, 58, 114, 28), c), shade(rrect(292, 252, 26, 102, 13), 0.16),
    ]


def speaker(c):
    holes = [(x, y) for y in range(256, 366, 18) for x in range(124, 290, 18)
             if ((x - 205) / 96) ** 2 + ((y - 310) / 62) ** 2 < 1]
    return [
        line("M286,226C338,196 354,262 312,284", WOOD, 11),
        fill("M200,190C284,190 322,236 322,304C322,370 284,400 200,400C116,400 78,370 78,304C78,236 116,190 200,190z", c),
        shade("M242,194C300,204 322,246 322,304C322,370 284,400 200,400C270,384 292,344 290,298C288,248 272,214 242,194z", 0.14),
        *[fill(ellipse(x, y, 4, 4), BLACK, 0.32) for x, y in holes],
        light("M116,250C130,224 160,210 196,208C160,218 140,234 128,258z", 0.4),
        fill(ellipse(174, 216, 7, 5), CREAM, 0.8), fill(ellipse(200, 212, 7, 5), CREAM, 0.8), fill(ellipse(226, 216, 7, 5), CREAM, 0.8),
    ]


PRODUCTS = {
    chair: ["sage", "clay"], stool: ["oak", "ink"], vase: ["terracotta", "sage"], candle: ["amber", "sage"],
    lamp: ["brass", "ink"], pendant: ["sage", "mustard"], mug: ["speckle", "forest"], kettle: ["sand", "ink"],
    tote: ["natural", "ink"], backpack: ["forest", "clay"], headphones: ["ink", "sand"], speaker: ["clay", "forest"],
}


def scene(draw, color):
    floor = [] if draw is pendant else [shade("M0,372H400V500H0z", 0.05), shade(ellipse(200, 402, 128, 15), 0.13)]
    return [fill("M0,0H400V500H0z", BACKDROPS[color]), *floor, *draw(COLORS[color])]


def svg(parts, w, h):
    body = []
    for p in parts:
        if "fill" in p:
            body.append(f'<path d="{p["d"]}" fill="{p["fill"]}" fill-opacity="{p["alpha"]}"/>')
        else:
            body.append(f'<path d="{p["d"]}" fill="none" stroke="{p["stroke"]}" stroke-width="{p["width"]}" '
                        f'stroke-opacity="{p["alpha"]}" stroke-linecap="round" stroke-linejoin="round"/>')
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}">' + "".join(body) + "</svg>\n"


def vector(parts, w, h, dp_w, dp_h):
    out = [f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="{dp_w}dp" '
           f'android:height="{dp_h}dp" android:viewportWidth="{w}" android:viewportHeight="{h}">']
    for p in parts:
        if "fill" in p:
            out.append(f'    <path android:fillColor="{p["fill"]}" android:fillAlpha="{p["alpha"]}" android:pathData="{p["d"]}" />')
        else:
            out.append(f'    <path android:strokeColor="{p["stroke"]}" android:strokeAlpha="{p["alpha"]}" '
                       f'android:strokeWidth="{p["width"]}" android:strokeLineCap="round" android:strokeLineJoin="round" '
                       f'android:pathData="{p["d"]}" />')
    return "\n".join(out) + "\n</vector>\n"


HEART = "M12,20.2C5.8,15.8 3,12.6 3,9.1C3,6.3 5.1,4.3 7.7,4.3C9.4,4.3 11,5.2 12,6.7C13,5.2 14.6,4.3 16.3,4.3C18.9,4.3 21,6.3 21,9.1C21,12.6 18.2,15.8 12,20.2z"
BAG = "M5.5,8H18.5L19.6,20.2H4.4zM8.7,10.5V7C8.7,2.8 15.3,2.8 15.3,7V10.5"
ICONS = {
    "home": "M4,10.5L12,4L20,10.5V20H14.5V14.5H9.5V20H4z", "heart": HEART, "bag": BAG,
    "person": "M12,11.5A3.8,3.8 0 1,0 12,3.9A3.8,3.8 0 1,0 12,11.5zM4.5,20.2C4.9,16.4 8,14.4 12,14.4C16,14.4 19.1,16.4 19.5,20.2",
    "search": "M10.8,17.4A6.6,6.6 0 1,0 10.8,4.2A6.6,6.6 0 1,0 10.8,17.4zM15.7,15.7L20,20",
    "back": "M20,12H4.5M11,5.2L4.2,12L11,18.8", "chevron": "M9,5L16,12L9,19", "plus": "M12,5V19M5,12H19", "minus": "M5,12H19",
    "close": "M6,6L18,18M18,6L6,18", "check": "M5,12.5L10,17.5L19.5,7",
    "trash": "M4.5,6.8H19.5M9,6.8V4.2H15V6.8M6.4,6.8L7.2,20H16.8L17.6,6.8M10.2,10.5V16.5M13.8,10.5V16.5",
    "truck": "M2.8,6H14V16.6H2.8zM14,9.6H18L21.2,13V16.6H14M7,19.2A1.9,1.9 0 1,0 7,15.4A1.9,1.9 0 1,0 7,19.2zM17.4,19.2A1.9,1.9 0 1,0 17.4,15.4A1.9,1.9 0 1,0 17.4,19.2z",
    "card": "M3,5.8H21V18.2H3zM3,9.8H21M6.2,14.8H10", "box": "M4,7.8L12,3.8L20,7.8V16.4L12,20.4L4,16.4zM4,7.8L12,11.8L20,7.8M12,11.8V20.4",
    "eye": "M2.8,12C5,8 8.2,6 12,6C15.8,6 19,8 21.2,12C19,16 15.8,18 12,18C8.2,18 5,16 2.8,12zM12,14.8A2.8,2.8 0 1,0 12,9.2A2.8,2.8 0 1,0 12,14.8z",
    "logout": "M10,4.5H4.8V19.5H10M9.5,12H20M15.8,7.6L20.2,12L15.8,16.4",
    "pin": "M12,21C7.4,16.6 5.4,13.4 5.4,10.2A6.6,6.6 0 1,1 18.6,10.2C18.6,13.4 16.6,16.6 12,21zM12,12.6A2.4,2.4 0 1,0 12,7.8A2.4,2.4 0 1,0 12,12.6z",
}
SOLID = {"heart_filled": HEART, "star": "M12,3.2L14.7,8.8L20.8,9.6L16.3,13.9L17.4,20L12,17L6.6,20L7.7,13.9L3.2,9.6L9.3,8.8z"}
INFO = {"author": "xcode", "version": 1}


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as out:
        out.write(text)


def app_icon():
    accent, bag = "#0F6E56", "M172,212H340L356,384H156zM210,248V196C210,134 302,134 302,196V248"
    ios = [fill("M0,0H512V512H0z", accent), line(bag, CREAM, 24)]
    with tempfile.TemporaryDirectory() as tmp:
        write(f"{tmp}/icon.svg", svg(ios, 512, 512).replace('width="512" height="512"', 'width="1024" height="1024"'))
        target = f"{ASSETS}/AppIcon.appiconset/icon.png"
        os.makedirs(os.path.dirname(target), exist_ok=True)
        subprocess.run(["sips", "-s", "format", "png", f"{tmp}/icon.svg", "--out", target], check=True, capture_output=True)
    images = [{"filename": "icon.png", "idiom": "universal", "platform": "ios", "size": "1024x1024"}]
    write(f"{ASSETS}/AppIcon.appiconset/Contents.json", json.dumps({"images": images, "info": INFO}, indent=2) + "\n")
    write(f"{APP_RES}/drawable/ic_launcher_foreground.xml", vector([line(bag, CREAM, 20)], 512, 512, 108, 108)
          .replace('viewportHeight="512">', 'viewportHeight="512">\n    <group android:pivotX="256" android:pivotY="256" android:scaleX="0.8" android:scaleY="0.8">')
          .replace("</vector>", "    </group>\n</vector>"))
    write(f"{APP_RES}/values/ic_launcher_background.xml", f'<resources>\n    <color name="ic_launcher_background">{accent}</color>\n</resources>\n')
    write(f"{APP_RES}/mipmap-anydpi/ic_launcher.xml",
          '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
          '    <background android:drawable="@color/ic_launcher_background" />\n'
          '    <foreground android:drawable="@drawable/ic_launcher_foreground" />\n</adaptive-icon>\n')


def main():
    write(f"{ASSETS}/Contents.json", json.dumps({"info": INFO}, indent=2) + "\n")
    for draw, colors in PRODUCTS.items():
        for color in colors:
            name = f"product_{draw.__name__}_{color}"
            parts = scene(draw, color)
            write(f"{RES}/{name}.xml", vector(parts, 400, 500, 400, 500))
            write(f"{ASSETS}/{name}.imageset/{name}.svg", svg(parts, 400, 500))
            contents = {"images": [{"filename": f"{name}.svg", "idiom": "universal"}], "info": INFO,
                        "properties": {"preserves-vector-representation": True}}
            write(f"{ASSETS}/{name}.imageset/Contents.json", json.dumps(contents, indent=2) + "\n")
    for name, d in ICONS.items():
        write(f"{RES}/ic_{name}.xml", vector([line(d, BLACK, 1.7)], 24, 24, 24, 24))
    for name, d in SOLID.items():
        write(f"{RES}/ic_{name}.xml", vector([fill(d, BLACK)], 24, 24, 24, 24))
    app_icon()


if __name__ == "__main__":
    main()
