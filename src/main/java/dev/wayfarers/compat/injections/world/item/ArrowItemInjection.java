/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ArrowItemInjection {
    default boolean isInfinite(ItemStack stack, ItemStack bow, LivingEntity entity) {
        throw WayfarersCompatHelper.createMixinException(ArrowItemInjection.class, "isInfinite");
    }
}
