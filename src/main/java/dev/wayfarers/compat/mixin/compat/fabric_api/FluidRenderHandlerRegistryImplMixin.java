/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.mixin.compat.fabric_api;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import dev.wayfarers.compat.hook.Scope;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import dev.wayfarers.compat.workarounds.FluidHandlerWorkaround;

import net.minecraft.world.level.material.Fluid;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.impl.client.rendering.fluid.FluidRenderHandlerRegistryImpl;

@Mixin(value = FluidRenderHandlerRegistryImpl.class, remap = false)
public abstract class FluidRenderHandlerRegistryImplMixin {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    public FluidRenderHandler wayfarerscompat$useForgeHandler(FluidRenderHandler original, @Local(argsOnly = true) Fluid fluid) {
        if (original != null)
            return original;

        var fluidType = fluid.neo$getFluidType();
        if (!wayfarerscompat$isNeoFluid(fluid, fluidType))
            return null;

        return FluidHandlerWorkaround.INSTANCE.getFluidRenderHandler(fluidType);
    }

    @ModifyReturnValue(method = "getOverride", at = @At("RETURN"))
    public FluidRenderHandler wayfarerscompat$useForgeOverrides(FluidRenderHandler original, @Local(argsOnly = true) Fluid fluid) {
        if (original != null)
            return original;

        var fluidType = fluid.neo$getFluidType();
        if (!wayfarerscompat$isNeoFluid(fluid, fluidType))
            return null;

        return FluidHandlerWorkaround.INSTANCE.getFluidRenderHandler(fluidType);
    }

    // Wayfarer's Compat: a Fabric or vanilla fluid without a handler stays null, as with plain Fabric API.
    @Unique
    private static boolean wayfarerscompat$isNeoFluid(Fluid fluid, FluidType fluidType) {
        return fluidType != NeoForgeMod.EMPTY_TYPE.value() && Scope.isNeoObject(BuiltInRegistries.FLUID.getKey(fluid));
    }
}
