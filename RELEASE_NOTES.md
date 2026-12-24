# Cobblemon 1.8.2 for Minecraft 26.4 (Fabric)

Unofficial Fabric port of Cobblemon 1.8.2. The original mod is by the Cobblemon contributors (MPL-2.0).
Pokémon models and animations are CC BY-NC 3.0. Source code is in this repository.

**Servers on test build 2 should update now.** In that build any player can run Cobblemon's admin commands
(give Pokémon, edit parties, and so on). This release fixes it.

## Fixed since test build 2
- Admin commands are refused to players without permission, and permission mods can grant them
- The game crashed when another player sent you a request, such as a trade
- Battle: R hides the menu again so you can move around
- Riding: Left Shift dismounts, and the hint shows the right key
- Cooking pot: the Cook button works, and the recipe book has its search tab and own settings
- Brewing, composting, axe stripping, beehive shearing, dispensers and villager job blocks work with Cobblemon items and blocks
- Tall hearty grain generates in the world
- Sounds: original volume, pitch and effects; underwater music
- Glowing layers, player icons and enchanted items look like the original
- `/levelup <slot>` works without a player name

## Tested in game
Starter, catching, evolving, riding, wild battles, player battles, trading, breeding and hatching, PC, pasture, cooking pot, TM machine, fossil machine,
fishing, Pokédex, display case, gilded chest, a new normal world (ores, berries, trees, structures, wild spawns),
and two players on one server.

## Not tested
Water and dive riding, spectating battles, NPC and dialogue screens, PC wallpapers, underwater music,
long play sessions, busy servers, and most other mods. Back up your world first.

## Left out
- LambDynamicLights support
- The settings screen of the bundled breeding add-on (edit `config/cobbreeding/main.json` instead)

## Install (client and server)
- Minecraft 26.4 with Java 25
- Fabric Loader 0.20.1 or newer
- Fabric API 0.170.1+26.4.1 or newer (0.169.4 does not work)
- Fabric Language Kotlin 1.14.2+kotlin.2.4.21 or newer
- The Cobblemon jar below

If the game crashes at launch with Mod Menu installed, update or remove Mod Menu.
