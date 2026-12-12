/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.item;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.EffectCures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.MilkBucketItem;

@Mixin(MilkBucketItem.class)
public abstract class MilkBucketItemInject {
    @WrapOperation(method = "finishUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
    private boolean wayfarerscompat$tryCureViaMilk(LivingEntity instance, Operation<Boolean> original) {
        if (WayfarersCompatHelper.INSTANCE.hasMethodOverrideWithReturnType(instance.getClass(), LivingEntity.class, "removeEffectsCuredBy", boolean.class, EffectCure.class)) {
            return instance.removeEffectsCuredBy(EffectCures.MILK);
        } else {
            Iterator<MobEffectInstance> itr = instance.getActiveEffectsMap().values().iterator();
            List<MobEffectInstance> effectsToReAdd = new ArrayList<>();

            while (itr.hasNext()) {
                MobEffectInstance effect = itr.next();

                if (!effect.neoforge$getCures().contains(EffectCures.MILK)) {
                    effectsToReAdd.add(effect);
                }
            }

            for (MobEffectInstance effect : effectsToReAdd) {
                instance.getActiveEffectsMap().remove(effect.getEffect());
            }

            var ret = original.call(instance);

            for (MobEffectInstance effect : effectsToReAdd) {
                instance.getActiveEffectsMap().put(effect.getEffect(), effect);
            }

            return ret;
        }
    }
}
