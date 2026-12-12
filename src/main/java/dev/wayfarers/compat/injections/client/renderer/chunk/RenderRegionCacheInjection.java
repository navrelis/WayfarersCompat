/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.chunk;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;

public interface RenderRegionCacheInjection {
    default void wayfarerscompat$setNullForEmpty(boolean value) {
        throw WayfarersCompatHelper.createMixinException(RenderRegionCacheInjection.class, "wayfarerscompat$setNullForEmpty");
    }

    default RenderChunkRegion createRegion(Level level, SectionPos pos, boolean nullForEmpty) {
        throw WayfarersCompatHelper.createMixinException(RenderRegionCacheInjection.class, "createRegion");
    }
}
