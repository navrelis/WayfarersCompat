/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client;

import net.minecraft.client.Camera;
import net.minecraft.world.level.block.state.BlockState;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

@FabricInjectedInterface(Camera.class)
public interface CameraInjection {
    default void setRotation(float yaw, float pitch, float roll) {
        throw WayfarersCompatHelper.createMixinException(CameraInjection.class, "setRotation");
    }

    default float getRoll() {
        throw WayfarersCompatHelper.createMixinException(CameraInjection.class, "getRoll");
    }

    default BlockState getBlockAtCamera() {
        throw WayfarersCompatHelper.createMixinException(CameraInjection.class, "getBlockAtCamera");
    }
}
