// TRACKED HASH: 65326a80010482966a2797124eab63fbaf21f71e
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level.biome;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.wayfarers.compat.injections.world.level.biome.BiomeInjection;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Biome.class)
public abstract class BiomeInject implements BiomeInjection {
    private ModifiableBiomeInfo modifiableBiomeInfo;

    @Shadow @Final @Mutable
    private BiomeGenerationSettings generationSettings;
    @Shadow @Final @Mutable
    private MobSpawnSettings mobSettings;
    @Shadow @Final @Mutable
    private Biome.ClimateSettings climateSettings;
    @Shadow @Final @Mutable
    private BiomeSpecialEffects specialEffects;

    // Wayfarer's Compat: what a biome modifier changed becomes the biome's own value, so there is one object for readers of the
    //  field (the codec) and of the getter, and a mod that edits it in place (WorldWeaver) is seen by both.
    @Override
    public void wayfarerscompat$adoptModifiedSettings() {
        ModifiableBiomeInfo.BiomeInfo original = this.modifiableBiomeInfo.getOriginalBiomeInfo();
        ModifiableBiomeInfo.BiomeInfo modified = this.modifiableBiomeInfo.get();
        if (this.generationSettings == original.generationSettings())
            this.generationSettings = modified.generationSettings();
        if (this.mobSettings == original.mobSpawnSettings())
            this.mobSettings = modified.mobSpawnSettings();
        if (this.climateSettings == original.climateSettings())
            this.climateSettings = modified.climateSettings();
        if (this.specialEffects == original.effects())
            this.specialEffects = modified.effects();
    }

    @Inject(at = @At("TAIL"), method = "<init>")
    public void wayfarerscompat$loadModifiableBiomeInfo(Biome.ClimateSettings climateSettings, BiomeSpecialEffects biomeSpecialEffects, BiomeGenerationSettings biomeGenerationSettings, MobSpawnSettings mobSpawnSettings, CallbackInfo ci) {
        this.modifiableBiomeInfo = new ModifiableBiomeInfo(new ModifiableBiomeInfo.BiomeInfo(climateSettings, biomeSpecialEffects, biomeGenerationSettings, mobSpawnSettings));
    }

    @Override
    public ModifiableBiomeInfo modifiableBiomeInfo() {
        return this.modifiableBiomeInfo;
    }

    // Wayfarer's Compat: these replaced the vanilla getters at HEAD, so another mod's mixin into them never ran. The vanilla body
    //  returns the original settings; swap in the biome-modifier result only when nothing else changed the value.
    @ModifyReturnValue(at = @At("RETURN"), method = "getMobSettings")
    public MobSpawnSettings wayfarerscompat$getModifiableMobSettings(MobSpawnSettings original) {
        return original == modifiableBiomeInfo().getOriginalBiomeInfo().mobSpawnSettings() ? modifiableBiomeInfo().get().mobSpawnSettings() : original;
    }

    @ModifyReturnValue(at = @At("RETURN"), method = "getGenerationSettings")
    public BiomeGenerationSettings wayfarerscompat$getModifiableGenerationSettings(BiomeGenerationSettings original) {
        return original == modifiableBiomeInfo().getOriginalBiomeInfo().generationSettings() ? modifiableBiomeInfo().get().generationSettings() : original;
    }
}
