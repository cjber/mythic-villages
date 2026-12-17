# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

### Added

- Config switches for each culture's villages, and a village spacing multiplier, so packs can turn a culture off or space villages out.
- A boss bar for guardians, shown to players within 32 blocks, with a config switch to hide it.
- Merchants sell an explorer map to the next culture's nearest village, and expert cartographers sell all four.
- Tags for guardians, coins, weapons, trophies and villages, and map tags for each village, for other mods and packs.
- Redrawn guardian skins and a new icon: the Minotaur's face in pixel art.
- Two village layouts for each culture, with the shrine on the north or south edge and lamp posts around the plaza.
- Supply chests in both houses of every village, each using a culture loot table of local goods, coins and trinkets.
- Crafting recipes for every culture's stall block and weapon.
- Advancements for defeating each culture's guardian and a Trophy Hunter challenge for collecting all four trophies.
- Config file at `config/mythicvillages.json` for guardian health, guardian damage, coin drop chance and leash radius.
- Village merchants and guardians now use translated names.

### Fixed

- Guardians now stay within a configurable distance of where they spawned, as documented, and ignore players outside it.
- Village supply chests sit on the house floor instead of sunk into it.

## [0.1.0] - 2026-12-16

### Added

- Four cultural villages (Hellenic, Norse, Egyptian, Japanese) that generate in matching biomes with their own architecture, market stall and shrine.
- A merchant profession per culture with stall points of interest and trades for its coin, weapon and trophy.
- Four mythic creatures (Minotaur, Fenrir, Sphinx, Kitsune) with distinct stats and behaviour, trophy drops, spawn eggs and models.
- Custom items tied to each culture: coin, weapon, trophy, and stall block.
