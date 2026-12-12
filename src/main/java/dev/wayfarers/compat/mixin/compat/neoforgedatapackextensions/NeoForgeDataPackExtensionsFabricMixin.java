package dev.wayfarers.compat.mixin.compat.neoforgedatapackextensions;

import dev.wayfarers.compat.WayfarersCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge Data Pack Extensions is a Fabric port of NeoForge's data maps. Wayfarer's Compat's NeoForge already loads, syncs and
 * negotiates data maps, so the library's own implementation is switched off (its mixins run but nothing calls them).
 */
@Pseudo
@Mixin(targets = "fuzs.neoforgedatapackextensions.fabric.impl.NeoForgeDataPackExtensionsFabric", remap = false)
public class NeoForgeDataPackExtensionsFabricMixin {
    @Inject(method = "onInitialize", at = @At("HEAD"), cancellable = true, require = 1)
    private void wayfarerscompat$disable(CallbackInfo ci) {
        WayfarersCompat.Companion.getLogger().info("Wayfarer's Compat: NeoForge Data Pack Extensions detected, its data maps are handled by Wayfarer's Compat's NeoForge");
        ci.cancel();
    }
}
