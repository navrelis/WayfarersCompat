<!-- Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-18; see docs/CHANGES.md. -->
<!-- Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1. -->

# Wayfarer's Compat

Wayfarer's Compat is a fork of [Kilt](https://github.com/KiltMC/Kilt) by BluSpring, AlphaMode and the Kilt contributors. Thank you
for it. This fork is maintained separately: report problems on [our issue page](https://github.com/navrelis/WayfarersCompat/issues),
not to Kilt and not to the authors of the four mods.

Wayfarer's Compat is a Fabric mod for Minecraft 1.21.1. It runs four NeoForge mods on Fabric.

It accepts them in any version. A version that was not tested gets one warning in the log and is loaded. Every other
NeoForge mod is ignored and not loaded.

Wayfarer's Compat is part of the Nytheria setup: it also requires the two Nytheria mods
[Nytheria Quests](https://www.curseforge.com/minecraft/mc-mods/nytheria-quests) and
[Wayfarer's Welcome](https://www.curseforge.com/minecraft/mc-mods/wayfarers-welcome), in any version. The game does not
start without them (Wayfarer's Welcome is a client mod, so a dedicated server starts without it).

**The four mods are not included.** Download their NeoForge 1.21.1 jars yourself, unchanged, from their authors' pages,
and respect each mod's licence and the wishes of its author. Nothing of them is in this jar, and this mod
downloads nothing.

It is experimental and may crash or break worlds. Back up your worlds first.

## What happens at the first start

1. The mod reads the four mods' jars in your `mods` folder.
2. It writes copies with renamed references (NeoForge's names to Fabric's) to `.wayfarers_compat/remappedMods` in the game folder.
3. It loads those copies. Your original jars are not changed.

You can delete the `.wayfarers_compat` folder whenever the game is closed; it is rebuilt at the next start.

## Why it says `provides: kilt`

Twilight Forest (Fabric) and Stellar View switch to code made for Kilt when a mod with the ID `kilt` is loaded. This fork
needs that code too: without the ID, a server with these mods crashes.

## Requirements

On the client and on the server, unless a row says otherwise:

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| Java | 21 |
| [Fabric Loader](https://fabricmc.net/use/) | 0.19.3 or newer (0.19.5 recommended) |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 0.116.14+1.21.1 or newer |
| [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) | 1.13.12+kotlin.2.4.0 or newer |
| [Nytheria Quests](https://www.curseforge.com/minecraft/mc-mods/nytheria-quests) | any version |
| [Wayfarer's Welcome](https://www.curseforge.com/minecraft/mc-mods/wayfarers-welcome) | any version, client only |
| [Ember's Questing](https://www.curseforge.com/minecraft/mc-mods/embers-questing) | 1.7.0 or newer (needed by Nytheria Quests) |
| [GeckoLib for Fabric](https://modrinth.com/mod/geckolib) | 4.9.3 or newer (needed by Nytheria Quests and Astral Dimension) |

## Installation

1. Install Fabric Loader for Minecraft 1.21.1.
2. Put Fabric API, Fabric Language Kotlin and the `WayfarersCompat` jar into the `mods` folder.
3. Put the NeoForge jars of all four mods into the same folder (all are needed, the game does not start with one missing).
4. Add Nytheria Quests, Ember's Questing and GeckoLib for Fabric.
5. Do the same on the server and on every client. On every client, also add Wayfarer's Welcome.

Tested versions: Cataclysm 3.33, Astral Dimension 3.0, Lionfish API 3.1, Curios 9.5.1.

Do not install it together with Kilt, Embeddium or Async.

## First start time and configuration

- The first start takes up to about half a minute longer, because the NeoForge jars are remapped. Later starts use the cache.
- `config/wayfarers_compat_overrides.json` is the optional override file (mod IDs to disable, dependency overrides).
- NeoForge data (overlays, conditions, biome and structure modifiers, loot modifier lists, data maps) applies only to
  the NeoForge mods this mod runs and to its own packs. Fabric mods and data packs behave as on plain Fabric. The JVM
  option `-Dwayfarerscompat.neoDataFromFabricMods=true` applies that data from every pack.

## Reporting bugs

Use the [issue tracker](https://github.com/navrelis/WayfarersCompat/issues) and add your `latest.log`. The authors of
the four mods do not support running their mods on Fabric.

## Building

```
git clone https://github.com/navrelis/WayfarersCompat.git
cd WayfarersCompat
./gradlew remapJar -Pbuild.release=true
```

Use JDK 21. The jar is written to `build/libs/`. Vendored code is described in [VENDORED.md](VENDORED.md). Use
`remapJar` only; the root `build` and `shadowJar` tasks are known to fail.

## Jars inside the jar

| Name | Version | Licence | Origin | Source |
| --- | --- | --- | --- | --- |
| Knit-Loader-Fabric | 0.1.0 | MIT | built by us | [loader/](loader) |
| WayfarersCompat-Fabric-Mod-Compats | 1.0.0 | LGPL-2.1 | built by us | [compat/fabric-compats/](compat/fabric-compats) |
| WayfarersCompat-NeoForge-Config-API | 8.1.0 | LGPL-2.1 | built by us | [compat/forge-config-api/](compat/forge-config-api) |
| WayfarersRemap | 1.0.1+mc1.21.1 | LGPL-2.1 | built by us, parts based on Kilt | [remap/](remap) |
| CursedMixinExtensions | 1.1.0 | CC0-1.0 | built by us, unchanged source | [vendor/CursedMixinExtensions/](vendor/CursedMixinExtensions) |
| mixinsquared-fabric | 0.3.3 | MIT | official download | https://github.com/Bawnorton/MixinSquared |
| mixinsquared-fabric (inside Knit-Loader-Fabric) | 0.3.3 | MIT | official download | https://github.com/Bawnorton/MixinSquared |
| bus | 8.0.5 | LGPL-2.1 | official download ¹ | https://github.com/neoforged/Bus |
| maven-artifact | 3.8.5 | Apache-2.0 | official download ¹ | https://github.com/apache/maven |
| typetools | 0.6.3 | Apache-2.0 | official download ¹ | https://github.com/jhalterman/typetools |
| mergetool (api) | 2.0.0 | LGPL-2.1 | official download ¹ | https://github.com/neoforged/MergeTool |
| Porting Lib base | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib blocks | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib brewing | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib chunk_loading | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib common | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib config | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib core | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib data | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib entity | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib fluids | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib item_abilities | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib items | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib level_events | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib loot | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib model_loader | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib models | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib registry | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib render_types | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib resources | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib tags | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| Porting Lib transfer | 3.1.0-beta.87+1.21.1 | LGPL-2.1 | official download, repacked by us ² | https://github.com/Fabricators-of-Create/Porting-Lib |
| core (night-config, inside Porting Lib config) | 3.8.0 | LGPL-3.0 | official download ¹ | https://github.com/TheElectronWill/night-config |
| toml (night-config, inside Porting Lib config) | 3.8.0 | LGPL-3.0 | official download ¹ | https://github.com/TheElectronWill/night-config |

¹ From the project's Maven repository. The build adds a `fabric.mod.json` to jars that have none; nothing else changes.

² From the devOS Maven repository. Changed: the MixinExtras copy nested in each module is removed and taken out of the
`jars` list in `fabric.mod.json`, and `depends` entries on modules that are not bundled (`porting_lib_gametest`,
`porting_lib_gui_utils`, `porting_lib_mixin_extensions`) are removed. Classes are unchanged. Why: Fabric Loader ships a
newer MixinExtras and only loads that one, so the copies were dead weight.

## Licence

GNU Lesser General Public License v2.1, see [LICENSE](LICENSE). Notices of the included code are in [NOTICE](NOTICE);
[docs/CHANGES.md](docs/CHANGES.md) lists the changes. This project is not affiliated with or endorsed by any mod author,
Mojang, Microsoft, NeoForged or FabricMC. No warranty.
