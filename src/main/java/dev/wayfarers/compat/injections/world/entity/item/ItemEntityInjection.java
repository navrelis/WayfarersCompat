/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity.item;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ItemEntityInjection {
    default int wayfarerscompat$getLifespan() {
        throw WayfarersCompatHelper.createMixinException(ItemEntityInjection.class, "wayfarerscompat$getLifespan");
    }

    @Nullable
    default UUID getTarget() {
        throw WayfarersCompatHelper.createMixinException(ItemEntityInjection.class, "getTarget");
    }
}
