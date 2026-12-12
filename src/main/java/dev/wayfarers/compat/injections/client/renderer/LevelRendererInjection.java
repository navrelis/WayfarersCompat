/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.function.Consumer;

public interface LevelRendererInjection {
    default Frustum getFrustum() {
        throw WayfarersCompatHelper.createMixinException(LevelRendererInjection.class, "getFrustum");
    }

    default int getTicks() {
        throw WayfarersCompatHelper.createMixinException(LevelRendererInjection.class, "getTicks");
    }

    default void iterateVisibleBlockEntities(Consumer<BlockEntity> blockEntityConsumer) {
        throw WayfarersCompatHelper.createMixinException(LevelRendererInjection.class, "blockEntityConsumer");
    }

    default void requestOutlineEffect() {
        throw WayfarersCompatHelper.createMixinException(LevelRendererInjection.class, "requestOutlineEffect");
    }
}
