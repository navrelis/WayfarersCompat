/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.pathfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

@FabricInjectedInterface(PathfindingContext.class)
public interface PathfindingContextInjection {
    default BlockPos currentEvalPos() {
        throw WayfarersCompatHelper.createMixinException(PathfindingContextInjection.class, "currentEvalPos");
    }
}
