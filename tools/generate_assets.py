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


def entity_texture(
    body: tuple[int, int, int],
    belly: tuple[int, int, int],
    accent: tuple[int, int, int],
    eye: tuple[int, int, int],
) -> Image.Image:
    """A 64x64 skin with distinct colour bands for head, torso, limbs and face."""
    img = Image.new("RGBA", (64, 64), body + (255,))
    d = ImageDraw.Draw(img)
    # Head region (top-left 32x32): face, eyes, accent markings.
    d.rectangle((4, 8, 30, 30), fill=body + (255,))
    d.rectangle((8, 14, 26, 28), fill=belly + (255,))
    d.rectangle((10, 16, 14, 21), fill=(255, 255, 255, 255))
    d.rectangle((20, 16, 24, 21), fill=(255, 255, 255, 255))
    d.rectangle((12, 18, 13, 20), fill=eye + (255,))
    d.rectangle((21, 18, 22, 20), fill=eye + (255,))
    d.rectangle((15, 24, 19, 26), fill=accent + (255,))
    d.rectangle((6, 4, 28, 8), fill=accent + (255,))
    # Torso region, limbs and legs get bands and grain.
    d.rectangle((32, 8, 63, 31), fill=body + (255,))
    d.rectangle((36, 12, 59, 24), fill=belly + (255,))
    d.rectangle((32, 8, 63, 11), fill=accent + (255,))
    d.rectangle((0, 32, 31, 63), fill=body + (255,))
    d.rectangle((32, 32, 63, 63), fill=belly + (255,))
    rng = random.Random(sum(body) + sum(accent))
    for _ in range(120):
        x = rng.randrange(64)
        y = rng.randrange(32, 64)
        shade = accent if rng.random() < 0.35 else body
        img.putpixel((x, y), shade + (255,))
    return img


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
        "minotaur": ((112, 74, 56), (164, 118, 88), (232, 196, 90), (255, 210, 70)),
        "fenrir": ((82, 92, 108), (140, 150, 164), (40, 46, 58), (190, 230, 255)),
        "sphinx": ((214, 180, 110), (238, 214, 160), (60, 140, 130), (255, 220, 90)),
        "kitsune": ((232, 220, 206), (246, 240, 232), (196, 76, 62), (86, 190, 160)),
    }
    for name, (body, belly, accent, eye) in entities.items():
        save(
            entity_texture(body, belly, accent, eye),
            ASSETS,
            "textures",
            "entity",
            f"{name}.png",
        )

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
