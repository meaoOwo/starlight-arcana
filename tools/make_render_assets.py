"""生成 Starlight Arcana 的渲染素材：

  1. textures/particle/starlight.png   16x16 亮火花
  2. textures/particle/stardust.png    16x16 暗星尘
  3. textures/entity/starlight_circle.png  512x512 地面法阵（复用 magic-vfx 的渲染结果）

跑法：
  python make_render_assets.py
"""

import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
PROJECT = os.path.abspath(os.path.join(HERE, ".."))
RES = os.path.join(PROJECT, "src", "main", "resources", "assets", "starlight_arcana")
PARTICLE_DIR = os.path.join(RES, "textures", "particle")
ENTITY_DIR = os.path.join(RES, "textures", "entity")
MAGIC_VFX = os.path.abspath(os.path.join(HERE, "..", "..", "magic-vfx", "out"))

os.makedirs(PARTICLE_DIR, exist_ok=True)
os.makedirs(ENTITY_DIR, exist_ok=True)

CORE = np.array([0.86, 0.95, 1.00], dtype=np.float32)
RIM = np.array([0.44, 0.28, 1.00], dtype=np.float32)


def colorize(intensity, glow):
    i = np.clip(intensity, 0, 1.6)
    warm = np.clip((i - 0.5) / 0.9, 0, 1)[..., None] ** 1.4
    rgb = RIM * np.clip(i, 0, 1)[..., None] * 0.9
    rgb = rgb * (1 - warm) + CORE * warm * np.clip(i, 0, 1)[..., None] * 1.2
    rgb += np.array([1.0, 1.0, 1.0], dtype=np.float32) * (warm ** 3) * 0.4
    rgb += RIM * glow[..., None] * 0.45
    alpha = np.clip(i * 1.5 + glow * 0.6, 0, 1)[..., None]
    return np.concatenate([np.clip(rgb, 0, 1), alpha], axis=2)


def make_particle(kind, size=16, ss=256):
    """画一个大图再缩小，缩小时天然抗锯齿。"""
    layer = Image.new("L", (ss, ss), 0)
    d = ImageDraw.Draw(layer)
    c = ss / 2

    if kind == "spark":
        # 四角星光 + 中心亮点
        L = ss * 0.40
        w = int(ss * 0.055)
        d.line([c, c - L, c, c + L], fill=255, width=w)
        d.line([c - L, c, c + L, c], fill=255, width=w)
        L2 = ss * 0.20
        w2 = int(ss * 0.035)
        for a in (45, 135):
            dx = L2 * 0.7071
            if a == 45:
                d.line([c - dx, c - dx, c + dx, c + dx], fill=170, width=w2)
            else:
                d.line([c - dx, c + dx, c + dx, c - dx], fill=170, width=w2)
        r = ss * 0.07
        d.ellipse([c - r, c - r, c + r, c + r], fill=255)

    elif kind == "dust":
        # 一颗偏软的小光点，不带尖角
        r = ss * 0.16
        d.ellipse([c - r, c - r, c + r, c + r], fill=210)
        r2 = ss * 0.09
        d.ellipse([c - r2, c - r2, c + r2, c + r2], fill=255)

    arr = np.asarray(layer, dtype=np.float32) / 255.0
    g1 = np.asarray(layer.filter(ImageFilter.GaussianBlur(ss * 0.02)), dtype=np.float32) / 255.0
    g2 = np.asarray(layer.filter(ImageFilter.GaussianBlur(ss * 0.06)), dtype=np.float32) / 255.0
    inten = arr * 0.95 + g1 * 0.9 + g2 * 1.2
    rgba = (np.clip(colorize(inten, g2), 0, 1) * 255).astype(np.uint8)
    im = Image.fromarray(rgba, "RGBA")
    return im.resize((size, size), Image.LANCZOS)


def make_circle(size=512):
    """直接复用 magic-vfx 渲染好的 2048 法阵，缩到 512。"""
    src = os.path.join(MAGIC_VFX, "spell_circle.png")
    if not os.path.exists(src):
        raise SystemExit(f"找不到法阵图：{src}\n先跑 magic-vfx/render_magic.py")
    im = Image.open(src).convert("RGBA")
    # 裁掉四周空白，让法阵撑满整张贴图（渲染器是按 1:1 铺的）
    bbox = im.getbbox()
    if bbox:
        im = im.crop(bbox)
    side = max(im.size)
    canvas = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    canvas.alpha_composite(im, ((side - im.width) // 2, (side - im.height) // 2))
    return canvas.resize((size, size), Image.LANCZOS)


def make_staff(size=16, ss=256):
    """星辉法杖的 16x16 物品贴图：斜握的杖身 + 顶端发光晶体。"""
    layer = Image.new("L", (ss, ss), 0)
    d = ImageDraw.Draw(layer)

    # 杖身：从左下到右上的一条斜线，带一点锥度
    x0, y0 = ss * 0.20, ss * 0.86
    x1, y1 = ss * 0.68, ss * 0.30
    steps = 90
    for i in range(steps):
        t = i / (steps - 1)
        x = x0 + (x1 - x0) * t
        y = y0 + (y1 - y0) * t
        w = ss * (0.042 - 0.014 * t)
        d.line([x - w, y - w, x + w, y + w], fill=int(90 + 70 * t), width=int(w * 2))
        d.line([x, y, x, y], fill=0)

    # 缠绕的纹路：沿杖身的几个小横杠
    for k in range(5):
        t = 0.18 + k * 0.16
        x = x0 + (x1 - x0) * t
        y = y0 + (y1 - y0) * t
        d.line([x - ss * 0.045, y + ss * 0.045, x + ss * 0.045, y - ss * 0.045],
               fill=150, width=int(ss * 0.016))

    # 顶端晶体
    tip = (x1, y1)
    r = ss * 0.105
    d.polygon([
        (tip[0], tip[1] - r * 1.35),
        (tip[0] + r, tip[1]),
        (tip[0], tip[1] + r * 1.35),
        (tip[0] - r, tip[1]),
    ], fill=255, outline=255)

    # 晶体外圈的一点微光
    r2 = ss * 0.16
    d.ellipse([tip[0] - r2, tip[1] - r2, tip[0] + r2, tip[1] + r2],
              outline=120, width=int(ss * 0.012))

    arr = np.asarray(layer, dtype=np.float32) / 255.0
    g = np.asarray(layer.filter(ImageFilter.GaussianBlur(ss * 0.03)), dtype=np.float32) / 255.0
    inten = arr * 1.0 + g * 0.5
    rgba = (np.clip(colorize(inten, g * 0.8), 0, 1) * 255).astype(np.uint8)
    # 杖身用低亮度灰蓝，晶体部分保持发光：靠 alpha 保留形状
    im = Image.fromarray(rgba, "RGBA")
    return im.resize((size, size), Image.LANCZOS)


def make_logo(size=128):
    """模组列表里显示的图标：深底 + 法阵 + 一点光晕。"""
    src = os.path.join(MAGIC_VFX, "spell_circle.png")
    if not os.path.exists(src):
        raise SystemExit(f"找不到法阵图：{src}")

    im = Image.open(src).convert("RGBA")
    bbox = im.getbbox()
    if bbox:
        im = im.crop(bbox)

    # 深紫黑底
    bg = Image.new("RGBA", (size, size), (10, 8, 22, 255))

    # 法阵缩到 88%，居中，稍微提亮
    inner = int(size * 0.88)
    circle = im.resize((inner, inner), Image.LANCZOS)
    offset = ((size - inner) // 2, (size - inner) // 2)
    bg.alpha_composite(circle, offset)

    # 边缘压暗，做出"图标感"
    arr = np.asarray(bg).astype(np.float32) / 255.0
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    cx = cy = (size - 1) / 2.0
    dist = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2) / (size * 0.62)
    vignette = np.clip(1.15 - dist ** 2.2, 0.25, 1.0)[..., None]
    arr[..., :3] *= vignette
    return Image.fromarray((np.clip(arr, 0, 1) * 255).astype(np.uint8), "RGBA")


def main():
    spark = make_particle("spark")
    dust = make_particle("dust")
    spark.save(os.path.join(PARTICLE_DIR, "starlight.png"))
    dust.save(os.path.join(PARTICLE_DIR, "stardust.png"))
    print("particle:", os.path.normpath(os.path.join(PARTICLE_DIR, "starlight.png")))
    print("particle:", os.path.normpath(os.path.join(PARTICLE_DIR, "stardust.png")))

    circle = make_circle()
    p = os.path.join(ENTITY_DIR, "starlight_circle.png")
    circle.save(p)
    print("circle:", os.path.normpath(p))

    item_dir = os.path.join(RES, "textures", "item")
    os.makedirs(item_dir, exist_ok=True)
    staff = make_staff()
    sp = os.path.join(item_dir, "starlight_staff.png")
    staff.save(sp)
    print("staff:", os.path.normpath(sp))

    # 模组图标放在资源根目录，mods.toml 的 logoFile 指向它
    logo = make_logo()
    lp = os.path.join(PROJECT, "src", "main", "resources", "logo.png")
    logo.save(lp)
    print("logo:", os.path.normpath(lp))

    # 预览：放大粒子，方便肉眼看清楚
    sheet = Image.new("RGBA", (16 * 8 * 2 + 24, 16 * 8 + 16), (10, 11, 20, 255))
    sheet.alpha_composite(spark.resize((128, 128), Image.NEAREST), (8, 8))
    sheet.alpha_composite(dust.resize((128, 128), Image.NEAREST), (152, 8))
    preview = os.path.join(HERE, "out", "render_assets_preview.png")
    os.makedirs(os.path.dirname(preview), exist_ok=True)
    sheet.save(preview)
    print("preview:", os.path.normpath(preview))


if __name__ == "__main__":
    main()
