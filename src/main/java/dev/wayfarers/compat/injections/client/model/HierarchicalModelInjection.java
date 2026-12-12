/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.model;

import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.entity.animation.json.AnimationLoader;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;

public interface HierarchicalModelInjection {
    static AnimationHolder getAnimation(ResourceLocation key) {
        return AnimationLoader.INSTANCE.getAnimationHolder(key);
    }

    default void animate(AnimationState state, AnimationHolder animation, float ageInTicks) {
        throw WayfarersCompatHelper.createMixinException(HierarchicalModelInjection.class, "animate");
    }

    default void animateWalk(AnimationHolder animation, float limbSwing, float limbSwingAmount, float maxAnimationSpeed, float animationScaleFactor) {
        throw WayfarersCompatHelper.createMixinException(HierarchicalModelInjection.class, "animateWalk");
    }

    default void animate(AnimationState state, AnimationHolder animation, float ageInTicks, float speed) {
        throw WayfarersCompatHelper.createMixinException(HierarchicalModelInjection.class, "animate");
    }

    default void applyStatic(AnimationHolder animation) {
        throw WayfarersCompatHelper.createMixinException(HierarchicalModelInjection.class, "applyStatic");
    }
}
