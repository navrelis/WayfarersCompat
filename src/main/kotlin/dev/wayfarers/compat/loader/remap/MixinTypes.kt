/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader.remap

import org.objectweb.asm.Type
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

object MixinTypes {
    // Mixin annotation
    @JvmField val MIXIN: Type = Type.getType(Mixin::class.java)

    // Mixin types
    @JvmField val CALLBACK_INFO: Type = Type.getType(CallbackInfo::class.java)
    @JvmField val CALLBACK_INFO_RETURNABLE: Type = Type.getType(CallbackInfoReturnable::class.java)

    // MixinExtras wrappers
    @JvmField val SUGAR_WRAPPER: Type = Type.getType("Lcom/llamalad7/mixinextras/sugar/impl/SugarWrapper;")
    @JvmField val FACTORY_REDIRECT_WRAPPER: Type = Type.getType("Lcom/llamalad7/mixinextras/wrapper/factory/FactoryRedirectWrapper;")
}
