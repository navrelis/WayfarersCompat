/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level.chunk.storage;

import dev.wayfarers.compat.hook.Scope;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityStorage.class)
public abstract class EntityStorageInject {
    @Shadow @Final private static Logger LOGGER;

    @WrapOperation(method = "method_31734", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;save(Lnet/minecraft/nbt/CompoundTag;)Z"))
    private static boolean wayfarerscompat$catchThrownException(Entity instance, CompoundTag compound, Operation<Boolean> original) {
        try {
            return original.call(instance, compound);
        } catch (Exception e) {
            // Wayfarer's Compat: another mod's entity crashes as in vanilla
            if (!Scope.isNeoObject(instance)) throw e;
            LOGGER.error("An Entity type {} has thrown an exception trying to write state. It will not persist. Report this to the mod author", instance.getType(), e);
            return false;
        }
    }
}
