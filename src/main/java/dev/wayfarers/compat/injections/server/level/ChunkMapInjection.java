/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.server.level;

import net.minecraft.server.level.ChunkTaskPriorityQueueSorter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.List;

public interface ChunkMapInjection {
    default void scheduleOnMainThreadMailbox(ChunkTaskPriorityQueueSorter.Message<Runnable> msg) {
        throw WayfarersCompatHelper.createMixinException(ChunkMapInjection.class, "scheduleOnMainThreadMailbox");
    }

    default List<ServerPlayer> getPlayersWatching(Entity entity) {
        throw WayfarersCompatHelper.createMixinException(ChunkMapInjection.class, "getPlayersWatching");
    }
}
