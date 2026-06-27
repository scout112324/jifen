from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import math


W = H = 1080
S = 3
OUT_DIR = Path("static/posters")

FONT_DIR = Path("/Users/scout/Library/Fonts")
F_REG = FONT_DIR / "MiSans-Regular.ttf"
F_MED = FONT_DIR / "AlibabaPuHuiTi-2-65-Medium.ttf"
F_BOLD = FONT_DIR / "AlibabaPuHuiTi-2-95-ExtraBold.ttf"
F_HEAVY = FONT_DIR / "AlibabaPuHuiTi-2-115-Black.ttf"


def f(path, size):
    return ImageFont.truetype(str(path), size * S)


def sc(v):
    return int(round(v * S))


def box(vals):
    return tuple(sc(v) for v in vals)


def draw_text_center(d, cx, y, text, font, fill, stroke=0, stroke_fill=None):
    b = d.textbbox((0, 0), text, font=font, stroke_width=sc(stroke))
    d.text((sc(cx) - (b[2] - b[0]) // 2, sc(y)), text, font=font, fill=fill,
           stroke_width=sc(stroke), stroke_fill=stroke_fill)


def round_rect(d, vals, radius, fill, outline=None, width=1):
    d.rounded_rectangle(box(vals), radius=sc(radius), fill=fill, outline=outline, width=sc(width))


def shadow_layer(size, vals, radius, color=(86, 26, 18, 42), blur=18, offset=(0, 8)):
    layer = Image.new("RGBA", size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle(box(vals), radius=sc(radius), fill=color)
    layer = layer.filter(ImageFilter.GaussianBlur(sc(blur)))
    shifted = Image.new("RGBA", size, (0, 0, 0, 0))
    shifted.alpha_composite(layer, (sc(offset[0]), sc(offset[1])))
    return shifted


def gradient_bg(c1, c2):
    im = Image.new("RGBA", (W * S, H * S))
    px = im.load()
    for y in range(H * S):
        t = y / (H * S - 1)
        for x in range(W * S):
            u = x / (W * S - 1)
            mix = min(1, t * 0.78 + u * 0.22)
            r = int(c1[0] * (1 - mix) + c2[0] * mix)
            g = int(c1[1] * (1 - mix) + c2[1] * mix)
            b = int(c1[2] * (1 - mix) + c2[2] * mix)
            px[x, y] = (r, g, b, 255)
    return im


def draw_document_icon(d, x, y, color, accent):
    x, y = sc(x), sc(y)
    w, h = sc(150), sc(186)
    d.rounded_rectangle((x, y, x + w, y + h), radius=sc(16), fill=(255, 255, 255, 230), outline=color, width=sc(4))
    d.polygon([(x + w - sc(45), y), (x + w, y + sc(45)), (x + w - sc(45), y + sc(45))], fill=(245, 226, 194, 255))
    for i in range(4):
        yy = y + sc(58 + i * 30)
        d.line((x + sc(30), yy, x + w - sc(30), yy), fill=(150, 92, 79, 170), width=sc(4))
    d.ellipse((x + sc(72), y + sc(114), x + sc(132), y + sc(174)), fill=accent)
    d.line((x + sc(88), y + sc(144), x + sc(102), y + sc(158), x + sc(121), y + sc(129)),
           fill=(255, 255, 255, 255), width=sc(6), joint="curve")


def draw_stamp(d, cx, cy, color):
    cx, cy = sc(cx), sc(cy)
    d.ellipse((cx - sc(66), cy - sc(66), cx + sc(66), cy + sc(66)), outline=color, width=sc(6))
    d.ellipse((cx - sc(44), cy - sc(44), cx + sc(44), cy + sc(44)), outline=color, width=sc(3))
    draw_text_center(d, cx / S, cy / S - 20, "合规", f(F_BOLD, 25), color)
    draw_text_center(d, cx / S, cy / S + 14, "办理", f(F_BOLD, 25), color)


def save(im, name):
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    im = im.resize((W, H), Image.Resampling.LANCZOS).convert("RGB")
    path = OUT_DIR / name
    im.save(path, quality=96, optimize=True)
    print(path.resolve())


def variant_clean():
    im = gradient_bg((250, 246, 237), (239, 226, 209))
    d = ImageDraw.Draw(im, "RGBA")
    red = (151, 28, 33, 255)
    deep = (83, 34, 31, 255)
    gold = (190, 137, 69, 255)

    d.polygon(box((0, 0, 1080, 0, 1080, 238, 0, 348)), fill=(151, 28, 33, 255))
    d.polygon(box((720, 0, 1080, 0, 1080, 430)), fill=(178, 42, 40, 120))
    d.line(box((70, 300, 1010, 204)), fill=(255, 224, 171, 130), width=sc(2))

    round_rect(d, (72, 68, 348, 126), 29, (255, 241, 207, 255))
    d.text((sc(108), sc(80)), "上海企业服务", font=f(F_BOLD, 31), fill=red)

    d.text((sc(72), sc(166)), "公司注销", font=f(F_HEAVY, 112), fill=(255, 255, 255, 255))
    d.text((sc(72), sc(288)), "个体户注销", font=f(F_HEAVY, 86), fill=(255, 226, 170, 255))
    d.text((sc(78), sc(396)), "无需到场，全流程线上沟通", font=f(F_BOLD, 52), fill=deep)
    d.text((sc(80), sc(466)), "材料指导  /  进度跟进  /  合规办理", font=f(F_MED, 34), fill=(116, 78, 68, 255))

    draw_document_icon(d, 800, 236, red, gold)
    draw_stamp(d, 846, 436, (178, 45, 45, 230))

    im.alpha_composite(shadow_layer(im.size, (70, 560, 1010, 842), 28, blur=16, offset=(0, 10)))
    round_rect(d, (70, 560, 1010, 842), 28, (255, 255, 255, 248), (230, 204, 168, 255), 2)
    items = [("01", "公司注销", "适合有限责任公司、贸易/咨询类企业"),
             ("02", "个体户注销", "适合个体工商户、门店主体"),
             ("03", "无需到场", "资料线上沟通，办理节点及时反馈")]
    for i, (num, title, desc) in enumerate(items):
        x = 118 + i * 300
        round_rect(d, (x, 606, x + 72, 678), 18, (151, 28, 33, 255))
        draw_text_center(d, x + 36, 622, num, f(F_BOLD, 28), (255, 239, 210, 255))
        d.text((sc(x), sc(704)), title, font=f(F_BOLD, 39), fill=deep)
        d.text((sc(x), sc(764)), desc, font=f(F_REG, 23), fill=(126, 88, 78, 255))
        if i < 2:
            d.line(box((x + 252, 604, x + 252, 796)), fill=(224, 201, 170, 255), width=sc(2))

    round_rect(d, (90, 895, 990, 995), 24, (151, 28, 33, 255), (227, 190, 125, 255), 2)
    d.text((sc(142), sc(918)), "承诺保障", font=f(F_BOLD, 34), fill=(255, 230, 178, 255))
    d.text((sc(338), sc(907)), "不成功  退全款", font=f(F_HEAVY, 62), fill=(255, 255, 255, 255))
    save(im, "shanghai-cancellation-clean-business-v2.png")


def variant_red():
    im = gradient_bg((116, 17, 29), (188, 42, 35))
    d = ImageDraw.Draw(im, "RGBA")
    red = (148, 27, 32, 255)
    gold = (222, 177, 106, 255)
    cream = (255, 246, 226, 255)
    dark = (88, 38, 33, 255)

    for i in range(9):
        x = 120 + i * 116
        d.line(box((x, 0, x - 160, 1080)), fill=(255, 255, 255, 18), width=sc(1))
    d.ellipse(box((690, -145, 1260, 420)), fill=(255, 214, 143, 40))

    im.alpha_composite(shadow_layer(im.size, (66, 66, 1014, 1014), 34, color=(50, 8, 10, 80), blur=18, offset=(0, 12)))
    round_rect(d, (66, 66, 1014, 1014), 34, (255, 249, 236, 255), (255, 224, 165, 255), 3)

    round_rect(d, (116, 116, 368, 176), 30, (148, 27, 32, 255))
    d.text((sc(152), sc(129)), "上海注销服务", font=f(F_BOLD, 29), fill=cream)

    d.text((sc(116), sc(238)), "公司注销", font=f(F_HEAVY, 104), fill=red)
    d.text((sc(116), sc(354)), "个体户注销", font=f(F_HEAVY, 88), fill=(63, 45, 42, 255))
    d.rectangle(box((120, 474, 608, 484)), fill=gold)
    d.text((sc(118), sc(512)), "无需到场办理", font=f(F_HEAVY, 74), fill=red)

    draw_document_icon(d, 780, 260, red, gold)
    draw_stamp(d, 876, 506, red)

    round_rect(d, (116, 638, 964, 764), 24, (151, 28, 33, 255))
    d.text((sc(160), sc(666)), "线上沟通", font=f(F_BOLD, 42), fill=(255, 231, 181, 255))
    d.text((sc(392), sc(666)), "材料指导", font=f(F_BOLD, 42), fill=(255, 255, 255, 255))
    d.text((sc(624), sc(666)), "全程跟进", font=f(F_BOLD, 42), fill=(255, 255, 255, 255))
    for x in (348, 580):
        d.line(box((x, 666, x, 732)), fill=(255, 224, 165, 170), width=sc(2))

    round_rect(d, (116, 818, 964, 930), 25, (255, 241, 211, 255), (226, 188, 126, 255), 2)
    d.text((sc(158), sc(846)), "承诺保障", font=f(F_BOLD, 38), fill=dark)
    d.text((sc(390), sc(830)), "不成功退全款", font=f(F_HEAVY, 66), fill=red)
    d.text((sc(120), sc(960)), "专业企业服务 · 合规办理 · 高效响应", font=f(F_REG, 27), fill=(129, 91, 77, 255))
    save(im, "shanghai-cancellation-red-business-v3.png")


def variant_final():
    im = gradient_bg((132, 19, 31), (197, 47, 39))
    d = ImageDraw.Draw(im, "RGBA")
    red = (150, 27, 33, 255)
    deep = (64, 42, 39, 255)
    gold = (219, 171, 96, 255)
    cream = (255, 248, 235, 255)

    d.ellipse(box((700, -180, 1290, 390)), fill=(255, 218, 146, 36))
    d.polygon(box((0, 810, 1080, 680, 1080, 1080, 0, 1080)), fill=(96, 14, 26, 95))
    for i in range(8):
        x = 80 + i * 136
        d.line(box((x, 0, x - 132, 1080)), fill=(255, 255, 255, 16), width=sc(1))

    im.alpha_composite(shadow_layer(im.size, (58, 58, 1022, 1022), 34, color=(42, 5, 8, 72), blur=20, offset=(0, 14)))
    round_rect(d, (58, 58, 1022, 1022), 34, (255, 249, 237, 255), (247, 217, 160, 255), 3)
    d.rounded_rectangle(box((86, 86, 994, 994)), radius=sc(26), outline=(231, 198, 139, 120), width=sc(1))

    round_rect(d, (120, 118, 410, 178), 30, red)
    d.text((sc(154), sc(130)), "上海企业注销服务", font=f(F_BOLD, 29), fill=cream)

    d.text((sc(120), sc(230)), "公司注销", font=f(F_HEAVY, 108), fill=red)
    d.text((sc(120), sc(352)), "个体户注销", font=f(F_HEAVY, 82), fill=deep)
    d.rectangle(box((124, 461, 620, 471)), fill=gold)
    d.text((sc(120), sc(510)), "无需到场办理", font=f(F_HEAVY, 76), fill=red)

    d.text((sc(124), sc(612)), "材料指导", font=f(F_BOLD, 36), fill=deep)
    d.text((sc(332), sc(612)), "线上沟通", font=f(F_BOLD, 36), fill=deep)
    d.text((sc(540), sc(612)), "进度跟进", font=f(F_BOLD, 36), fill=deep)
    for x in (292, 500):
        d.line(box((x, 616, x, 660)), fill=(196, 151, 93, 210), width=sc(2))

    draw_document_icon(d, 774, 214, red, gold)
    draw_stamp(d, 874, 462, red)

    round_rect(d, (118, 704, 962, 822), 28, red)
    d.text((sc(165), sc(734)), "服务范围", font=f(F_BOLD, 37), fill=(255, 228, 178, 255))
    d.text((sc(372), sc(730)), "公司主体  /  个体工商户", font=f(F_HEAVY, 48), fill=(255, 255, 255, 255))

    round_rect(d, (118, 862, 962, 952), 25, (255, 239, 207, 255), (222, 176, 102, 255), 2)
    d.text((sc(162), sc(884)), "承诺保障", font=f(F_BOLD, 34), fill=deep)
    d.text((sc(382), sc(870)), "不成功退全款", font=f(F_HEAVY, 60), fill=red)

    save(im, "shanghai-cancellation-final-business-v4.png")


if __name__ == "__main__":
    variant_clean()
    variant_red()
    variant_final()
