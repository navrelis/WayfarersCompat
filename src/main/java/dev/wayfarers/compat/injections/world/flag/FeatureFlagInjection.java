/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.flag;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.world.flag.FeatureFlagUniverse;

public interface FeatureFlagInjection {
    default int wayfarerscompat$extMaskIndex() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "wayfarerscompat$extMaskIndex");
    }

    default void wayfarerscompat$setExtMaskIndex(int index) {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "wayfarerscompat$setExtMaskIndex");
    }

    default boolean isModded() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "isModded");
    }

    default void wayfarerscompat$setModded(boolean modded) {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "wayfarerscompat$setModded");
    }

    default FeatureFlagUniverse wayfarerscompat$universe() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "wayfarerscompat$universe");
    }

    default long wayfarerscompat$mask() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "wayfarerscompat$mask");
    }
}
