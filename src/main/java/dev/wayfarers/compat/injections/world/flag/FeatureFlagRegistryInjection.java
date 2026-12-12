/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.flag;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlag;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Map;

public interface FeatureFlagRegistryInjection {
    default Map<ResourceLocation, FeatureFlag> getAllFlags() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "getAllFlags");
    }

    default boolean hasAnyModdedFlags() {
        throw WayfarersCompatHelper.createMixinException(FeatureFlagInjection.class, "hasAnyModdedFlags");
    }

    interface BuilderInjection {
        default FeatureFlag create(ResourceLocation id, boolean modded) {
            throw WayfarersCompatHelper.createMixinException(FeatureFlagRegistryInjection.BuilderInjection.class, "create");
        }
    }
}
