/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.block;

import net.minecraft.world.level.block.state.BlockState;

public interface CropBlockInjection {
    ThreadLocal<BlockState> wayfarerscompat$currentState = new ThreadLocal<>();
}
