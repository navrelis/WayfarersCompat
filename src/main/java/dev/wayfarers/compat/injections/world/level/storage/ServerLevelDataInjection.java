/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.storage;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ServerLevelDataInjection {
    default void setDayTimeFraction(float dayTimeFraction) {
        throw WayfarersCompatHelper.createMixinException(ServerLevelDataInjection.class, "setDayTimeFraction");
    }

    default float getDayTimeFraction() {
        throw WayfarersCompatHelper.createMixinException(ServerLevelDataInjection.class, "getDayTimeFraction");
    }

    default float getDayTimePerTick() {
        throw WayfarersCompatHelper.createMixinException(ServerLevelDataInjection.class, "getDayTimePerTick");
    }

    default void setDayTimePerTick(float dayTimePerTick) {
        throw WayfarersCompatHelper.createMixinException(ServerLevelDataInjection.class, "setDayTimePerTick");
    }
}
