# Changes in Wayfarer's Compat

Wayfarer's Compat is a modified version of Kilt v21.1.13 (https://github.com/KiltMC/Kilt, LGPL-2.1). As the LGPL
requires, this page records what was changed. Wayfarer's Compat is made from Nytheria Compat 1.0.10; the entries below
1.0.0 are that mod's history and keep the names it used.

Every upstream source file that was modified (Java and Kotlin files in `src/`, `compat/`, `remap/`, `forge/`, `fml/` and `loader/`)
carries a dated notice in its header: "Changed by the Wayfarer's Compat project between YYYY-MM-DD and YYYY-MM-DD", with
the upstream project and licence it is based on. An existing licence header in a file is left as it was; the notice comes
directly after it. The script `tools/licence/add-change-notices.py` (Python 3, run from the repository root) finds the
modified files with git and refreshes these notices; `--check` only reports files whose notice is missing or out of date.

## Wayfarer's Compat 1.0.1

2026-12-18.

- Wayfarer's Compat now requires Nytheria Quests (`nytheriaquests`) and, on a client, Wayfarer's Welcome
  (`wayfarerswelcome`), in any version. It is meant to run as part of the Nytheria setup. Nytheria Quests is a
  `depends` entry of `fabric.mod.json`; Wayfarer's Welcome is checked at start on the client only, because a `depends`
  entry would also make a dedicated server ask for that client mod.
- Credits corrected: `NOTICE` no longer names Team Reborn Energy and ModMenu Badges Lib (not in the jar) and now names
  ModLauncher, Iris and Quilt Loader, whose code the jar contains. A contributor handle in `fabric.mod.json` is
  corrected (vgskye).

## Wayfarer's Compat 1.0.0

New name and identity, made from Nytheria Compat 1.0.10:

- Mod id `wayfarers_compat`, package `dev.wayfarers.compat`, mixin member prefix `wayfarerscompat$`, class names
  `WayfarersCompat*`, cache folder `.wayfarers_compat/`, override file `config/wayfarers_compat_overrides.json`.
- The override file and the `-Dnytheriacompat.*` options of 1.0.10 are no longer read. `provides: kilt` stays.
  The mod declares that it does not run together with Nytheria Compat.
- `fabric.mod.json` says that this is a fork of Kilt and lists Kilt's authors. The nested jars built here carry their
  licence file, and the two compatibility jars declare LGPL-2.1 as their sources do.

Less interference (world). Content that is not from the four mods behaves like vanilla with Fabric API again:

- Comparators after a block entity removal, lava setting blocks on fire, pathfinding next to fluids, riding a vehicle,
  and a saving entity that throws: the NeoForge behaviour applies to the four mods' content only.
- Nether fortresses spawn vanilla's list plus what the four mods add; a data pack's spawn override has no effect again.
- Vanilla time packet (unless the day time speed was changed), no extra command resend after `/reload`, no extra
  position check for command arguments. The connection setup only re-orders packet filters that are already installed.
- Only vanilla shears carve pumpkins, dripstone drips as in vanilla, chest subclasses without vanilla's block
  properties no longer crash, and hashing an unregistered registry holder no longer throws.

Mods it accepts:

- All four mods are needed: with one missing the game stops at start and names it.
- The four mods are accepted in any version. A version that was not tested gets one warning and loads.
- A NeoForge mod other than Cataclysm, Astral Dimension, Lionfish API and Curios no longer stops the game: its jar is
  ignored with one log line (also a Sinytra Connector jar). No other mods are required any more.

Less interference (client), for content that is not from the four mods:

- Block entities are no longer culled; only those of the four mods are, by their own box.
- A Fabric wrapper model keeps its own quads, transforms, particle icon and render passes; the wrapped model is asked
  directly only when it is a NeoForge model.
- Vanilla and Fabric elytra use vanilla's flight update, and a Fabric fluid without a render handler has none.
- Quad alpha and baked light are vanilla again. Fog setup, the local player while the camera is elsewhere, clicks in
  container screens, pick block, particle render types, dimension effects, FRAPI model random and duplicate biome features
  behave as without Wayfarer's Compat.
- A NeoForge mod's key mapping no longer takes another mapping's place on the same key.
- Fixed: data maps of Fabric mods that use NeoForge Data Pack Extensions were not registered.

Less code and fewer internals:

- The remapper is rewritten as a small library of its own (`remap/`, nested as `wayfarers_remap`, plain Java with the ASM
  that Fabric Loader brings) that does only what these four mods use; parts of it are based on Kilt's. The libraries
  AutoRenamingTool and srgutils are no longer bundled, and no copy of Minecraft in Mojang names is written to the cache
  any more (an old one is deleted), so the first start is faster. It warns, naming the jar, when a jar uses something it
  does not support. A remapped jar is cached under the content hash of the original, and the remapper only writes and deletes its
  own files in the cache.
- The access widening the mods need is fixed at build time; no Fabric Loader internals are used for it.
- Only the SecureJarHandler classes that are reached are built into the jar. Its union file system and its use of
  `sun.misc.Unsafe` and `IMPL_LOOKUP` are removed; mod files are read through the JDK's zip file system.
- Fabric-ASM is no longer bundled: what it did is done by fixed mixins and mixin plugin hooks.
- The MixinConstraints library is no longer bundled: mod-conditional mixins are decided by `MixinConditions` in the mixin
  plugins. The Sodium-conditional handlers of `ModelBlockRendererInject` and `MultiPartBakedModelInject` are separate
  mixins. The minecart collision handler is registered through an invoker mixin instead of reflection.
- NeoForge data generation is removed (data providers, `DatagenModLoader`, `ObfuscationReflectionHelper`, datagen
  mixins); `ExistingFileHelper` stays, `GatherDataEvent` stays as an event that is never fired.
- A broken `neoforge.mods.toml` in an unsupported or nested jar is logged and ignored instead of stopping the game.
- Astral Dimension without GeckoLib for Fabric stops the game with a message that says so, instead of a class error.
- Mod jars are hashed in chunks for the remap cache name; unused flags and classes are removed.
- The Porting Lib modules `gametest`, `gui_utils` and `mixin_extensions` (LGPL-2.1) are no longer bundled, and the
  `depends` entries on them are removed from the repacked `core`, `base` and `entity` modules. Every other file of those
  modules is unchanged.
- `DualStackUtils` (address lookup), `UsernameCache` (NeoForge's `usernamecache.json` is no longer written) and
  `IOUtilities` are removed. Nothing saved a world through `IOUtilities`, so saving is unchanged.
- NeoForge and FancyModLoader classes that neither this mod nor the four mods refer to are removed (server
  commands, model generators, the loader's discovery and launch code, unused events and helpers), with the service files
  that nothing loads and a few unused classes of this mod.

Less interference (entities and items); content that is not from the four mods takes the vanilla and Fabric API path:

- Attacks: the cooldown is reset after the hit only with a NeoForge weapon. Shields: the cooldown goes to the vanilla shield unless a NeoForge item blocks.
- Blocked hits: damage, statistic and "blocked" flag are vanilla unless a NeoForge listener blocks only a part, also with other mods hooking the shield.
- Elytra flight, item despawn and pickup counts, tilling, enchanting power, buckets, brewing bottle slots and fluid pushing: NeoForge behaviour only for NeoForge content.
- The skeleton trap hook (a fix for the vanilla bug MC-206338) and the extra boat boarding fix are gone.
- An item with a negative use duration is no longer cancelled unless a listener cancels it.
- Other mods at the same place: vanilla holder sets, the objective suggestions, datapack registries without NeoForge settings, composting and copper oxidation run the original again, so other mods' changes to them apply.
- Another mod overwriting a method of `Player`, `ItemStack`, `Level`, `ServerPlayerGameMode`, `ItemEntity` or `EnchantmentMenu` with a priority below 1000 no longer stops the start because of our hooks in it, and other mods can inject into the methods our mixins add to those classes (puffish_attributes into `Player#getDigSpeed`).
- Mixins of other mods are no longer rewritten or removed (Quark, Epic Fight, GTCEu, LittleTiles, Iris); only the two Porting Lib mixins stay cancelled.
- Effect icons and potion tooltips: the filtered iterator no longer lets a hidden entry through or drops one.
- Biome modifiers: a biome keeps its own climate, effects, generation and spawn objects unless a modifier of the four
  changed them; changed ones become the biome's own values, so another mod that edits them in place later (WorldWeaver,
  used by BetterNether and BetterEnd) is seen. Before, their features and spawns were missing from the biomes.
- Another mod's mixin that adds `new Object()` to `Entity` (or another class given a new superclass) no longer ends in a VerifyError.

## Nytheria Compat 1.0.10 (2026-12-09)

Knit Loader starts and loads the four mods with less of Fabric Loader's internals:
- Knit no longer starts through a Fabric language adapter (`KnitEarlierInitializer` is gone) and no longer uses Fabric Loader
  internals, except to add the remapped jars to the class path.
- The remapped jars are put on the class path early, from the Mixin plugin, with a cache check.
- The access transformers of the four mods are applied statically (access widener generated by `tools/accesswidener/neo-mods-widener.py`).
- Knit's fake Fabric mod containers are removed. The four mods' resources reach the game through Fabric API resource packs, and
  Mod Menu no longer lists them separately.
- A clear error is reported if Mixin skips the mods' mixin configs.
- Fix: Astral Dimension's Fiery Cow was rendered distorted with Entity Model Features and Fresh Animations: the cow
  bakes the vanilla cow model layer, which Entity Model Features replaces with the Fresh Animations cow model. The fiery cow now
  bakes its own copy of the cow layer (`astral_dimension:fiery_cow`, registered by `NytheriaCompatClient`, chosen by
  `FieryCowRendererMixin`, only active with Astral Dimension).

## Nytheria Compat 1.0.8 (2026-12-05)

AsmFabricLoader is no longer bundled, neither at the top level nor inside Knit Loader, and its own nested libraries Reflect and
ClassTransform go with it. Nytheria Compat no longer uses `java.lang.instrument` and no longer changes Fabric Loader's class
loader: the class path isolation of Fabric Loader stays as it is. What AsmFabricLoader was used for:
- Mixin's `conformOverwriteVisibility` was forced on for every mixin config by rewriting a loaded Mixin class through
  Instrumentation. `NytheriaCompatMixinModifier` (a Mixin extension) now sets the same config option before each mixin is
  applied, so an `@Overwrite` that is less visible than its access-widened target is still upgraded instead of failing.
- The two ClassTransform transforms are removed without replacement: `ConfigParserTransform` (recreating broken NeoForge
  config files; Nytheria Compat's `ConfigTracker` already does this and never reaches the patched night-config method) and
  `MixinInfoTransform` (only for the mod NightConfigFixes, which does not exist for Minecraft 1.21.1).
- Knit Loader's early mod scan ran from an AsmFabricLoader entrypoint. Knit now declares a plain Fabric language adapter
  (`KnitEarlierInitializer`, which creates no entrypoints) that makes the game libraries available with one call of
  Fabric Loader's own `unlockClassPath` and then scans, at the same point of startup as before.


CursedMixinExtensions 1.1.0 (CatCore, CC0-1.0) is built from its source in `vendor/CursedMixinExtensions` instead of being taken from JitPack (same classes, version and mod ID). No library comes from JitPack any more. The shaded copy of tiny-json (CichlidMC, MIT) is modified: the unused `TinyJson.fetch`/`fetchOrThrow` methods, which read JSON from a URL, are removed at build time (`relocateCichlid` in `build.gradle.kts`); the rest of the class is unchanged.

## Nytheria Compat 1.0.7 (2026-12-05)

The online update check is gone: `VersionChecker` no longer connects to the internet, and every result stays `PENDING`.

The jar bundles fewer libraries and shrinks from 26.9 MB to 11.3 MB. Removed, because nothing in Nytheria Compat or the four supported mods uses them: Apache commons-codec (Minecraft brings its own), jline-reader and terminalconsoleappender. mergetool is now only its `api` jar (the `net.neoforged.api.distmarker` classes, the only part that is used). AsmFabricLoader is the 2.2.0 release from Maven Central instead of a 2.1.1 snapshot build (same classes), also inside Knit Loader. MixinSquared comes from its official maven instead of JitPack (same files).

The nested Porting Lib module jars (Fabricators of Create, LGPL-2.1) are modified: each is repacked without the copy of MixinExtras 0.5.0-rc.2 it nested, and the `jars` list in its `fabric.mod.json` no longer names that copy. Everything else in these jars is unchanged. Fabric Loader (0.19.3 and later) ships a newer MixinExtras, which is the one that was loaded already. The repacking is done at build time by `stripPortingLibMixinExtras` in `build.gradle.kts`.

## Nytheria Compat 1.0.6 (2026-12-01)

The remapped mod jars are now the same file on every PC (tested on Windows with Java 21 from three vendors), so servers that check files can recognise them. Their entries were written in the order in which the threads finished, with the time stamps of the original jar and compressed. Now they are sorted by name and stored uncompressed with a fixed time (`RemappedJarWriter`), and the names in a remapped refmap are sorted. The content of the classes and resources did not change. The jars take more space and are created again once on the next start (`REMAPPER_VERSION` 258).

## Nytheria Compat 1.0.5 (2026-11-30)

The client no longer builds a `BlockSnapshot` (block state and saved block entity data) when it predicts a block change, such as breaking or placing a block. Nothing read it: Kilt never finished the code that should keep it, and those unused parts were removed in 1.0.0. Nothing else changed.

## Nytheria Compat 1.0.4 (2026-11-22)

Small patch

## Nytheria Compat 1.0.3 (2026-11-15)

A vehicle the player steers from the client (boat, horse, pig, strider, camel) now counts towards the riding statistics (`boat_one_cm`, `horse_one_cm`, ...). The move-vehicle patch ported from NeoForge resynced the player with the vehicle but left out NeoForge's following `checkRidingStatistics` call, so these statistics stayed at 0 for every player.

## Nytheria Compat 1.0.2 (2026-11-08)

A change to the start-up check for required mods only.

## Nytheria Compat 1.0.1 (2026-11-02)

A change to the start-up check for required mods only.

## Nytheria Compat 1.0.0 (released 2026-11-02)

Compared with Kilt v21.1.13 (and with earlier build 1.0.2, the last release before this one). This is the first release under the
name Nytheria Compat, and the scope changed: it is no longer a general NeoForge loader.

Counts below compare this release with earlier build 1.0.8 (the last build before the trimming) unless said
otherwise. Source files are the mod's `.java` and `.kt` files; a renamed file is matched after the package rename.

Status: checked by automated tests and by server and client runs. It has not yet been play-tested by hand through a full
playthrough.

### Scope

- Nytheria Compat now runs exactly four NeoForge 1.21.1 mods on Fabric: L_Ender's Cataclysm 3.33, Astral Dimension 3.0,
  Lionfish API 3.1 and Curios 9.5.1. Everything else is plain Fabric and is meant to behave as it does without Nytheria Compat.
- Other NeoForge mods are not supported and not tested.
- Nytheria Compat refuses any NeoForge mod other than these four.
- Fabric GeckoLib (tested with 4.9.3) serves Astral Dimension. Nytheria Compat does not load NeoForge's GeckoLib.
- Code that none of the four mods reaches was removed or narrowed, so that it cannot interfere with other mods
  (1052 hooks removed, 19 events narrowed, 795 source files removed; how each was counted is under "Removed").

### NeoForge-only data is scoped to the four mods (F1)

NeoForge-specific data was applied to every data pack and mod in the game. It now applies only to the data of the
NeoForge mods Nytheria Compat runs and to Nytheria Compat's own packs. Fabric mods (many ship NeoForge data next to their Fabric data),
data packs and all other packs get plain Fabric semantics:

- `neoforge:overlays` are ignored, `fabric:overlays` are decided by Fabric API.
- A file with both `fabric:load_conditions` and `neoforge:conditions` is decided by Fabric API alone. A file with only
  `neoforge:conditions` is still checked, so recipes for missing mods stay out.
- Biome modifiers, structure modifiers, global loot modifier lists and data maps of other packs are not applied. Data
  map types that Fabric mods register through NeoForge Data Pack Extensions are still read from every pack.
- The log says what was left out ("Ignored ... not NeoForge mods").
- The JVM option `-Dnytheriacompat.neoDataFromFabricMods=true` applies that data from every pack again, as earlier versions did.

### NeoForge's versions of vanilla data are no longer applied (F2)

earlier build 1.0.2 shipped NeoForge's generated versions of vanilla recipes (191 files), loot tables and advancements, which
replaced the vanilla ids (and those of Fabric mods) for the whole game. On plain Fabric those ids belong to vanilla, so
they are not part of Nytheria Compat any more.

- The same goes for NeoForge's data maps `furnace_fuels` and `compostables`, its copies of the vanilla fuel and compost
  values. None of the four mods reads them, but Fabric mods with their own data map support picked them up: the Aether's
  Fabric port copied every vanilla fuel (tags expanded, about 3500 items) into Fabric's fuel registry as a single item
  entry, which overrode the burn times other Fabric mods had set for their items.

- The same goes for NeoForge's other vanilla data maps. None of the four mods reads or ships one; each is gone, and the
  vanilla or Fabric value applies:
  - `oxidizables`: the oxidation hook looked here before Fabric's `OxidizableBlocksRegistry` and vanilla, so a Fabric mod that
    changed a vanilla copper block's next stage would not have got it.
  - `waxables`: NeoForge's wax-off lookup (`getBlockUnwaxed`, reached through `getToolModifiedState`) looked here before Fabric's waxable pairs and vanilla.
  - `strippables`: nothing read it (the axe uses vanilla's and Fabric's strippable map).
  - `vibration_frequencies`: the vibration hook returned this value instead of the one vanilla and Fabric mods set for a
    vanilla game event.
  - `raid_hero_gifts`: only a fallback behind vanilla's gift table; nothing changed.
  - `monster_room_mobs`, `parrot_imitations`, `villager_types`: nothing read them.

### Removed

- Loader and runtime parts none of the four mods reaches: the `forge/coremods` transforms for biome climate and effects
  getters and `finalizeSpawn` (the one the four mods need, `Structure.settings`, is a mixin now), the `forge/patches`
  folder (742 files), `NEOFORGE_TO_FABRIC_MODS` and its two branches in `ModList`, and the compat modules
  `forge-compats`, `create-compat` and `transfer-api-compat`. That is 4 Gradle modules (counted by
  `build.gradle(.kts)` files against earlier build 1.0.8: `compat/forge-compats`, `compat/create-compat`,
  `compat/transfer-api-compat`, `forge/coremods`).
- Source files: 795 of the 2604 `.java` and `.kt` files of earlier build 1.0.8 are gone (478 in `src/`, 203 in `forge/`, 104 in
  `compat/`, 10 in `fml/`; the compat modules shrank from 111 files to 7); 20 new files were added (the `hook` package,
  `ModLock`, `ModJars`, the bridges and unit tests), so the total went from 2604 to 1829. Counted as the set difference of
  `git ls-tree` file lists after the package rename.
- Registry entries nobody references (attributes `creative_flight` and `nametag_distance`, argument types `enum` and
  `modid`, four predicates and two loot conditions). Old worlds still load; a scan of the jars of the target mods
  found no reference to them in code or data files.
- Vanilla-side hooks and events that no subscriber of the four mods reaches. Event
  hooks that remain only act where a listener of the four mods can be affected.
  - Hooks: Mixin injector annotations (`@Inject`, `@Redirect`, `@Overwrite`, `@Modify*`, `@Wrap*`) in the `injects/` and
    `mixin/` packages of `src/main` went from 1706 to 654, so 1052 were removed.
    Of the 975 classes in those two packages, 465 are gone and 510 remain.
  - Events: 19 events are narrowed, so a hook posts them only when a listener of the four mods can be affected (the
    methods of `hook/Need`). Nothing else is counted as narrowed.
- Not changed on purpose: the persistent data key stays `ForgeData` (NeoForge uses `NeoForgeData`), so worlds saved
  by earlier Nytheria Compat versions keep their data.

### Restructured

- `Nytheria Compat.kt` only registers two bridges now (`bridge/PlayerBridge`, `bridge/ServerBridge`); the event wiring moved
  there unchanged.
- Fixes found while trimming: `LivingDamageEvent.Post` firing on a blocked hit, a hang when stopping the dedicated
  server, and the chunk ticket methods of `ServerChunkCache` that threw (they now use vanilla tickets). Further corrections
  to match NeoForge:
  Cataclysm's eye items complete at a remaining use time below 0, fire catches next to Astral's blocks, and levels without
  players go idle as in vanilla while chunk loaders keep counting.

## Earlier build 1.0.2 (2026-10-27)

More hooks that replaced vanilla code although no NeoForge mod needed them (continuation of 1.0.1):

- Override checks: about 40 places asked "does this class override the NeoForge method" against the vanilla class
  (`Item`, `Block`, `BakedModel`, `Fluid`, `BlockEntity`, `CommandSourceStack`, `DimensionSpecialEffects`, ...) while
  the method is a default of a NeoForge extension interface, so the answer was always yes. They now ask against the
  extension interface (or, where a Nytheria Compat mixin adds the method to a vanilla class, against that class). Among them:
  sound types, block friction, fire spread, light emission, explosion resistance, neighbour changes, path finding,
  item damage and stack size, food, shield disabling, bundle contents, lightmap colours. Places where NeoForge's
  default does more than vanilla (supportsEnchantment for enchanted books, canBoatInFluid, attribute tooltips,
  getToolModifiedState with item abilities) were left as they are.
- Checks that could never be true because of a wrong parameter list now find real overrides: `onBlockExploded`,
  `onDestroyedByPlayer` (server and client), `IItemExtension.onDestroyed`, `getLightEmission`, `useAmbientOcclusion`,
  and `getToolModifiedState` for fire charges and flint and steel. Cats and wolves checked `getFoodProperties` on the
  stack class instead of the item class.
- Hoppers: when the container above or below is a plain vanilla container (NeoForge's `InvWrapper`/`SidedInvWrapper`
  over a block entity or entity that is a `Container`), vanilla's `ejectItems`/`suckInItems` run again; NeoForge item
  handlers of mods keep the NeoForge path.
- `Entity.isEyeInFluid`, `Biome.getMobSettings`/`getGenerationSettings` and `VibrationSystem.getGameEventFrequency`
  run their vanilla bodies; NeoForge's answer (fluid types, biome modifiers, the vibration frequency data map) is
  applied to the result instead of replacing the method.
- `ItemStack.useOn` on the server: NeoForge returns `CommonHooks.onPlaceItemIntoWorld` there, so the vanilla body
  (and every other mod's mixin into it or into its `Item.useOn` call) never ran. The vanilla body runs again; the
  placement handling of `onPlaceItemIntoWorld` (block snapshots, `PlayerDestroyItemEvent`, the (multi) place event with
  the stack at its pre-use count, restoring the blocks and the count on cancel) is done around its `Item.useOn` call.
  The `ITEM_USED` stat is awarded by the vanilla body (for `SUCCESS`/`CONSUME`, not for a cancelled placement).
  Nested `useOn` calls get their own snapshots and events, and capturing is switched back when `Item.useOn` throws.
  `onPlaceItemIntoWorld` itself is unchanged for NeoForge mods that call it (its second half is shared). Also: a
  cancelled `ITEM_BEFORE_BLOCK` event no longer leaves `onItemUseFirst`'s callback set on the stack.
- `ServerPlayerGameMode.destroyBlock` always makes vanilla's `hasCorrectToolForDrops` call again. The override check
  for `canHarvestBlock` asked against `Block`, but it is a default of `IBlockExtension`, so the call was replaced by
  `state.canHarvestBlock(...)` for every block and other mods' mixins on that call never ran. A block that really
  overrides `canHarvestBlock` still decides. For every other block NeoForge's default did exactly one thing, post
  `PlayerEvent.HarvestCheck` with the vanilla answer, and that is now done on the result of the vanilla call (the event
  still fires once per break, with the same input and effect).
- Container data values (`ServerPlayer`'s container synchronizer, `broadcastDataValue`): the vanilla method body runs
  again and only its one `send` is replaced by the `AdvancedContainerSetDataPayload` for clients that have the channel
  (it used to cancel the method at its head, so other mods' injections into it never ran for Nytheria Compat clients).
- `Ingredient.neoforge$getCustomIngredient`: the override check was right (`getCustomIngredient` is merged into
  `Ingredient` itself, a soft implementation of `IngredientInjection`, so it is false for every plain ingredient and only
  a subclass that overrides it is asked). But the merged `getCustomIngredient` called `neoforge$getCustomIngredient`,
  so a subclass override that calls `super.getCustomIngredient()` recursed until a stack overflow. It now returns the
  field, like NeoForge's method.
- Block render types: the vanilla section compiler, `BlockRenderDispatcher.renderSingleBlock` and Sodium's
  `getModelRenderTypes` asked whether the model overrides `getRenderTypes`, which was true for every `SimpleBakedModel`,
  `MultiPartBakedModel` and `WeightedBakedModel` (Nytheria Compat adds the method to them), so no block took the vanilla or
  Sodium path. They now use NeoForge's render types only for a model with a RenderTypeGroup (`render_type` in its
  model json), a model that really overrides `getRenderTypes`, a multipart/weighted/forwarding model with such a part,
  or a block a NeoForge mod gave several layers with `ItemBlockRenderTypes.setRenderLayer`. Every other model gets the
  single `ItemBlockRenderTypes` layer, which is what NeoForge would have returned for it too.
- Sodium (`FabricBlockAccess`): light emission, face hiding, fluid overlay, fluid face occlusion, ambient occlusion and
  block entity glow keep Sodium's own answer unless the block, model or block entity overrides the NeoForge method;
  then they return what Sodium's NeoForge build returns. The checks were against `Block`, `BakedModel` and `BlockEntity`
  (always true), and those for `getLightEmission` and `hidesNeighborFace` had wrong parameter lists (never true).
  Multipart, weighted and Fabric forwarding models are looked through to the model they forward ambient occlusion to.
- `BlockModel.bake`: the check that hands models with `builtin/generated` as root to NeoForge's baking was verified and
  kept. Vanilla flat item models never reach it (vanilla's model baker generates them first and bakes the generated
  model, which has no parent); only a direct bake of such a model by a NeoForge geometry does, where vanilla would bake
  an empty model.

## Earlier build 1.0.1 (2026-10-27)

Three hooks replaced vanilla code for every item, also for plain vanilla items that no NeoForge mod overrides or
listens to. Fabric mods that hook the same vanilla methods with their own mixins then never ran. Each hook now takes over only when a NeoForge mod needs it:

- `EnchantmentHelper.getItemEnchantmentLevel`: the check "does this item override `getEnchantmentLevel`" asked
  against `Item`, but the method is a default of `IItemExtension`, so the answer was yes for every item and the vanilla
  method body was skipped. It now asks against `IItemExtension`, like the other override checks. NeoForge's
  `GetEnchantmentLevelEvent` is still applied to the vanilla result. The same wrong check was fixed in the other
  enchantment hooks of `EnchantmentHelper` (all enchantments of a stack, enchantment value, primary item filter).
- Enchanting table pool (`EnchantmentHelper.getAvailableEnchantmentResults`): vanilla's `Enchantment.isPrimaryItem`
  decides again unless the item overrides `isPrimaryItemFor` or `supportsEnchantment`. The default of
  `IItemExtension.isPrimaryItemFor` now calls `Enchantment.isPrimaryItem` instead of a copy of its rule, so mixins into
  it apply wherever NeoForge code asks `ItemStack.isPrimaryItemFor`.
- Grindstone (`GrindstoneMenu` result slot, `onTake`): `CommonHooks.onGrindstoneTake` always took over, so taking the
  result always emptied both inputs NeoForge's way and vanilla's code never ran (a Fabric mod that grinds one book off
  a stack lost the whole stack). Nytheria Compat now posts `GrindstoneEvent.OnTakeItem` itself and replaces vanilla's code only
  when a listener cancelled the event or changed the XP or an input; otherwise vanilla runs, with the XP amount the
  listeners saw. The event now gets the player (it was passed as `null`).

The same kind of takeover was fixed in four more hooks, whose NeoForge replacement gave the vanilla result anyway:
`BlockStateBase.isAir` (the override check looked for `isAir` on `IBlockExtension`, which does not declare it),
`ShulkerBoxSlot.mayPlace` (same `Item` vs. `IItemExtension` check), `CauldronBlock.receiveStalactiteDrip` (vanilla
water and lava are left to vanilla) and, on the client, `KeyMapping.same` (key mappings without key modifiers).

## Earlier build 1.0.0 (2026-10-26)

This is the first release of the relaunched Nytheria Compat project. It lists everything Nytheria Compat changes compared with
Kilt 21.1.13, grouped by theme. Everything the earlier builds changed is included here.

### Renaming

Everything Kilt-named was renamed to Nytheria Compat:

- Fabric mod ID `nytheria_compat` (Kilt: `kilt`). Mod name, description, icon and version (`1.0.0+mc1.21.1`) are Nytheria Compat's own.
  For compatibility the jar still provides the mod ID `kilt` and keeps one interface under Kilt's
  package name, `xyz.bluspring.kilt.injections.client.renderer.entity.BoatRendererInjection`: Twilight Forest (Fabric)
  enables its Kilt compatibility mixins, which implement that interface, when `kilt` is loaded (and otherwise applies
  mixins that conflict with Nytheria Compat), and Stellar View changes its shader ID handling when `kilt` is loaded.
- Java/Kotlin package `dev.nytheria.compat` (Kilt: `xyz.bluspring.kilt`), class names `Nytheria Compat*` (Kilt: `Kilt*`), mixin member
  prefix `nytheriacompat$` (Kilt: `kilt$`), the `nytheria_compat:` ID namespace, the Knit loader ID `nytheria_compat`, mixin/class tweaker/mapping
  resource names, `-Dnytheria_compat.*` system properties (the `-Dkilt.*` ones are no longer read), the nested compat modules
  (`nytheria_compat_*`) and all log, error and branding texts.
- The bundled NeoForge and FancyModLoader code (`forge/`, `fml/`) follows the same renames; `FMLLoader` reports the
  launch handler `nytheria_compat`, the title screen and server brand say Nytheria Compat.
- Fabric-ASM (Manningham Mills), which Kilt nests for its early risers and enum extensions, is not shipped. Fixed mixins and
  mixin plugin hooks do its work, and the constants of NeoForge enum extensions are added by `EnumExtensionLoader`. Access
  transformers are no longer applied at run time; lines without static widening are reported with the mod's ID.
- Cache and config: `<game dir>/.nytheria_compat/` and `config/nytheria_compat_overrides.json`.

### Drops and death events

- Block drops were added to the world twice, which logged "UUID of added entity already exists" on every start
  and made cancelling drop events impossible. Drops are now captured instead of added, as NeoForge does.
- Entity deaths caused by NeoForge mods were invisible to Fabric mods and to Architectury mods such as FTB Quests
  kill tasks (upstream KiltMC/Kilt#695). Death events now reach both sides exactly once, and a cancelled death is
  respected.

### Player and gameplay events

- NeoForge's player tick event fired twice per tick, so anything driven by it, such as charge-up timers, ran at
  double speed.
- Several NeoForge events fired twice, had the wrong target or lost their result: critical hits, right-click
  item and entity interaction, left-click block, explosions, and screen mouse events.
- `ProjectileImpactEvent` now fires for arrows and tridents (as on NeoForge), so mods that react to or cancel
  arrow impacts work.
- Item tooltips had no player, which broke Curios slot tooltips.
- The respawn event was given the old player instead of the new one.
- Data attachments were not re-synced to the client on login, respawn or dimension change.
- Container data values above 32767 were truncated, because NeoForge's int sync was never applied.

### Mobs, projectiles and fluids

- Fixed: mobs between 0.75 and 1 block wide never walked along their path (they stood still while chasing or
  wandering). This hit many mobs of NeoForge mods (for example Cataclysm's Koboleton and Astral Dimension's Bovelin,
  Astranite Cutter, Corrupted Astral Golem and Gloom) and also vanilla mobs such as cows, pigs and sheep.
  Pathfinding now matches NeoForge.
- Fixed: arrow-type projectiles from NeoForge mods ran their hit logic on every tick of flight. L_Ender's
  Cataclysm's Void Scatter Arrow burst at the shooter, the thrown Ceraunus and Brontes returned immediately, and
  Scylla's Ceraunus throw did not reach its target. Arrows now behave as on NeoForge.
- Fixed: a server crash (`StackOverflowError: Ticking entity`, entity `minecraft:magma_cube`) when a magma cube swims
  in a fluid other than lava that is not plain water, for example a fluid of a NeoForge mod (Astral Dimension spawns
  magma cubes next to its own fluids). NeoForge's `jumpInFluid` gives a magma cube its own jump in lava and the jump
  of any other mob in every other fluid; Nytheria Compat's version of the second case called itself without end. It now does
  that jump once.
- Fixed: a crash on saving (`StackOverflowError` while saving a player or mob) when a stronger potion effect ran out
  and a weaker one of the same type took over. This is caused by a bug in newer Porting Lib versions bundled by other
  mods (for example Twilight Forest); Nytheria Compat now works around it.

### Camera and rendering

- Fixed: the screen shake of NeoForge mods spun the picture instead of tilting it. A NeoForge mod can tilt the camera
  (the "roll") through `ViewportEvent.ComputeCameraAngles` and `Camera#setRotation(yaw, pitch, roll)`; it gives the
  roll in degrees, like yaw and pitch. Nytheria Compat handed that number on in degrees where the game expects radians (and
  with the sign the other way round): the roll was 57 times too strong. A boss slam that is meant to tilt the screen by
  a few degrees turned it by a full circle and more, many times a second, so that nothing could be seen. The roll is now
  converted as in NeoForge (`-roll * (PI / 180)`), so a roll of 7.5 degrees tilts the view by 7.5 degrees. Yaw and pitch
  were always right.
- Fixed: a camera roll is no longer kept in the view of a sleeping player (NeoForge sets it back to 0 there).
- Fixed: `IncompatibleClassChangeError: Conflicting default methods` on `getAppearance`. NeoForge's `IBlockExtension`
  declares `getAppearance(BlockState, BlockAndTintGetter, BlockPos, Direction, BlockState, BlockPos)` as a default
  method, and Nytheria Compat's `IBlockExtension` extends Fabric API's `FabricBlock`, which has a default method with the same
  name and descriptor. A block class that also gets `FabricBlock` through a third interface that overrides the method
  (FramedBlocks' `IFramedBlock`) therefore inherited two unrelated most-specific defaults, and the JVM threw on every
  call, for example when connected textures asked a framed block for its appearance. `IBlockExtension` no longer
  re-declares it: the method is inherited from `FabricBlock`, whose default also returns the given state, so NeoForge
  mods that call or override it (same name and descriptor) behave as before.
- Fixed: a stack trace on every start (`AnalyzerException: Error at instruction 95: Insufficient maximum stack size`)
  when another mod's mixin captures local variables in `LiquidBlock` (BetterNether does). Nytheria Compat makes the
  `LiquidBlock` methods that read the block's fluid call `getFluid()` first and left the unused result on the stack,
  one slot more than the method declares, so Mixin's analysis of the method failed. The result is now dropped again;
  the call itself stays.

### Recipes, registries and networking

- Fixed: in the first world of a game run (and on a dedicated server until the next `/reload`) the trapped chest, chest
  minecart, chest boat and bamboo chest raft recipes had an empty chest slot. Recipe viewers showed them without the
  chest (EMI logged `Exception thrown setting remainders for minecraft:trapped_chest` and ten more), and a server sent
  them to its players that way. These recipes use NeoForge's `neoforge:difference` ingredient ("wooden chests without
  trapped chests"). An ingredient keeps the items it finds the first time it is asked, and a mod that looks at the
  recipes while they are loaded (Sawmill, for example) asks before the item tags exist. Such a mod puts a plain tag
  ingredient right again itself, but it cannot see the two tag ingredients inside the NeoForge one, which then stayed
  empty. Ingredients that were asked before the tags of the first data pack load were bound now look their items up
  again once they are. Ingredients that have items, and all later loads, are untouched.
- Fixed: joining a dedicated server failed with "Registry remapping failed" (`value already present`) and then crashed
  the client when another Fabric mod keeps its own `Holder.Reference` subclass in a registry, for example Puffish
  Attributes' aliases for its old attribute ids. NeoForge's key-based `Holder.Reference` equality now only applies
  between plain registry references and holders such as `DeferredHolder`; other mods' `Holder.Reference` subclasses
  keep vanilla identity.

### World generation and data pack overlays

- Structures whose placement checks a skull block entity could not generate. The check never worked in production
  (Mojang names were compared against runtime names).
- A race in structure generation could hang the server (vanilla MC-271899, a `HashMap` cache shared between
  threads). NeoForge fixes this; it is now fixed here too.
- Fixed: Fabric mods that declare both `fabric:overlays` and `neoforge:overlays` in `pack.mcmeta` (for example
  Lithostitched 1.8.1) no longer get their NeoForge overlays applied on top. Fabric API already decides the overlays of
  such a pack with the conditions the author wrote for Fabric. Nytheria Compat additionally read `neoforge:overlays` for every
  pack in `Pack.readPackMetadata` and decoded the entry conditions through `ConditionalOps`, where a condition that is
  not a NeoForge one (here `apollib:config`) falls back to "true". Overlays the author had switched off by config were
  applied anyway: Lithostitched's `overlay.debug_suite` added armadillos with weight 200 to every Overworld biome and
  sky islands. `PackInject` now skips the `neoforge:overlays` directories of a pack that also has a `fabric:overlays`
  section (logged at DEBUG with the pack id). Packs without `fabric:overlays`, such as NeoForge mods, behave as before,
  and the fallback in `ICondition.CODEC` is unchanged. Chunks generated before the fix keep what was generated.
- Changed: Terralith 2.6.2 (`Terralith_1.21.x_v2.6.2.jar`) now follows `config/terralith.json`. It declares six
  overlays in both `fabric:overlays` and `neoforge:overlays`, gated by `terralith:config` (`custom_structures`,
  `intro_message`, `skylands`, `terrain_slabs` with `invert: true` for the `disable.*` overlays; `recipe_changes`,
  `vanilla_stone_gen` for the `enable.*` overlays). Before this fix the unknown condition fell back to "true", so all
  six were always applied: custom structures, skylands and terrain slabs off, recipe changes and vanilla stone
  generation on, intro message off, whatever the config said. With Terralith's default config, new chunks now get its
  structures, skylands biomes, terrain slabs and stone generation (seams against older chunks), and its recipe changes
  are gone. To keep the previous behaviour, set under `"modules"`: `custom_structures`, `skylands`, `terrain_slabs`,
  `intro_message` false; `recipe_changes`, `vanilla_stone_gen` true.

### Other mods

- Fixed: the spark profiler's mod-sources view. spark builds a table from every Fabric mod's root path to the mod id and
  stops on a path that two mods share. Nytheria Compat adds the container `neoforge`, whose root path is the Nytheria Compat jar, the
  same as Nytheria Compat's own, so spark logged "Multiple entries with same key" and its profiles had no per-mod "Sources"
  view. A compat mixin now leaves the repeated root path out of that table, so the first mod keeps it. Nytheria Compat's own
  containers are not changed.

### Logging

- Log noise was reduced: fewer warnings from duplicate data-map loading, fewer warnings for optional mixins whose
  target is missing, and other repeated messages.

### Performance

- Faster: chunk building with Sodium. For every block, face and model Nytheria Compat asks whether its class overrides a
  NeoForge rendering method (ambient occlusion, quads, model data, render types, light emission, face hiding, fluid
  overlay). Each of these questions created two short-lived objects and searched a map again; in a flight through a
  heavily modded world they took 14 % of the working time of Sodium's chunk build threads and produced about a quarter of the
  game's garbage. The answer is now looked up directly. The same was done for the vanilla chunk builder, the light
  engine, the lightmap, the default spawn check of blocks and the item, armor, elytra, boat, camera and container
  screen rendering.
- Faster: all other checks of this kind (`NytheriaCompatHelper.hasMethodOverride`) find their cached answer without creating a
  key object first.
- No change in behaviour from the two points above: every check gives the same answer as before.

Measured on our test setup (not a general benchmark):

- First start about 32% faster.
- Cached start about 11% faster.
- Server tick time under load about 9% lower.

## Upstream issues that do not apply

- KiltMC/Kilt#459 (Curios items or their keybound abilities breaking after a dimension change) does not reproduce
  on 1.21.1. The items stay in the Curios slot and their abilities keep working after a nether portal trip, a
  teleport and a respawn.

## Known limitations

- It is experimental. Since 1.0.0 only the four mods named under "Nytheria Compat 1.0.0" are supported; other NeoForge mods
  are not.
- Updating one of the four mods to a different version than the one listed may need re-testing.
- Remaining minor NeoForge API gaps (inherited from Kilt), none of them needed by the mods tested so far:
  - keyboard screen Post events
  - sleep and spawn-point events
  - `SweepAttackEvent`
  - `EntityInteractSpecific` for spectators
- Some warnings in the log come from the original mods and happen on NeoForge too:
  - missing translations and sounds
  - missing particle textures
  - unknown recipe categories
  - unknown tags
