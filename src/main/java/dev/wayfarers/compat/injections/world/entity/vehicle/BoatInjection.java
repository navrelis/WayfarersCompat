/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity.vehicle;

import java.util.function.Supplier;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.world.item.Item;

public interface BoatInjection {
    interface TypeInjection {
        default Item getSticks() {
            throw WayfarersCompatHelper.createMixinException(TypeInjection.class, "getSticks");
        }

        default boolean isRaft() {
            throw WayfarersCompatHelper.createMixinException(TypeInjection.class, "isRaft");
        }

        default void wayfarerscompat$setRaft(boolean raft) {
            throw WayfarersCompatHelper.createMixinException(TypeInjection.class, "wayfarerscompat$setRaft");
        }

        default Supplier<Item> wayfarerscompat$getBoatItem() {
            throw WayfarersCompatHelper.createMixinException(TypeInjection.class, "wayfarerscompat$getBoatItem");
        }

        default Supplier<Item> wayfarerscompat$getChestBoatItem() {
            throw WayfarersCompatHelper.createMixinException(TypeInjection.class, "wayfarerscompat$getChestBoatItem");
        }
    }
}
