<p align="center"><img src="media/icon-400.png" width="128" height="128" alt="Mythic Villages icon"></p>

# Mythic Villages

Mythic Villages adds four villages inspired by real-world cultures to Minecraft 1.21.1. Each culture builds its own village layout with distinct buildings, traders, coin, weapon, supply chests and mythic guardian. Find one in its biome, trade with its merchants and defeat the mythic creature guarding its center.

[![CI](https://github.com/cjber/mythic-villages/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/mythic-villages/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/mythic-villages)](https://github.com/cjber/mythic-villages/releases)

![Hellenic village](docs/screenshots/hellenic-village.png)

A Hellenic village with its columned temple, paved agora, market stall, side houses and Minotaur guardian on natural plains terrain.

## Install

Needs Minecraft 1.21.1 (Java Edition), Java 21, [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or later and [Fabric API](https://modrinth.com/mod/fabric-api). Put the Mythic Villages jar in the `mods` folder on your server and on every client that joins it.

New chunks generate villages in matching biomes. In an existing world, place one with `/place structure mythicvillages:hellenic_village` (or `norse_village`, `egyptian_village`, `japanese_village`).

## Cultures

| Culture | Biomes | Coin | Weapon | Creature | Trophy |
|---|---|---|---|---|---|
| Hellenic | Plains, meadows, sunflower plains, forests | Drachma | Hoplite Spear | Minotaur | Minotaur Horn |
| Norse | Taiga, snowy plains | Silver Arm Ring | Bearded Axe | Fenrir | Fenrir Fang |
| Egyptian | Desert, badlands, savanna | Scarab Talisman | Khopesh | Sphinx | Sphinx Riddle Stone |
| Japanese | Cherry grove, birch and dark forest | Koban | Katana | Kitsune | Kitsune Tail |

## Villages

Each culture has two village layouts built from its own start piece, terrain matching streets and a pool of several building types in different sizes. The streets and attached buildings follow the terrain as a jigsaw village generates.

- Hellenic: a blue roofed temple with a columned porch, a paved agora with a market stall, white houses and a colonnaded stoa.
- Norse: a steep roofed timber mead hall, a turf roofed longhouse and cabins inside a log palisade, with a campfire in the plaza.
- Egyptian: a walled courtyard with a striped obelisk and pylon gate, flat roofed mud brick homes with parapets, rooftop awnings and orange trimmed stalls.
- Japanese: a three tier pagoda, a red torii gate, engawa houses with wooden verandas and deep slate tile roofs, and cherry trees.

Each village has three merchants around its market stall and its guardian on a plinth in the center. Buildings contain supply chests with local goods and a chance of the culture's coin or trinket.

## Trades and recipes

Three merchants spawn in each village with the culture's profession. They use the culture's stall block as their workstation.

- Level 1 buys 4 coins for an emerald and sells the culture's weapon for 9 emeralds.
- Level 2 buys the culture's trophy for 6 emeralds.
- Level 3 sells the culture's trophy for 14 emeralds.

You can also craft the stall blocks and weapons away from a village. A stall takes four planks and one of the culture's coins. The Hoplite Spear takes an iron ingot and two sticks, the Bearded Axe takes three iron ingots and two sticks, the Khopesh takes a gold ingot and two sticks, and the Katana takes an iron ingot and two sticks.

## Mythic creatures

Each culture's creature has its own model and texture, is hostile, stays near its village and drops its trophy when defeated. It also has a 60% chance to drop 1 to 3 of the culture's coins. Spawn eggs are in the Mythic Villages creative tab.

- Minotaur: slow, tough and armoured, with 60 health and 6 armour.
- Fenrir: fast, with 45 health, and immune to fire.
- Sphinx: 50 health, and each hit applies Weakness.
- Kitsune: 40 health, immune to fire, and sometimes teleports when hurt.

Defeating each guardian completes its advancement. Carry all four trophies at once to complete the Trophy Hunter challenge.

## Configuration

The mod writes `config/mythicvillages.json` on first start and works without editing it. Restart the game or server after changing it.

| Field | Default | Range | Effect |
|---|---|---|---|
| `guardianHealthMultiplier` | 1.0 | 0.25 to 4.0 | Scales every guardian's maximum health. |
| `guardianDamageMultiplier` | 1.0 | 0.25 to 4.0 | Scales every guardian's attack damage. |
| `coinDropChance` | 0.6 | 0.0 to 1.0 | Chance each guardian drops 1 to 3 coins. |

Values outside the range are clamped. A missing or unreadable file uses the defaults.

## Compatibility

Works in singleplayer and on dedicated Fabric servers. Install the mod on both the server and every client. All items, blocks, creatures and advancements appear under the `mythicvillages` namespace. No other mods are needed beyond Fabric API.

## Screenshots

![Hellenic village](docs/screenshots/hellenic-village.png)

A Hellenic village with its columned temple, paved agora, market stall, side houses and Minotaur guardian on natural plains terrain.

![Minotaur guardian](docs/screenshots/minotaur-guardian.png)

The Minotaur guardian on its stone plinth in front of the Hellenic temple.

![Norse village](docs/screenshots/norse-village.png)

A Norse village with its timber mead hall, turf roofed longhouse, log palisade, campfire and stone paths on natural taiga terrain.

![Egyptian village](docs/screenshots/egyptian-village.png)

An Egyptian village with its walled obelisk courtyard, pylon gate, flat roofed mud brick homes and orange awnings on natural desert terrain.

![Japanese village](docs/screenshots/japanese-village.png)

A Japanese village with its three tier pagoda, red torii gate, engawa houses and cherry trees on natural cherry grove terrain.

![Kitsune guardian](docs/screenshots/kitsune-guardian.png)

The Kitsune guardian on its plinth in front of the Japanese pagoda, with its nine tails spread behind it.

## Development

```sh
./gradlew spotlessApply         # format Java sources
./gradlew spotlessCheck build   # format check, compile, unit tests, jar in build/libs
./gradlew runGametest           # headless server game tests
./gradlew runClient             # client with the mod loaded
scripts/capture.sh              # rebuild docs/screenshots on Xvfb
```

Loom needs JDK 25 or newer to run; the mod compiles for Java 21. Common code lives in `src/main`, client rendering in `src/client`, and server game tests in `src/gametest`. Village templates and assets are generated by `tools/generate_structures.py` and `tools/generate_assets.py`. See [AGENTS.md](AGENTS.md) for conventions and credits in [THIRD_PARTY.md](THIRD_PARTY.md).

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) · [Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
