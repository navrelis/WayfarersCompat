// TRACKED HASH: 4b295056fcc0933cc21e852fd285a0e2f5c42bfe
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-11-02; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.client.renderer.block;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wayfarers.compat.injections.client.renderer.block.ModelBlockRendererInjection;
import dev.wayfarers.compat.util.WayfarersCompatHelper;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Wayfarer's Compat: for Sodium up to 0.6.0, see MixinConditions. The rest is in ModelBlockRendererInject.
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererSodiumInject {
    @Dynamic
    @TargetHandler(
        mixin = "me.jellysquid.mods.sodium.mixin.features.render.model.block.BlockModelRendererMixin",
        name = "renderFast"
    )
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;)Ljava/util/List;"), order = 1050)
    private List<BakedQuad> wayfarerscompat$getForgeQuadsDirectional(BakedModel instance, BlockState state, Direction direction, RandomSource randomSource, Operation<List<BakedQuad>> original) {
        if (WayfarersCompatHelper.INSTANCE.hasMethodOverride(instance.getClass(), IBakedModelExtension.class, "getQuads", BlockState.class, Direction.class, RandomSource.class, ModelData.class, RenderType.class)) {
            return instance.getQuads(state, direction, randomSource, ((ModelBlockRendererInjection) (Object) this).wayfarerscompat$modelData(), ((ModelBlockRendererInjection) (Object) this).wayfarerscompat$renderType());
        }

        return original.call(instance, state, direction, randomSource);
    }
}
