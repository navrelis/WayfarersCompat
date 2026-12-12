/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.workarounds

import net.minecraft.resources.ResourceLocation
import dev.wayfarers.compat.WayfarersCompat

object WayfarersCompatGuiLayers {
    @JvmField val HOTBAR_AND_DECORATIONS: ResourceLocation = ResourceLocation.fromNamespaceAndPath(WayfarersCompat.MOD_ID, "hotbar_and_decorations")
}
