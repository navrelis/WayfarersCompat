/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.flag;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface FeatureFlagSetInjection {
    default long[] wayfarerscompat$extendedMask() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagSetInjection.class, "wayfarerscompat$extendedMask");
    }

    default void wayfarerscompat$setExtendedMask(long[] extendedMask) {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagSetInjection.class, "wayfarerscompat$setExtendedMask");
    }
}
