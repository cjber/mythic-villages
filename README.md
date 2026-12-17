<p align="center"><img src="media/icon-400.png" width="128" height="128" alt="The Minotaur guardian's face in pixel art"></p>

# Mythic Villages

[![CI](https://github.com/cjber/mythic-villages/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/mythic-villages/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/mythic-villages)](https://github.com/cjber/mythic-villages/releases)

Four new villages for Minecraft 1.21.1: Hellenic, Norse, Egyptian and Japanese. Each one is built in its own style, has merchants who trade in its own coin, and is guarded by a creature from its own myths: a Minotaur, Fenrir, a Sphinx or a Kitsune. The villages replace nothing in vanilla. They generate beside it, in biomes that suit them.

![A Hellenic village in both layouts](docs/screenshots/hellenic-layouts.png)

A Hellenic village in both of its layouts, with the paved plaza, market stall, two houses and the shrine.

## Playing it

Fly or walk to the biome a culture likes (the table below), find its village, and talk to the merchants. They sell the culture's weapon for emeralds and buy its coins. The guardian stands on the shrine at the edge of the village. Beat it and it drops its trophy, which merchants buy for more emeralds, and sometimes a few coins.

A guardian never wanders far from where it stood when it spawned. Its health shows as a boss bar to anyone within 32 blocks, so you know how the fight is going.

![The Minotaur guardian with its boss bar](docs/screenshots/guardian-boss-bar.png)

The Minotaur at 60 per cent health. The bar appears when you come within 32 blocks and follows its health.

| Culture | Biomes | Coin | Weapon | Guardian | Trophy |
|---|---|---|---|---|---|
| Hellenic | plains, meadows, sunflower plains, forests | Drachma | Hoplite Spear | Minotaur | Minotaur Horn |
| Norse | taiga, snowy plains | Silver Arm Ring | Bearded Axe | Fenrir | Fenrir Fang |
| Egyptian | desert, badlands, savanna | Scarab Talisman | Khopesh | Sphinx | Sphinx Riddle Stone |
| Japanese | cherry grove, birch and dark forest | Koban | Katana | Kitsune | Kitsune Tail |

Three merchants live in every village. At level 1 they buy 4 coins for an emerald and sell the weapon for 9 emeralds. At level 2 they buy the trophy for 6 emeralds, and also sell an explorer map to the next culture's nearest village, for 10 emeralds and a compass. At level 3 they sell the trophy for 14 emeralds. Expert cartographers sell a map to each of the four cultures.

![A supply chest in a Norse house](docs/screenshots/norse-supply-chest.png)

Each house holds a supply chest with local goods and now and then a coin or trinket.

The guardians:

- Minotaur: slow and tough, with 60 health and 6 armour.
- Fenrir: fast, with 45 health, and immune to fire.
- Sphinx: 50 health, and every hit applies Weakness.
- Kitsune: 40 health, immune to fire, and sometimes teleports when hurt.

Beating each guardian earns an advancement. Carry all four trophies at once for the Trophy Hunter challenge. Spawn eggs for the guardians are in the Mythic Villages creative tab.

You can craft a stall block from four planks and one of the culture's coins. The Hoplite Spear and the Katana take an iron ingot and two sticks, the Khopesh takes a gold ingot and two sticks, and the Bearded Axe takes three iron ingots and two sticks.

## Install

You need Minecraft 1.21.1 (Java Edition), Java 21, [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or later and [Fabric API](https://modrinth.com/mod/fabric-api). Put the jar in the `mods` folder of your server and of every client that joins it.

Villages generate in new chunks only. To try one in an existing world, stand where you want it and run `/place structure mythicvillages:hellenic_village`, or `norse_village`, `egyptian_village` or `japanese_village`. `/locate structure mythicvillages:hellenic_village` finds the nearest one.

## Configuration

The mod writes `config/mythicvillages.json` on first start and works without editing it. Restart the game or server after changing it. Numbers outside the range are clamped, and a missing or broken file uses the defaults.

```json
{
  "guardianHealthMultiplier": 1.0,
  "guardianDamageMultiplier": 1.0,
  "coinDropChance": 0.6,
  "villageSpacingMultiplier": 1.0,
  "guardianLeashRadius": 24,
  "guardianBossBar": true,
  "cultures": { "hellenic": true, "norse": true, "egyptian": true, "japanese": true }
}
```

- `guardianHealthMultiplier` and `guardianDamageMultiplier` scale every guardian, from 0.25 to 4.0.
- `coinDropChance` is the chance a guardian drops 1 to 3 coins, from 0.0 to 1.0.
- `villageSpacingMultiplier` stretches or shrinks the distance between villages of a culture, from 0.5 to 4.0. At 2.0 they are twice as far apart.
- `guardianLeashRadius` is how many blocks a guardian may roam from where it spawned, from 8 to 64.
- `guardianBossBar` turns the boss bar off.
- `cultures` switches a culture's villages off with `false`. Villages already generated stay.

## For modpack makers

Guardians are in the entity tag `mythicvillages:guardians`. The items are in the tags `mythicvillages:coins`, `mythicvillages:weapons` and `mythicvillages:trophies`, and the weapons are also in the vanilla sword and axe tags. The villages are in the structure tag `mythicvillages:villages`, and each has an explorer map tag such as `mythicvillages:on_hellenic_village_maps`. Everything lives in the `mythicvillages` namespace.

## More screenshots

![Norse villages in both layouts](docs/screenshots/norse-layouts.png)

Norse villages with spruce halls and stone paths.

![Egyptian villages in both layouts](docs/screenshots/egyptian-layouts.png)

Egyptian villages with sandstone walls and orange awnings.

![Fenrir on the Norse shrine](docs/screenshots/norse-guardian.png)

Fenrir guards the Norse shrine.

![The Sphinx on its plinth](docs/screenshots/egyptian-guardian.png)

The Sphinx on its gold plinth.

![The Kitsune on the Japanese shrine](docs/screenshots/japanese-guardian.png)

The Kitsune on the Japanese shrine.

![The Minotaur on its shrine](docs/screenshots/hellenic-guardian.png)

The Minotaur on the Hellenic shrine plinth.

## Development

```sh
./gradlew spotlessApply         # format Java sources
./gradlew spotlessCheck build   # format check, compile, unit tests, jar in build/libs
./gradlew runGametest           # headless server game tests
./gradlew runClient             # client with the mod loaded
scripts/capture.sh              # rebuild docs/screenshots on Xvfb
```

Loom needs JDK 25 or newer to run; the mod compiles for Java 21. Common code lives in `src/main`, client rendering in `src/client`, and server game tests in `src/gametest`. Village templates and pixel art are generated by `tools/generate_structures.py` and `tools/generate_assets.py`. See [AGENTS.md](AGENTS.md) for conventions and [THIRD_PARTY.md](THIRD_PARTY.md) for credits.

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) · [Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
