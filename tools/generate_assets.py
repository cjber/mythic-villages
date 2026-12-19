#!/usr/bin/env python3
"""Generates the mod's own pixel art: item icons, stall textures, entity textures and logo."""

from __future__ import annotations

import os
import random

from PIL import Image, ImageDraw

ASSETS = os.path.join("src", "main", "resources", "assets", "mythicvillages")
MEDIA = "media"


def save(img: Image.Image, *parts: str) -> None:
    path = os.path.join(*parts)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def coin_texture(primary: tuple[int, int, int], mark: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((2, 2, 13, 13), fill=primary + (255,), outline=(60, 44, 20, 255), width=1)
    d.ellipse((4, 4, 11, 11), outline=mark + (255,))
    d.line((8, 5, 8, 10), fill=mark + (255,))
    d.point((8, 12), fill=mark + (255,))
    d.point((5, 5), fill=(255, 255, 255, 200))
    return img


def sword_texture(blade: tuple[int, int, int], accent: tuple[int, int, int], curved: bool = False) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # Diagonal blade from bottom-left handle to top-right tip.
    for i in range(5):
        x = 6 + i
        y = 9 - i
        d.point((x, y), fill=blade + (255,))
        d.point((x, y - 1), fill=blade + (255,))
    if curved:
        d.point((12, 3), fill=blade + (255,))
        d.point((11, 2), fill=blade + (255,))
    d.point((13, 2), fill=outline_color(blade))
    # Guard and grip.
    d.line((4, 10, 6, 12), fill=accent + (255,))
    d.line((3, 12, 5, 14), fill=(90, 62, 34, 255))
    d.point((2, 13), fill=accent + (255,))
    return img


def outline_color(color: tuple[int, int, int]) -> tuple[int, int, int, int]:
    return (max(color[0] - 70, 0), max(color[1] - 70, 0), max(color[2] - 70, 0), 255)


def axe_texture(blade: tuple[int, int, int], accent: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line((4, 14, 10, 5), fill=(92, 62, 34, 255), width=1)
    d.polygon([(8, 6), (12, 2), (13, 6), (10, 8)], fill=blade + (255,), outline=outline_color(blade))
    d.line((7, 9, 10, 10), fill=accent + (255,))
    d.point((3, 13), fill=accent + (255,))
    return img


def horn_texture(primary: tuple[int, int, int], tip: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    pts = [(3, 13), (5, 12), (7, 10), (8, 8), (8, 5), (9, 3), (11, 2), (12, 3), (10, 5), (10, 8), (9, 10), (7, 12), (5, 14)]
    d.polygon(pts, fill=primary + (255,), outline=outline_color(primary))
    d.point((11, 2), fill=tip + (255,))
    d.point((12, 3), fill=tip + (255,))
    for x, y in ((5, 12), (7, 10), (9, 7)):
        d.point((x, y), fill=outline_color(primary))
    return img


def fang_texture(primary: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(5, 2), (10, 2), (9, 8), (7, 14), (6, 8)], fill=primary + (255,), outline=outline_color(primary))
    d.line((7, 4, 7, 11), fill=(255, 255, 255, 170))
    d.point((8, 5), fill=outline_color(primary))
    return img


def talisman_texture(primary: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((4, 5, 11, 12), fill=primary + (255,), outline=outline_color(primary))
    d.ellipse((6, 7, 9, 10), fill=(40, 30, 70, 255))
    d.line((8, 2, 8, 5), fill=(220, 190, 90, 255))
    d.point((7, 3), fill=(255, 230, 140, 255))
    d.point((10, 4), fill=(220, 190, 90, 255))
    return img


def stone_texture(primary: tuple[int, int, int], mark: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(3, 5), (8, 2), (13, 5), (12, 12), (8, 14), (4, 12)], fill=primary + (255,), outline=outline_color(primary))
    d.line((6, 6, 10, 6), fill=mark + (255,))
    d.line((7, 9, 9, 9), fill=mark + (255,))
    d.point((6, 11), fill=mark + (255,))
    return img


def tail_texture(primary: tuple[int, int, int], tip: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line((4, 13, 6, 9, 8, 6, 10, 4, 12, 3), fill=primary + (255,), width=2)
    d.line((12, 3, 13, 2), fill=tip + (255,), width=2)
    d.point((5, 9), fill=outline_color(primary))
    d.point((9, 5), fill=outline_color(primary))
    return img


def spawn_egg_texture(base: tuple[int, int, int], spot: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((4, 2, 11, 14), fill=base + (255,), outline=outline_color(base))
    for x, y in ((6, 5), (9, 7), (6, 9), (8, 11), (10, 4)):
        d.point((x, y), fill=spot + (255,))
    d.point((6, 4), fill=(255, 255, 255, 200))
    return img


def stall_texture(primary: tuple[int, int, int], accent: tuple[int, int, int], stripe: bool) -> Image.Image:
    img = Image.new("RGBA", (16, 16), primary + (255,))
    d = ImageDraw.Draw(img)
    if stripe:
        for y in range(16):
            for x in range(16):
                if (x + y) % 4 < 2:
                    img.putpixel((x, y), accent + (255,))
    else:
        d.rectangle((1, 1, 14, 14), outline=accent + (255,))
        d.line((1, 6, 14, 6), fill=accent + (255,))
        d.line((6, 1, 6, 14), fill=accent + (255,))
        d.line((10, 1, 10, 14), fill=accent + (255,))
    # Dark wood base trim.
    d.rectangle((0, 12, 15, 15), fill=(96, 62, 34, 255))
    d.line((0, 12, 15, 12), fill=(63, 40, 22, 255))
    return img


class TexturePainter:
    """Paints box unwrapped pixel art for a 128x128 entity texture."""

    def __init__(self, size: int = 128, seed: int = 1) -> None:
        self.size = size
        self.img = Image.new("RGBA", (size, size), (0, 0, 0, 255))
        self.d = ImageDraw.Draw(self.img)
        self.rng = random.Random(seed)

    @staticmethod
    def shade(color: tuple[int, int, int], factor: float) -> tuple[int, int, int, int]:
        return (
            max(0, min(255, int(color[0] * factor))),
            max(0, min(255, int(color[1] * factor))),
            max(0, min(255, int(color[2] * factor))),
            255,
        )

    def face(self, rect: tuple[int, int, int, int], color: tuple[int, int, int], noise: int = 6) -> None:
        x, y, w, h = rect
        for py in range(h):
            for px in range(w):
                n = self.rng.randint(-noise, noise) if noise else 0
                rgb = (
                    max(0, min(255, color[0] + n)),
                    max(0, min(255, color[1] + n)),
                    max(0, min(255, color[2] + n)),
                    255,
                )
                self.d.point((x + px, y + py), fill=rgb)

    def box(
        self,
        u: int,
        v: int,
        w: int,
        h: int,
        d: int,
        base: tuple[int, int, int],
        *,
        top: tuple[int, int, int] | None = None,
        bottom: tuple[int, int, int] | None = None,
        front: tuple[int, int, int] | None = None,
        back: tuple[int, int, int] | None = None,
        right: tuple[int, int, int] | None = None,
        left: tuple[int, int, int] | None = None,
        noise: int = 6,
    ) -> dict[str, tuple[int, int, int, int]]:
        rects = {
            "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h),
            "back": (u + d + w + d, v + d, w, h),
            "top": (u + d, v, w, d),
            "bottom": (u + d + w, v, w, d),
        }
        colors = {
            "right": right or self.shade(base, 0.9)[:3],
            "front": front or base,
            "left": left or self.shade(base, 0.86)[:3],
            "back": back or self.shade(base, 0.82)[:3],
            "top": top or self.shade(base, 1.12)[:3],
            "bottom": bottom or self.shade(base, 0.7)[:3],
        }
        for key, rect in rects.items():
            self.face(rect, colors[key], noise)
        return rects

    def paint(self, rect: tuple[int, int, int, int], x: int, y: int, color: tuple[int, int, int]) -> None:
        ex, ey, w, h = rect
        if 0 <= x < w and 0 <= y < h:
            self.d.point((ex + x, ey + y), fill=color + (255,))

    def fill(
        self,
        rect: tuple[int, int, int, int],
        x: int,
        y: int,
        w: int,
        h: int,
        color: tuple[int, int, int],
    ) -> None:
        for py in range(y, y + h):
            for px in range(x, x + w):
                self.paint(rect, px, py, color)

    def bands(
        self,
        rect: tuple[int, int, int, int],
        pattern: list[tuple[int, int, tuple[int, int, int]]],
    ) -> None:
        _, _, fw, fh = rect
        for y0, y1, color in pattern:
            self.fill(rect, 0, y0, fw, min(y1, fh) - y0, color)


def minotaur_texture() -> Image.Image:
    fur = (116, 76, 52)
    fur_dark = (82, 54, 38)
    fur_light = (168, 122, 84)
    muzzle = (186, 140, 98)
    horn = (226, 208, 176)
    horn_dark = (166, 146, 112)
    horn_tip = (246, 236, 214)
    bronze = (188, 138, 54)
    bronze_dark = (132, 94, 34)
    gold = (232, 196, 96)
    blue = (64, 110, 176)
    blue_dark = (42, 76, 132)
    blue_light = (86, 138, 200)
    leather = (92, 62, 40)
    hoof = (54, 38, 32)
    p = TexturePainter(seed=11)

    body = p.box(
        0, 0, 14, 16, 8, fur,
        top=fur_dark, bottom=blue_dark, back=fur,
    )
    for face_name in ("front", "back", "right", "left"):
        rect = body[face_name]
        p.bands(
            rect,
            [
                (0, 8, bronze),
                (8, 15, blue),
                (15, 16, blue_dark),
            ],
        )
        w = rect[2]
        p.fill(rect, 0, 0, w, 1, gold)
        p.fill(rect, 0, 7, w, 1, gold)
        p.fill(rect, 0, 8, w, 1, leather)
        for x in range(0, w, 2):
            p.paint(rect, x, 8, gold)
        if face_name == "front":
            p.fill(rect, 4, 2, 6, 1, bronze_dark)
            p.fill(rect, 6, 1, 2, 5, gold)
            p.fill(rect, 5, 3, 4, 1, bronze_dark)
            p.fill(rect, 5, 5, 4, 1, gold)
            p.fill(rect, 0, 9, 1, 6, blue_dark)
            p.fill(rect, 13, 9, 1, 6, blue_dark)
            for x in (3, 7, 10):
                p.fill(rect, x, 10, 1, 4, blue_dark)
            p.fill(rect, 6, 8, 2, 1, gold)
    p.fill(body["top"], 2, 2, 10, 4, fur_dark)
    p.fill(body["top"], 5, 0, 4, 8, (98, 64, 44))

    skirt = p.box(0, 45, 15, 5, 9, blue, top=blue_light, bottom=blue_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = skirt[face_name]
        w = rect[2]
        p.fill(rect, 0, 0, w, 1, gold)
        p.fill(rect, 0, 4, w, 1, gold)
        for x in range(1, w, 3):
            p.fill(rect, x, 1, 1, 3, blue_dark)

    head = p.box(
        45, 0, 10, 12, 10, fur,
        top=fur_dark, bottom=fur_dark, back=fur_dark,
    )
    hf = head["front"]
    p.fill(hf, 0, 0, 10, 3, fur_dark)
    p.fill(hf, 4, 0, 2, 4, fur_light)
    for x0 in (1, 6):
        p.fill(hf, x0, 4, 3, 2, (34, 26, 22))
        p.fill(hf, x0 + 1, 4, 1, 1, (250, 206, 70))
        p.paint(hf, x0 + 1, 5, (250, 230, 160))
        p.fill(hf, x0, 3, 3, 1, fur_dark)
    p.fill(hf, 3, 8, 4, 1, muzzle)
    p.fill(hf, 0, 9, 10, 3, muzzle)
    p.fill(hf, 0, 10, 1, 2, fur)
    p.fill(hf, 9, 10, 1, 2, fur)
    for side in ("right", "left", "back"):
        rect = head[side]
        p.fill(rect, 0, 0, rect[2], 2, fur_dark)
        for y in range(3, rect[3], 3):
            p.fill(rect, 0, y, rect[2], 1, (98, 64, 44))

    muzzle_box = p.box(
        86, 0, 7, 6, 5, muzzle,
        top=fur_light, bottom=fur_dark, back=fur,
    )
    mf = muzzle_box["front"]
    p.fill(mf, 0, 0, 7, 2, (74, 48, 40))
    p.fill(mf, 2, 0, 3, 1, (126, 86, 70))
    p.fill(mf, 1, 1, 2, 1, (44, 30, 26))
    p.fill(mf, 4, 1, 2, 1, (44, 30, 26))
    p.fill(mf, 1, 4, 5, 1, (78, 50, 40))
    p.fill(mf, 2, 3, 1, 1, gold)
    p.fill(mf, 4, 3, 1, 1, gold)
    p.fill(mf, 2, 4, 3, 1, gold)

    ear = p.box(111, 0, 2, 5, 3, fur, top=fur_dark)
    p.fill(ear["front"], 0, 1, 2, 3, (168, 116, 86))

    horn_box = p.box(0, 25, 6, 3, 4, horn, top=horn_tip, bottom=horn_dark)
    for face_name in ("front", "back", "top", "bottom"):
        rect = horn_box[face_name]
        for x in range(1, rect[2], 2):
            p.fill(rect, x, 0, 1, rect[3], horn_dark)
    tip_box = p.box(21, 25, 4, 3, 3, horn, top=horn_tip, bottom=horn_dark)
    for face_name in ("front", "back", "top", "bottom"):
        rect = tip_box[face_name]
        p.fill(rect, max(0, rect[2] - 2), 0, 2, rect[3], horn_tip)

    arm = p.box(36, 25, 6, 12, 6, fur, top=bronze, bottom=fur_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = arm[face_name]
        w = rect[2]
        p.fill(rect, 0, 0, w, 2, bronze)
        p.fill(rect, 0, 0, w, 1, gold)
        p.fill(rect, 0, 8, w, 3, gold)
        p.fill(rect, 0, 8, w, 1, bronze_dark)
        p.fill(rect, 0, 10, w, 1, bronze_dark)
        p.fill(rect, 0, 11, w, 1, fur_dark)
    hand = p.box(61, 25, 7, 4, 7, fur, bottom=hoof)
    for face_name in ("front", "back", "bottom"):
        rect = hand[face_name]
        for x in range(1, rect[2], 2):
            p.fill(rect, x, max(0, rect[3] - 2), 1, 2, hoof)

    leg = p.box(90, 25, 6, 12, 7, fur, top=fur_dark, bottom=hoof)
    for face_name in ("front", "back", "right", "left"):
        rect = leg[face_name]
        w = rect[2]
        p.fill(rect, 0, 9, w, 3, hoof)
        p.fill(rect, w // 2, 9, 1, 3, (32, 22, 20))
        p.fill(rect, 0, 2, w, 1, fur_dark)
        p.fill(rect, 0, 6, w, 1, (98, 64, 44))

    tail = p.box(49, 45, 3, 10, 3, fur, top=fur_dark, bottom=fur_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = tail[face_name]
        p.fill(rect, 0, 0, rect[2], 3, fur_dark)
    tuft = p.box(62, 45, 4, 5, 4, fur_dark, top=fur, bottom=(60, 40, 30))
    for face_name in ("front", "back", "right", "left"):
        rect = tuft[face_name]
        p.fill(rect, 0, 0, 2, 2, fur_light)
    return p.img


def fenrir_texture() -> Image.Image:
    fur = (82, 92, 108)
    fur_dark = (52, 60, 76)
    fur_light = (126, 138, 156)
    belly = (166, 176, 190)
    paw = (64, 72, 88)
    nose = (28, 32, 40)
    eye = (132, 222, 252)
    eye_bright = (224, 248, 255)
    fang = (238, 234, 220)
    iron = (122, 128, 142)
    iron_dark = (76, 82, 96)
    iron_light = (176, 184, 198)
    p = TexturePainter(seed=21)

    body = p.box(
        0, 0, 12, 9, 22, fur,
        top=fur_dark, bottom=belly, back=fur_dark,
    )
    for face_name in ("front", "back", "right", "left"):
        rect = body[face_name]
        w, h = rect[2], rect[3]
        p.fill(rect, 0, 0, w, 2, fur_dark)
        p.fill(rect, 0, h - 2, w, 2, belly)
        for x in range(0, w, 4):
            p.fill(rect, x, 2, 1, h - 4, fur_light)
        for x in range(2, w, 5):
            p.fill(rect, x, 2, 1, h - 4, fur_dark)
    top = body["top"]
    p.fill(top, 0, 0, 12, 22, fur_dark)
    for z in range(2, 20, 4):
        p.fill(top, 2, z, 8, 1, fur)
    p.fill(top, 0, 0, 1, 22, fur)
    p.fill(top, 11, 0, 1, 22, fur)

    neck = p.box(69, 0, 8, 8, 6, fur, top=fur_dark, bottom=belly)
    p.fill(neck["front"], 0, 5, 8, 3, fur_light)
    p.fill(neck["back"], 0, 0, 8, 3, fur_dark)
    p.fill(neck["top"], 0, 0, 8, 6, fur_dark)

    collar = p.box(19, 67, 9, 2, 8, iron, top=iron_light, bottom=iron_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = collar[face_name]
        w = rect[2]
        p.fill(rect, 0, 1, w, 1, iron_dark)
        for x in range(1, w, 2):
            p.paint(rect, x, 0, iron_light)
        if face_name == "front":
            p.fill(rect, 4, 0, 1, 2, (232, 196, 96))

    head = p.box(
        0, 32, 10, 9, 9, fur,
        top=fur_dark, bottom=fur_light, back=fur_dark,
    )
    hf = head["front"]
    p.fill(hf, 0, 0, 10, 2, fur_dark)
    p.fill(hf, 3, 0, 4, 1, fur_light)
    for x0 in (2, 6):
        p.fill(hf, x0 - 1, 3, 4, 3, fur_dark)
        p.fill(hf, x0, 3, 2, 2, eye)
        p.paint(hf, x0, 3, eye_bright)
        p.paint(hf, x0 + 1, 4, (28, 58, 82))
    p.fill(hf, 0, 6, 10, 3, fur_light)
    p.fill(hf, 0, 8, 10, 1, belly)
    for side in ("right", "left"):
        rect = head[side]
        p.fill(rect, 0, 0, rect[2], 2, fur_dark)
        p.fill(rect, 0, 5, max(2, rect[2] // 2), 3, fur_light)
    p.fill(head["back"], 0, 0, 10, 3, fur_dark)

    snout_box = p.box(
        39, 32, 6, 5, 7, fur_light,
        top=fur, bottom=fur, back=fur,
    )
    sf = snout_box["front"]
    p.fill(sf, 0, 0, 6, 1, fur_dark)
    p.fill(sf, 0, 3, 6, 1, (48, 50, 58))
    p.fill(sf, 1, 2, 1, 1, fang)
    p.fill(sf, 4, 2, 1, 1, fang)
    p.paint(sf, 1, 1, fur_dark)
    p.paint(sf, 4, 1, fur_dark)
    jaw = p.box(66, 32, 5, 2, 6, fur_light, top=fur, bottom=belly)
    p.fill(jaw["front"], 0, 0, 5, 1, (112, 62, 68))
    p.fill(jaw["front"], 1, 1, 1, 1, fang)
    p.fill(jaw["front"], 3, 1, 1, 1, fang)
    nose_box = p.box(89, 32, 2, 2, 2, nose, top=(82, 88, 100))
    p.paint(nose_box["front"], 0, 0, (96, 100, 112))

    ear = p.box(98, 32, 3, 6, 2, fur, top=fur_dark)
    p.fill(ear["front"], 1, 1, 1, 4, (154, 144, 154))
    p.fill(ear["front"], 0, 0, 3, 1, fur_dark)

    leg = p.box(0, 51, 5, 9, 6, fur, top=fur_dark, bottom=paw)
    for face_name in ("front", "back", "right", "left"):
        rect = leg[face_name]
        p.fill(rect, 0, 0, rect[2], 2, fur_dark)
        p.fill(rect, 0, 5, rect[2], 1, fur_light)
        p.fill(rect, 1, 2, 1, 3, fur_light)
    paw_box = p.box(23, 51, 6, 3, 7, paw, top=fur, bottom=iron_dark)
    for face_name in ("front", "back"):
        rect = paw_box[face_name]
        for x in range(1, rect[2], 2):
            p.fill(rect, x, rect[3] - 2, 1, 2, nose)

    tail_base = p.box(50, 51, 4, 4, 9, fur_dark, top=fur_dark, bottom=fur)
    tail_mid = p.box(77, 51, 5, 5, 8, fur, top=fur_dark, bottom=fur_light)
    tail_tip = p.box(104, 51, 4, 4, 7, fur_light, top=fur, bottom=belly)
    for held in (tail_base, tail_mid, tail_tip):
        for face_name in ("front", "back", "right", "left", "top"):
            rect = held[face_name]
            for x in range(0, rect[2], 3):
                p.fill(rect, x, 0, 1, rect[3], fur_dark)

    mane = p.box(0, 67, 5, 7, 4, fur_dark, top=fur, bottom=fur_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = mane[face_name]
        for y in range(1, 7, 2):
            p.fill(rect, 0, y, rect[2], 1, (40, 46, 60))
        p.fill(rect, 0, 6, rect[2], 1, fur_light)
    return p.img


def sphinx_texture() -> Image.Image:
    fur = (208, 174, 112)
    fur_dark = (166, 134, 82)
    fur_light = (238, 214, 164)
    spot = (140, 110, 66)
    gold = (222, 176, 64)
    gold_light = (248, 214, 116)
    gold_dark = (160, 120, 40)
    lapis = (44, 88, 158)
    lapis_light = (76, 132, 204)
    skin = (226, 188, 140)
    skin_dark = (184, 142, 98)
    kohl = (34, 28, 26)
    lips = (152, 76, 74)
    p = TexturePainter(seed=31)

    body = p.box(
        0, 0, 14, 10, 20, fur,
        top=fur_dark, bottom=fur_light, back=fur,
    )
    for face_name in ("front", "back", "right", "left", "top"):
        rect = body[face_name]
        for _ in range(14):
            sx = p.rng.randrange(max(1, rect[2] - 1))
            sy = p.rng.randrange(max(1, rect[3] - 1))
            p.fill(rect, sx, sy, 2 if rect[2] > 2 else 1, 1, spot)
    for face_name in ("right", "left"):
        rect = body[face_name]
        p.fill(rect, 0, rect[3] - 2, rect[2], 2, fur_light)
        p.fill(rect, 0, 0, rect[2], 1, fur_dark)

    chest = p.box(69, 0, 12, 8, 5, fur, top=fur_dark, bottom=fur_light)
    chest_front = chest["front"]
    for y in range(4):
        for x in range(12):
            color = gold if (x // 2) % 2 == 0 else lapis
            p.paint(chest_front, x, y, color)
    p.fill(chest_front, 0, 4, 12, 1, gold_light)
    p.fill(chest_front, 0, 5, 12, 3, fur)
    p.fill(chest_front, 5, 5, 2, 2, gold)
    for side in ("right", "left"):
        rect = chest[side]
        p.fill(rect, 0, 0, rect[2], 4, gold)
        for y in range(1, 4, 2):
            p.fill(rect, 0, y, rect[2], 1, lapis)
        p.fill(rect, 0, 4, rect[2], 1, gold_light)

    head = p.box(0, 31, 8, 10, 8, skin, top=skin_dark, bottom=skin_dark)
    hf = head["front"]
    p.fill(hf, 0, 0, 8, 2, skin_dark)
    for x0 in (1, 5):
        p.fill(hf, x0, 3, 2, 2, kohl)
        p.paint(hf, x0, 4, (244, 244, 232))
        p.paint(hf, x0 + 1, 3, lapis)
        p.fill(hf, x0, 2, 2, 1, kohl)
    p.fill(hf, 3, 4, 2, 4, skin_dark)
    p.paint(hf, 3, 4, (244, 220, 178))
    p.fill(hf, 2, 8, 4, 1, lips)
    p.paint(hf, 3, 9, skin_dark)
    p.paint(hf, 4, 9, skin_dark)
    for side in ("right", "left"):
        rect = head[side]
        p.fill(rect, 0, 0, rect[2], 3, skin_dark)
        p.fill(rect, 0, 7, rect[2], 2, skin)

    nose = p.box(33, 31, 2, 3, 2, skin, top=skin_dark)
    p.fill(nose["front"], 0, 1, 2, 1, skin_dark)
    p.paint(nose["front"], 0, 0, (248, 226, 188))

    def stripes(rect: tuple[int, int, int, int], vertical: bool) -> None:
        w, h = rect[2], rect[3]
        for y in range(h):
            for x in range(w):
                if vertical:
                    color = lapis if (x // 2) % 2 else gold
                else:
                    color = lapis if (y // 2) % 2 else gold
                p.paint(rect, x, y, color)
        if vertical:
            p.fill(rect, 0, 0, w, 1, gold_light)
        else:
            p.fill(rect, 0, 0, w, 1, gold_light)

    nemes_top = p.box(42, 31, 10, 3, 10, gold, top=gold_light, bottom=gold_dark)
    for face_name, rect in nemes_top.items():
        stripes(rect, face_name in ("front", "back", "top", "bottom"))
    nemes_back = p.box(83, 31, 10, 10, 3, gold, top=gold_light, bottom=gold_dark)
    for face_name, rect in nemes_back.items():
        stripes(rect, face_name in ("front", "back", "right", "left"))
    nemes_side = p.box(0, 50, 2, 9, 8, gold, top=gold_light, bottom=gold_dark)
    for rect in nemes_side.values():
        stripes(rect, False)
    beard = p.box(21, 50, 2, 4, 2, lapis, top=gold_light)
    for rect in beard.values():
        stripes(rect, False)
    uraeus = p.box(30, 50, 2, 3, 2, gold, top=gold_light)
    p.paint(uraeus["front"], 0, 0, (208, 58, 48))
    p.paint(uraeus["front"], 1, 0, (208, 58, 48))
    p.fill(uraeus["front"], 0, 2, 2, 1, gold_dark)

    wing = p.box(
        39, 50, 14, 10, 3, gold,
        top=gold_light, bottom=gold_dark, back=gold_dark,
    )
    for face_name in ("front", "back", "right", "left", "top"):
        rect = wing[face_name]
        w, h = rect[2], rect[3]
        for y in range(h):
            for x in range(w):
                if face_name in ("front", "back"):
                    color = gold_light if (x // 2) % 2 else fur_light
                    if y > h - 3:
                        color = gold_dark
                    if y < 1:
                        color = lapis
                elif face_name in ("right", "left"):
                    color = gold if y % 3 else gold_dark
                else:
                    color = fur_light if (x // 2) % 2 else gold
                p.paint(rect, x, y, color)
    wing_tip = p.box(74, 50, 10, 8, 2, fur_light, top=gold_light, bottom=gold_dark)
    for face_name in ("front", "back", "right", "left", "top"):
        rect = wing_tip[face_name]
        w, h = rect[2], rect[3]
        for y in range(h):
            for x in range(w):
                color = gold_light if (x // 2) % 2 else fur_light
                if y > h - 2:
                    color = gold_dark
                p.paint(rect, x, y, color)

    front_leg = p.box(99, 50, 5, 9, 7, fur, top=fur_dark, bottom=fur_light)
    for rect in front_leg.values():
        for _ in range(5):
            p.paint(rect, p.rng.randrange(rect[2]), p.rng.randrange(rect[3]), spot)
    back_leg = p.box(0, 75, 7, 8, 8, fur, top=fur_dark, bottom=fur_light)
    for rect in back_leg.values():
        for _ in range(6):
            p.paint(rect, p.rng.randrange(rect[2]), p.rng.randrange(rect[3]), spot)
        p.fill(rect, 0, 0, rect[2], 1, fur_dark)
    paw = p.box(31, 75, 6, 3, 8, fur_light, top=fur, bottom=fur_dark)
    for face_name in ("front", "back"):
        rect = paw[face_name]
        for x in range(1, rect[2], 2):
            p.fill(rect, x, rect[3] - 2, 1, 2, (92, 68, 42))

    tail = p.box(60, 75, 3, 3, 11, fur, top=fur_dark, bottom=fur_light)
    for rect in tail.values():
        for _ in range(6):
            p.paint(rect, p.rng.randrange(rect[2]), p.rng.randrange(rect[3]), spot)
    tuft = p.box(89, 75, 4, 4, 4, gold_dark, top=gold, bottom=gold_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = tuft[face_name]
        p.fill(rect, 0, 1, rect[2], 1, gold)
        p.fill(rect, 0, 3, rect[2], 1, gold_light)
    return p.img


def kitsune_texture() -> Image.Image:
    fur = (242, 238, 230)
    fur_cream = (250, 246, 236)
    fur_grey = (212, 206, 198)
    fur_shadow = (188, 182, 174)
    red = (190, 58, 52)
    red_dark = (140, 38, 36)
    red_light = (224, 96, 82)
    pink = (234, 150, 156)
    gold = (230, 180, 72)
    gold_light = (252, 222, 126)
    gold_dark = (166, 122, 42)
    teal = (70, 196, 176)
    teal_light = (176, 244, 228)
    dark = (48, 42, 40)
    p = TexturePainter(seed=41)

    body = p.box(
        0, 0, 8, 8, 16, fur,
        top=fur_cream, bottom=fur_grey, back=fur_cream,
    )
    for face_name in ("front", "back", "right", "left"):
        rect = body[face_name]
        w, h = rect[2], rect[3]
        p.fill(rect, 0, 0, w, 2, fur_cream)
        p.fill(rect, 0, h - 2, w, 2, fur_grey)
        if face_name in ("right", "left"):
            p.fill(rect, 2, 2, 3, 1, red)
            p.fill(rect, 3, 3, 1, 2, red_dark)
            p.fill(rect, 10, 2, 3, 1, red)
            p.fill(rect, 11, 3, 1, 2, red_dark)
        for x in range(0, w, 5):
            p.fill(rect, x, 2, 1, h - 4, fur_shadow)
    top = body["top"]
    p.fill(top, 0, 0, 8, 16, fur_cream)
    p.fill(top, 0, 0, 1, 16, fur_grey)
    p.fill(top, 7, 0, 1, 16, fur_grey)
    p.fill(top, 3, 4, 2, 6, red)
    p.fill(top, 3, 11, 2, 3, red_dark)

    ruff = p.box(49, 0, 7, 5, 5, fur_cream, top=fur, bottom=fur_grey)
    for face_name in ("front", "back", "right", "left"):
        rect = ruff[face_name]
        for x in range(0, rect[2], 3):
            p.fill(rect, x, 1, 1, rect[3] - 1, fur_shadow)
        p.fill(rect, 0, rect[3] - 1, rect[2], 1, fur_grey)

    head = p.box(74, 0, 8, 7, 8, fur, top=fur_cream, bottom=fur_grey, back=fur_cream)
    hf = head["front"]
    p.fill(hf, 0, 0, 8, 1, fur_cream)
    p.fill(hf, 3, 1, 2, 1, red)
    for x0 in (1, 5):
        p.fill(hf, x0, 3, 2, 1, dark)
        p.paint(hf, x0, 4, teal_light)
        p.paint(hf, x0 + 1, 4, teal)
    p.fill(hf, 0, 4, 1, 1, red)
    p.fill(hf, 7, 4, 1, 1, red)
    p.paint(hf, 2, 2, red_light)
    p.paint(hf, 5, 2, red_light)
    p.fill(hf, 0, 5, 8, 2, fur_grey)
    p.fill(hf, 0, 6, 8, 1, fur_cream)
    for side in ("right", "left"):
        rect = head[side]
        p.fill(rect, 0, 2, rect[2], 1, red)
        p.fill(rect, 1, 3, 2, 1, red_dark)
        p.fill(rect, 0, 5, rect[2], 2, fur_grey)
    p.fill(head["back"], 0, 0, 8, 1, fur_cream)
    p.fill(head["back"], 3, 2, 2, 3, red)

    snout = p.box(107, 0, 3, 3, 4, fur_cream, top=fur, bottom=fur_grey)
    sf = snout["front"]
    p.fill(sf, 0, 0, 3, 1, fur_cream)
    p.paint(sf, 1, 0, dark)
    p.paint(sf, 0, 1, dark)
    p.paint(sf, 2, 1, dark)
    p.fill(sf, 1, 2, 1, 1, pink)
    p.paint(sf, 0, 2, fur_grey)
    p.paint(sf, 2, 2, fur_grey)
    for rect in snout.values():
        pass

    ear = p.box(0, 25, 2, 5, 2, fur, top=red)
    for face_name, rect in ear.items():
        p.fill(rect, 0, 0, rect[2], 2, red)
        if face_name in ("front", "back"):
            p.fill(rect, 0, 2, rect[2], 3, pink)
        else:
            p.fill(rect, 0, 2, rect[2], 1, fur_cream)

    leg = p.box(9, 25, 3, 10, 3, fur, top=fur_shadow, bottom=red_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = leg[face_name]
        p.fill(rect, 0, 0, 3, 1, fur_shadow)
        p.fill(rect, 0, 2, 3, 1, fur_grey)
        p.fill(rect, 0, 8, 3, 2, red)
        p.fill(rect, 0, 9, 3, 1, red_dark)
    paw = p.box(22, 25, 4, 2, 5, red, top=red_light, bottom=red_dark)
    for face_name in ("front", "back"):
        rect = paw[face_name]
        for x in range(1, rect[2], 2):
            p.fill(rect, x, rect[3] - 1, 1, 1, dark)

    tail = p.box(41, 25, 3, 10, 3, fur, top=red, bottom=fur_grey)
    for face_name in ("front", "back", "right", "left"):
        rect = tail[face_name]
        w, h = rect[2], rect[3]
        for y in range(h):
            if y < 2:
                color = red
            elif y < 4:
                color = red_light
            elif y < 6:
                color = pink
            elif y < 8:
                color = fur_cream
            else:
                color = fur
            p.fill(rect, 0, y, w, 1, color)
        for x in range(0, w, 2):
            p.fill(rect, x, 4, 1, 4, fur_shadow)
    tail_tip = p.box(54, 25, 3, 5, 3, red, top=red_light, bottom=red_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = tail_tip[face_name]
        p.fill(rect, 0, 0, rect[2], 1, red_light)
        p.fill(rect, 0, rect[3] - 1, rect[2], 1, red_dark)
        p.fill(rect, 1, 2, 1, 1, pink)

    collar = p.box(67, 25, 7, 2, 6, red, top=red_light, bottom=red_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = collar[face_name]
        p.fill(rect, 0, 0, rect[2], 1, gold)
        p.fill(rect, 0, 1, rect[2], 1, red_dark)
    bell = p.box(94, 25, 3, 3, 3, gold, top=gold_light, bottom=gold_dark)
    for face_name in ("front", "back", "right", "left"):
        rect = bell[face_name]
        p.fill(rect, 0, 0, 3, 1, gold_dark)
        p.fill(rect, 1, 1, 1, 1, gold_light)
        p.fill(rect, 1, 2, 1, 1, dark)
    return p.img


def profession_texture(robe: tuple[int, int, int], trim: tuple[int, int, int], skin: tuple[int, int, int]) -> Image.Image:
    """A 64x64 villager profession skin in the culture colours."""
    img = Image.new("RGBA", (64, 64), skin + (255,))
    d = ImageDraw.Draw(img)
    # Head band, face and brow.
    d.rectangle((0, 0, 32, 8), fill=trim + (255,))
    d.rectangle((4, 8, 28, 30), fill=skin + (255,))
    d.rectangle((8, 14, 12, 17), fill=(255, 255, 255, 255))
    d.rectangle((20, 14, 24, 17), fill=(255, 255, 255, 255))
    d.rectangle((10, 15, 11, 16), fill=(40, 40, 60, 255))
    d.rectangle((21, 15, 22, 16), fill=(40, 40, 60, 255))
    d.rectangle((14, 22, 18, 26), fill=trim + (255,))
    # Body and robe.
    d.rectangle((32, 8, 63, 31), fill=robe + (255,))
    d.rectangle((36, 12, 59, 20), fill=trim + (255,))
    d.rectangle((44, 12, 51, 31), fill=robe + (255,))
    # Arms and legs.
    d.rectangle((0, 32, 31, 63), fill=robe + (255,))
    d.rectangle((32, 32, 63, 63), fill=robe + (255,))
    d.rectangle((0, 52, 31, 63), fill=trim + (255,))
    d.rectangle((32, 52, 63, 63), fill=trim + (255,))
    return img


def make_icon() -> Image.Image:
    img = Image.new("RGBA", (400, 400), (28, 36, 58, 255))
    d = ImageDraw.Draw(img)
    # Sky bands and sun.
    for y in range(0, 260):
        t = y / 260
        d.line((0, y, 400, y), fill=(int(40 + 90 * t), int(58 + 70 * t), int(96 + 50 * t), 255))
    d.ellipse((262, 40, 338, 116), fill=(255, 214, 120, 255))
    d.ellipse((274, 52, 326, 104), fill=(255, 236, 170, 255))
    # Distant hills.
    d.polygon([(0, 260), (110, 190), (210, 250), (310, 180), (400, 250), (400, 400), (0, 400)], fill=(52, 78, 74, 255))
    d.polygon([(0, 300), (140, 240), (260, 300), (400, 250), (400, 400), (0, 400)], fill=(38, 60, 56, 255))
    # Four culture roofs around a plaza.
    roofs = [
        (36, 246, 120, 120, (78, 138, 214)),
        (280, 246, 120, 120, (110, 72, 44)),
        (36, 330, 120, 90, (224, 150, 62)),
        (280, 330, 120, 90, (186, 66, 62)),
    ]
    for x, y, w, h, color in roofs:
        d.polygon([(x - 12, y + 34), (x + w // 2, y), (x + w + 12, y + 34)], fill=color, outline=(20, 22, 32, 255))
        d.rectangle((x + 10, y + 34, x + w - 10, y + h), fill=(232, 224, 208, 255), outline=(20, 22, 32, 255))
        d.rectangle((x + w // 2 - 10, y + h - 34, x + w // 2 + 10, y + h), fill=(74, 52, 34, 255))
        d.rectangle((x + 22, y + 48, x + 42, y + 66), fill=(96, 150, 190, 255), outline=(20, 22, 32, 255))
        d.rectangle((x + w - 42, y + 48, x + w - 22, y + 66), fill=(96, 150, 190, 255), outline=(20, 22, 32, 255))
    # Central mythic creature eyes and horns.
    d.polygon([(160, 300), (176, 214), (200, 268), (224, 214), (240, 300)], fill=(238, 196, 96, 255), outline=(20, 22, 32, 255))
    d.ellipse((176, 280, 224, 336), fill=(54, 42, 66, 255), outline=(20, 22, 32, 255))
    d.ellipse((186, 296, 196, 308), fill=(255, 228, 120, 255))
    d.ellipse((204, 296, 214, 308), fill=(255, 228, 120, 255))
    # Name band.
    d.rectangle((0, 352, 400, 400), fill=(20, 22, 32, 255))
    d.text((22, 366), "MYTHIC VILLAGES", fill=(246, 226, 170, 255))
    return img


def main() -> None:
    # Named culture items.
    names = {
        "drachma": coin_texture((232, 196, 90), (120, 84, 30)),
        "hoplite_spear": sword_texture((200, 210, 220), (86, 132, 210)),
        "minotaur_horn": horn_texture((230, 220, 200), (150, 110, 70)),
        "silver_arm_ring": coin_texture((196, 208, 220), (80, 96, 120)),
        "bearded_axe": axe_texture((176, 186, 196), (110, 72, 44)),
        "fenrir_fang": fang_texture((236, 232, 220)),
        "scarab_talisman": talisman_texture((40, 130, 118)),
        "khopesh": sword_texture((224, 186, 92), (150, 90, 40), curved=True),
        "sphinx_riddle_stone": stone_texture((206, 176, 118), (150, 96, 40)),
        "koban": coin_texture((232, 178, 66), (110, 70, 30)),
        "katana": sword_texture((226, 232, 240), (170, 50, 50), curved=True),
        "kitsune_tail": tail_texture((236, 224, 214), (240, 170, 80)),
        "minotaur_spawn_egg": spawn_egg_texture((110, 72, 54), (232, 196, 90)),
        "fenrir_spawn_egg": spawn_egg_texture((88, 98, 112), (206, 216, 226)),
        "sphinx_spawn_egg": spawn_egg_texture((214, 180, 110), (54, 138, 126)),
        "kitsune_spawn_egg": spawn_egg_texture((232, 222, 210), (196, 76, 62)),
    }
    for name, img in names.items():
        save(img, ASSETS, "textures", "item", f"{name}.png")

    stalls = {
        "hellenic": ((242, 238, 224), (78, 138, 214), True),
        "norse": ((112, 78, 52), (186, 156, 112), False),
        "egyptian": ((214, 180, 110), (206, 108, 48), True),
        "japanese": ((236, 230, 220), (186, 66, 62), True),
    }
    for culture, (primary, accent, stripe) in stalls.items():
        save(stall_texture(primary, accent, stripe), ASSETS, "textures", "block", f"{culture}_stall.png")

    entities = {
        "minotaur": minotaur_texture,
        "fenrir": fenrir_texture,
        "sphinx": sphinx_texture,
        "kitsune": kitsune_texture,
    }
    for name, builder in entities.items():
        save(builder(), ASSETS, "textures", "entity", f"{name}.png")

    professions = {
        "hellenic": ((86, 132, 210), (232, 196, 90), (236, 200, 170)),
        "norse": ((108, 76, 52), (190, 204, 214), (236, 200, 170)),
        "egyptian": ((60, 140, 130), (228, 170, 54), (224, 184, 140)),
        "japanese": ((186, 66, 62), (236, 226, 214), (236, 200, 170)),
    }
    for culture, (robe, trim, skin) in professions.items():
        save(
            profession_texture(robe, trim, skin),
            ASSETS,
            "textures",
            "entity",
            "villager",
            "profession",
            f"{culture}.png",
        )

    icon = make_icon()
    save(icon, MEDIA, "icon-400.png")
    save(icon.resize((128, 128), Image.Resampling.NEAREST), ASSETS, "icon.png")

    # Block models, blockstates and item models.
    import json

    def write_json(path: str, obj: dict) -> None:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w") as handle:
            json.dump(obj, handle, indent=2)
            handle.write("\n")

    for culture in stalls:
        write_json(
            os.path.join(ASSETS, "blockstates", f"{culture}_stall.json"),
            {"variants": {"": {"model": f"mythicvillages:block/{culture}_stall"}}},
        )
        write_json(
            os.path.join(ASSETS, "models", "block", f"{culture}_stall.json"),
            {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"mythicvillages:block/{culture}_stall"},
            },
        )
        write_json(
            os.path.join(ASSETS, "models", "item", f"{culture}_stall.json"),
            {"parent": f"mythicvillages:block/{culture}_stall"},
        )
    for name in names:
        write_json(
            os.path.join(ASSETS, "models", "item", f"{name}.json"),
            {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"mythicvillages:item/{name}"},
            },
        )


if __name__ == "__main__":
    main()
