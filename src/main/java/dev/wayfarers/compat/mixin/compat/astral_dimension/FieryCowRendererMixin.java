package dev.wayfarers.compat.mixin.compat.astral_dimension;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wayfarers.compat.helpers.FieryCowLayer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Wayfarer's Compat: Astral Dimension's fiery cow bakes the vanilla {@code ModelLayers.COW}. With Entity Model Features and a
 * Fresh Animations cow present, that layer gets the Fresh Animations cow model, whose UVs don't match the fiery cow's
 * texture (distorted, detached legs). The fiery cow bakes its own copy of the layer instead (registered in
 * {@code WayfarersCompatClient}), so it renders as on NeoForge without those mods.
 */
@Pseudo
@Mixin(targets = "net.mcreator.astraldimension.client.renderer.FieryCowRenderer", remap = false)
public abstract class FieryCowRendererMixin {
    @WrapOperation(method = "<init>", remap = false, at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/geom/ModelLayers;COW:Lnet/minecraft/client/model/geom/ModelLayerLocation;"))
    private static ModelLayerLocation wayfarerscompat$ownLayer(Operation<ModelLayerLocation> original) {
        return FieryCowLayer.LAYER;
    }
}
