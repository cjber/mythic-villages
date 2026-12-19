#!/usr/bin/env python3
"""Generates the village templates, template pools and structure data.

Every culture has its own jigsaw village: two start layouts with a landmark,
market place and guardian plinth, terrain matching streets, and a pool of
several building types. Run from the repository root:
    python3 tools/generate_structures.py
"""

from __future__ import annotations

import copy
import gzip
import json
import os
import struct
from typing import Any

DATA_VERSION = 3955  # Minecraft 1.21.1
START_SIZE = 31
AIR = "minecraft:air"
VOID = "minecraft:structure_void"
ROT_FACING = {
    0: {"north": "north", "east": "east", "south": "south", "west": "west", "up": "up", "down": "down"},
    1: {"north": "east", "east": "south", "south": "west", "west": "north", "up": "up", "down": "down"},
    2: {"north": "south", "east": "west", "south": "north", "west": "east", "up": "up", "down": "down"},
    3: {"north": "west", "east": "north", "south": "east", "west": "south", "up": "up", "down": "down"},
}

TAG_END = 0
TAG_BYTE = 1
TAG_INT = 3
TAG_FLOAT = 5
TAG_DOUBLE = 6
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10

PALETTES = {
    "hellenic": {
        "base": "minecraft:polished_andesite",
        "floor": "minecraft:smooth_quartz",
        "path": "minecraft:stone_bricks",
        "wall": "minecraft:quartz_block",
        "trim": "minecraft:chiseled_quartz_block",
        "pillar": "minecraft:quartz_pillar",
        "roof": "minecraft:prismarine_bricks",
        "roof_stair": "minecraft:prismarine_brick_stairs",
        "roof_slab": "minecraft:prismarine_brick_slab",
        "accent": "minecraft:light_blue_terracotta",
        "band": "minecraft:blue_terracotta",
        "gold": "minecraft:gold_block",
        "light": "minecraft:sea_lantern",
        "plant": "minecraft:potted_blue_orchid",
        "window": "minecraft:light_blue_stained_glass",
        "chest_facing": "west",
        "creature": "mythicvillages:minotaur",
        "villager_type": "minecraft:plains",
    },
    "norse": {
        "base": "minecraft:cobblestone",
        "floor": "minecraft:stone_bricks",
        "path": "minecraft:stone_bricks",
        "wall": "minecraft:spruce_planks",
        "trim": "minecraft:dark_oak_log",
        "pillar": "minecraft:stripped_spruce_log",
        "roof": "minecraft:dark_oak_planks",
        "roof_stair": "minecraft:dark_oak_stairs",
        "roof_slab": "minecraft:dark_oak_slab",
        "turf": "minecraft:moss_block",
        "turf_alt": "minecraft:grass_block",
        "accent": "minecraft:spruce_log",
        "band": "minecraft:spruce_planks",
        "gold": "minecraft:gold_block",
        "light": "minecraft:lantern",
        "plant": "minecraft:potted_fern",
        "window": "minecraft:glass",
        "chest_facing": "west",
        "creature": "mythicvillages:fenrir",
        "villager_type": "minecraft:taiga",
    },
    "egyptian": {
        "base": "minecraft:mud_bricks",
        "floor": "minecraft:smooth_sandstone",
        "path": "minecraft:sandstone",
        "wall": "minecraft:mud_bricks",
        "trim": "minecraft:cut_sandstone",
        "pillar": "minecraft:chiseled_sandstone",
        "roof": "minecraft:sandstone",
        "roof_slab": "minecraft:sandstone_slab",
        "roof_stair": "minecraft:sandstone_stairs",
        "accent": "minecraft:orange_terracotta",
        "band": "minecraft:red_sandstone",
        "gold": "minecraft:gold_block",
        "light": "minecraft:torch",
        "plant": "minecraft:potted_dead_bush",
        "window": "minecraft:glass",
        "chest_facing": "west",
        "creature": "mythicvillages:sphinx",
        "villager_type": "minecraft:desert",
    },
    "japanese": {
        "base": "minecraft:polished_andesite",
        "floor": "minecraft:cherry_planks",
        "path": "minecraft:gravel",
        "wall": "minecraft:white_terracotta",
        "trim": "minecraft:dark_oak_log",
        "pillar": "minecraft:dark_oak_log",
        "roof": "minecraft:deepslate_tiles",
        "roof_stair": "minecraft:deepslate_tile_stairs",
        "roof_slab": "minecraft:deepslate_tile_slab",
        "accent": "minecraft:red_terracotta",
        "band": "minecraft:cherry_planks",
        "gold": "minecraft:gold_block",
        "light": "minecraft:lantern",
        "plant": "minecraft:potted_cherry_sapling",
        "window": "minecraft:white_stained_glass",
        "chest_facing": "west",
        "creature": "mythicvillages:kitsune",
        "villager_type": "minecraft:plains",
    },
}


def state(name: str, **props: str) -> str:
    if not props:
        return name
    pairs = ",".join(f"{key}={props[key]}" for key in sorted(props))
    return f"{name}[{pairs}]"


def parse_state(text: str) -> tuple[str, dict[str, str]]:
    if "[" not in text:
        return text, {}
    name, rest = text[:-1].split("[", 1)
    props: dict[str, str] = {}
    for pair in rest.split(","):
        key, value = pair.split("=", 1)
        props[key] = value
    return name, props


def stair(block: str, facing: str, half: str | None = None) -> str:
    props = {"facing": facing}
    if half:
        props["half"] = half
    return state(block, **props)


def slab(block: str, half: str | None = None) -> str:
    return state(block, type=half) if half else block


def rotate_state(text: str, rot: int) -> str:
    rot %= 4
    if rot == 0:
        return text
    name, props = parse_state(text)
    if "orientation" in props:
        raise ValueError("stamped pieces must not contain jigsaw blocks")
    if "facing" in props:
        props["facing"] = ROT_FACING[rot][props["facing"]]
    if "axis" in props and rot % 2 == 1:
        props["axis"] = {"x": "z", "z": "x"}.get(props["axis"], props["axis"])
    if "shape" in props and rot % 2 == 1:
        shape = props["shape"]
        if shape == "outer_left":
            props["shape"] = "outer_right"
        elif shape == "outer_right":
            props["shape"] = "outer_left"
        elif shape == "inner_left":
            props["shape"] = "inner_right"
        elif shape == "inner_right":
            props["shape"] = "inner_left"
    return state(name, **props) if props else name


class Piece:
    def __init__(self, width: int, depth: int, height: int = 24):
        self.width = width
        self.depth = depth
        self.height = height
        self.blocks: dict[tuple[int, int, int], str] = {}
        self.block_entities: dict[tuple[int, int, int], dict[str, str]] = {}
        self.entities: list[dict[str, Any]] = []

    def put(self, x: int, y: int, z: int, block: str) -> None:
        if not (0 <= x < self.width and 0 <= y < self.height and 0 <= z < self.depth):
            raise ValueError(
                f"block {block} at {x},{y},{z} outside {self.width}x{self.height}x{self.depth}"
            )
        self.blocks[(x, y, z)] = block

    def fill(self, x0: int, y0: int, z0: int, x1: int, y1: int, z1: int, block: str) -> None:
        xa, xb = sorted((x0, x1))
        ya, yb = sorted((y0, y1))
        za, zb = sorted((z0, z1))
        for x in range(xa, xb + 1):
            for y in range(ya, yb + 1):
                for z in range(za, zb + 1):
                    self.put(x, y, z, block)

    def carve(self, x0: int, y0: int, z0: int, x1: int, y1: int, z1: int) -> None:
        self.fill(x0, y0, z0, x1, y1, z1, AIR)

    def chest(self, x: int, y: int, z: int, culture: str, palette: dict[str, str]) -> None:
        self.put(x, y, z, state("minecraft:chest", facing=palette["chest_facing"]))
        self.block_entities[(x, y, z)] = {
            "id": "minecraft:chest",
            "LootTable": f"mythicvillages:chests/{culture}",
        }

    def jigsaw(
        self,
        x: int,
        y: int,
        z: int,
        orientation: str,
        name: str,
        target: str,
        pool: str,
        final_state: str,
        joint: str = "aligned",
    ) -> None:
        self.put(x, y, z, state("minecraft:jigsaw", orientation=orientation))
        self.block_entities[(x, y, z)] = {
            "id": "minecraft:jigsaw",
            "name": name,
            "target": target,
            "pool": pool,
            "final_state": final_state,
            "joint": joint,
        }

    def trimmed(self) -> Piece:
        highest = 0
        for _, y, _ in self.blocks:
            highest = max(highest, y)
        for entity in self.entities:
            highest = max(highest, int(entity["pos"][1]))
        copy_piece = Piece(self.width, self.depth, max(1, highest + 1))
        copy_piece.blocks = dict(self.blocks)
        copy_piece.block_entities = copy.deepcopy(self.block_entities)
        copy_piece.entities = copy.deepcopy(self.entities)
        return copy_piece


def rotated(piece: Piece, rot: int) -> Piece:
    rot %= 4
    if rot == 0:
        return piece
    width, depth = (piece.depth, piece.width) if rot % 2 == 1 else (piece.width, piece.depth)
    result = Piece(width, depth, piece.height)
    for (x, y, z), block in piece.blocks.items():
        if rot == 1:
            nx, nz = piece.depth - 1 - z, x
        elif rot == 2:
            nx, nz = piece.width - 1 - x, piece.depth - 1 - z
        else:
            nx, nz = z, piece.width - 1 - x
        result.blocks[(nx, y, nz)] = rotate_state(block, rot)
    for (x, y, z), nbt in piece.block_entities.items():
        if rot == 1:
            nx, nz = piece.depth - 1 - z, x
        elif rot == 2:
            nx, nz = piece.width - 1 - x, piece.depth - 1 - z
        else:
            nx, nz = z, piece.width - 1 - x
        result.block_entities[(nx, y, nz)] = copy.deepcopy(nbt)
    for entity in piece.entities:
        x, y, z = entity["pos"]
        if rot == 1:
            nx, nz = piece.depth - z, x
        elif rot == 2:
            nx, nz = piece.width - x, piece.depth - z
        else:
            nx, nz = z, piece.width - x
        moved = copy.deepcopy(entity)
        moved["pos"] = (nx, y, nz)
        moved["blockPos"] = (int(nx), int(y), int(nz))
        result.entities.append(moved)
    return result


def stamp(target: Piece, child: Piece, ox: int, oz: int, rot: int = 0) -> Piece:
    placed = rotated(child, rot)
    for (x, y, z), block in placed.blocks.items():
        target.put(ox + x, y, oz + z, block)
    for (x, y, z), nbt in placed.block_entities.items():
        target.block_entities[(ox + x, y, oz + z)] = nbt
    for entity in placed.entities:
        x, y, z = entity["pos"]
        moved = copy.deepcopy(entity)
        moved["pos"] = (ox + x, y, oz + z)
        moved["blockPos"] = (int(ox + x), int(y), int(oz + z))
        target.entities.append(moved)
    return placed


def shell(
    piece: Piece,
    x0: int,
    z0: int,
    x1: int,
    z1: int,
    y0: int,
    y1: int,
    wall: str,
    corner: str | None = None,
    floor: str | None = None,
) -> None:
    if floor:
        piece.fill(x0, 0, z0, x1, 0, z1, floor)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                if not edge:
                    continue
                corner_block = x in (x0, x1) and z in (z0, z1)
                piece.put(x, y, z, corner if corner_block and corner else wall)
    piece.carve(x0 + 1, y0, z0 + 1, x1 - 1, y1, z1 - 1)


def gable_roof(
    piece: Piece,
    x0: int,
    z0: int,
    x1: int,
    z1: int,
    base_y: int,
    roof: str,
    roof_stair: str,
    axis: str = "z",
    ridge: str | None = None,
) -> int:
    """Builds a pitched roof; returns the top y of the roof ridge."""
    if axis == "z":
        span0, span1 = x0, x1
        y = base_y
        i = 0
        while span0 + i <= span1 - i:
            yy = base_y + i
            lo = span0 + i
            hi = span1 - i
            for z in range(z0, z1 + 1):
                if lo == hi:
                    piece.put(lo, yy, z, ridge if ridge else roof)
                else:
                    piece.put(lo, yy, z, stair(roof_stair, "east"))
                    piece.put(hi, yy, z, stair(roof_stair, "west"))
                    for x in range(lo + 1, hi):
                        piece.put(x, yy, z, roof)
            y = yy
            i += 1
        return y
    span0, span1 = z0, z1
    y = base_y
    i = 0
    while span0 + i <= span1 - i:
        yy = base_y + i
        lo = span0 + i
        hi = span1 - i
        for x in range(x0, x1 + 1):
            if lo == hi:
                piece.put(x, yy, lo, ridge if ridge else roof)
            else:
                piece.put(x, yy, lo, stair(roof_stair, "south"))
                piece.put(x, yy, hi, stair(roof_stair, "north"))
                for z in range(lo + 1, hi):
                    piece.put(x, yy, z, roof)
        y = yy
        i += 1
    return y


def stepped_roof(
    piece: Piece,
    x0: int,
    z0: int,
    x1: int,
    z1: int,
    base_y: int,
    block_a: str,
    block_b: str | None = None,
    axis: str = "z",
) -> int:
    """Stepped full block roof for turf or thatch."""
    if axis == "z":
        span0, span1 = x0, x1
        y = base_y
        i = 0
        while span0 + i <= span1 - i:
            yy = base_y + i
            for z in range(z0, z1 + 1):
                for x in range(span0 + i, span1 - i + 1):
                    use = block_a if block_b is None or (x + z + i) % 3 else block_b
                    piece.put(x, yy, z, use)
            y = yy
            i += 1
        return y
    span0, span1 = z0, z1
    y = base_y
    i = 0
    while span0 + i <= span1 - i:
        yy = base_y + i
        for x in range(x0, x1 + 1):
            for z in range(span0 + i, span1 - i + 1):
                use = block_a if block_b is None or (x + z + i) % 3 else block_b
                piece.put(x, yy, z, use)
        y = yy
        i += 1
    return y


def lamp_post(piece: Piece, x: int, z: int, base: str, light: str) -> None:
    piece.put(x, 1, z, base)
    piece.put(x, 2, z, light)


def tent_canopy(
    piece: Piece,
    x0: int,
    z0: int,
    x1: int,
    z1: int,
    post: str,
    roof_a: str,
    roof_b: str,
) -> None:
    for x, z in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
        for y in range(1, 4):
            piece.put(x, y, z, post)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                piece.put(x, 4, z, roof_a if (x + z) % 2 == 0 else roof_b)


def villager_entity(x: float, z: float, y: float, culture: str, palette: dict[str, str], level: int) -> dict[str, Any]:
    return {
        "pos": (x, y, z),
        "blockPos": (int(x), int(y), int(z)),
        "nbt": {
            "id": (TAG_STRING, "minecraft:villager"),
            "VillagerData": (
                TAG_COMPOUND,
                {
                    "type": (TAG_STRING, palette["villager_type"]),
                    "profession": (TAG_STRING, f"mythicvillages:{culture}"),
                    "level": (TAG_INT, level),
                },
            ),
            "PersistenceRequired": (TAG_BYTE, 1),
            "CustomName": (
                TAG_STRING,
                '{"translate":"entity.minecraft.villager.' + culture + '"}',
            ),
            "CustomNameVisible": (TAG_BYTE, 0),
            "Rotation": (TAG_LIST, (TAG_FLOAT, [0.0, 0.0])),
        },
    }


def guardian_entity(x: float, z: float, y: float, palette: dict[str, str]) -> dict[str, Any]:
    creature_id = palette["creature"].split(":", 1)[1]
    return {
        "pos": (x, y, z),
        "blockPos": (int(x), int(y), int(z)),
        "nbt": {
            "id": (TAG_STRING, palette["creature"]),
            "PersistenceRequired": (TAG_BYTE, 1),
            "CustomName": (
                TAG_STRING,
                '{"translate":"entity.mythicvillages.' + creature_id + '"}',
            ),
            "CustomNameVisible": (TAG_BYTE, 0),
            "Rotation": (TAG_LIST, (TAG_FLOAT, [0.0, 0.0])),
        },
    }


# ---------------------------------------------------------------------------
# Building pieces. Each building is built with its door on the west side so a
# single west_up jigsaw connector lets the game rotate it onto any street side.
# ---------------------------------------------------------------------------


def hellenic_house_small(p: dict[str, str]) -> Piece:
    piece = Piece(9, 9)
    shell(piece, 0, 0, 8, 8, 1, 3, p["wall"], p["pillar"], p["floor"])
    piece.fill(0, 1, 4, 0, 2, 4, AIR)
    piece.put(4, 2, 8, p["window"])
    piece.put(8, 2, 4, p["window"])
    piece.chest(7, 1, 2, "hellenic", p)
    piece.put(7, 1, 6, p["plant"])
    piece.put(4, 1, 7, p["light"])
    gable_roof(piece, 0, 0, 8, 8, 4, p["roof"], p["roof_stair"], axis="z")
    return piece


def hellenic_house_large(p: dict[str, str]) -> Piece:
    piece = Piece(11, 11)
    shell(piece, 0, 0, 10, 10, 1, 4, p["wall"], p["pillar"], p["floor"])
    piece.fill(0, 1, 5, 0, 2, 5, AIR)
    # A partition makes two rooms.
    piece.fill(5, 1, 1, 5, 3, 9, p["wall"])
    piece.fill(5, 1, 5, 5, 2, 5, AIR)
    for x in (3, 7):
        piece.put(x, 2, 10, p["window"])
        piece.put(x, 2, 0, p["window"])
    for z in (3, 7):
        piece.put(10, 2, z, p["window"])
    piece.chest(9, 1, 2, "hellenic", p)
    piece.put(2, 1, 9, p["plant"])
    piece.put(8, 1, 8, p["light"])
    gable_roof(piece, 0, 0, 10, 10, 5, p["roof"], p["roof_stair"], axis="z")
    return piece


def hellenic_stoa(p: dict[str, str]) -> Piece:
    piece = Piece(9, 13)
    piece.fill(0, 0, 0, 8, 0, 12, p["path"])
    piece.fill(4, 0, 1, 8, 0, 11, p["floor"])
    piece.fill(8, 1, 1, 8, 4, 11, p["wall"])
    piece.fill(1, 1, 0, 8, 4, 0, p["wall"])
    piece.fill(1, 1, 12, 8, 4, 12, p["wall"])
    piece.carve(1, 1, 1, 7, 4, 11)
    for z in (1, 4, 7, 10):
        piece.fill(1, 1, z, 1, 4, z, p["pillar"])
        piece.put(1, 5, z, p["trim"])
    piece.put(2, 4, 6, p["light"])
    piece.chest(7, 1, 2, "hellenic", p)
    piece.put(7, 1, 10, p["plant"])
    gable_roof(piece, 0, 0, 8, 12, 5, p["roof"], p["roof_stair"], axis="z")
    return piece


def norse_cabin_small(p: dict[str, str]) -> Piece:
    piece = Piece(9, 9)
    shell(piece, 0, 0, 8, 8, 1, 3, p["wall"], p["trim"], p["base"])
    piece.fill(0, 1, 4, 0, 2, 4, AIR)
    piece.put(4, 2, 8, p["window"])
    piece.put(8, 2, 4, p["window"])
    piece.chest(7, 1, 2, "norse", p)
    piece.put(7, 1, 6, "minecraft:barrel")
    piece.put(4, 1, 7, p["light"])
    gable_roof(piece, 0, 0, 8, 8, 4, p["roof"], p["roof_stair"], axis="z")
    return piece


def norse_longhouse(p: dict[str, str]) -> Piece:
    piece = Piece(9, 13)
    piece.fill(0, 0, 0, 8, 0, 12, p["base"])
    shell(piece, 0, 0, 8, 12, 1, 3, p["wall"], p["trim"], None)
    for z in range(0, 13):
        if z in (0, 3, 6, 9, 12):
            piece.put(0, 1, z, p["trim"])
            piece.put(8, 1, z, p["trim"])
            piece.put(0, 2, z, p["trim"])
            piece.put(8, 2, z, p["trim"])
    piece.fill(0, 1, 6, 0, 2, 6, AIR)
    piece.put(4, 2, 12, p["window"])
    piece.put(4, 2, 0, p["window"])
    piece.chest(7, 1, 2, "norse", p)
    piece.put(7, 1, 10, "minecraft:barrel")
    piece.put(2, 1, 2, "minecraft:barrel")
    piece.put(3, 1, 4, p["light"])
    stepped_roof(piece, 0, 0, 8, 12, 4, p["turf"], p["turf_alt"], axis="z")
    return piece


def norse_storehouse(p: dict[str, str]) -> Piece:
    piece = Piece(11, 9)
    shell(piece, 0, 0, 10, 8, 1, 2, p["base"], p["trim"], p["floor"])
    shell(piece, 0, 0, 10, 8, 3, 4, p["wall"], p["trim"], None)
    piece.fill(0, 1, 4, 0, 2, 4, AIR)
    piece.put(4, 3, 8, p["window"])
    piece.put(10, 3, 4, p["window"])
    piece.chest(8, 1, 2, "norse", p)
    piece.put(8, 1, 6, "minecraft:barrel")
    piece.put(2, 1, 6, "minecraft:barrel")
    piece.put(5, 3, 7, p["light"])
    gable_roof(piece, 0, 0, 10, 8, 5, p["roof"], p["roof_stair"], axis="z")
    return piece


def egyptian_mud_house_small(p: dict[str, str]) -> Piece:
    piece = Piece(9, 9)
    shell(piece, 0, 0, 8, 8, 1, 4, p["wall"], p["trim"], p["floor"])
    piece.fill(0, 1, 4, 0, 2, 4, AIR)
    piece.put(4, 3, 8, p["window"])
    piece.put(8, 3, 4, p["window"])
    piece.fill(2, 4, 8, 6, 4, 8, p["accent"])
    piece.chest(7, 1, 2, "egyptian", p)
    piece.put(7, 1, 6, p["plant"])
    piece.put(4, 1, 7, p["light"])
    piece.fill(0, 5, 0, 8, 5, 8, p["roof"])
    for x in range(0, 9):
        for z in range(0, 9):
            if x in (0, 8) or z in (0, 8):
                piece.put(x, 6, z, p["wall"])
    piece.put(4, 6, 8, p["accent"])
    return piece


def egyptian_mud_house_large(p: dict[str, str]) -> Piece:
    piece = Piece(11, 9)
    shell(piece, 0, 0, 10, 8, 1, 4, p["wall"], p["trim"], p["floor"])
    piece.fill(0, 1, 4, 0, 2, 4, AIR)
    piece.fill(5, 1, 1, 5, 3, 7, p["wall"])
    piece.fill(5, 1, 4, 5, 2, 4, AIR)
    piece.put(3, 3, 8, p["window"])
    piece.put(8, 3, 8, p["window"])
    piece.put(10, 3, 4, p["window"])
    piece.fill(2, 4, 8, 8, 4, 8, p["accent"])
    piece.chest(8, 1, 2, "egyptian", p)
    piece.put(2, 1, 6, "minecraft:barrel")
    piece.put(9, 1, 6, p["plant"])
    piece.fill(0, 5, 0, 10, 5, 8, p["roof"])
    for x in range(0, 11):
        for z in range(0, 9):
            if x in (0, 10) or z in (0, 8):
                piece.put(x, 6, z, p["wall"])
    # Rooftop awning.
    for x, z in ((6, 2), (9, 2), (6, 6), (9, 6)):
        piece.fill(x, 6, z, x, 8, z, p["trim"])
    piece.fill(6, 9, 2, 9, 9, 6, p["accent"])
    piece.put(6, 9, 4, p["trim"])
    piece.put(9, 9, 4, p["trim"])
    return piece


def egyptian_mud_house_tall(p: dict[str, str]) -> Piece:
    piece = Piece(9, 9)
    shell(piece, 0, 0, 8, 8, 1, 4, p["wall"], p["trim"], p["floor"])
    piece.fill(0, 1, 4, 0, 2, 4, AIR)
    piece.put(4, 3, 8, p["window"])
    piece.put(8, 3, 4, p["window"])
    piece.fill(2, 4, 8, 6, 4, 8, p["accent"])
    piece.fill(0, 5, 0, 8, 5, 8, p["floor"])
    shell(piece, 0, 0, 8, 8, 6, 8, p["wall"], p["trim"], None)
    piece.put(4, 7, 8, p["window"])
    piece.put(8, 7, 4, p["window"])
    piece.fill(0, 9, 0, 8, 9, 8, p["roof"])
    for x in range(0, 9):
        for z in range(0, 9):
            if x in (0, 8) or z in (0, 8):
                piece.put(x, 10, z, p["wall"])
    piece.chest(7, 1, 2, "egyptian", p)
    piece.put(7, 1, 6, p["plant"])
    piece.put(1, 6, 1, p["light"])
    return piece


def japanese_engawa_small(p: dict[str, str]) -> Piece:
    piece = Piece(9, 9)
    piece.fill(0, 0, 0, 8, 0, 8, p["floor"])
    shell(piece, 1, 1, 7, 7, 1, 2, p["wall"], p["trim"], None)
    piece.fill(1, 3, 1, 7, 3, 7, p["accent"])
    piece.carve(1, 1, 4, 1, 2, 4)
    piece.put(4, 2, 7, p["window"])
    piece.put(7, 2, 4, p["window"])
    piece.put(4, 2, 1, p["window"])
    for x, z in ((0, 0), (8, 0), (0, 8), (8, 8)):
        piece.fill(x, 1, z, x, 3, z, p["pillar"])
    piece.put(1, 1, 8, p["light"])
    piece.chest(6, 1, 2, "japanese", p)
    piece.put(6, 1, 6, p["plant"])
    gable_roof(piece, 0, 0, 8, 8, 4, p["roof"], p["roof_stair"], axis="z")
    return piece


def japanese_engawa_large(p: dict[str, str]) -> Piece:
    piece = Piece(13, 11)
    piece.fill(0, 0, 0, 12, 0, 10, p["floor"])
    shell(piece, 2, 2, 10, 8, 1, 2, p["wall"], p["trim"], None)
    piece.fill(2, 3, 2, 10, 3, 8, p["accent"])
    piece.carve(2, 1, 5, 2, 2, 5)
    for x in (4, 8):
        piece.put(x, 2, 8, p["window"])
        piece.put(x, 2, 2, p["window"])
    piece.put(10, 2, 5, p["window"])
    for x, z in ((0, 0), (12, 0), (0, 10), (12, 10), (6, 0), (6, 10)):
        piece.fill(x, 1, z, x, 3, z, p["pillar"])
    piece.put(1, 1, 10, p["light"])
    piece.put(11, 1, 10, p["light"])
    piece.chest(8, 1, 3, "japanese", p)
    piece.put(4, 1, 4, p["plant"])
    gable_roof(piece, 0, 0, 12, 10, 4, p["roof"], p["roof_stair"], axis="z")
    return piece


def japanese_tea_house(p: dict[str, str]) -> Piece:
    piece = Piece(9, 11)
    piece.fill(0, 0, 0, 8, 0, 10, p["floor"])
    shell(piece, 1, 1, 7, 9, 1, 2, p["wall"], p["trim"], None)
    piece.fill(1, 3, 1, 7, 3, 9, p["accent"])
    piece.carve(1, 1, 4, 1, 2, 6)
    for z in (3, 5, 7):
        piece.put(4, 2, 9, p["window"])
    piece.put(7, 2, 3, p["window"])
    piece.put(7, 2, 7, p["window"])
    for x, z in ((0, 0), (8, 0), (0, 10), (8, 10)):
        piece.fill(x, 1, z, x, 3, z, p["pillar"])
    piece.put(1, 1, 10, p["light"])
    piece.put(7, 1, 10, p["light"])
    piece.chest(6, 1, 2, "japanese", p)
    piece.put(3, 1, 8, p["plant"])
    gable_roof(piece, 0, 0, 8, 10, 4, p["roof"], p["roof_stair"], axis="z")
    return piece


HOUSE_BUILDERS = {
    "hellenic": [
        ("house_small", hellenic_house_small),
        ("house_large", hellenic_house_large),
        ("stoa", hellenic_stoa),
    ],
    "norse": [
        ("cabin_small", norse_cabin_small),
        ("longhouse", norse_longhouse),
        ("storehouse", norse_storehouse),
    ],
    "egyptian": [
        ("mud_house_small", egyptian_mud_house_small),
        ("mud_house_large", egyptian_mud_house_large),
        ("mud_house_tall", egyptian_mud_house_tall),
    ],
    "japanese": [
        ("engawa_small", japanese_engawa_small),
        ("engawa_large", japanese_engawa_large),
        ("tea_house", japanese_tea_house),
    ],
}


def house_for_pool(builder, culture: str, palette: dict[str, str]) -> Piece:
    piece = builder(palette)
    door_z = piece.depth // 2
    # The west wall doorway sits at the border above the floor.
    piece.put(0, 1, door_z, AIR)
    piece.put(0, 2, door_z, AIR)
    piece.jigsaw(
        0,
        1,
        door_z,
        "west_up",
        "minecraft:building_entrance",
        "minecraft:building_entrance",
        f"mythicvillages:{culture}_village/streets",
        AIR,
    )
    return piece.trimmed()


# ---------------------------------------------------------------------------
# Street pieces
# ---------------------------------------------------------------------------


def straight_street(culture: str, p: dict[str, str]) -> Piece:
    piece = Piece(16, 16, 2)
    piece.fill(6, 0, 0, 8, 0, 15, p["path"])
    pool = f"mythicvillages:{culture}_village/streets"
    piece.jigsaw(7, 1, 0, "north_up", "minecraft:street", "minecraft:street", pool, VOID)
    piece.jigsaw(7, 1, 15, "south_up", "minecraft:street", "minecraft:street", pool, VOID)
    piece.jigsaw(
        6,
        1,
        8,
        "west_up",
        "minecraft:building_entrance",
        "minecraft:building_entrance",
        f"mythicvillages:{culture}_village/houses",
        VOID,
    )
    piece.jigsaw(
        8,
        1,
        8,
        "east_up",
        "minecraft:building_entrance",
        "minecraft:building_entrance",
        f"mythicvillages:{culture}_village/houses",
        VOID,
    )
    piece.put(4, 0, 3, p["base"])
    piece.put(4, 1, 3, p["light"])
    piece.put(10, 0, 12, p["base"])
    piece.put(10, 1, 12, p["light"])
    return piece


def corner_street(culture: str, p: dict[str, str], mirrored: bool) -> Piece:
    piece = Piece(16, 16, 2)
    piece.fill(6, 0, 0, 8, 0, 8, p["path"])
    if mirrored:
        piece.fill(0, 0, 6, 8, 0, 8, p["path"])
        out_x = 0
        orientation = "west_up"
        straight_x = 15
    else:
        piece.fill(6, 0, 6, 15, 0, 8, p["path"])
        out_x = 15
        orientation = "east_up"
        straight_x = 0
    pool = f"mythicvillages:{culture}_village/streets"
    piece.jigsaw(7, 1, 0, "north_up", "minecraft:street", "minecraft:street", pool, VOID)
    piece.jigsaw(out_x, 1, 7, orientation, "minecraft:street", "minecraft:street", pool, VOID)
    piece.put(straight_x, 0, 3, p["base"])
    piece.put(straight_x, 1, 3, p["light"])
    return piece


def dead_end_street(culture: str, p: dict[str, str]) -> Piece:
    piece = Piece(16, 9, 2)
    piece.fill(6, 0, 0, 8, 0, 8, p["path"])
    pool = f"mythicvillages:{culture}_village/streets"
    piece.jigsaw(7, 1, 0, "north_up", "minecraft:street", "minecraft:street", pool, VOID)
    piece.put(4, 0, 5, p["base"])
    piece.put(4, 1, 5, p["light"])
    piece.put(10, 0, 5, p["base"])
    piece.put(10, 1, 5, p["light"])
    piece.put(7, 0, 8, p["plant"])
    return piece


# ---------------------------------------------------------------------------
# Start pieces
# ---------------------------------------------------------------------------


def start_base(culture: str, palette: dict[str, str], variant: int) -> Piece:
    piece = Piece(START_SIZE, START_SIZE)
    piece.fill(9, 0, 12, 21, 0, 27, palette["path"])
    # A contrasting border around the plaza.
    for x in range(9, 22):
        piece.put(x, 0, 12, palette["floor"])
        piece.put(x, 0, 27, palette["floor"])
    for z in range(12, 28):
        piece.put(9, 0, z, palette["floor"])
        piece.put(21, 0, z, palette["floor"])
    # Paths to the east and west street connectors.
    piece.fill(0, 0, 27, 30, 0, 27, palette["path"])
    piece.carve(9, 1, 12, 21, 8, 27)
    pool = f"mythicvillages:{culture}_village/streets"
    piece.jigsaw(0, 1, 27, "west_up", "minecraft:street", "minecraft:street", pool, VOID)
    piece.jigsaw(30, 1, 27, "east_up", "minecraft:street", "minecraft:street", pool, VOID)
    return piece


def market_stall(piece: Piece, culture: str, palette: dict[str, str], x0: int, z0: int) -> None:
    x1 = x0 + 4
    z1 = z0 + 4
    tent_canopy(piece, x0, z0, x1, z1, palette["pillar"], palette["accent"], palette["band"])
    piece.put(x0 + 2, 1, z0 + 2, f"mythicvillages:{culture}_stall")


def add_plaza_lamps(piece: Piece, palette: dict[str, str]) -> None:
    for x, z in ((9, 12), (21, 12), (9, 27), (21, 27)):
        lamp_post(piece, x, z, palette["pillar"], palette["light"])


def build_hellenic_start(variant: int, p: dict[str, str]) -> Piece:
    piece = start_base("hellenic", p, variant)
    add_plaza_lamps(piece, p)
    # Temple with a colonnaded porch and a pediment roof.
    piece.fill(8, 0, 1, 22, 0, 10, p["floor"])
    piece.fill(9, 1, 2, 21, 1, 9, p["wall"])
    piece.fill(10, 2, 3, 20, 7, 8, AIR)
    piece.fill(11, 2, 2, 19, 7, 2, p["wall"])
    piece.fill(11, 2, 3, 11, 7, 7, p["wall"])
    piece.fill(19, 2, 3, 19, 7, 7, p["wall"])
    piece.fill(11, 2, 7, 13, 7, 7, p["wall"])
    piece.fill(17, 2, 7, 19, 7, 7, p["wall"])
    piece.fill(14, 2, 7, 16, 4, 7, AIR)
    piece.chest(15, 2, 4, "hellenic", p)
    piece.put(12, 2, 4, p["light"])
    piece.put(18, 2, 4, p["light"])
    for x, z in ((9, 9), (12, 9), (18, 9), (21, 9), (9, 2), (9, 6), (21, 2), (21, 6)):
        piece.fill(x, 2, z, x, 6, z, p["pillar"])
        piece.put(x, 7, z, p["trim"])
    piece.fill(9, 8, 2, 21, 8, 9, p["roof"])
    for x in range(9, 22):
        if x % 2 == 0:
            piece.put(x, 8, 9, p["accent"])
    gable_roof(piece, 9, 2, 21, 9, 9, p["roof"], p["roof_stair"], axis="z")
    piece.put(15, 11, 9, p["gold"])
    piece.put(15, 13, 9, p["light"])
    # Minotaur on a low plinth on the agora in front of the temple.
    piece.fill(14, 1, 12, 16, 1, 14, p["trim"])
    piece.put(15, 1, 13, p["gold"])
    piece.entities.append(guardian_entity(15.5, 13.5, 2.0, p))
    market_stall(piece, "hellenic", p, 9, 19)
    piece.chest(12, 1, 25, "hellenic", p)
    piece.entities.append(villager_entity(11.5, 22.5, 1.0, "hellenic", p, 1))
    piece.entities.append(villager_entity(15.5, 24.5, 1.0, "hellenic", p, 2))
    piece.entities.append(villager_entity(18.5, 20.5, 1.0, "hellenic", p, 3))
    small = hellenic_house_small(p)
    stoa = hellenic_stoa(p)
    if variant == 0:
        stamp(piece, small, 0, 15, 2)
        stamp(piece, stoa, 22, 14, 0)
    else:
        stamp(piece, stoa, 0, 14, 2)
        stamp(piece, small, 22, 15, 0)
    return piece.trimmed()


def build_norse_start(variant: int, p: dict[str, str]) -> Piece:
    piece = start_base("norse", p, variant)
    # Mead hall with a steep dark oak roof and crossed gable horns.
    piece.fill(9, 0, 1, 21, 0, 11, p["floor"])
    piece.fill(9, 1, 1, 21, 5, 11, AIR)
    for x in range(9, 22):
        for z in (1, 11):
            if x not in (14, 15, 16) or z == 1:
                piece.put(x, 1, z, p["wall"] if x not in (9, 21) else p["trim"])
    for z in range(1, 12):
        for x in (9, 21):
            piece.put(x, 1, z, p["trim"])
    for y in range(1, 6):
        for x in (9, 21):
            for z in (1, 11):
                piece.put(x, y, z, p["trim"])
        for x in range(9, 22):
            if y == 5:
                piece.put(x, y, 1, p["wall"])
                piece.put(x, y, 11, p["wall"] if x not in (14, 15, 16) else AIR)
        for z in range(1, 12):
            if y == 5:
                piece.put(9, y, z, p["wall"])
                piece.put(21, y, z, p["wall"])
    for x in (9, 15, 21):
        for z in (1, 6, 11):
            piece.fill(x, 1, z, x, 5, z, p["trim"] if x != 15 or z != 11 else p["trim"])
    piece.fill(14, 1, 11, 16, 3, 11, AIR)
    for z in (4, 8):
        piece.put(9, 3, z, p["window"])
        piece.put(21, 3, z, p["window"])
    piece.fill(10, 1, 2, 20, 5, 10, AIR)
    piece.chest(11, 1, 3, "norse", p)
    piece.put(19, 1, 9, "minecraft:barrel")
    piece.put(12, 1, 9, p["light"])
    gable_roof(piece, 9, 1, 21, 11, 6, p["roof"], p["roof_stair"], axis="z", ridge=p["trim"])
    # Carved gable horns on the south front.
    for x in (11, 20):
        piece.fill(x, 9, 11, x, 11, 11, p["trim"])
        piece.put(x + (1 if x == 11 else -1), 12, 11, stair(p["roof_stair"], "south"))
    # Fenrir on the runestone plinth in front of the hall.
    piece.fill(14, 1, 12, 16, 1, 14, p["trim"])
    piece.put(15, 1, 13, p["gold"])
    piece.entities.append(guardian_entity(15.5, 13.5, 2.0, p))
    market_stall(piece, "norse", p, 9, 19)
    piece.put(5, 1, 25, "minecraft:campfire")
    piece.entities.append(villager_entity(11.5, 22.5, 1.0, "norse", p, 1))
    piece.entities.append(villager_entity(15.5, 24.5, 1.0, "norse", p, 2))
    piece.entities.append(villager_entity(18.5, 20.5, 1.0, "norse", p, 3))
    # Palisade along the south edge with two open gates.
    for x in range(2, 29):
        if x in range(9, 12) or x in range(19, 22):
            continue
        piece.fill(x, 1, 29, x, 2, 29, p["pillar"])
        if (x - 2) % 3 == 0:
            piece.put(x, 3, 29, p["pillar"])
    for z in range(12, 29):
        if 13 <= z <= 17:
            continue
        piece.fill(1, 1, z, 1, 2, z, p["pillar"])
        piece.fill(29, 1, z, 29, 2, z, p["pillar"])
    longhouse = norse_longhouse(p)
    cabin = norse_cabin_small(p)
    if variant == 0:
        stamp(piece, longhouse, 0, 14, 2)
        stamp(piece, cabin, 22, 15, 0)
    else:
        stamp(piece, cabin, 0, 15, 2)
        stamp(piece, longhouse, 22, 14, 0)
    return piece.trimmed()


def build_egyptian_start(variant: int, p: dict[str, str]) -> Piece:
    piece = start_base("egyptian", p, variant)
    # Walled obelisk courtyard with pylon gate.
    piece.fill(8, 0, 2, 22, 0, 12, p["floor"])
    piece.fill(7, 0, 1, 23, 0, 13, p["base"])
    piece.fill(8, 0, 2, 22, 0, 12, p["floor"])
    for x in range(7, 24):
        for z in (1, 13):
            if z == 13 and 11 <= x <= 19:
                continue
            piece.fill(x, 1, z, x, 2, z, p["wall"])
        if not (11 <= x <= 19):
            piece.put(x, 3, 13, p["trim"])
        piece.put(x, 3, 1, p["trim"])
    for z in range(1, 14):
        for x in (7, 23):
            piece.fill(x, 1, z, x, 2, z, p["wall"])
            piece.put(x, 3, z, p["trim"])
    for x0 in (11, 17):
        piece.fill(x0, 1, 12, x0 + 2, 5, 13, p["trim"])
        piece.fill(x0, 2, 12, x0 + 2, 4, 13, p["wall"])
        piece.put(x0 + 1, 4, 13, p["accent"])
        piece.put(x0 + 1, 6, 13, p["gold"])
    piece.fill(14, 1, 13, 16, 4, 13, AIR)
    piece.carve(8, 1, 2, 22, 8, 12)
    piece.put(14, 0, 5, p["trim"])
    piece.put(16, 0, 5, p["trim"])
    piece.put(14, 0, 6, p["trim"])
    piece.put(16, 0, 6, p["trim"])
    piece.fill(15, 1, 5, 15, 4, 5, p["trim"])
    piece.fill(15, 5, 5, 15, 13, 5, p["band"])
    for y in range(6, 14, 3):
        piece.put(15, y, 5, p["trim"])
    piece.put(15, 14, 5, p["gold"])
    # Sphinx plinth in the courtyard.
    piece.fill(14, 1, 9, 16, 1, 11, p["trim"])
    piece.put(15, 1, 10, p["gold"])
    piece.entities.append(guardian_entity(15.5, 10.5, 2.0, p))
    piece.chest(8, 1, 2, "egyptian", p)
    piece.put(21, 1, 11, p["plant"])
    piece.put(9, 1, 10, p["light"])
    piece.put(21, 1, 3, p["light"])
    market_stall(piece, "egyptian", p, 9, 19)
    piece.entities.append(villager_entity(11.5, 22.5, 1.0, "egyptian", p, 1))
    piece.entities.append(villager_entity(15.5, 24.5, 1.0, "egyptian", p, 2))
    piece.entities.append(villager_entity(18.5, 20.5, 1.0, "egyptian", p, 3))
    small = egyptian_mud_house_small(p)
    tall = egyptian_mud_house_tall(p)
    if variant == 0:
        stamp(piece, small, 0, 15, 2)
        stamp(piece, tall, 22, 15, 0)
    else:
        stamp(piece, tall, 0, 15, 2)
        stamp(piece, small, 22, 15, 0)
    return piece.trimmed()


def pagoda_roof(piece: Piece, x0: int, z0: int, x1: int, z1: int, y: int, p: dict[str, str]) -> None:
    piece.fill(x0 + 1, y, z0 + 1, x1 - 1, y, z1 - 1, p["roof"])
    for x in range(x0 + 1, x1):
        piece.put(x, y, z0, stair(p["roof_stair"], "north"))
        piece.put(x, y, z1, stair(p["roof_stair"], "south"))
    for z in range(z0 + 1, z1):
        piece.put(x0, y, z, stair(p["roof_stair"], "west"))
        piece.put(x1, y, z, stair(p["roof_stair"], "east"))
    for x, z, facing in (
        (x0, z0, "north"),
        (x1, z0, "north"),
        (x0, z1, "south"),
        (x1, z1, "south"),
    ):
        piece.put(x, y, z, stair(p["roof_stair"], facing))
        piece.put(x, y + 1, z, slab(p["roof_slab"], "top"))


def build_japanese_start(variant: int, p: dict[str, str]) -> Piece:
    piece = start_base("japanese", p, variant)
    # Pagoda base and three tiers.
    piece.fill(9, 0, 1, 21, 0, 12, "minecraft:polished_andesite")
    piece.fill(10, 1, 2, 20, 1, 11, p["floor"])
    piece.fill(11, 2, 2, 19, 5, 10, AIR)
    for x in (11, 19):
        for z in (2, 10):
            piece.fill(x, 2, z, x, 5, z, p["trim"])
    for z in range(2, 11):
        piece.fill(11, 2, z, 11, 5, z, p["trim"])
        piece.fill(19, 2, z, 19, 5, z, p["trim"])
    for x in range(11, 20):
        piece.fill(x, 2, 2, x, 5, 2, p["wall"])
        if not (14 <= x <= 16):
            piece.fill(x, 2, 10, x, 5, 10, p["wall"])
    piece.fill(14, 2, 10, 16, 4, 10, AIR)
    piece.fill(14, 2, 2, 16, 2, 2, p["window"])
    piece.put(11, 4, 6, p["accent"])
    piece.put(19, 4, 6, p["accent"])
    piece.put(15, 2, 10, p["light"])
    piece.chest(15, 2, 4, "japanese", p)
    pagoda_roof(piece, 9, 0, 21, 12, 6, p)
    # Second tier.
    piece.fill(12, 7, 3, 18, 7, 9, p["floor"])
    piece.fill(13, 8, 3, 17, 9, 9, AIR)
    for x in (12, 18):
        piece.fill(x, 7, 3, x, 9, 9, p["trim"])
    for z in range(3, 10):
        piece.fill(12, 7, z, 12, 9, z, p["trim"])
        piece.fill(18, 7, z, 18, 9, z, p["trim"])
    piece.fill(13, 7, 9, 17, 9, 9, p["wall"])
    piece.fill(15, 8, 9, 15, 9, 9, p["window"])
    piece.put(12, 8, 6, p["accent"])
    piece.put(18, 8, 6, p["accent"])
    pagoda_roof(piece, 10, 1, 20, 11, 10, p)
    # Third tier and finial.
    piece.fill(13, 11, 4, 17, 11, 8, AIR)
    for x in (13, 17):
        for z in (4, 8):
            piece.fill(x, 11, z, x, 12, z, p["trim"])
    for z in range(4, 9):
        piece.fill(13, 11, z, 13, 12, z, p["trim"])
        piece.fill(17, 11, z, 17, 12, z, p["trim"])
    for x in range(13, 18):
        piece.fill(x, 11, 4, x, 12, 4, p["wall"])
        piece.fill(x, 11, 8, x, 12, 8, p["wall"])
    piece.put(15, 12, 8, p["accent"])
    pagoda_roof(piece, 11, 2, 19, 10, 13, p)
    piece.put(15, 14, 6, p["gold"])
    piece.put(15, 15, 6, state("minecraft:end_rod", facing="up"))
    piece.put(15, 16, 6, state("minecraft:end_rod", facing="up"))
    # Kitsune plinth in front of the pagoda.
    piece.fill(14, 1, 13, 16, 1, 15, p["base"])
    piece.put(15, 1, 14, p["accent"])
    piece.entities.append(guardian_entity(15.5, 14.5, 2.0, p))
    market_stall(piece, "japanese", p, 9, 19)
    piece.entities.append(villager_entity(11.5, 22.5, 1.0, "japanese", p, 1))
    piece.entities.append(villager_entity(15.5, 24.5, 1.0, "japanese", p, 2))
    piece.entities.append(villager_entity(18.5, 18.5, 1.0, "japanese", p, 3))
    # Torii gate at the south side of the plaza.
    for x in (11, 19):
        piece.fill(x, 1, 25, x, 6, 25, p["accent"])
        piece.put(x, 1, 25, p["trim"])
    piece.fill(10, 5, 25, 20, 5, 25, p["trim"])
    piece.fill(8, 7, 25, 22, 7, 25, p["accent"])
    piece.put(8, 8, 25, p["accent"])
    piece.put(22, 8, 25, p["accent"])
    piece.put(15, 6, 25, p["gold"])
    # Cherry trees at the corners of the plot.
    for tx, tz in ((4, 4), (26, 8)):
        piece.fill(tx, 1, tz, tx, 4, tz, state("minecraft:cherry_log", axis="y"))
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for dy in (5, 6):
                    if abs(dx) + abs(dz) <= 3 and not (abs(dx) == 2 and abs(dz) == 2 and dy == 6):
                        piece.put(tx + dx, dy, tz + dz, "minecraft:cherry_leaves")
        piece.put(tx, 7, tz, "minecraft:cherry_leaves")
    small = japanese_engawa_small(p)
    tea = japanese_tea_house(p)
    if variant == 0:
        stamp(piece, small, 0, 15, 2)
        stamp(piece, tea, 22, 14, 0)
    else:
        stamp(piece, tea, 0, 14, 2)
        stamp(piece, small, 22, 15, 0)
    return piece.trimmed()


START_BUILDERS = {
    "hellenic": build_hellenic_start,
    "norse": build_norse_start,
    "egyptian": build_egyptian_start,
    "japanese": build_japanese_start,
}


# ---------------------------------------------------------------------------
# NBT encoding
# ---------------------------------------------------------------------------


def _name(name: str) -> bytes:
    raw = name.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def _payload(tag: int, value: Any) -> bytes:
    if tag == TAG_BYTE:
        return struct.pack(">b", value)
    if tag == TAG_INT:
        return struct.pack(">i", value)
    if tag == TAG_FLOAT:
        return struct.pack(">f", value)
    if tag == TAG_DOUBLE:
        return struct.pack(">d", value)
    if tag == TAG_STRING:
        raw = value.encode("utf-8")
        return struct.pack(">H", len(raw)) + raw
    if tag == TAG_LIST:
        elem_tag, items = value
        out = struct.pack(">Bi", elem_tag, len(items))
        for item in items:
            out += _payload(elem_tag, item)
        return out
    if tag == TAG_COMPOUND:
        out = b""
        for key, (child_tag, child_value) in value.items():
            out += bytes([child_tag]) + _name(key) + _payload(child_tag, child_value)
        return out + bytes([TAG_END])
    raise ValueError(f"unsupported tag {tag}")


def write_nbt(path: str, root: dict) -> None:
    data = bytes([TAG_COMPOUND]) + _name("") + _payload(TAG_COMPOUND, root)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with gzip.open(path, "wb") as handle:
        handle.write(data)


def encode_piece(piece: Piece) -> dict:
    palette_entries: dict[str, int] = {}
    palette: list[dict] = []
    for block in sorted(set(piece.blocks.values())):
        palette_entries[block] = len(palette)
        name, props = parse_state(block)
        entry: dict[str, Any] = {"Name": (TAG_STRING, name)}
        if props:
            entry["Properties"] = (
                TAG_COMPOUND,
                {key: (TAG_STRING, value) for key, value in props.items()},
            )
        palette.append(entry)
    blocks = []
    for (x, y, z), block in sorted(piece.blocks.items()):
        entry: dict[str, Any] = {
            "pos": (TAG_LIST, (TAG_INT, [x, y, z])),
            "state": (TAG_INT, palette_entries[block]),
        }
        block_entity = piece.block_entities.get((x, y, z))
        if block_entity is not None:
            entry["nbt"] = (
                TAG_COMPOUND,
                {key: (TAG_STRING, value) for key, value in block_entity.items()},
            )
        blocks.append(entry)
    entities = []
    for entity in piece.entities:
        x, y, z = entity["pos"]
        entities.append(
            {
                "pos": (TAG_LIST, (TAG_DOUBLE, [float(x), float(y), float(z)])),
                "blockPos": (TAG_LIST, (TAG_INT, list(entity["blockPos"]))),
                "nbt": (TAG_COMPOUND, entity["nbt"]),
            }
        )
    return {
        "DataVersion": (TAG_INT, DATA_VERSION),
        "size": (TAG_LIST, (TAG_INT, [piece.width, piece.height, piece.depth])),
        "palette": (TAG_LIST, (TAG_COMPOUND, palette)),
        "blocks": (TAG_LIST, (TAG_COMPOUND, blocks)),
        "entities": (TAG_LIST, (TAG_COMPOUND, entities)),
    }


def write_json(path: str, obj: dict) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as handle:
        json.dump(obj, handle, indent=2)
        handle.write("\n")


def pool_element(location: str, projection: str = "rigid", weight: int = 1) -> dict:
    return {
        "weight": weight,
        "element": {
            "location": location,
            "processors": "minecraft:empty",
            "projection": projection,
            "element_type": "minecraft:single_pool_element",
        },
    }


def write_pools(culture: str, houses: list[str]) -> None:
    pool_root = os.path.join(
        "src", "main", "resources", "data", "mythicvillages", "worldgen", "template_pool"
    )
    base = f"mythicvillages:{culture}_village"
    write_json(
        os.path.join(pool_root, f"{culture}_village", "start.json"),
        {
            "name": f"{base}/start",
            "fallback": "minecraft:empty",
            "elements": [
                pool_element(f"{base}/start"),
                pool_element(f"{base}/variant_2"),
            ],
        },
    )
    street_elements = [
        pool_element(f"{base}/streets/straight", "terrain_matching", 5),
        pool_element(f"{base}/streets/corner", "terrain_matching", 3),
        pool_element(f"{base}/streets/corner_mirror", "terrain_matching", 3),
        pool_element(f"{base}/streets/dead_end", "terrain_matching", 4),
    ]
    write_json(
        os.path.join(pool_root, f"{culture}_village", "streets.json"),
        {"name": f"{base}/streets", "fallback": "minecraft:empty", "elements": street_elements},
    )
    house_elements = [pool_element(f"{base}/houses/{name}") for name in houses]
    write_json(
        os.path.join(pool_root, f"{culture}_village", "houses.json"),
        {"name": f"{base}/houses", "fallback": "minecraft:empty", "elements": house_elements},
    )
    write_json(
        os.path.join("src", "main", "resources", "data", "mythicvillages", "worldgen", "structure", f"{culture}_village.json"),
        {
            "type": "minecraft:jigsaw",
            "biomes": f"#mythicvillages:has_structure/{culture}_village",
            "step": "surface_structures",
            "spawn_overrides": {},
            "terrain_adaptation": "beard_thin",
            "start_pool": f"{base}/start",
            "size": 3,
            "start_height": {"absolute": 0},
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "max_distance_from_center": 64,
            "use_expansion_hack": False,
        },
    )


def main() -> None:
    root = os.path.join("src", "main", "resources", "data", "mythicvillages", "structure")
    for culture, palette in PALETTES.items():
        base_dir = os.path.join(root, f"{culture}_village")
        for variant, name in ((0, "start"), (1, "variant_2")):
            piece = START_BUILDERS[culture](variant, palette)
            path = os.path.join(base_dir, f"{name}.nbt")
            write_nbt(path, encode_piece(piece))
            print(f"wrote {path} ({piece.width}x{piece.height}x{piece.depth})")
        streets = {
            "straight": straight_street(culture, palette),
            "corner": corner_street(culture, palette, False),
            "corner_mirror": corner_street(culture, palette, True),
            "dead_end": dead_end_street(culture, palette),
        }
        for name, piece in streets.items():
            path = os.path.join(base_dir, "streets", f"{name}.nbt")
            write_nbt(path, encode_piece(piece))
            print(f"wrote {path}")
        house_names = []
        for name, builder in HOUSE_BUILDERS[culture]:
            house_names.append(name)
            piece = house_for_pool(builder, culture, palette)
            path = os.path.join(base_dir, "houses", f"{name}.nbt")
            write_nbt(path, encode_piece(piece))
            print(f"wrote {path} ({piece.width}x{piece.height}x{piece.depth})")
        write_pools(culture, house_names)


if __name__ == "__main__":
    main()
