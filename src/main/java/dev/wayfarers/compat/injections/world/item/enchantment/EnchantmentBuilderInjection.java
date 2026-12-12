/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item.enchantment;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.enchantment.Enchantment;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.function.UnaryOperator;

public interface EnchantmentBuilderInjection {
    default Enchantment.Builder withCustomName(UnaryOperator<MutableComponent> nameFactory) {
        throw WayfarersCompatHelper.createMixinException(EnchantmentBuilderInjection.class, "withCustomName");
    }
}
