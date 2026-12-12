/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity.raid;

import java.util.function.Supplier;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raider;

public interface RaidRaiderTypeInjection {

    default Supplier<EntityType<? extends Raider>> wayfarerscompat$getEntityTypeSupplier() {
        throw WayfarersCompatHelper.createMixinException(RaidRaiderTypeInjection.class, "wayfarerscompat$getEntityTypeSupplier");
    }

    default boolean wayfarerscompat$isNeo() {
        throw WayfarersCompatHelper.createMixinException(RaidRaiderTypeInjection.class, "wayfarerscompat$isNeo");
    }
}
