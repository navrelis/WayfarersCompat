/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level.chunk;


import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.neoforged.neoforge.attachment.AttachmentSync;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.common.world.LevelChunkAuxiliaryLightManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import dev.wayfarers.compat.workarounds.CommonLevelWorkaround;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.BlendingData;

@Implements(@Interface(iface = CommonLevelWorkaround.class, prefix = "wayfarerscompat$i$", remap = Interface.Remap.NONE))
@Mixin(LevelChunk.class)
public abstract class LevelChunkInject extends ChunkAccess implements IAttachmentHolder {
    @Shadow @Final private Level level;

    public LevelChunkInject(ChunkPos chunkPos, UpgradeData upgradeData, LevelHeightAccessor levelHeightAccessor, Registry<Biome> biomeRegistry, long inhabitedTime, @Nullable LevelChunkSection[] sections, @Nullable BlendingData blendingData) {
        super(chunkPos, upgradeData, levelHeightAccessor, biomeRegistry, inhabitedTime, sections, blendingData);
    }

    @Definition(id = "level", field = "Lnet/minecraft/world/level/chunk/LevelChunk;level:Lnet/minecraft/world/level/Level;")
    @Definition(id = "isClientSide", field = "Lnet/minecraft/world/level/Level;isClientSide:Z")
    @Expression("this.level.isClientSide == 0")
    @ModifyExpressionValue(method = "setBlockState", at = @At("MIXINEXTRAS:EXPRESSION"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;"), to = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;onPlace(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V")))
    private boolean wayfarerscompat$checkShouldLevelCaptureSnapshots(boolean original) {
        return original && !this.level.wayfarerscompat$getCapturingBlockSnapshots();
    }

    @Unique private final LevelChunkAuxiliaryLightManager auxLightManager = new LevelChunkAuxiliaryLightManager((LevelChunk) (Object) this);

    @Override
    public @Nullable AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
        return this.auxLightManager;
    }

    @Override
    public void syncData(AttachmentType<?> type) {
        AttachmentSync.syncChunkUpdate((LevelChunk) (Object) this, this.getAttachmentHolder(), type);
    }

    // Wayfarer's Compat: do we need to do tracking?

    @Intrinsic
    public Level wayfarerscompat$i$getLevel() { // that's bullshit
        return this.getLevel();
    }
}
