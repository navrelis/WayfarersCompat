/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.storage.loot;

import java.util.Optional;
import java.util.function.BiConsumer;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.resources.ResourceLocation;

public interface LootDataTypeInjection<T> {
    default @Nullable T defaultValue() {
        throw WayfarersCompatHelper.createMixinException(LootDataTypeInjection.class, "defaultValue");
    }

    default Codec<Optional<T>> conditionalCodec() {
        throw WayfarersCompatHelper.createMixinException(LootDataTypeInjection.class, "conditionalCodec");
    }

    default BiConsumer<T, ResourceLocation> idSetter() {
        throw WayfarersCompatHelper.createMixinException(LootDataTypeInjection.class, "idSetter");
    }
}
