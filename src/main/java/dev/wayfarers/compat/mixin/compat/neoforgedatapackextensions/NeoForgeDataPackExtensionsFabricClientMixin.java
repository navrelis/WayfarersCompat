package dev.wayfarers.compat.mixin.compat.neoforgedatapackextensions;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See NeoForgeDataPackExtensionsFabricMixin. */
@Pseudo
@Mixin(targets = "fuzs.neoforgedatapackextensions.fabric.impl.client.NeoForgeDataPackExtensionsFabricClient", remap = false)
public class NeoForgeDataPackExtensionsFabricClientMixin {
    @Inject(method = "onInitializeClient", at = @At("HEAD"), cancellable = true, require = 1)
    private void wayfarerscompat$disable(CallbackInfo ci) {
        ci.cancel();
    }
}
