/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.storage;

import net.minecraft.world.level.storage.PrimaryLevelData;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface PrimaryLevelDataInjection {
    default boolean hasConfirmedExperimentalWarning() {
        throw WayfarersCompatHelper.createMixinException(PrimaryLevelDataInjection.class, "hasConfirmedExperimentalWarning");
    }

    default PrimaryLevelData withConfirmedWarning(boolean confirmedWarning) {
        throw WayfarersCompatHelper.createMixinException(PrimaryLevelDataInjection.class, "withConfirmedWarning");
    }
}
