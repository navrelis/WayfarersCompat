/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level;

import java.util.ArrayList;
import java.util.Collection;

import javax.annotation.Nullable;

import io.github.fabricators_of_create.porting_lib.extensions.common.LevelExtensions;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public interface LevelInjection {
    default ArrayList<BlockSnapshot> wayfarerscompat$getCapturedBlockSnapshots() {
        throw new IllegalStateException();
    }

    default boolean wayfarerscompat$getRestoringBlockSnapshots() {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "wayfarerscompat$getRestoringBlockSnapshots");
    }

    default boolean wayfarerscompat$getCapturingBlockSnapshots() {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "wayfarerscompat$getCapturingBlockSnapshots");
    }

    default void wayfarerscompat$setCapturingBlockSnapshots(boolean value) {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "wayfarerscompat$setCapturingBlockSnapshots");
    }

    default void wayfarerscompat$setRestoringBlockSnapshots(boolean value) {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "wayfarerscompat$setRestoringBlockSnapshots");
    }

    default void setDayTimeFraction(float dayTimeFraction) {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "setDayTimeFraction");
    }

    default float getDayTimeFraction() {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "getDayTimeFraction");
    }

    default float getDayTimePerTick() {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "getDayTimePerTick");
    }

    default void setDayTimePerTick(float dayTimePerTick) {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "setDayTimePerTick");
    }

    default long advanceDaytime() {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "advanceDaytime");
    }

    default void markAndNotifyBlock(BlockPos pos, @Nullable LevelChunk levelchunk, BlockState oldState, BlockState newState, int flags, int p_46608_) {
        ((LevelExtensions) this).port_lib$markAndNotifyBlock(pos, levelchunk, oldState, newState, flags, p_46608_);
    }

    default void addFreshBlockEntities(Collection<BlockEntity> list) {
        throw WayfarersCompatHelper.createMixinException(LevelInjection.class, "addFreshBlockEntities");
    }
}
