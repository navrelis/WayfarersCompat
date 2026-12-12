/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.block.model;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.world.item.ItemDisplayContext;

public interface ItemTransformsInjection {
    ImmutableMap<ItemDisplayContext, ItemTransform> wayfarerscompat$getModdedTransforms();
    void wayfarerscompat$setModdedTransforms(ImmutableMap<ItemDisplayContext, ItemTransform> moddedTransforms);
}
