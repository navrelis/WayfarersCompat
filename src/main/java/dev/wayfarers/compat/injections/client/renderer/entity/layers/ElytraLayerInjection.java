/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.entity.layers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface ElytraLayerInjection<T extends LivingEntity> {
    boolean shouldRender(ItemStack stack, T entity);
    ResourceLocation getElytraTexture(ItemStack stack, T entity);
}
