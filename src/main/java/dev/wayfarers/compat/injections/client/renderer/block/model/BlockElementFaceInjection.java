/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.block.model;

import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface BlockElementFaceInjection {
    static BlockElementFace create(@Nullable Direction cullForDirection, int tintIndex, String texture, BlockFaceUV uv, @Nullable ExtraFaceData faceData) {
        return create(cullForDirection, tintIndex, texture, uv, faceData, new MutableObject<>());
    }

    static BlockElementFace create(@Nullable Direction cullForDirection, int tintIndex, String texture, BlockFaceUV uv, @Nullable ExtraFaceData faceData, MutableObject<BlockElement> parent) {
        var face = new BlockElementFace(cullForDirection, tintIndex, texture, uv);
        face.wayfarerscompat$setFaceData(faceData);
        face.wayfarerscompat$setParent(parent);
        return face;
    }

    default MutableObject<BlockElement> parent() {
        throw WayfarersCompatHelper.createMixinException(BlockElementFaceInjection.class, "parent");
    }

    default void wayfarerscompat$setParent(MutableObject<BlockElement> parent) {
        throw WayfarersCompatHelper.createMixinException(BlockElementFaceInjection.class, "wayfarerscompat$setParent");
    }

    default ExtraFaceData faceData() {
        throw WayfarersCompatHelper.createMixinException(BlockElementFaceInjection.class, "faceData");
    }

    default void wayfarerscompat$setFaceData(ExtraFaceData faceData) {
        throw WayfarersCompatHelper.createMixinException(BlockElementFaceInjection.class, "wayfarerscompat$setFaceData");
    }
}
