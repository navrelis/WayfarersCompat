/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import dev.wayfarers.compat.processor.FabricInjectedInterface;

@FabricInjectedInterface(Minecraft.class)
public interface MinecraftInjection {
    default ItemColors getItemColors() {
        throw new IllegalStateException();
    }
}
