/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.compat.fabric.mixin.sophisticatedcore;

import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.p3pp3rf1y.sophisticatedcore.extensions.item.SophisticatedItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(IItemStackExtension.class)
public interface IForgeItemStackMixin extends SophisticatedItemStack {
}
