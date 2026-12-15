<p align="center"><img src="media/icon-400.png" width="128" height="128" alt="Mythic Villages icon"></p>

# Mythic Villages

Mythic Villages is a Fabric mod for Minecraft 1.21.1 that adds villages inspired by real-world cultures. Each culture brings its own architecture, merchant trades, custom items and a mythic creature guarding its shrine.

[![CI](https://github.com/cjber/mythic-villages/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/mythic-villages/actions/workflows/ci.yml)

![A Hellenic village plaza with its stall, shrine and Minotaur guardian](docs/screenshots/hellenic-village.png)

## Cultures

| Culture | Biomes | Coin | Weapon | Creature | Trophy |
|---|---|---|---|---|---|
| Hellenic | Plains, meadows, forests | Drachma | Hoplite Spear | Minotaur | Minotaur Horn |
| Norse | Taiga, snowy plains | Silver Arm Ring | Bearded Axe | Fenrir | Fenrir Fang |
| Egyptian | Desert, badlands, savanna | Scarab Talisman | Khopesh | Sphinx | Sphinx Riddle Stone |
| Japanese | Cherry grove, birch and dark forest | Koban | Katana | Kitsune | Kitsune Tail |

## What you get

- **Villages**: each culture generates a 17x17 village with a paved plaza, two houses, a roofed market stall, lamp posts and a shrine where its mythic creature stands.
- **Trades**: each culture's merchants use its stall block as a workstation. Level 1 buys 4 coin for an emerald and sells the weapon for 9 emeralds, level 2 buys the trophy for 6 emeralds, level 3 sells the trophy for 14 emeralds.
- **Creatures**: Minotaur (tough and armored), Fenrir (fast and fire immune), Sphinx (weakens what it hits), Kitsune (fire immune, sometimes teleports when hurt). Each drops its trophy and a chance of its coin. Spawn eggs are in the Mythic Villages creative tab.
- **Items**: all coins, weapons, trophies, spawn eggs, stall blocks and the creative tab appear under `mythicvillages`.

## Screenshots

| Hellenic village | Norse village | Egyptian village | Japanese village |
|---|---|---|---|
| ![Hellenic village](docs/screenshots/hellenic-village.png) | ![Norse village](docs/screenshots/norse-village.png) | ![Egyptian village](docs/screenshots/egyptian-village.png) | ![Japanese village](docs/screenshots/japanese-village.png) |
| ![Minotaur](docs/screenshots/hellenic-guardian.png) | ![Fenrir](docs/screenshots/norse-guardian.png) | ![Sphinx](docs/screenshots/egyptian-guardian.png) | ![Kitsune](docs/screenshots/japanese-guardian.png) |

## Install

Needs Minecraft 1.21.1 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). Put the jar from `build/libs` in your `mods` folder.

In an existing world, place a village with `/place structure mythicvillages:hellenic_village` (or `norse_village`, `egyptian_village`, `japanese_village`). New chunks generate them in matching biomes.

## Build from source

```sh
./gradlew spotlessCheck build   # format check, compile, unit tests, jar
./gradlew runGameTest           # headless server game tests
```

The game tests cover registration of every culture's items, professions, stalls, offers, creatures and structure generation.

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) · [Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
