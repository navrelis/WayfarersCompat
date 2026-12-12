/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level;

import io.github.fabricators_of_create.porting_lib.chunk.loading.extensions.ForcedChunksSavedDataExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.UUID;

@FabricInjectedInterface(ForcedChunksSavedData.class)
public interface ForcedChunksSavedDataInjection extends ForcedChunksSavedDataExtension {
    default ForcedChunkManager.TicketTracker<BlockPos> neo$getBlockForcedChunks() {
        throw WayfarersCompatHelper.createMixinException(ForcedChunksSavedDataInjection.class, "neo$getBlockForcedChunks");
    }

    default ForcedChunkManager.TicketTracker<UUID> neo$getEntityForcedChunks() {
        throw WayfarersCompatHelper.createMixinException(ForcedChunksSavedDataInjection.class, "neo$getEntityForcedChunks");
    }
}
