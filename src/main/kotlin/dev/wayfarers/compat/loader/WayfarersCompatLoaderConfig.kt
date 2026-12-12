/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader

import net.fabricmc.loader.api.FabricLoader
import dev.wayfarers.compat.shaded.cichlidmc.tinycodecs.api.codec.Codec
import java.nio.file.Path

@JvmRecord
data class WayfarersCompatLoaderConfig(
    /**
     * Represents the list of mod IDs that should not be getting resolved by Wayfarer's Compat.
     */
    val forceDisabledModIds: List<String> = emptyList()
) {
    companion object {
        val PATH: Path = FabricLoader.getInstance().configDir.resolve("wayfarers_compat_overrides.json")
        val CODEC: Codec<WayfarersCompatLoaderConfig> = Codec.STRING.listOf().optional(emptyList())
            .fieldOf("force_disabled_mods").asCodec().xmap(::WayfarersCompatLoaderConfig, WayfarersCompatLoaderConfig::forceDisabledModIds)
    }
}
