/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.server.level;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;
import net.neoforged.neoforge.entity.PartEntity;
import dev.wayfarers.compat.injections.world.level.LevelInjection;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ServerLevelInjection extends LevelInjection {
    default Int2ObjectMap<PartEntity<?>> wayfarerscompat$getEntityParts() {
        throw WayfarersCompatHelper.createMixinException(ServerLevelInjection.class, "wayfarerscompat$getEntityParts");
    }

    default void registerCapabilityListener(BlockPos pos, ICapabilityInvalidationListener listener) {
        throw WayfarersCompatHelper.createMixinException(ServerLevelInjection.class, "registerCapabilityListener");
    }

    default void cleanCapabilityListenerReferences() {
        throw WayfarersCompatHelper.createMixinException(ServerLevelInjection.class, "cleanCapabilityListenerReferences");
    }

    @Override
    default void setDayTimeFraction(float dayTimeFraction) {
        throw WayfarersCompatHelper.createMixinException(ServerLevelInjection.class, "setDayTimeFraction");
    }

    @Override
    default float getDayTimeFraction() {
        throw WayfarersCompatHelper.createMixinException(ServerLevelInjection.class, "getDayTimeFraction");
    }

    @Override
    default float getDayTimePerTick() {
        throw WayfarersCompatHelper.createMixinException(ServerLevelInjection.class, "getDayTimePerTick");
    }
}
