/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.biome;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Set;

public interface MobSpawnSettingsInjection {
    default Set<MobCategory> getSpawnerTypes() {
        throw WayfarersCompatHelper.createMixinException(MobSpawnSettingsInjection.class, "getSpawnerTypes");
    }

    default Set<EntityType<?>> getEntityTypes() {
        throw WayfarersCompatHelper.createMixinException(MobSpawnSettingsInjection.class, "getEntityTypes");
    }
}
