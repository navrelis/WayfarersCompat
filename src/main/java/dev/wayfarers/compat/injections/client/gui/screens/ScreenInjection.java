/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.gui.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ScreenInjection {
    default void wayfarerscompat$addEventWidget(GuiEventListener b) {
        throw new IllegalStateException();
    }
    default Minecraft getMinecraft() {
        throw WayfarersCompatHelper.createMixinException(ScreenInjection.class, "getMinecraft");
    }
}
