# Cobblemon 26.4 port: test checklist


## Test lab (level `testlab`, flat, separate from `world`)
Setup already run. Stand on the platform at y=99 (stone, 80x80 around 0,0). Use `/tp 0 100 0` to land there.

| Spot | What is there |
|---|---|
| Water -20..-10 x, 100..101 y, -20..-10 z | Fishing pond (poke rod) |
| 0,100,10 `oak_log[axis=y]` and 2,100,10 `oak_log[axis=x]` | Logs to strip |
| 4,100,10 `oak_sign` | Sign for glow ink |
| 8,100,10 `decorated_pot` | Pot for sherds |
| Chest 10,100,10 | Slots 0-5 sherds (bygone, capture, dome, helix, nostalgic, suspicious), 6 iron axe, 7 bright powder (glow ink), 8 poke rod, 9 poke balls, 10 decorated pot |
| Chest 12,100,10 | Slot 0 poke balls, 1 ultra balls, 2 potions, 3 white mint seeds |

Pokemon spawned by `function cobblemon_test:spawns` (re-run only if they are gone):
magikarp (-15,101,-15), gyarados (0,101,25), pikachu (20,100,20), unown (-20,100,20), vivillon (20,100,-20), tauros (-25,100,0), eevee (25,100,0), lucario (0,100,-25), sinistcha (-10,100,-30), gimmighoul (30,100,30).
Re-place the lab blocks with `function cobblemon_test:setup` (it does not spawn Pokemon).

## Things to test

### Fishing and loot
- [ ] Cast the poke rod in the pond. Bobber is in open water. Catches come, the bobber predicate works (pokerod loot table).
- [ ] Ancient poke rod (if present) gives its own catches.
- [ ] Break a black tumblestone with a stone pickaxe: four shards. With silk touch: the block. (Console-tested 2026-12-23; repeat in game.)
- [ ] Fortune on an ore block gives extra drops.

### Stripping
- [ ] Right-click 0,100,10 with the iron axe: log becomes stripped, axis kept, axe sound plays, axe loses 1 durability.
- [ ] Right-click 2,100,10: axis x kept.
- [ ] Creative or survival with no axe: nothing happens.

### Glow ink (bright powder)
- [ ] Use bright powder on the sign at 4,100,10: text glows, one powder used up.
- [ ] Wax and waxed signs: 26.4 has no waxed sign block, so wax the sign in game first, then try again. Glow must refuse.

### Sherds and pot patterns
- [ ] Craft a decorated pot from four sherds (recipe). Each sherd gives its own pattern on the pot. Check all six patterns: bygone, capture, dome, helix, nostalgic, suspicious.
- [ ] Hold a sherd: the item shows the pattern tooltip (if 26.4 shows it).
- [ ] Place the decorated pot and break it: the sherds drop back.

### Teleport effects
- [ ] Find a move or effect that teleports the user or target. Portal particles at both ends and the teleport sound. (Caller not yet identified; check which features call randomTeleport.)

### Pokemon spawns and models
- [ ] Each lab Pokemon renders with the right model and texture: gyarados (jump texture pack), magikarp (jump forms), unown (letters), vivillon (wings), tauros, eevee, lucario, sinistcha (matcha), gimmighoul.
- [ ] Region-bias forms: spawn a Pikachu and a Pichu in a region (regionbiasforms pack).
- [ ] Shiny Magikarp jump forms (uniqueshinyforms pack).
- [ ] Colored eggs: find or hatch a Pokemon egg. Egg colour matches the types inside (coloredeggs pack, cobbreeding models).
- [ ] Pasture block fix (pasturefix pack).

### Battles
- [ ] Battle a wild Unown or Magikarp. Battle music starts (battle music fix was a comment rewrite only, check it plays).
- [ ] Battle chat shows attract and confusion start and end messages with names, not raw keys (use an attract or confuse move).
- [ ] Catch with poke balls from chest 12,100,10. Catch counts and the Pokemon goes to the party or PC.
- [ ] Level up gains XP and the level-up message appears.

### Party, PC, Pokedex (client)
- [ ] Party overlay draws below the chat (GuiMixin moved to Hud, not run on a client yet).
- [ ] Pokedex screen title reads "Pokédex" (lang key added). PC title reads "PC".
- [ ] Open the Pokedex scanner in first-person: the HUD hides and the scanner draws (new cancel-at-head hook).
- [ ] Interaction wheel labels: "Pokémon", "Player", "Move Select" (lang keys added).
- [ ] Debug keybind category name reads "Cobblemon Debug".
- [ ] Scroll with the party send key held: party slots change (MouseHandler hook).

### Blocks, models and textures
- [ ] White mint crop: plant the seeds at a farmland spot. Each stage renders (texture path fixed to block/crops/white_mint).
- [ ] Orb block (orb_life) walls and ceilings render (texture path fixed).
- [ ] Terrain extender held item renders (texture path fixed).
- [ ] Decorated pots and other pots render with no purple/black missing textures.

### Commands and permissions
- [ ] Non-op player runs commands that need a permission level: they are refused or accepted as the level says.
- [ ] `/cobblemon` commands show suggestions where they should (ChangeBoxWallpaper player suggestions).
- [ ] `/reload` with a player online: no errors in the log (server reload was clean on 2026-12-23).

### Structures and worldgen (needs the normal world, not testlab)
- Console sweep on testlab (2026-12-23): all 67 structure ids placed. Fixed: flowerbed templates used a block name that 26.x lacks (dirt_block), and the crumbling and rooted arch ruins had an empty start pool so they could never place (now they generate underground). Still unexplained: pinkflowerbed_clearing placed at +x on the floating platform but failed at -x. Test on ground in the normal world before calling it fine.
- [ ] Pokecenter villages spawn, and the per-village limit holds (structure pool mixin now applies again).
- [ ] Berry farm structures respect their limit.
- [ ] Shipwreck cove treasure map (fishing boat loot) points at a real shipwreck.
- [ ] Repurposed Structures pack: not installed on live or test, so inactive. Test only if the mod is added.

### Worldgen features (sweep on testlab, 2026-12-23)
- 78 configured features placed with `place feature`. 43 placed on the stone platform. 35 failed; 30 still failed after a retry at ground level (plants) or underground (ores). The flat testlab has only dirt and grass, so stone-target ores can't place there, and plants need natural ground. Inconclusive: re-test these in the normal world at real terrain.
- Ore list still failing on testlab: dawn, dripstone moon, dusk, fire, ice, leaf, moon, nether fire, shiny, sun, thunder, water stone. Apricorn trees, berry groves, mints, medicinal leek, revival herb, saccharine tree, type gems, galarica bushes, hearty grains, ancient wellsprings.

### Spawning
- [ ] Natural spawns in the Overworld biomes produce species.
- [ ] Nether and End: species counts are low (design choice pending). Confirm the spawn is acceptable or ask for more.
- [ ] `the_void`: intentionally no spawns (design choice pending).

### Known gaps (expected to be missing)
- [ ] State-dependent block sounds (water and mimicked block) use one fixed sound per block.
- [ ] Sign-based decorations beyond glow ink: check against expected behaviour.

### Release (do not do without the owner's go-ahead)
- [ ] The public release jar `v1.8.2-26.4-test1` is the old build. Replace it only after this checklist passes.
