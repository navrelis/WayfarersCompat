/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.storage.loot;

import io.github.fabricators_of_create.porting_lib.loot.extensions.LootTableExtensions;
import dev.wayfarers.compat.util.WayfarersCompatHelper;


public interface LootTableInjection extends LootTableExtensions {
    default void freeze() {
        throw WayfarersCompatHelper.createMixinException(LootTableInjection.class, "freeze");
    }

    default boolean isFrozen() {
        throw WayfarersCompatHelper.createMixinException(LootPoolInjection.class, "isFrozen");
    }

}
