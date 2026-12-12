/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.mixin.compat.fabric_api.rendering;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import dev.wayfarers.compat.helpers.BakedModelOverrides;

@Mixin(ForwardingBakedModel.class)
public abstract class ForwardingBakedModelMixin implements IBakedModelExtension, BakedModelOverrides.Forwarding {
    @Shadow
    protected BakedModel wrapped;

    // Wayfarer's Compat: the render type and ambient occlusion hooks look through to the wrapped model (BakedModelOverrides). The
    //  overrides below forward to it only around a NeoForge model; a Fabric wrapper's own overrides win.
    @Override
    public BakedModel wayfarerscompat$getWrapped() {
        return this.wrapped;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        return BakedModelOverrides.forwardsQuads((BakedModel) this, this.wrapped)
            ? this.wrapped.getQuads(state, side, rand, data, renderType)
            : IBakedModelExtension.super.getQuads(state, side, rand, data, renderType);
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
        return BakedModelOverrides.forwardsAmbientOcclusion((BakedModel) this, this.wrapped)
            ? this.wrapped.useAmbientOcclusion(state, data, renderType)
            : IBakedModelExtension.super.useAmbientOcclusion(state, data, renderType);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext transformType, PoseStack poseStack, boolean applyLeftHandTransform) {
        return BakedModelOverrides.forwardsTransforms((BakedModel) this, this.wrapped)
            ? this.wrapped.applyTransform(transformType, poseStack, applyLeftHandTransform)
            : IBakedModelExtension.super.applyTransform(transformType, poseStack, applyLeftHandTransform);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return BakedModelOverrides.isNeoModel(this.wrapped) ? this.wrapped.getModelData(level, pos, state, modelData) : modelData;
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return BakedModelOverrides.forwardsParticleIcon((BakedModel) this, this.wrapped)
            ? this.wrapped.getParticleIcon(data)
            : IBakedModelExtension.super.getParticleIcon(data);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return BakedModelOverrides.isNeoModel(this.wrapped)
            ? this.wrapped.getRenderTypes(state, rand, data)
            : IBakedModelExtension.super.getRenderTypes(state, rand, data);
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
        return BakedModelOverrides.forwardsQuads((BakedModel) this, this.wrapped) && BakedModelOverrides.forwardsTransforms((BakedModel) this, this.wrapped)
            ? this.wrapped.getRenderPasses(itemStack, fabulous)
            : IBakedModelExtension.super.getRenderPasses(itemStack, fabulous);
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
        return BakedModelOverrides.isNeoModel(this.wrapped)
            ? this.wrapped.getRenderTypes(itemStack, fabulous)
            : IBakedModelExtension.super.getRenderTypes(itemStack, fabulous);
    }
}
