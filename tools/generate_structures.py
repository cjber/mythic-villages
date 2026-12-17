#!/usr/bin/env python3
"""Generates the village structure templates (NBT) for Mythic Villages.

Each culture gets one deterministic village template: a paved plaza, two houses,
a market stall, a shrine for its mythic creature, villagers with the culture
profession and one mythic creature. Run from the repository root:
    python3 tools/generate_structures.py
"""

from __future__ import annotations

import gzip
import os
import struct
from typing import Any

DATA_VERSION = 3955  # Minecraft 1.21.1
SIZE = 17
HEIGHT = 11
MERCHANT_XP = (1, 10, 70)  # experience at villager levels 1, 2 and 3

TAG_END = 0
TAG_BYTE = 1
TAG_INT = 3
TAG_DOUBLE = 6
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10

CULTURES = {
    "hellenic": {
        "base": "minecraft:smooth_quartz",
        "path": "minecraft:stone_bricks",
        "wall": "minecraft:quartz_block",
        "pillar": "minecraft:quartz_pillar",
        "roof": "minecraft:blue_terracotta",
        "accent": "minecraft:light_blue_terracotta",
        "light": "minecraft:sea_lantern",
        "decor": "minecraft:chiseled_quartz_block",
        "creature": "mythicvillages:minotaur",
    },
    "norse": {
        "base": "minecraft:stone_bricks",
        "path": "minecraft:cobblestone",
        "wall": "minecraft:spruce_planks",
        "pillar": "minecraft:stripped_spruce_log",
        "roof": "minecraft:dark_oak_planks",
        "accent": "minecraft:spruce_log",
        "light": "minecraft:lantern",
        "decor": "minecraft:barrel",
        "creature": "mythicvillages:fenrir",
    },
    "egyptian": {
        "base": "minecraft:sandstone",
        "path": "minecraft:smooth_sandstone",
        "wall": "minecraft:cut_sandstone",
        "pillar": "minecraft:chiseled_sandstone",
        "roof": "minecraft:orange_terracotta",
        "accent": "minecraft:cut_red_sandstone",
        "light": "minecraft:torch",
        "decor": "minecraft:gold_block",
        "creature": "mythicvillages:sphinx",
    },
    "japanese": {
        "base": "minecraft:polished_andesite",
        "path": "minecraft:gravel",
        "wall": "minecraft:white_terracotta",
        "pillar": "minecraft:dark_oak_log",
        "roof": "minecraft:deepslate_tiles",
        "accent": "minecraft:red_terracotta",
        "light": "minecraft:lantern",
        "decor": "minecraft:pink_terracotta",
        "creature": "mythicvillages:kitsune",
    },
}


def _name(name: str) -> bytes:
    raw = name.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def _payload(tag: int, value: Any) -> bytes:
    if tag == TAG_BYTE:
        return struct.pack(">b", value)
    if tag == TAG_INT:
        return struct.pack(">i", value)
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


def build_village(culture_id: str, palette: dict) -> tuple[dict, list[dict]]:
    blocks: dict[tuple[int, int, int], str] = {}

    def put(x: int, y: int, z: int, block: str) -> None:
        if 0 <= x < SIZE and 0 <= y < HEIGHT and 0 <= z < SIZE:
            blocks[(x, y, z)] = block

    # Paved foundation, plaza and cross paths.
    for x in range(SIZE):
        for z in range(SIZE):
            in_plaza = 5 <= x <= 11 and 5 <= z <= 11
            on_path = (x in (7, 8, 9) and 0 <= z < SIZE) or (z in (7, 8, 9) and 0 <= x < SIZE)
            if in_plaza or on_path:
                put(x, 0, z, palette["path"])
            else:
                put(x, 0, z, palette["base"])

    # Market stall in the plaza: an open awning on four posts with the
    # culture's stall block (the merchant workstation) at ground level so
    # villagers can reach it from any side.
    for x, z in ((6, 6), (10, 6), (6, 10), (10, 10)):
        for y in range(1, 4):
            put(x, y, z, palette["pillar"])
    for x in range(6, 11):
        for z in range(6, 11):
            if x in (6, 10) or z in (6, 10):
                put(x, 4, z, palette["roof"] if (x + z) % 2 == 0 else palette["accent"])
    put(8, 0, 8, f"mythicvillages:{culture_id}_stall")

    # Two houses on opposite corners.
    for ox, oz in ((1, 1), (11, 11)):
        for x in range(ox, ox + 5):
            for z in range(oz, oz + 5):
                put(x, 1, z, palette["base"] if 1 <= x - ox <= 3 and 1 <= z - oz <= 3 else palette["wall"])
                for y in range(2, 5):
                    edge = x in (ox, ox + 4) or z in (oz, oz + 4)
                    corner = x in (ox, ox + 4) and z in (oz, oz + 4)
                    if corner:
                        put(x, y, z, palette["pillar"])
                    elif edge:
                        put(x, y, z, palette["wall"])
                    else:
                        put(x, y, z, "minecraft:air")
                put(x, 5, z, palette["roof"])
        door_x = ox + 2
        door_z = oz + 4 if oz == 1 else oz
        put(door_x, 1, door_z, "minecraft:air")
        put(door_x, 2, door_z, "minecraft:air")
        window_z = oz + 4 if oz == 1 else oz
        put(ox + 3, 3, window_z, palette["light"])
        for x in range(ox + 1, ox + 4):
            for z in range(oz + 1, oz + 4):
                put(x, 6, z, palette["accent"])

    # Shrine along the north edge, roofed and open at the front.
    for x in range(6, 11):
        for z in range(1, 5):
            put(x, 0, z, palette["base"])
    for x in range(7, 10):
        for z in range(2, 4):
            put(x, 1, z, palette["decor"])
    for x, z in ((6, 1), (10, 1), (6, 4), (10, 4)):
        for y in range(1, 5):
            put(x, y, z, palette["pillar"])
        put(x, 5, z, palette["light"])
    for x in range(6, 11):
        for z in range(1, 5):
            put(x, 5, z, palette["roof"])
    # The creature stands on top of the plinth.
    clear_creature_spot = [(8, 2, 3), (8, 3, 3), (8, 4, 3), (9, 2, 3), (9, 3, 3), (9, 4, 3)]
    walking_spot_y = 2
    for x, y, z in clear_creature_spot:
        put(x, y, z, "minecraft:air")

    # Lamp posts around the plaza corners.
    for x, z in ((4, 4), (12, 4), (4, 12), (12, 12)):
        put(x, 1, z, palette["pillar"])
        put(x, 2, z, palette["light"])

    entities: list[dict] = []
    for index, (x, z) in enumerate(((11.5, 8.5), (5.5, 9.5), (9.5, 11.5))):
        entities.append(
            {
                "pos": (x, 1.0, z),
                "blockPos": (int(x), 1, int(z)),
                "nbt": {
                    "id": (TAG_STRING, "minecraft:villager"),
                    "VillagerData": (
                        TAG_COMPOUND,
                        {
                            "type": (TAG_STRING, "minecraft:plains"),
                            "profession": (TAG_STRING, f"mythicvillages:{culture_id}"),
                            "level": (TAG_INT, 1 + index),
                        },
                    ),
                    # A level 1 villager with no experience and no claimed job site
                    # resets to no profession on its first brain tick, so each
                    # merchant starts with the experience its level requires.
                    "Xp": (TAG_INT, MERCHANT_XP[index]),
                    "PersistenceRequired": (TAG_BYTE, 1),
                    "CustomName": (TAG_STRING, '{"text":"' + culture_id.title() + ' Merchant"}'),
                    "CustomNameVisible": (TAG_BYTE, 0),
                },
            }
        )
    entities.append(
        {
            "pos": (8.5, float(walking_spot_y), 3.5),
            "blockPos": (8, walking_spot_y, 3),
            "nbt": {
                "id": (TAG_STRING, palette["creature"]),
                "PersistenceRequired": (TAG_BYTE, 1),
                "CustomName": (TAG_STRING, '{"text":"Mythic ' + culture_id.title() + ' Guardian"}'),
                "CustomNameVisible": (TAG_BYTE, 0),
            },
        }
    )

    palette_blocks = sorted(set(blocks.values()))
    state_index = {name: i for i, name in enumerate(palette_blocks)}
    block_list = []
    for (x, y, z), block in sorted(blocks.items()):
        if block == "minecraft:air":
            continue
        block_list.append(([x, y, z], state_index[block]))
    return {"palette": palette_blocks, "blocks": block_list}, entities


def encode_structure(village: dict, entities: list[dict]) -> dict:
    palette = [{"Name": (TAG_STRING, name)} for name in village["palette"]]
    blocks = [
        {
            "pos": (TAG_LIST, (TAG_INT, pos)),
            "state": (TAG_INT, state),
        }
        for pos, state in village["blocks"]
    ]
    entity_compounds = []
    for entity in entities:
        x, y, z = entity["pos"]
        entity_compounds.append(
            {
                "pos": (TAG_LIST, (TAG_DOUBLE, [x, y, z])),
                "blockPos": (TAG_LIST, (TAG_INT, list(entity["blockPos"]))),
                "nbt": (TAG_COMPOUND, entity["nbt"]),
            }
        )
    return {
        "DataVersion": (TAG_INT, DATA_VERSION),
        "size": (TAG_LIST, (TAG_INT, [SIZE, HEIGHT, SIZE])),
        "palette": (TAG_LIST, (TAG_COMPOUND, palette)),
        "blocks": (TAG_LIST, (TAG_COMPOUND, blocks)),
        "entities": (TAG_LIST, (TAG_COMPOUND, entity_compounds)),
    }


def main() -> None:
    root = os.path.join("src", "main", "resources", "data", "mythicvillages", "structure")
    for culture_id, palette in CULTURES.items():
        village, entities = build_village(culture_id, palette)
        path = os.path.join(root, f"{culture_id}_village", "start.nbt")
        write_nbt(path, encode_structure(village, entities))
        print(f"wrote {path}")


if __name__ == "__main__":
    main()
