/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.resources.model;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.processor.FabricInjectedInterface;

import java.util.BitSet;
import java.util.List;

@FabricInjectedInterface(MultiPartBakedModel.class)
public interface MultiPartBakedModelInjection {
    // Wayfarer's Compat: state of the NeoForge getQuads below, read by the Sodium-conditional mixins.
    default boolean wayfarerscompat$inNeoQuads() {
        throw new IllegalStateException();
    }

    default RenderType wayfarerscompat$renderType() {
        throw new IllegalStateException();
    }

    default ModelData wayfarerscompat$modelData() {
        throw new IllegalStateException();
    }

    default BitSet getSelectors(@Nullable BlockState state) {
        throw new IllegalStateException();
    }

    default List<BakedQuad> getQuads(@Nullable BlockState p_235050_, @Nullable Direction p_235051_, RandomSource p_235052_, ModelData modelData, @Nullable RenderType renderType) {
        throw new IllegalStateException();
    }
}
