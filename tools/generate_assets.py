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


Color = tuple[int, int, int]


def box_faces(u: int, v: int, w: int, h: int, d: int) -> dict[str, tuple[int, int, int, int]]:
    """Pixel rectangles (x, y, width, height) of a Minecraft box's six faces in a skin."""
    return {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "left": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "right": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }


class Skin:
    """A 64x64 entity skin painted face by face, so every model box has its own pixels."""

    def __init__(self, seed: int) -> None:
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.rng = random.Random(seed)

    def box(self, u: int, v: int, w: int, h: int, d: int, base: Color, dark: Color, light: Color) -> dict:
        """Fill a box with speckled fur: mostly base, some dark and light pixels, dark seams."""
        faces = box_faces(u, v, w, h, d)
        for name, (x, y, fw, fh) in faces.items():
            for py in range(fh):
                for px in range(fw):
                    roll = self.rng.random()
                    colour = dark if roll < 0.18 else light if roll > 0.9 else base
                    if name == "top" or (name == "front" and py == 0):
                        colour = light if roll > 0.5 else base
                    if name == "bottom" or py == fh - 1 and name in ("left", "front", "right", "back"):
                        colour = dark if roll < 0.7 else base
                    self.img.putpixel((x + px, y + py), colour + (255,))
        return faces

    def dot(self, face: tuple[int, int, int, int], px: int, py: int, colour: Color) -> None:
        x, y, fw, fh = face
        if 0 <= px < fw and 0 <= py < fh:
            self.img.putpixel((x + px, y + py), colour + (255,))

    def rect(self, face: tuple[int, int, int, int], x0: int, y0: int, x1: int, y1: int, colour: Color) -> None:
        for py in range(y0, y1 + 1):
            for px in range(x0, x1 + 1):
                self.dot(face, px, py, colour)


WHITE: Color = (244, 244, 240)
PUPIL: Color = (24, 20, 28)


def minotaur_texture() -> Image.Image:
    fur, dark, light = (118, 76, 56), (84, 52, 40), (146, 98, 72)
    skin = Skin(11)
    head = skin.box(0, 0, 10, 10, 10, fur, dark, light)
    front = head["front"]
    for ex in (2, 6):
        skin.rect(front, ex, 4, ex + 1, 4, WHITE)
        skin.dot(front, ex + 1, 4, (214, 56, 40))
        skin.rect(front, ex - 1, 3, ex + 2, 3, dark)
    skin.rect(front, 2, 6, 7, 9, (190, 142, 108))
    skin.rect(front, 3, 8, 3, 8, PUPIL)
    skin.rect(front, 6, 8, 6, 8, PUPIL)
    skin.rect(front, 4, 9, 5, 9, (150, 104, 80))
    skin.box(40, 0, 5, 2, 2, (236, 226, 196), (190, 170, 130), (250, 244, 224))
    body = skin.box(0, 20, 14, 14, 8, fur, dark, light)
    skin.rect(body["front"], 3, 0, 10, 5, (146, 98, 72))
    skin.rect(body["front"], 0, 11, 13, 13, (74, 52, 36))
    skin.rect(body["front"], 6, 11, 7, 13, (232, 196, 90))
    skin.box(0, 42, 5, 16, 5, fur, dark, light)
    skin.box(20, 42, 5, 14, 5, fur, dark, light)
    return skin.img


def quadruped_skin(
    seed: int,
    fur: Color,
    dark: Color,
    light: Color,
    eye: Color,
    nose: Color,
    body_size: tuple[int, int, int],
    tail_tip: Color,
    sphinx: bool = False,
) -> Image.Image:
    skin = Skin(seed)
    head = skin.box(0, 0, 8, 8, 8, fur, dark, light)
    front = head["front"]
    for ex in (1, 5):
        skin.rect(front, ex, 3, ex + 1, 3, WHITE)
        skin.dot(front, ex if ex == 1 else ex + 1, 3, eye)
        skin.dot(front, ex, 2, dark)
        skin.dot(front, ex + 1, 2, dark)
    skin.rect(front, 2, 5, 5, 7, light)
    skin.rect(front, 3, 5, 4, 5, nose)
    skin.dot(front, 2, 7, dark)
    skin.dot(front, 5, 7, dark)
    skin.box(32, 0, 2, 4, 2, fur, dark, light)
    cloth = skin.box(40, 0, 10, 10, 2, (230, 184, 70), (60, 120, 160), (250, 224, 130))
    for stripe in range(1, 10, 2):
        skin.rect(cloth["front"], 0, stripe, 9, stripe, (60, 120, 160))
        skin.rect(cloth["back"], 0, stripe, 9, stripe, (60, 120, 160))
    skin.box(0, 16, 4, 8, 4, fur, dark, light)
    tail = skin.box(16, 16, 3, 10, 3, fur, dark, light)
    for face in ("front", "back", "left", "right"):
        _, _, _, fh = tail[face]
        skin.rect(tail[face], 0, fh - 3, 2, fh - 1, tail_tip)
    wing = skin.box(36, 12, 2, 12, 12, (232, 214, 170), (150, 112, 60), (250, 240, 214))
    for feather in range(2, 12, 3):
        skin.rect(wing["left"], 0, feather, 11, feather, (150, 112, 60))
        skin.rect(wing["right"], 0, feather, 11, feather, (150, 112, 60))
    bw, bh, bl = body_size
    body = skin.box(0, 36, bw, bh, bl, fur, dark, light)
    skin.rect(body["bottom"], 0, 0, bw - 1, bl - 1, light)
    skin.rect(body["right"], 0, bh - 2, bl - 1, bh - 1, light)
    skin.rect(body["left"], 0, bh - 2, bl - 1, bh - 1, light)
    if sphinx:
        skin.rect(body["top"], 0, 0, bw - 1, 1, (60, 120, 160))
    return skin.img


def entity_textures() -> dict[str, Image.Image]:
    return {
        "minotaur": minotaur_texture(),
        "fenrir": quadruped_skin(
            21, (88, 96, 112), (60, 66, 80), (130, 140, 156), (150, 220, 255), PUPIL, (10, 8, 16), (226, 232, 240)
        ),
        "sphinx": quadruped_skin(
            31, (214, 180, 110), (176, 140, 80), (238, 214, 160), (255, 200, 60), (140, 96, 60), (12, 9, 18), (60, 140, 130), True
        ),
        "kitsune": quadruped_skin(
            41, (236, 142, 70), (196, 100, 50), (252, 200, 140), (86, 200, 160), PUPIL, (10, 8, 16), (250, 246, 240)
        ),
    }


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


ICON_PALETTE = {
    ".": (40, 52, 74),
    "K": (30, 20, 20),
    "H": (236, 226, 196),
    "h": (190, 170, 130),
    "B": (130, 84, 60),
    "b": (96, 60, 44),
    "L": (190, 142, 108),
    "W": (244, 244, 240),
    "E": (214, 56, 40),
    "N": (60, 36, 30),
}

# The Minotaur guardian's face, drawn by hand one pixel at a time on a 16x16 grid.
ICON_ROWS = [
    "................",
    "..HH........HH..",
    ".HHhK......KhHH.",
    ".HhK.KKKKKK.KhH.",
    "..K.KBBBBBBK.K..",
    "....KBBBBBBK....",
    "...KKBBBBBBKK...",
    "...KBWWBBWWBK...",
    "...KBWEBBEWBK...",
    "...KBBBBBBBBK...",
    "...KbLLLLLLbK...",
    "....KLNLLNLK....",
    "....KLLLLLLK....",
    ".....KLLLLK.....",
    "......KKKK......",
    "................",
]


def make_icon() -> Image.Image:
    """The guardian face at its native 16x16, on a flat background."""
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(ICON_ROWS):
        assert len(row) == 16, row
        for x, key in enumerate(row):
            img.putpixel((x, y), ICON_PALETTE[key] + (255,))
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

    for name, img in entity_textures().items():
        save(img, ASSETS, "textures", "entity", f"{name}.png")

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
    save(icon.resize((400, 400), Image.Resampling.NEAREST), MEDIA, "icon-400.png")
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
