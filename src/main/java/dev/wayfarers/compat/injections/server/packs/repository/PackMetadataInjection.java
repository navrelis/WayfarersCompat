/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.server.packs.repository;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.world.flag.FeatureFlagSet;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.List;

public interface PackMetadataInjection {
    static Pack.Metadata create(Component description, PackCompatibility compatibility, FeatureFlagSet requestedFeatures, List<String> overlays, boolean hidden) {
        var metadata = new Pack.Metadata(description, compatibility, requestedFeatures, overlays);
        metadata.wayfarerscompat$markForge();
        metadata.wayfarerscompat$setHidden(hidden);
        return metadata;
    }

    default void wayfarerscompat$setHidden(boolean hidden) {
        throw WayfarersCompatHelper.createMixinException(PackMetadataInjection.class, "wayfarerscompat$setHidden");
    }

    default void wayfarerscompat$markForge() {
        throw WayfarersCompatHelper.createMixinException(PackMetadataInjection.class, "wayfarerscompat$markForge");
    }

    default boolean hidden() {
        throw WayfarersCompatHelper.createMixinException(PackMetadataInjection.class, "hidden");
    }
}
