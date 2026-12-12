/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.gui;

import java.util.Collection;
import java.util.Map;

import net.neoforged.neoforge.client.gui.GuiLayerManager;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

public interface LayeredDrawInjection {
    default GuiLayerManager wayfarerscompat$getLayerManager() {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$getLayerManager");
    }

    default Collection<ResourceLocation> wayfarerscompat$getOrderedLayerIds() {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$getOrderedLayerIds");
    }

    default Map<ResourceLocation, LayeredDraw.Layer> wayfarerscompat$getNamedLayers() {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$getNamedLayers");
    }

    default void wayfarerscompat$add(ResourceLocation id) {
        this.wayfarerscompat$addVanilla(id, GuiLayerManager.WAYFARERSCOMPAT_EMPTY_LAYER);
    }

    default void wayfarerscompat$addVanilla(ResourceLocation id, LayeredDraw.Layer layer) {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$addVanilla");
    }

    default Collection<LayeredDraw> wayfarerscompat$getInnerDraws() {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$getInnerDraws");
    }

    default void wayfarerscompat$updateInternalLayers() {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$updateInternalLayers");
    }

    default int wayfarerscompat$getLayerCount() {
        throw WayfarersCompatHelper.createMixinException(LayeredDrawInjection.class, "wayfarerscompat$getLayerCount");
    }
}
