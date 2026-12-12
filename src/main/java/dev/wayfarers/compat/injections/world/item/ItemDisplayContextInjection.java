/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item;

import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.world.item.ItemDisplayContext;

public interface ItemDisplayContextInjection {
    default boolean isModded() {
        return false;
    }

    default @Nullable ItemDisplayContext fallback() {
        throw WayfarersCompatHelper.createMixinException(ItemDisplayContextInjection.class, "fallback");
    }

    default void wayfarerscompat$markModded() {
        throw WayfarersCompatHelper.createMixinException(ItemDisplayContextInjection.class, "wayfarerscompat$markModded");
    }

    default void wayfarerscompat$setFallback(ItemDisplayContext fallback) {
        throw WayfarersCompatHelper.createMixinException(ItemDisplayContextInjection.class, "wayfarerscompat$setFallback");
    }
}
