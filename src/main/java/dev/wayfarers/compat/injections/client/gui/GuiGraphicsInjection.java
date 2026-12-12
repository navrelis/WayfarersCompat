/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.List;
import java.util.Optional;

public interface GuiGraphicsInjection {
    default int drawString(Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow) {
        throw WayfarersCompatHelper.createMixinException(GuiGraphicsInjection.class, "drawString");
    }

    default int drawString(Font font, @Nullable String text, float x, float y, int color, boolean dropShadow)  {
        throw WayfarersCompatHelper.createMixinException(GuiGraphicsInjection.class, "drawString");
    }

    default void blitRepeating(ResourceLocation atlasLocation, int x, int y, int width, int height, int uOffset, int vOffset, int sourceWidth, int sourceHeight, int textureWidth, int textureHeight) {
        throw WayfarersCompatHelper.createMixinException(GuiGraphicsInjection.class, "blitRepeating");
    }

    default void renderTooltip(Font font, List<Component> textComponents, Optional<TooltipComponent> tooltipComponent, ItemStack stack, int mouseX, int mouseY) {
        throw WayfarersCompatHelper.createMixinException(GuiGraphicsInjection.class, "renderTooltip");
    }

    default void wayfarerscompat$setTooltipStack(ItemStack stack) {
        throw WayfarersCompatHelper.createMixinException(GuiGraphicsInjection.class, "wayfarerscompat$setTooltipStack");
    }
}
