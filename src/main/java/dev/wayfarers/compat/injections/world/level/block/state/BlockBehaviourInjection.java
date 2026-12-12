/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.block.state;

import java.util.function.Supplier;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

public interface BlockBehaviourInjection {
    default boolean isAir(BlockState state) {
        throw WayfarersCompatHelper.createMixinException(BlockBehaviourInjection.class, "isAir");
    }

    interface PropertiesInjection {
        default Supplier<ResourceKey<LootTable>> getLootTableSupplier() {
            throw new IllegalStateException();
        }
    }

    interface BlockStateBaseInjection {
        default boolean wayfarerscompat$isAir() {
            throw WayfarersCompatHelper.createMixinException(BlockStateBaseInjection.class, "wayfarerscompat$isAir");
        }
    }
}
