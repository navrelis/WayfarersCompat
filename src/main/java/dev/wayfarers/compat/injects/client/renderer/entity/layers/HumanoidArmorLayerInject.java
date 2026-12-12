/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.client.renderer.entity.layers;

import java.util.concurrent.atomic.AtomicBoolean;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.wayfarers.compat.WayfarersCompat;
import dev.wayfarers.compat.injections.client.renderer.entity.layers.HumanoidArmorLayerInjection;
import dev.wayfarers.compat.util.WayfarersCompatHelper;
import dev.wayfarers.compat.workarounds.RenderLayerData;
import dev.wayfarers.compat.workarounds.WrappedModelAsHumanoid;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;

@Implements(@Interface(iface = HumanoidArmorLayerInjection.class, prefix = "wayfarerscompat$i$"))
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerInject<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> {
    @Shadow @Final private TextureAtlas armorTrimAtlas;
    @Shadow protected abstract void renderArmorPiece(PoseStack poseStack, MultiBufferSource bufferSource, T livingEntity, EquipmentSlot slot, int packedLight, A model);

    @Unique private final RenderLayerData wayfarerscompat$renderLayerData = new RenderLayerData();
    @Unique private final WrappedModelAsHumanoid wayfarerscompat$wrappedHumanoidModel = new WrappedModelAsHumanoid();
    @Unique private final AtomicBoolean wayfarerscompat$isRunningCompatibility = new AtomicBoolean(false);

    // Wayfarer's Compat: these run for every armor piece of every entity in every frame, resolve the override checks only once.
    //  getArmorModelHook is protected, so ofDeclared: Class.getMethod (what "of" uses) only finds public methods and would never see an override.
    @Unique private static final WayfarersCompatHelper.MethodOverrideCheck wayfarerscompat$GET_ARMOR_MODEL_HOOK_OVERRIDE = WayfarersCompatHelper.MethodOverrideCheck.ofDeclared(HumanoidArmorLayer.class, "getArmorModelHook", LivingEntity.class, ItemStack.class, EquipmentSlot.class, HumanoidModel.class);
    @Unique private static final WayfarersCompatHelper.MethodOverrideCheck wayfarerscompat$GET_ARMOR_TEXTURE_OVERRIDE = WayfarersCompatHelper.MethodOverrideCheck.withReturnType(IItemExtension.class, "getArmorTexture", ResourceLocation.class, ItemStack.class, Entity.class, EquipmentSlot.class, ArmorMaterial.Layer.class, boolean.class);

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"))
    private void wayfarerscompat$updateRenderLayerData(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        this.wayfarerscompat$renderLayerData.update(limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }

    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V"))
    private void wayfarerscompat$tryHandleRenderArmorPieceCompatibility(HumanoidArmorLayer<T, M, A> instance, PoseStack poseStack, MultiBufferSource bufferSource, T livingEntity, EquipmentSlot slot, int packedLight, A model, Operation<Void> original) {
        this.wayfarerscompat$isRunningCompatibility.set(true);
        var renderData = this.wayfarerscompat$renderLayerData;

        // this is probably one of the dumber things I've done but hey I mean, it works
        ((HumanoidArmorLayer<T, M, A>) (Object) this).renderArmorPiece(poseStack, bufferSource, livingEntity, slot, packedLight, model, renderData.getLimbSwing(), renderData.getLimbSwingAmount(), renderData.getPartialTicks(), renderData.getAgeInTicks(), renderData.getNetHeadYaw(), renderData.getHeadPitch());

        // Wayfarer's Compat: If this passes, that means it never got to run, which means we should cancel it.
        if (this.wayfarerscompat$isRunningCompatibility.getAndSet(false)) {
            return;
        }

        original.call(instance, poseStack, bufferSource, livingEntity, slot, packedLight, model);
    }

    @Inject(method = "renderArmorPiece", at = @At("HEAD"))
    private void wayfarerscompat$initShareData(PoseStack poseStack, MultiBufferSource bufferSource, T livingEntity, EquipmentSlot slot, int packedLight, A model, CallbackInfo ci,
                                    @Share(value = "limbSwing", namespace = WayfarersCompat.MOD_ID) LocalFloatRef limbSwing,
                                    @Share(value = "limbSwingAmount", namespace = WayfarersCompat.MOD_ID) LocalFloatRef limbSwingAmount,
                                    @Share(value = "partialTicks", namespace = WayfarersCompat.MOD_ID) LocalFloatRef partialTicks,
                                    @Share(value = "ageInTicks", namespace = WayfarersCompat.MOD_ID) LocalFloatRef ageInTicks,
                                    @Share(value = "netHeadYaw", namespace = WayfarersCompat.MOD_ID) LocalFloatRef netHeadYaw,
                                    @Share(value = "headPitch", namespace = WayfarersCompat.MOD_ID) LocalFloatRef headPitch) {
        limbSwing.set(this.wayfarerscompat$renderLayerData.getLimbSwing());
        limbSwingAmount.set(this.wayfarerscompat$renderLayerData.getLimbSwingAmount());
        partialTicks.set(this.wayfarerscompat$renderLayerData.getPartialTicks());
        ageInTicks.set(this.wayfarerscompat$renderLayerData.getAgeInTicks());
        netHeadYaw.set(this.wayfarerscompat$renderLayerData.getNetHeadYaw());
        headPitch.set(this.wayfarerscompat$renderLayerData.getHeadPitch());
    }

    @Inject(method = "renderArmorPiece", at= @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V", shift = At.Shift.AFTER))
    private void wayfarerscompat$storeCustomArmorModel(PoseStack poseStack, MultiBufferSource bufferSource, T livingEntity, EquipmentSlot slot, int packedLight, A model, CallbackInfo ci, @Share(value = "model", namespace = WayfarersCompat.MOD_ID) LocalRef<Model> modelRef, @Local ItemStack stack) {
        modelRef.set(this.getArmorModelHook(livingEntity, stack, slot, model));
    }

    @ModifyVariable(method = "renderArmorPiece", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorMaterial;layers()Ljava/util/List;"), ordinal = 1)
    private int wayfarerscompat$setupCustomDefaultDyeColor(int original, PoseStack poseStack, MultiBufferSource bufferSource, T livingEntity, EquipmentSlot slot, int packedLight, A model, @Local ItemStack stack, @Share(value = "extensions", namespace = WayfarersCompat.MOD_ID) LocalRef<IClientItemExtensions> extensionsRef, @Share(value = "model", namespace = WayfarersCompat.MOD_ID) LocalRef<Model> modelRef) {
        extensionsRef.set(IClientItemExtensions.of(stack));
        if (extensionsRef.get() == IClientItemExtensions.DEFAULT)
            return original;

        extensionsRef.get().setupModelAnimations(livingEntity, stack, slot, modelRef.get(), this.wayfarerscompat$renderLayerData.getLimbSwing(), this.wayfarerscompat$renderLayerData.getLimbSwingAmount(), this.wayfarerscompat$renderLayerData.getPartialTicks(), this.wayfarerscompat$renderLayerData.getAgeInTicks(), this.wayfarerscompat$renderLayerData.getNetHeadYaw(), this.wayfarerscompat$renderLayerData.getHeadPitch());
        return extensionsRef.get().getDefaultDyeColor(stack);
    }

    @WrapOperation(method = "renderArmorPiece", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/HumanoidModel;ILnet/minecraft/resources/ResourceLocation;)V"))
    private void wayfarerscompat$tryRenderModel(HumanoidArmorLayer<T, M, A> instance, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, A humanoidModel, int dyeColor, ResourceLocation resourceLocation, Operation<Void> original, @Share(value = "model", namespace = WayfarersCompat.MOD_ID) LocalRef<Model> modelRef, @Share(value = "extensions", namespace = WayfarersCompat.MOD_ID) LocalRef<IClientItemExtensions> extensionsRef, @Local ItemStack stack, @Local(argsOnly = true) LivingEntity entity, @Local ArmorMaterial.Layer layer, @Local ArmorMaterial material, @Local boolean flag, @Local(argsOnly = true) EquipmentSlot slot) {
        if (extensionsRef.get() != IClientItemExtensions.DEFAULT
            || wayfarerscompat$GET_ARMOR_MODEL_HOOK_OVERRIDE.test(this.getClass())
            || wayfarerscompat$GET_ARMOR_TEXTURE_OVERRIDE.test(stack.getItem().getClass())
        ) {
            int color = extensionsRef.get().getArmorLayerTintColor(stack, entity, layer, material.layers().indexOf(layer), dyeColor);

            if (color != 0) {
                this.wayfarerscompat$wrappedHumanoidModel.getWrapped().set(modelRef.get());
                var texture = ClientHooks.getArmorTexture(entity, stack, layer, flag, slot);
                original.call(instance, poseStack, bufferSource, packedLight, this.wayfarerscompat$wrappedHumanoidModel, color, texture);
            }
        } else {
            original.call(instance, poseStack, bufferSource, packedLight, humanoidModel, dyeColor, resourceLocation);
        }
    }

    @WrapOperation(method = "renderArmorPiece", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderTrim(Lnet/minecraft/core/Holder;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/armortrim/ArmorTrim;Lnet/minecraft/client/model/HumanoidModel;Z)V"))
    private void wayfarerscompat$tryUseWrapperForTrim(HumanoidArmorLayer<T, M, A> instance, Holder<ArmorMaterial> holder, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, ArmorTrim armorTrim, A humanoidModel, boolean bl, Operation<Void> original, @Share(value = "model", namespace = WayfarersCompat.MOD_ID) LocalRef<Model> modelRef, @Share(value = "extensions", namespace = WayfarersCompat.MOD_ID) LocalRef<IClientItemExtensions> extensionsRef) {
        if (extensionsRef.get() != IClientItemExtensions.DEFAULT || wayfarerscompat$GET_ARMOR_MODEL_HOOK_OVERRIDE.test(this.getClass())) {
            this.wayfarerscompat$wrappedHumanoidModel.getWrapped().set(modelRef.get());
            original.call(instance, holder, poseStack, multiBufferSource, i, armorTrim, this.wayfarerscompat$wrappedHumanoidModel, bl);
        } else {
            original.call(instance, holder, poseStack, multiBufferSource, i, armorTrim, humanoidModel, bl);
        }
    }

    @WrapOperation(method = "renderArmorPiece", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderGlint(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/HumanoidModel;)V"))
    private void wayfarerscompat$tryUseWrapperForGlint(HumanoidArmorLayer<T, M, A> instance, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, A humanoidModel, Operation<Void> original, @Share(value = "model", namespace = WayfarersCompat.MOD_ID) LocalRef<Model> modelRef, @Share(value = "extensions", namespace = WayfarersCompat.MOD_ID) LocalRef<IClientItemExtensions> extensionsRef) {
        if (extensionsRef.get() != IClientItemExtensions.DEFAULT || wayfarerscompat$GET_ARMOR_MODEL_HOOK_OVERRIDE.test(this.getClass())) {
            this.wayfarerscompat$wrappedHumanoidModel.getWrapped().set(modelRef.get());
            original.call(instance, poseStack, multiBufferSource, i, this.wayfarerscompat$wrappedHumanoidModel);
        } else {
            original.call(instance, poseStack, multiBufferSource, i, humanoidModel);
        }
    }

    protected Model getArmorModelHook(T entity, ItemStack stack, EquipmentSlot slot, A model) {
        return ClientHooks.getArmorModel(entity, stack, slot, model);
    }

    public void wayfarerscompat$i$renderArmorPiece(PoseStack poseStack, MultiBufferSource bufferSource, T livingEntity, EquipmentSlot slot, int packedLight, A model, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (this.wayfarerscompat$isRunningCompatibility.getAndSet(false)) {
            return;
        }

        this.wayfarerscompat$renderLayerData.update(limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
        this.renderArmorPiece(poseStack, bufferSource, livingEntity, slot, packedLight, model);
    }

    // Wayfarer's Compat: let's just. copy these. Mowzie's Mobs needs these.
    protected void renderModel(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Model model, int dyeColor, ResourceLocation textureLocation) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.armorCutoutNoCull(textureLocation));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, dyeColor);
    }

    protected void renderTrim(Holder<ArmorMaterial> armorMaterial, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, ArmorTrim trim, Model model, boolean innerTexture) {
        TextureAtlasSprite textureAtlasSprite = this.armorTrimAtlas.getSprite(innerTexture ? trim.innerTexture(armorMaterial) : trim.outerTexture(armorMaterial));
        VertexConsumer vertexConsumer = textureAtlasSprite.wrap(bufferSource.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
    }

    protected void renderGlint(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Model model) {
        model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.armorEntityGlint()), packedLight, OverlayTexture.NO_OVERLAY);
    }
}
