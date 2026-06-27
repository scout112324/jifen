from PIL import Image, ImageDraw, ImageFont, ImageFilter
import math
from pathlib import Path


OUT = Path("static/posters/shanghai-cancellation-professional-v1.png")
W, H = 1080, 1080
S = 3

FONT_DIR = Path("/Users/scout/Library/Fonts")
FONT_HEAVY = FONT_DIR / "AlibabaPuHuiTi-2-105-Heavy.ttf"
FONT_BLACK = FONT_DIR / "AlibabaPuHuiTi-2-115-Black.ttf"
FONT_BOLD = FONT_DIR / "SourceHanSansCN-Bold.ttf"
FONT_REGULAR = FONT_DIR / "MiSans-Regular.ttf"


def font(path, size):
    return ImageFont.truetype(str(path), size * S)


def sc(v):
    if isinstance(v, tuple):
        return tuple(int(x) for x in v)
    return int(v * S)


def xy(box):
    return tuple(sc(v) for v in box)


def rounded(draw, box, r, fill, outline=None, width=1):
    draw.rounded_rectangle(xy(box), radius=sc(r), fill=fill, outline=outline, width=sc(width))


def text_center(draw, center_x, y, text, fnt, fill, stroke_fill=None, stroke_width=0):
    bbox = draw.textbbox((0, 0), text, font=fnt, stroke_width=sc(stroke_width))
    x = sc(center_x) - (bbox[2] - bbox[0]) // 2
    draw.text(
        (x, sc(y)),
        text,
        font=fnt,
        fill=fill,
        stroke_width=sc(stroke_width),
        stroke_fill=stroke_fill,
    )


def text_size(draw, text, fnt, stroke_width=0):
    bbox = draw.textbbox((0, 0), text, font=fnt, stroke_width=sc(stroke_width))
    return bbox[2] - bbox[0], bbox[3] - bbox[1]


def add_shadow(base, box, r, opacity=85, blur=18, offset=(0, 12)):
    layer = Image.new("RGBA", base.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle(xy(box), radius=sc(r), fill=(36, 8, 4, opacity))
    layer = layer.filter(ImageFilter.GaussianBlur(sc(blur)))
    shifted = Image.new("RGBA", base.size, (0, 0, 0, 0))
    shifted.alpha_composite(layer, (sc(offset[0]), sc(offset[1])))
    base.alpha_composite(shifted)


def draw_badge(base, cx, cy, radius):
    d = ImageDraw.Draw(base)
    cx, cy, r = sc(cx), sc(cy), sc(radius)
    glow = Image.new("RGBA", base.size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse((cx - r - sc(18), cy - r - sc(18), cx + r + sc(18), cy + r + sc(18)), fill=(255, 205, 96, 75))
    base.alpha_composite(glow.filter(ImageFilter.GaussianBlur(sc(13))))

    for i, color in enumerate([(255, 231, 147, 255), (206, 137, 39, 255), (255, 246, 190, 255)]):
        inset = sc(i * 9)
        d.ellipse((cx - r + inset, cy - r + inset, cx + r - inset, cy + r - inset), outline=color, width=sc(5))

    points = []
    for i in range(16):
        ang = -math.pi / 2 + i * math.pi / 8
        rr = r * (0.9 if i % 2 == 0 else 0.72)
        points.append((cx + math.cos(ang) * rr, cy + math.sin(ang) * rr))
    d.polygon(points, fill=(232, 176, 69, 255))
    d.ellipse((cx - r * 0.62, cy - r * 0.62, cx + r * 0.62, cy + r * 0.62), fill=(168, 32, 27, 255))
    d.ellipse((cx - r * 0.49, cy - r * 0.49, cx + r * 0.49, cy + r * 0.49), outline=(255, 223, 128, 255), width=sc(5))

    shield = [
        (cx, cy - r * 0.36),
        (cx + r * 0.34, cy - r * 0.18),
        (cx + r * 0.27, cy + r * 0.24),
        (cx, cy + r * 0.44),
        (cx - r * 0.27, cy + r * 0.24),
        (cx - r * 0.34, cy - r * 0.18),
    ]
    d.polygon(shield, fill=(247, 196, 80, 255))
    d.line(
        [
            (cx - r * 0.22, cy + r * 0.03),
            (cx - r * 0.06, cy + r * 0.19),
            (cx + r * 0.27, cy - r * 0.2),
        ],
        fill=(255, 255, 244, 255),
        width=sc(8),
        joint="curve",
    )


def make_background():
    img = Image.new("RGBA", (W * S, H * S), (0, 0, 0, 0))
    pix = img.load()
    for y in range(H * S):
        for x in range(W * S):
            nx = x / (W * S)
            ny = y / (H * S)
            vignette = max(0, 1 - ((nx - 0.58) ** 2 + (ny - 0.42) ** 2) * 1.25)
            r = int(112 + 78 * nx + 28 * vignette)
            g = int(16 + 22 * nx + 12 * vignette)
            b = int(22 + 14 * ny)
            pix[x, y] = (r, g, b, 255)

    d = ImageDraw.Draw(img, "RGBA")
    d.polygon(xy((760, 0, 1080, 0, 1080, 1080, 910, 1080)), fill=(255, 220, 170, 16))
    d.polygon(xy((0, 830, 1080, 690, 1080, 1080, 0, 1080)), fill=(59, 8, 13, 70))

    for i in range(11):
        x = 44 + i * 102
        d.line(xy((x, 0, x + 190, 1080)), fill=(255, 255, 255, 10), width=sc(1))

    return img


def draw_skyline(draw):
    base_y = 880
    color = (255, 229, 166, 42)
    line = (255, 239, 190, 70)
    buildings = [
        (94, 805, 150, base_y), (165, 775, 220, base_y), (238, 825, 288, base_y),
        (312, 742, 385, base_y), (407, 792, 450, base_y), (470, 716, 540, base_y),
        (560, 784, 625, base_y), (650, 748, 710, base_y), (738, 808, 808, base_y),
        (832, 770, 900, base_y), (924, 822, 980, base_y),
    ]
    for b in buildings:
        draw.rectangle(xy(b), fill=color)
        draw.line(xy((b[0], b[1], b[2], b[1])), fill=line, width=sc(2))
    draw.line(xy((70, base_y, 1010, base_y)), fill=(255, 236, 182, 105), width=sc(3))


def main():
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img = make_background()
    draw = ImageDraw.Draw(img, "RGBA")

    draw_skyline(draw)

    add_shadow(img, (66, 62, 1014, 1018), 34, opacity=68, blur=20, offset=(0, 14))
    rounded(draw, (66, 62, 1014, 1018), 34, fill=(134, 22, 28, 255), outline=(255, 238, 196, 218), width=3)
    rounded(draw, (86, 82, 994, 998), 26, fill=(255, 255, 255, 0), outline=(255, 255, 255, 58), width=1)

    f_top = font(FONT_BOLD, 34)
    f_city = font(FONT_BLACK, 82)
    f_title = font(FONT_BLACK, 112)
    f_service = font(FONT_HEAVY, 56)
    f_body = font(FONT_BOLD, 38)
    f_small = font(FONT_REGULAR, 24)
    f_guarantee = font(FONT_BLACK, 76)

    rounded(draw, (112, 110, 330, 168), 29, fill=(255, 238, 194, 255))
    draw.text((sc(142), sc(119)), "上海服务", font=f_top, fill=(114, 23, 24, 255))

    draw_badge(img, 860, 154, 72)

    text_center(draw, 540, 202, "企业注销", f_title, (255, 250, 235, 255), (83, 12, 16, 210), 2)
    text_center(draw, 540, 325, "公司注销  ·  个体户注销", f_service, (255, 226, 163, 255), (84, 11, 15, 180), 1)

    draw.line(xy((218, 420, 862, 420)), fill=(255, 226, 154, 170), width=sc(2))
    draw.line(xy((330, 438, 750, 438)), fill=(255, 255, 255, 66), width=sc(1))

    add_shadow(img, (128, 488, 952, 665), 24, opacity=70, blur=13, offset=(0, 8))
    rounded(draw, (128, 488, 952, 665), 24, fill=(255, 247, 226, 255), outline=(255, 255, 255, 120), width=2)
    text_center(draw, 540, 516, "无需到场办理", f_city, (120, 22, 23, 255))
    text_center(draw, 540, 616, "材料指导  |  线上沟通  |  全程跟进", f_body, (90, 45, 36, 255))

    add_shadow(img, (150, 724, 930, 860), 22, opacity=105, blur=12, offset=(0, 8))
    rounded(draw, (150, 724, 930, 860), 22, fill=(112, 17, 22, 255), outline=(255, 222, 145, 220), width=2)
    rounded(draw, (178, 752, 316, 832), 18, fill=(255, 226, 149, 255))
    text_center(draw, 247, 766, "承诺", font(FONT_BLACK, 48), (124, 23, 24, 255))
    draw.text((sc(350), sc(746)), "不成功", font=f_body, fill=(255, 239, 196, 255))
    draw.text((sc(350), sc(780)), "退全款", font=f_guarantee, fill=(255, 255, 246, 255), stroke_width=sc(1), stroke_fill=(55, 8, 12, 180))

    text_center(draw, 540, 940, "专业企业服务  ·  合规办理  ·  高效响应", f_small, (255, 238, 196, 215))

    img = img.resize((W, H), Image.Resampling.LANCZOS).convert("RGB")
    img.save(OUT, quality=96, optimize=True)
    print(OUT.resolve())


if __name__ == "__main__":
    main()
