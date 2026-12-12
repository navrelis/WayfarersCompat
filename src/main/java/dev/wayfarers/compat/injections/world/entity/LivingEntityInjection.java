/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Stack;

public interface LivingEntityInjection {
    default Stack<DamageContainer> wayfarerscompat$getDamageContainers() {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "wayfarerscompat$getDamageContainers");
    }

    default boolean removeEffectsCuredBy(EffectCure cure) {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "removeEffectsCuredBy");
    }

    default boolean shouldRiderFaceForward(Player player) {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "shouldRiderFaceForward");
    }

    // Wayfarer's Compat: used to report deaths of NeoForge mod entities that override die() without calling super to Fabric
    default void wayfarerscompat$setPendingDeathEvent(LivingDeathEvent event) {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "wayfarerscompat$setPendingDeathEvent");
    }

    default void wayfarerscompat$markFabricDeathReported() {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "wayfarerscompat$markFabricDeathReported");
    }

    // Wayfarer's Compat: posts LivingDeathEvent from inside vanilla LivingEntity/Player/ServerPlayer.die, see ArchitecturyLivingDeathBridge
    default boolean wayfarerscompat$postVanillaLivingDeath(DamageSource source) {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "wayfarerscompat$postVanillaLivingDeath");
    }

    default boolean wayfarerscompat$isPostingVanillaLivingDeath() {
        throw WayfarersCompatHelper.createMixinException(LivingEntityInjection.class, "wayfarerscompat$isPostingVanillaLivingDeath");
    }
}
