/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.network.protocol.configuration;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ServerboundSelectKnownPacks.class, priority = 1250)
public abstract class ServerboundSelectKnownPacksInject {
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "CONSTANT", args = "intValue=64"))
    private static int wayfarerscompat$increaseKnownPacksValue(int original) {
        if (original > 64) // Wayfarer's Compat: prioritize other mixins
            return original;

        return 1024;
    }
}
