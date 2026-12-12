/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.gui.screens.inventory;

import net.minecraft.world.inventory.Slot;

import java.util.concurrent.atomic.AtomicInteger;

public interface AbstractContainerScreenInjection {
    AtomicInteger wayfarerscompat$slotColor = new AtomicInteger(-2130706433);
    int defaultSlotColor = -2130706433;

    Slot getSlotUnderMouse();
    int getGuiLeft();
    int getGuiTop();
    int getSlotColor(int index);
    void wayfarerscompat$setSlotColor(int slotColor);
}
