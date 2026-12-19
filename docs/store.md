# Mythic Villages

Mythic Villages adds four villages inspired by real-world cultures to Minecraft 1.21.1. Each culture has its own village layout, buildings, merchants, coin, weapon, trophy and mythic guardian.

![Hellenic village](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/hellenic-village.png)

A Hellenic village with its columned temple, paved agora, market stall, side houses and Minotaur guardian on natural plains terrain.

## Cultures

| Culture | Where it builds | Coin | Weapon | Guardian | Trophy |
|---|---|---|---|---|---|
| Hellenic | Plains, meadows, sunflower plains and forests | Drachma | Hoplite Spear | Minotaur | Minotaur Horn |
| Norse | Taiga and snowy plains | Silver Arm Ring | Bearded Axe | Fenrir | Fenrir Fang |
| Egyptian | Deserts, badlands and savanna | Scarab Talisman | Khopesh | Sphinx | Sphinx Riddle Stone |
| Japanese | Cherry groves, birch forests and dark forests | Koban | Katana | Kitsune | Kitsune Tail |

## Villages and traders

Each culture has two village layouts built from its own start piece, terrain matching streets and several building types in different sizes. The streets and buildings follow the terrain as a jigsaw village generates.

- Hellenic: a blue roofed temple with a columned porch, a paved agora with a market stall, white houses and a colonnaded stoa.
- Norse: a steep roofed timber mead hall, a turf roofed longhouse and cabins inside a log palisade, with a campfire in the plaza.
- Egyptian: a walled courtyard with a striped obelisk and pylon gate, flat roofed mud brick homes with parapets, rooftop awnings and orange trimmed stalls.
- Japanese: a three tier pagoda, a red torii gate, engawa houses with wooden verandas and deep slate tile roofs, and cherry trees.

Three merchants spawn near the market stall with the culture's profession and use the culture's stall as their workstation. The guardian stands on a plinth in the center. Buildings hold supply chests with local goods and a chance of the culture's coin or trinket.

- Level 1 merchants buy 4 coins for an emerald and sell the culture's weapon for 9 emeralds.
- Level 2 merchants buy the culture's guardian trophy for 6 emeralds.
- Level 3 merchants sell the guardian trophy for 14 emeralds.

You can craft a stall from four planks and one of its culture's coins. Each weapon also has a crafting recipe: the Hoplite Spear and Katana use an iron ingot and two sticks, the Khopesh uses a gold ingot and two sticks, and the Bearded Axe uses three iron ingots and two sticks.

## Mythic guardians

Each guardian has its own model and texture, is hostile, stays near its village center and drops its trophy. It also has a chance to drop 1 to 3 of its culture's coins. Spawn eggs are in the Mythic Villages creative tab.

- Minotaur: slow, tough and armoured.
- Fenrir: fast and immune to fire.
- Sphinx: each hit applies Weakness.
- Kitsune: immune to fire, and sometimes teleports when hurt.

Defeating each guardian completes an advancement, and carrying all four trophies completes the Trophy Hunter challenge.

## Configuration

The mod writes `config/mythicvillages.json` on first start. Restart after editing it.

- `guardianHealthMultiplier`: scales guardian health, default 1.0.
- `guardianDamageMultiplier`: scales guardian damage, default 1.0.
- `coinDropChance`: chance of a coin drop, default 0.6.

## Compatibility

Minecraft 1.21.1 Java Edition with Fabric Loader 0.20.1 or later and Fabric API. Works in singleplayer and on dedicated servers. Install the mod on the server and on every client that connects.

## Screenshots

![Hellenic village](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/hellenic-village.png)

A Hellenic village with its columned temple, paved agora, market stall, side houses and Minotaur guardian on natural plains terrain.

![Minotaur guardian](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/minotaur-guardian.png)

The Minotaur guardian on its stone plinth in front of the Hellenic temple.

![Norse village](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/norse-village.png)

A Norse village with its timber mead hall, turf roofed longhouse, log palisade, campfire and stone paths on natural taiga terrain.

![Egyptian village](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/egyptian-village.png)

An Egyptian village with its walled obelisk courtyard, pylon gate, flat roofed mud brick homes and orange awnings on natural desert terrain.

![Japanese village](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/japanese-village.png)

A Japanese village with its three tier pagoda, red torii gate, engawa houses and cherry trees on natural cherry grove terrain.

![Kitsune guardian](https://raw.githubusercontent.com/cjber/mythic-villages/main/docs/screenshots/kitsune-guardian.png)

The Kitsune guardian on its plinth in front of the Japanese pagoda, with its nine tails spread behind it.
