/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.block.model;

import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Map;

public interface BlockElementInjection {
    static BlockElement create(Vector3f from, Vector3f to, Map<Direction, BlockElementFace> faces, @Nullable BlockElementRotation rotation, boolean shade, ExtraFaceData faceData) {
        var element = new BlockElement(from, to, faces, rotation, shade);
        element.setFaceData(faceData);
        element.wayfarerscompat$setFaces();
        return element;
    }

    default ExtraFaceData getFaceData() {
        throw WayfarersCompatHelper.createMixinException(BlockElementInjection.class, "getFaceData");
    }

    default void setFaceData(ExtraFaceData faceData) {
        throw WayfarersCompatHelper.createMixinException(BlockElementInjection.class, "setFaceData");
    }

    default void wayfarerscompat$setFaces() {
        throw WayfarersCompatHelper.createMixinException(BlockElementInjection.class, "wayfarerscompat$setFaces");
    }
}
