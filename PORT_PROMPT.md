# Cobblemon -> Minecraft 26.4 (Fabric only) — standing instructions

Goal: a Cobblemon jar for Minecraft 26.4 on Fabric that runs on the terra server (/home/deezer/minecraft-terra)
with the same features and behaviour as Cobblemon 1.8.5 (source: /mnt/ssdshare/cobblemon-main.zip, 1.21.1).
Done means: builds with zero compile errors, boots on a 26.4 test server copy with no errors in the log,
and the feature list below is checked off.

## Where things are
- Working repo: /home/deezer/cobblemon-26.4 (git; base commit eff3fbb = unofficial 26.1.2 port by Scwunge, retargeted to 26.4 by probe; ~3,574 compile errors at start).
- Reference 26.1.2 port (read-only, compiles clean): /home/deezer/cobblemon-ref-26.1
- Original 1.21.1 source (read-only): /mnt/ssdshare/cobblemon-main.zip (mod_version 1.8.5)
- Old attempt (superseded, keep for lookups): /home/deezer/cobblemon-26.4-old-attempt
- Fixer helpers: /tmp/claude-1000/-home-deezer/87e1d9c6-56e1-4594-a268-cf78cbe5ec78/scratchpad/fixer.py (position-based rename from compile log)
- Live server: /home/deezer/minecraft-terra — NEVER modify. Test copies only.
- Versions: Minecraft 26.4, Fabric Loader 0.20.1, Fabric API 0.170.1+26.4.1, Loom 1.19.7, Gradle 9.8.0, Java 25, Kotlin 2.4.21 (see gradle/libs.versions.toml).

## Rules
- Fabric only. NeoForge is out of scope.
- Integrations with no 26.4 build (JEI, AppleSkin, Mod Menu, C2ME, LambDynamicLights, Adorn) are dropped.
- Do NOT copy any jar into /home/deezer/minecraft-terra/mods and do NOT restart the live server. Deploy only after the user approves.
- The terra world is kept (not reset). The "delete everything past 700 blocks from spawn" request applies to a COPY of the world for testing only; the live world is untouched.
- Each fix: compile, read the new errors, fix the root cause once. Commit to git after each verified step (one logical change per commit).
- Put every shortcut in code as `// shortcut: <limit>, <when to upgrade>`.
- Keep a list of anything not verified in PORT_NOTES.md.

## Procedure per tick
1. `cd ~/cobblemon-26.4 && ./gradlew compileKotlin --no-daemon --continue > compile.log 2>&1`, then count `^e: ` lines and group by message.
2. Fix the largest group of root causes first. Prefer small position-based rewrites and shim functions in util/CompatShims.kt over touching many call sites.
3. Look up any 26.4 API with `javap -cp <minecraft-merged-deobf-26.4.jar> <class>` (jar under ~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged-deobf/26.4/).
4. When compile errors reach 0: build the jar (`./gradlew build --no-daemon`), copy to a test server, boot it headless, and read the log for errors.
5. Compare features against the 1.8.5 source (ssdshare zip) for anything the reference port dropped or changed.

## Done checklist
- [ ] compileKotlin: 0 errors
- [ ] `./gradlew build` produces the Cobblemon 26.4 jar
- [ ] test server (copy of terra, 26.4 + Fabric API + the terra server mods) boots with no errors in the log
- [ ] Pokémon spawn, battle, capture, PC, party, evolution, berries, pasture, rides render and work (checked by a server-side smoke test where possible; list anything that needs a human in game)
- [ ] feature list compared with the 1.8.5 source; differences recorded
- [ ] report to the user: what was verified, what was not, and that deploy needs approval

## Progress log
- Start: 3574 compile errors (base eff3fbb).
- SoundType -> BlockSoundSets (+ 30 custom sets as datapack JSON); getSoundType overrides dropped (shortcut: state-dependent sounds lost).
- Buffer collection helpers: FriendlyByteBuf.writeCollection/readCollection (VarInt) added; imports wired.
- DESTROY -> POPPED, setScreen -> setScreenAndShow, MoveControl<PokemonEntity>.
- CompatShims: clamp, sidedSuccessCompat, ownerUUID, suggestStrings, propertiesCodec/simpleCodec (shortcut: codecs drop properties).
- Stale net.minecraft imports rewritten (scratch imports.py).
- 2383 errors. Open: MultiBufferSource (99) + getBuffer (31) rendering, ContextAwarePredicate (23, advancement criteria redesigned in 26.4), DispenseItemBehavior (21), screen (20), KEYSYM (20).
- Tick (03:2x): PushReaction.BLOCK -> IMMOVEABLE; InputConstants.Type.KEYSYM -> KEYBOARD. 2344 errors.
  Note: DispenseItemBehavior, SingletonArgumentInfo, FeaturePlaceContext and ContextAwarePredicate are not in the 26.4 jar at all: each needs a redesign, not a rename.
- Tick (03:3x): advancement criteria ContextAwarePredicate -> EntityPredicate.CODEC (shortcut: custom criterion conditions now match on EntityPredicate only, not the old full predicate). 2293 errors.
- Tick (03:4x): DispenseItemBehavior -> DispenseBehavior (26.x name); BlockPos.bottomCenter shim added. 2253 errors.
- Tick (03:5x): KeyEvent.scancode -> keycode(); Minecraft.screen -> minecraft.gui.screen() (26.4 moved the accessor to Gui). 2218 errors.
  Remaining: MultiBufferSource 99 + getBuffer 31 (rendering), SingletonArgumentInfo 15, FeaturePlaceContext 12, BlockStateConfiguration 12 (worldgen redesign).
- Tick (04:0x): SoundEvent -> Holder.direct(...) at 53 UI sound call sites (scratch wrapholder.py). 2165 errors.
  Findings for the next ticks (these are redesigns, not renames, do not batch-rename):
  - Command argument types: SingletonArgumentInfo/ArgumentTypeInfo gone; 26.4 uses SerializableArgument + SerializableArgumentTypes.bootstrap. Affects Cobblemon.kt:598-603 and CobblemonImplementation.registerCommandArgument.
  - Block entity NBT: ContainerHelper.load/saveAllItems now take ValueInput/ValueOutput, not HolderLookup.Provider (~10 errors, CampfireBlockEntity, DiscShelfBlockEntity).
  - Worldgen: FeaturePlaceContext, BlockStateConfiguration, ConfiguredFeature, PlacementModifierType, NoneFeatureConfiguration are not in the 26.4 jar at those names.
  - Rendering: 255 'extractRenderState' arg-count errors, 47 'extractWidgetRenderState', MultiBufferSource 99, getBuffer 31; needs the submit/RenderState pipeline.
- Tick (04:1x): BlockPos.center shim (Vec3.atCenterOf) + imports in affected files. 2156 errors.
- Tick (04:3x): FormattedText.string shim (getString(Int.MAX_VALUE), shortcut: no length cap); buffer.registryAccess() -> registries() as HolderLookup.Provider (shortcut: cast assumes the server registry is a HolderLookup.Provider, true in practice); PokedexTooltip visit -> visitUnbounded. 2130 errors.
- Tick (05:0x): render API. Widgets: 4-arg extractWidgetRenderState becomes a public helper; the 1-arg protected override forwards with mouse/partial from GuiGraphicsExtractor (55 files). Screens: same with extractScreenRenderState (28 files). Vanilla-widget calls use 1-arg extractRenderState. Removed `override` on codec()/spawnFallingLeavesParticle that no longer exist (43 sites). SHORTCUT: codec() is now a plain method, not used by the 26.x registry for these blocks. 1729 errors.
  Open: 'overrides nothing' 150 (extractContents/extractContent/isValidBonemealTarget/performBonemeal: check each, these ARE behavior, do not just drop override), MultiBufferSource 99 + getBuffer 31, SingletonArgumentInfo 15.
- Tick (05:1x): bonemeal hooks get the 26.x BonemealSource parameter (29 sites); extractContents (AbstractButton, 1-arg) and extractContent (2-arg) overrides use the forwarder pattern (34 + 22); getUpdateTag and every HolderLookup.Provider type in our code widened to HolderGetter.Provider (26.4 passes the getter type; supertype, so callers still compile); RegistryAccess casts where needed. 1556 errors.
  Open: MultiBufferSource 99 + getBuffer 31 (rendering), SingletonArgumentInfo 15, DynamicOps encode mismatch ~41 (codec redesign), readList receiver mismatch, RenderPipeline/OIT.
- Tick (05:3x): DynamicOps type params bounded `<T : Any>` (17 files, 26.x DynamicOps<T : Any>); plain-buffer readList returning MutableList (BufferUtils). 1312 errors.
- Tick (05:4x): extractBackground forwarders (4 sites). 1308 errors.
  Remaining 44 'overrides nothing' are each behaviour-bearing and need a case-by-case call, not a bulk drop: spawnDestroyParticles (2), narrationPriority (2, now takes NarrationTrigger), isInstantenous/applyInstantenousEffect (2+2, mob effect API), getPositions/type (placement modifiers, 3+3), update (DataFixer, 1), tryApplyToSign (1), PartyOverlay extractRenderState(DeltaTracker, bool, bool) (3).
- Tick (06:0x): no change this tick; 1308 errors. MultiBufferSource (99) is spread over ~35 renderer/GUI files (PokemonRenderer 8, LegacyItemRendering 5, LegacyEntityRenderer 5, ...). Needs a 26.4 render-state design (extractRenderState + SubmitNodeCollector), not a mechanical pass. Loop paused here for a design decision; see the summary in the chat.
- Session 2026-12-23 (continued, user said keep going): render and registry work done. Kotlin 0 errors; Java 0 errors; `./gradlew build` succeeds (build/libs/Cobblemon-fabric-1.8.2+26.4.jar).
  - Dynamic textures: common/client/render/texture/DynamicTexture.kt (TextureProvider on the 26.x texture manager).
  - Item tint, range-select, select, and special renderer registries: filled from four bootstrap mixins (CobblemonItemRegistries). Declarations run inside the bootstrap; unverified at runtime.
  - Legacy text: drawText helper submits to the deferred node collector; non-deferred text is skipped (shortcut).
  - Dropped with no 26.4 target (shortcut, each needs a redesign later): ItemInHandRendererMixin, ItemInHandLayerMixin (recall/Pokedex first-person arm), RecipeBookComponentMixin (cooking pot search tab; search tab now uses the campfire category), SimpleBlockFeatureMixin (hearty grains double-block), ShearsDispenserBehaviorMixin, BrewingStandBlockEntityMixin (custom brewing), LambDynamicLights integration (user agreed), sherd decorated pot patterns (data-driven now; no datapack entries yet), menu/renderer registrations moved to bootstrap mixins.
  - Access widener: 7 stale entries removed.
  - Test boot: test copy at /home/deezer/cobblemon-test-terra (not the live server). First boot blocked on fabric-language-kotlin 1.14.2+kotlin.2.4.21 (the live server needs it added before deploy).
- Session 2026-12-23 (boot work, test copy only): the server now boots to `Done` on the test copy with Cobblemon loaded (boot20). Commits, in order:
  - Dispenser: DispenserBehaviorRegistry chained through a DispenserBlock.getDispenseMethods mixin (replaces the DISPENSER_REGISTRY accessor).
  - Worldgen data: 78 features flattened (no `config` wrapper); 226 files block states as `"id"`/`{"id","properties"}`; provider types `minecraft:simple`/`minecraft:weighted`; 37 `random_offset` placements become `minecraft:offset` (x and z from xz_spread, y from y_spread).
  - Advancements: conditions in the 26.x object form (single condition unwrapped, several in all_of); `recipe` becomes `recipes`; `block_state_property` becomes `match_block`; entity predicates wrapped in entity_properties with sub-predicate ids; dangling candy and relic/vivichoke/leek recipe references point at recipes that exist (remapped to the same output).
  - Loot: uniform number providers typed (72 files); LootInjector takes the nested table holder from the loot registry lookup (LootTableEvents.MODIFY), not a stand-alone unbound holder.
  - Commands: `requires { }` lambdas and `permission()`/`appendRequirement()`/`requiresWithPermission()` routed through `commandRequirement` (Fabric's FabricPermissionCommandCheck with the Cobblemon check as fallback for CommandSourceStack; parse-time function checks allowed). Brigadier integer/float/string/bool arguments switched to the vanilla serializable argument classes (26.x rejects plain Brigadier types). The wallpaper suggestion is a ServerOnlyCustomSuggestion.
  - Datafixer: CobblemonRootSchema receives a null parent (shortcut: unchecked null helper).
  - Shortcuts added: commandRequirement uses an impl class (FabricPermissionCommandCheck) because the public custom() takes a constant fallback; the parse-time path is permissive by design.
  - Verified on the test copy: boot to Done with 0 registry errors; the bundled cobbletowns spawn functions parse; console `function` and `spawnpokemon` run without errors (spawn result itself not checked in-world).
  - Still open: the probe for `components=` on item selectors (not used by cobbletowns); in-game behaviour (commands with a real player, loot injection, datafixer, client-side rendering) is not tested; the Fabric validator is the one the server boots with, and the command requirements rely on it.
  - Live server (/home/deezer/minecraft-terra) untouched. Deploy needs: fabric-language-kotlin 1.14.2+kotlin.2.4.21, fabric-api 0.170.1+26.4.1 (replacing 0.169.4), the Cobblemon jar, and explicit user approval.
- Session 2026-12-23 (diagnostics pass, test server only):
  - Loot tables (644 files): old `conditions`/`functions`/`function` keys are ignored by 26.x. They became `condition`/`modifier`/`type`. Before the fix, silk touch and fortune never applied (91 "Unreachable entry" warnings). Fabric `fabric:load_conditions` keep their own key. Verified in-game console: stone pickaxe drops 4 black tumblestone; silk touch drops the block.
  - Entity sub-predicate types now register under their full id (`cobblemon:poke_bobber`); the path-only registration put it in the minecraft namespace. Pokerod bobber check uses that key.
  - Treasure map destination is a structure tag (`cobblemon:shipwreck_coves/*`), since 26.x reads destinations as tags.
  - Spawn data: all 873 species ids in spawn pools exist in the species data (form properties ignored).
  - Smoke test on the test server: 27 species spawned via `spawnpokemon` with no exceptions.
  - Startup: test server reaches `Done` with 0 errors and 0 unreachable-entry warnings. Remaining warnings come from other mods (clumps refmap, Screen and Create class loading).
  - Shortcut ledger: 37 comments. The battle-music placeholder is stale (every battle sets the track before use); the comment should be rewritten. Visible gaps still open: sherd pots do not decorate, sign glow ink does nothing, stripping has no durability or sound, teleport particles are not replayed, and state-dependent block sounds are lost.
  - Not checked: real player sessions, fishing with a real bobber, and client rendering.
- Session 2026-12-23, second pass (static checks plus test-server boots; client not run):
  - Structure pool mixin constructor takes HolderGetter (26.x). Before, the whole mixin failed, so the pokecenter and berry-farm limits were off.
  - Client mixins: SnapshotWarningMixin targets Gui (addInitialScreens moved). GuiMixin is now on Hud (extractCameraOverlays, extractRenderState); the hideGui redirect had no target, so the Pokédex HUD-hide is a HEAD cancel while scanning in first person. Compiled, not run on a client.
  - All 108 mixin target classes and 139 method references checked against the 26.4 jar. Only the four above were wrong; the JetMixin hit is a commented-out line.
  - Models: white mint, orb life and terrain extender texture paths fixed; 3,356 texture refs resolve; BOM removed from 15 models and showdown.json; 2,966 sound refs resolve; all JSON parses.
  - Attract and confusion statuses used missing keys (battle chat showed raw keys). Now use the start/end keys; zh_hk keys renamed to match.
  - Six missing English strings added (Pokédex and PC titles, wheel labels, debug keybind category).
  - Open, design-level: sherd pottery does not decorate. 26.x links a sherd to a pattern through the PROVIDES_POTTERY_PATTERN item component, and pattern entries are datapack-loaded, so the link cannot be set at item registration without a design choice. DecoratedPotPatternsMixin targets getPatternFromItem, which 26.4 removed; it is dead code.
- Session 2026-12-23, sherds: each sherd item sets its pot pattern with Item.Properties.potPattern (the key form vanilla uses), and data/cobblemon/decorated_pot_pattern/*_pottery_pattern.json point at the existing textures. Removed the dead DecoratedPotPatternsMixin and the sherds package. Test server boots clean with the new jar (f067bfe0). Not checked in game: a real pot decorated with a sherd, since no player was online to test it.
- Session 2026-12-23, third pass (static checks; test server boots, /reload clean):
  - Access widener: all 76 v2 entries checked against the 26.4 jar; one entry for a removed ClientboundAddEntityPacket constructor dropped. Constructor entries match.
  - Accessor and invoker mixins: all 24 targets checked; the four constructor invokers match 26.4 signatures.
  - Bundled pack formats: resource packs 84 -> 104, the repurposed-structures datapack 101 -> 129 (26.4 resource_major 104, data_major 129). Repurposed Structures and Adorn are not installed on live or test, so those two packs are inactive for now.
  - Mod metadata: rendered fabric.mod.json matches the installed fabric-api, language-kotlin and loader versions.
  - Not checked: client mixin handler parameter types (need a client run), and the colored eggs and region-bias packs on a real client.
- Session 2026-12-23, bug-fix job (until 21:00): stripping plays the axe sound and wears the axe; battle music placeholder comment rewritten; glow ink implements SignApplicator (glows the sign, refuses waxed signs, uses up the ink). Test boot clean on dfccd80a. Not deployed; no public release change.
- bug-fix job: randomTeleport plays portal particles and the teleport sound when asked (5bc7512a boot clean). Teleport shortcut closed.
- bug-fix job (to 22:00): GameRenderer mixin handler took DeltaTracker/boolean but render() has no arguments in 26.x (client would fail to load it) -> fixed 45d47ac1. Mixin handler parameter types checked by name against 26.4 targets; the rest were parser noise after manual reading. Entrypoint classes all exist. Test boot clean on 45d47ac1.
- bug-fix/test job (to 11pm): structure sweep found the flowerbed dirt_block name (fixed, 7 NBT files). Arch ruins start pool change (34217305) was WRONG and is reverted: the empty pool is deliberate, arches are worldgen features. pinkflowerbed_clearing is fine: 20 of 28 pool weights are empty. Spawn sweep: all 1025 species spawn without errors.
- testing pass (to 11pm): full loot sweep on fixed jar: 740 tables, 689 drops, 51 validate warnings all console-context (tool/block entity). Structure start pools all resolve now except unused pool ruins/cave_support (missing fossils/decorations/stone_pillar1, no references; left alone).
- Session 2026-12-23 late, review of the earlier fixes, first real client run (Xvfb on this server, tools/client_run.sh + tools/xin.py; Mod Menu disabled, no sound device):
  - Client crashed at launch, every player was kicked on join, every Cobblemon screen disconnected the player, and battles crashed. All fixed and seen working: title screen, join, starter pick, party HUD, send out, battle won with a move, summary, Pokédex, scanner, sherd pots, glow ink (uses exactly one).
  - Earlier fixes that were wrong: access widener entry 830d84a2 (constructor still exists; broke Pokémon spawn packets), arch ruins pool, glow ink used two items, teleport helper replaced by vanilla randomTeleport.
  - "All mixin references checked" was wrong: names only. All mixin configs now have defaultRequire 1, and every target class was loaded with all injections applied. tools/mixcheck.py does the static check (nested classes show as ???).
  - Loot conversion re-checked against vanilla 26.4 keys: 1,482 modifiers and every condition kept.
  - Not tested: sounds, PC, trading, riding, pasture, fishing, evolution, NPC and config screens, two players, natural terrain.
- Release 2026-12-24: v1.8.2-26.4. Fixed since test build 2: see RELEASE_NOTES.md. The exact release jar was run on a server and in a clean client (only Fabric API and Kotlin beside it): join, evolve. Two players: trade, battle. Breeding: egg laid, collected, hatched. Not tested: water and dive rides, spectating, NPC and dialogue screens, wallpapers.
