/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.compat.neoconfig.mixin;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;

import fuzs.forgeconfigapiport.fabric.impl.core.ForgeConfigRegistryImpl;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.LoadedConfig;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModConfig.class)
public abstract class ModConfigMixin {
    // Wayfarer's Compat: I don't... i..... FCAP why do you do this?!
    @Unique @ApiStatus.Internal @Nullable
    public net.minecraftforge.fml.config.ModConfig modConfig;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void wayfarerscompat$neoconfig$adaptForgeConfigInstance(ModConfig.Type type, IConfigSpec spec, ModContainer container, String fileName, ReentrantLock lock, CallbackInfo ci) {
        this.modConfig = ForgeConfigRegistryImpl.adapt((ModConfig) (Object) this);
    }

    @Inject(method = "setConfig", at = @At(value = "INVOKE", target = "Lnet/neoforged/fml/ModContainer;acceptEvent(Lnet/neoforged/bus/api/Event;)V"))
    private void wayfarerscompat$neoconfig$changeLoadedConfigForge(@Nullable LoadedConfig loadedConfig, Function<ModConfig, ModConfigEvent> eventConstructor, CallbackInfo ci) {
        if (this.modConfig != null)
            this.modConfig.loadedConfig = loadedConfig;
    }
}
