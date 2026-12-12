/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item.component;

import net.minecraft.world.item.ItemStack;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ItemContainerContentsInjection {
    default int getSlots() {
        throw WayfarersCompatHelper.createMixinException(ItemContainerContentsInjection.class, "getSlots");
    }

    default ItemStack getStackInSlot(int slot) {
        throw WayfarersCompatHelper.createMixinException(ItemContainerContentsInjection.class, "getStackInSlot");
    }
}
