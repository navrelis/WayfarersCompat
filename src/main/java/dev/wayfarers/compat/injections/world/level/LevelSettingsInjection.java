/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level;

import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.LevelSettings;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface LevelSettingsInjection {
    default LevelSettings withLifecycle(Lifecycle lifecycle) {
        throw WayfarersCompatHelper.createMixinException(LevelSettingsInjection.class, "withLifecycle");
    }

    default Lifecycle getLifecycle() {
        throw WayfarersCompatHelper.createMixinException(LevelSettingsInjection.class, "getLifecycle");
    }

    default void wayfarerscompat$setLifecycle(Lifecycle lifecycle) {
        throw WayfarersCompatHelper.createMixinException(LevelSettingsInjection.class, "wayfarerscompat$setLifecycle");
    }
}
