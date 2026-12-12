/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader

object WayfarersCompatFlags {
    // Mainly for debugging, enables profiling if the DeltaTimeProfiler#dumpTree method is called.
    // No longer does anything.
    //@JvmField val ENABLE_PROFILING = "wayfarerscompat.enableProfiling".checkPropertyBoolean()


    // Wayfarer's Compat: logs the startup phase timings (dev.wayfarers.compat.util.WayfarersCompatTimings) under the INFO level instead of DEBUG.
    @JvmField val PRINT_TIMINGS = "wayfarerscompat.printTimings".checkPropertyBoolean()

    // Wayfarer's Compat: NeoForge data (neoforge:overlays, neoforge:conditions next to fabric:load_conditions, biome/structure
    // modifiers, global loot modifier lists, data maps) is only applied from the packs of the NeoForge mods Wayfarer's Compat runs
    // and Wayfarer's Compat's own packs; Fabric mods, datapacks and every other pack get plain Fabric's behaviour (see
    // dev.wayfarers.compat.util.NeoForgeSources). This flag makes Wayfarer's Compat apply that data from every pack again, as earlier
    // versions did.
    @JvmField val NEO_DATA_FROM_FABRIC_MODS = "wayfarerscompat.neoDataFromFabricMods".checkPropertyBoolean()

    // For tests only: starts although one of the four NeoForge mods is missing.
    @JvmField val ALLOW_MISSING_MODS = "wayfarerscompat.allowMissingMods".checkPropertyBoolean()

    private fun String.checkPropertyBoolean(): Boolean {
        return System.getProperty(this)?.lowercase() == "true"
    }
}