"""Render Iron's Spells spell icons for the Starlight Arcana addon.

Iron's Spells looks up an icon at
  assets/<modid>/textures/gui/spell_icons/<spell id>.png
(the path format string is `textures/gui/spell_icons/%s.png`, confirmed by decompiling
AbstractSpell.getSpellIconResource from irons_spellbooks 1.20.1-3.16.4).

Run:
  python make_icons.py
Writes into ../starlight-arcana/src/main/resources/assets/starlight_arcana/textures/gui/spell_icons/
plus preview PNGs in ./out/.
"""

import math
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "out")
ICON_DIR = os.path.join(HERE, "..", "src", "main", "resources",
                        "assets", "starlight_arcana", "textures", "gui", "spell_icons")
SIZE = 32          # icon size shipped in the jar
SS = 512           # supersampled working canvas
os.makedirs(OUT, exist_ok=True)
os.makedirs(ICON_DIR, exist_ok=True)

CORE = np.array([0.85, 0.94, 1.00], dtype=np.float32)
RIM = np.array([0.42, 0.26, 1.00], dtype=np.float32)


def colorize(intensity, glow):
    i = np.clip(intensity, 0, 1.6)
    warm = np.clip((i - 0.5) / 0.9, 0, 1)[..., None] ** 1.4
    rgb = RIM * np.clip(i, 0, 1)[..., None] * 0.9
    rgb = rgb * (1 - warm) + CORE * warm * np.clip(i, 0, 1)[..., None] * 1.2
    rgb += np.array([1.0, 1.0, 1.0], dtype=np.float32) * (warm ** 3) * 0.4
    rgb += RIM * glow[..., None] * 0.45
    alpha = np.clip(i * 1.5 + glow * 0.6, 0, 1)[..., None]
    return np.concatenate([np.clip(rgb, 0, 1), alpha], axis=2)


def finish(layer, work=SS):
    arr = np.asarray(layer, dtype=np.float32) / 255.0
    g1 = np.asarray(layer.filter(ImageFilter.GaussianBlur(work * 0.012)), dtype=np.float32) / 255.0
    g2 = np.asarray(layer.filter(ImageFilter.GaussianBlur(work * 0.05)), dtype=np.float32) / 255.0
    inten = arr * 0.9 + g1 * 1.1 + g2 * 1.6
    rgba = (np.clip(colorize(inten, g2), 0, 1) * 255).astype(np.uint8)
    im = Image.fromarray(rgba, "RGBA")
    return im.resize((SIZE, SIZE), Image.LANCZOS)


def layer():
    return Image.new("L", (SS, SS), 0)


def icon_bolt():
    """Diagonal comet: bright head, tapered tail, 4-point sparkle."""
    img = layer()
    d = ImageDraw.Draw(img)
    c = SS / 2

    head = (c + SS * 0.10, c - SS * 0.10)
    tail = (c - SS * 0.34, c + SS * 0.34)

    # tapered tail: draw shrinking circles along the line
    steps = 60
    for i in range(steps):
        t = i / (steps - 1)
        x = tail[0] + (head[0] - tail[0]) * t
        y = tail[1] + (head[1] - tail[1]) * t
        r = SS * (0.012 + 0.055 * t ** 1.8)
        v = int(60 + 195 * t ** 1.2)
        d.ellipse([x - r, y - r, x + r, y + r], fill=v)

    # head
    r = SS * 0.085
    d.ellipse([head[0] - r, head[1] - r, head[0] + r, head[1] + r], fill=255)

    # sparkle cross on the head
    L = SS * 0.16
    w = int(SS * 0.014)
    d.line([head[0] - L, head[1], head[0] + L, head[1]], fill=255, width=w)
    d.line([head[0], head[1] - L, head[0], head[1] + L], fill=255, width=w)

    return finish(img)


def icon_veil():
    """Shield-ish arc made of two rings + a star core + orbiting sparks."""
    img = layer()
    d = ImageDraw.Draw(img)
    c = SS / 2

    # outer shield arc (open at the bottom)
    r = SS * 0.34
    d.arc([c - r, c - r, c + r, c + r], start=200, end=520, fill=235, width=int(SS * 0.028))
    r2 = SS * 0.255
    d.arc([c - r2, c - r2, c + r2, c + r2], start=215, end=505, fill=150, width=int(SS * 0.014))

    # central 4-point star
    def star(cx, cy, R, r, val=255, w=None):
        pts = []
        for i in range(8):
            a = math.pi / 4 * i - math.pi / 2
            rr = R if i % 2 == 0 else r
            pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
        pts.append(pts[0])
        d.line(pts, fill=val, width=w or int(SS * 0.02), joint="curve")

    star(c, c, SS * 0.20, SS * 0.055)
    d.ellipse([c - SS * 0.045, c - SS * 0.045, c + SS * 0.045, c + SS * 0.045], fill=255)

    # orbiting sparks
    for k, (ang, rad, s) in enumerate([(0.4, 0.40, 0.016), (2.3, 0.42, 0.011), (4.4, 0.39, 0.013)]):
        x = c + SS * rad * math.cos(ang)
        y = c + SS * rad * math.sin(ang)
        d.ellipse([x - SS * s, y - SS * s, x + SS * s, y + SS * s], fill=230)

    return finish(img)


def icon_nova():
    """爆发：同心环 + 放射状尖刺 + 亮核。"""
    img = layer()
    d = ImageDraw.Draw(img)
    c = SS / 2

    # 三层同心环，越外越淡
    for k, (rad, w, val) in enumerate([(0.14, 0.020, 255), (0.25, 0.014, 200), (0.36, 0.010, 130)]):
        r = SS * rad
        d.ellipse([c - r, c - r, c + r, c + r], outline=val, width=int(SS * w))

    # 放射尖刺
    for i in range(8):
        a = math.pi / 4 * i
        r1, r2 = SS * 0.16, SS * 0.42
        d.line([c + r1 * math.cos(a), c + r1 * math.sin(a),
                c + r2 * math.cos(a), c + r2 * math.sin(a)],
               fill=210, width=max(2, int(SS * 0.012)))

    # 中心亮核
    r = SS * 0.07
    d.ellipse([c - r, c - r, c + r, c + r], fill=255)
    return finish(img)


def icon_blink():
    """跃迁：起点小环 → 虚线轨迹 → 终点大环。"""
    img = layer()
    d = ImageDraw.Draw(img)

    start = (SS * 0.24, SS * 0.76)
    end = (SS * 0.74, SS * 0.26)

    # 起点环
    r = SS * 0.075
    d.ellipse([start[0] - r, start[1] - r, start[0] + r, start[1] + r],
              outline=170, width=int(SS * 0.013))

    # 终点环
    r2 = SS * 0.13
    d.ellipse([end[0] - r2, end[1] - r2, end[0] + r2, end[1] + r2],
              outline=255, width=int(SS * 0.018))
    r3 = SS * 0.055
    d.ellipse([end[0] - r3, end[1] - r3, end[0] + r3, end[1] + r3], fill=255)

    # 虚线轨迹
    steps = 14
    for i in range(steps):
        t0 = i / steps
        t1 = t0 + 0.035
        p0 = (start[0] + (end[0] - start[0]) * t0, start[1] + (end[1] - start[1]) * t0)
        p1 = (start[0] + (end[0] - start[0]) * t1, start[1] + (end[1] - start[1]) * t1)
        val = int(120 + 135 * t0)
        d.line([p0, p1], fill=val, width=max(2, int(SS * 0.010)))

    return finish(img)


def icon_comet():
    """星陨：竖直下落的长拖尾 + 底部星头 + 地面冲击环。"""
    img = layer()
    d = ImageDraw.Draw(img)
    c = SS / 2

    head = (c, SS * 0.70)
    top = (c + SS * 0.02, SS * 0.10)

    # 拖尾：越往上越细越淡
    steps = 70
    for i in range(steps):
        t = i / (steps - 1)
        x = top[0] + (head[0] - top[0]) * t
        y = top[1] + (head[1] - top[1]) * t
        r = SS * (0.008 + 0.045 * t ** 2)
        val = int(70 + 185 * t ** 1.1)
        d.ellipse([x - r, y - r, x + r, y + r], fill=val)

    # 星头
    r = SS * 0.075
    d.ellipse([head[0] - r, head[1] - r, head[0] + r, head[1] + r], fill=255)

    # 地面冲击环（压扁的椭圆，暗示落在平面上）
    for rad, val, w in ((0.30, 190, 0.012), (0.40, 120, 0.008)):
        rx, ry = SS * rad, SS * rad * 0.26
        d.ellipse([c - rx, head[1] + SS * 0.045 - ry, c + rx, head[1] + SS * 0.045 + ry],
                  outline=val, width=max(1, int(SS * w)))

    return finish(img)


def preview(icons, scale=4, pad=8):
    n = len(icons)
    cell = SIZE * scale
    sheet = Image.new("RGBA", (n * (cell + pad) + pad, cell + 2 * pad), (8, 9, 16, 255))
    for i, im in enumerate(icons):
        big = im.resize((cell, cell), Image.NEAREST)
        sheet.alpha_composite(big, (pad + i * (cell + pad), pad))
    return sheet


def main():
    bolt = icon_bolt()
    veil = icon_veil()
    nova = icon_nova()
    blink = icon_blink()
    comet = icon_comet()

    for name, im in (("starlight_bolt", bolt), ("astral_veil", veil),
                     ("starlight_nova", nova), ("starblink", blink),
                     ("comet_strike", comet)):
        p = os.path.join(ICON_DIR, name + ".png")
        im.save(p)
        im.resize((128, 128), Image.LANCZOS).save(os.path.join(OUT, name + "_128.png"))
        print("wrote", os.path.normpath(p))

    preview([bolt, veil, nova, blink, comet]).save(os.path.join(OUT, "icons_preview.png"))
    print("wrote", os.path.normpath(os.path.join(OUT, "icons_preview.png")))


if __name__ == "__main__":
    main()
