/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface FireBlockInjection {
    default boolean canCatchFire(BlockGetter level, BlockPos pos, Direction face) {
        throw WayfarersCompatHelper.createMixinException(FireBlockInjection.class, "canCatchFire");
    }
}
