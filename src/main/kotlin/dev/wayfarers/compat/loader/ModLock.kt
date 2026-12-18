package dev.wayfarers.compat.loader

/**
 * Wayfarer's Compat: the NeoForge mods it loads. Any other NeoForge mod jar is ignored with one log line; nothing here stops the game.
 */
object ModLock {
    // Also the registry namespaces of dev.wayfarers.compat.hook.Scope.
    @JvmField val ALLOWED_NEOFORGE_MODS = setOf("cataclysm", "astral_dimension", "lionfishapi", "curios")

    // Another version is loaded too, with a warning.
    val TESTED_VERSIONS = mapOf("cataclysm" to "3.33", "astral_dimension" to "3.0", "lionfishapi" to "3.1", "curios" to "9.5.1+1.21.1")

    // Enums those mods extend (enumextensions.json; intermediary names): Cataclysm's Rarity. Each needs an enum mixin (RarityInject);
    // EnumExtensionLoader fails on an extended enum that is not listed here.
    val EXTENDED_ENUMS = setOf("net.minecraft.class_1814")

    /** A jar is loaded when one of its NeoForge mods is supported. */
    fun isSupported(modIds: List<String>): Boolean = modIds.any { it in ALLOWED_NEOFORGE_MODS }

    private val DISPLAY_NAMES = mapOf("cataclysm" to "L_Ender's Cataclysm", "astral_dimension" to "Astral Dimension", "lionfishapi" to "Lionfish API", "curios" to "Curios API")

    /** The reason to stop the game when one of the four is not there, else null. Knit's fabric.mod.json provides all four ids, so other mods would believe a missing one is installed. */
    fun missingModsText(modIds: Collection<String>): String? {
        val missing = ALLOWED_NEOFORGE_MODS.filter { it !in modIds }.map { DISPLAY_NAMES.getValue(it) }
        if (missing.isEmpty()) return null
        return "Wayfarer's Compat needs all four mods. Missing: ${missing.joinToString(", ")}. " +
            "Put the NeoForge 1.21.1 ${if (missing.size == 1) "jar" else "jars"} into the mods folder."
    }

    /** The reason to stop the game when Astral Dimension would run without Fabric's GeckoLib, else null. */
    fun missingGeckoLibText(modIds: Collection<String>, geckoLibLoaded: Boolean): String? =
        if ("astral_dimension" !in modIds || geckoLibLoaded) null
        else "Astral Dimension needs GeckoLib for Fabric. Put the Fabric version of GeckoLib for Minecraft 1.21.1 into the mods folder; the NeoForge version is not used."

    /** The reason to stop a client without Wayfarers Welcome, else null. Not in "depends": Fabric Loader would ask a server for that client-only mod too. */
    fun missingWelcomeText(client: Boolean, welcomeLoaded: Boolean): String? =
        if (!client || welcomeLoaded) null
        else "Wayfarer's Compat needs the mod Wayfarers Welcome (wayfarerswelcome). Put its jar into the mods folder."

    fun brokenText(jar: String): String =
        "$jar: META-INF/neoforge.mods.toml is broken, no supported mod in it, so it is not loaded."

    fun ignoredText(jar: String, modId: String): String =
        "$jar: NeoForge mod $modId is not supported by Wayfarer's Compat and is not loaded. Supported: L_Ender's Cataclysm, Astral Dimension, Lionfish API, Curios."
}
