/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.mixin.workarounds.fluid_type;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.fabricators_of_create.porting_lib.fluids.PortingLibFluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.wayfarers.compat.helpers.StupidWorkarounds;
import dev.wayfarers.compat.workarounds.FabricFluidTypeExtensions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

@Mixin(IClientFluidTypeExtensions.class)
public interface IClientFluidTypeExtensionsMixin {
    @WrapOperation(method = {"of(Lnet/minecraft/world/level/material/Fluid;)Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;"}, at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;of(Lnet/neoforged/neoforge/fluids/FluidType;)Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;"))
    private static IClientFluidTypeExtensions wayfarerscompat$tryHandleFabricFluidTypes(FluidType type, Operation<IClientFluidTypeExtensions> original, @Local(argsOnly = true) Fluid fluid) {
        if (type.wayfarerscompat$isWrapped) {
            return StupidWorkarounds.wayfarerscompat$fabricFluidExtensions.computeIfAbsent(type, $ -> new FabricFluidTypeExtensions(fluid));
        }

        return original.call(type);
    }

    @WrapOperation(method = {"of(Lnet/minecraft/world/level/material/FluidState;)Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;"}, at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;of(Lnet/neoforged/neoforge/fluids/FluidType;)Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;"))
    private static IClientFluidTypeExtensions wayfarerscompat$tryHandleFabricFluidTypes(FluidType type, Operation<IClientFluidTypeExtensions> original, @Local(argsOnly = true) FluidState state) {
        if (type.wayfarerscompat$isWrapped) {
            return StupidWorkarounds.wayfarerscompat$fabricFluidExtensions.computeIfAbsent(type, $ -> new FabricFluidTypeExtensions(state.getType()));
        }

        return original.call(type);
    }

    @Inject(method = "of(Lnet/neoforged/neoforge/fluids/FluidType;)Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;", at = @At("HEAD"), cancellable = true)
    private static void wayfarerscompat$tryHandleFabricFluidTypes(FluidType type, CallbackInfoReturnable<IClientFluidTypeExtensions> cir) {
        if (type.wayfarerscompat$isWrapped) {
            if (StupidWorkarounds.wayfarerscompat$fabricFluidExtensions.containsKey(type)) {
                cir.setReturnValue(StupidWorkarounds.wayfarerscompat$fabricFluidExtensions.get(type));
                return;
            }

            // Wayfarer's Compat: Try to derive the fluid type
            if (type.wayfarerscompat$wrapped != null) {
                var key = PortingLibFluids.FLUID_TYPES.getKey(type.wayfarerscompat$wrapped);
                var fluid = BuiltInRegistries.FLUID.getOptional(key).orElse(null);

                if (fluid != null) {
                    var fabricExt = new FabricFluidTypeExtensions(fluid);
                    StupidWorkarounds.wayfarerscompat$fabricFluidExtensions.put(type, fabricExt);

                    cir.setReturnValue(fabricExt);
                    StupidWorkarounds.wayfarerscompat$fabricFluidExtensions.put(type, fabricExt);
                    return;
                }
            }
        }
    }
}
