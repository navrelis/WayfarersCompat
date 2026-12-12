/*
 * Added by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.mixin;

import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.neoforged.neoforge.common.IMinecartCollisionHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractMinecart.class)
public interface AbstractMinecartAccessor {
    // Added by AbstractMinecartInject, so there is nothing to remap.
    @Invoker(value = "registerCollisionHandler", remap = false)
    static void wayfarerscompat$registerCollisionHandler(IMinecartCollisionHandler handler) {
        throw new AssertionError();
    }
}
