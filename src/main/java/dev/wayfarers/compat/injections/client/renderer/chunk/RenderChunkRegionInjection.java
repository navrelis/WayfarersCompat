/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import net.neoforged.neoforge.client.model.data.ModelData;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface RenderChunkRegionInjection {
    default void wayfarerscompat$setModelDataSnapshot(Long2ObjectFunction<ModelData> modelDataSnapshot) {
        throw WayfarersCompatHelper.createMixinException(RenderChunkRegionInjection.class, "wayfarerscompat$setModelDataSnapshot");
    }
}
