// TRACKED HASH: a6a92c5ed3c30e0c66da8293c5f764431f4fee0f
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-11-02; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.client.resources.model;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.wayfarers.compat.injections.client.resources.model.MultiPartBakedModelInjection;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.MultipartModelData;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Wayfarer's Compat: getQuads without Sodium, see MixinConditions. The rest is in MultiPartBakedModelInject.
@Mixin(value = MultiPartBakedModel.class, priority = 1050)
public abstract class MultiPartBakedModelNoSodiumInject {
    @Shadow @Final private List<Pair<Predicate<BlockState>, BakedModel>> selectors;

    @WrapOperation(method = "getQuads", at = @At(value = "INVOKE", target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z"), require = 0)
    private boolean wayfarerscompat$useQuadDataIfAvailable(List<BakedQuad> instance, Collection<BakedQuad> es, Operation<Boolean> original, @Local int j, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) RandomSource randomSource, @Share("model") LocalRef<BakedModel> model) {
        if (!wayfarerscompat$self().wayfarerscompat$inNeoQuads()) return original.call(instance, es);
        model.set(this.selectors.get(j).getRight());
        if (wayfarerscompat$self().wayfarerscompat$renderType() == null || model.get().getRenderTypes(state, randomSource, wayfarerscompat$self().wayfarerscompat$modelData()).contains(wayfarerscompat$self().wayfarerscompat$renderType())) {
            return original.call(instance, es);
        } else {
            return false;
        }
    }

    @WrapOperation(method = "getQuads", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;)Ljava/util/List;"), require = 0)
    private List<BakedQuad> wayfarerscompat$useForgeQuadGetterIfAvailable(BakedModel instance, BlockState blockState, Direction direction, RandomSource randomSource, Operation<List<BakedQuad>> original, @Local long l) {
        if (!wayfarerscompat$self().wayfarerscompat$inNeoQuads()) return original.call(instance, blockState, direction, randomSource);
        var renderType = wayfarerscompat$self().wayfarerscompat$renderType();
        var modelData = wayfarerscompat$self().wayfarerscompat$modelData();

        if (renderType == null && modelData.equals(ModelData.EMPTY)) {
            // Defer back to original call in this case, in case some other mods are relying on this behaviour.
            return original.call(instance, blockState, direction, randomSource);
        }

        return instance.getQuads(blockState, direction, RandomSource.create(l), MultipartModelData.resolve(modelData, instance), renderType);
    }

    @Unique
    private MultiPartBakedModelInjection wayfarerscompat$self() {
        return (MultiPartBakedModelInjection) (Object) this;
    }
}
