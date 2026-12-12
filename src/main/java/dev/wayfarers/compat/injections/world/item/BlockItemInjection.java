/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item;


import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockItemInjection {
    default SoundEvent getPlaceSound(BlockState state, Level world, BlockPos pos, Player entity) {
        throw WayfarersCompatHelper.createMixinException(BlockItemInjection.class, "getPlaceSound");
    }

}
