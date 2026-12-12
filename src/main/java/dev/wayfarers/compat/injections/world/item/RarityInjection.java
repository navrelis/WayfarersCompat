/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item;

import net.minecraft.network.chat.Style;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.function.UnaryOperator;

public interface RarityInjection {

    default UnaryOperator<Style> getStyleModifier() {
        throw WayfarersCompatHelper.createMixinException(RarityInjection.class, "getStyleModifier");
    }

    default boolean wayfarerscompat$hasCustomStyleModifier() {
        throw WayfarersCompatHelper.createMixinException(RarityInjection.class, "wayfarerscompat$hasCustomStyleModifier");
    }

}
