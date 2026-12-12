/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.chunk.status;

import java.util.EnumSet;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.world.level.levelgen.Heightmap;

public interface ChunkStatusInjection {
    default EnumSet<Heightmap.Types> getChunkSaveHeightmaps() {
        throw WayfarersCompatHelper.createMixinException(ChunkStatusInjection.class, "getChunkSaveHeightmaps");
    }
}
