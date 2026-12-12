/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level.block;

import com.google.common.collect.BiMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.neoforged.neoforge.common.DataMapHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopper;

@Mixin(WeatheringCopper.class)
public interface WeatheringCopperInject extends ChangeOverTimeBlock<WeatheringCopper.WeatherState> {

    @WrapOperation(method = {
        "getNext(Lnet/minecraft/world/level/block/Block;)Ljava/util/Optional;"
    }, at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private static <T, U> U wayfarerscompat$tryGetNextOxidizedStage(BiMap<T, U> instance, T o, Operation<U> original) {
        U next = original.call(instance, o);

        // The data map only adds stages vanilla and Fabric don't know; it never replaces theirs.
        if (next == null && o instanceof Block block) {
            return (U) DataMapHooks.getNextOxidizedStage(block);
        }

        return next;
    }
}
