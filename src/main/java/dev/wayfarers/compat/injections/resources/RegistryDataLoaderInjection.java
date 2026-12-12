/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.resources;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegistryBuilder;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.function.Consumer;

public interface RegistryDataLoaderInjection {
    interface RegistryDataInjection<T> {
        default Consumer<RegistryBuilder<T>> registryBuilderConsumer() {
            throw WayfarersCompatHelper.createMixinException(RegistryDataInjection.class, "registryBuilderConsumer");
        }

        default void wayfarerscompat$setRegistryBuilderConsumer(Consumer<RegistryBuilder<T>> builderConsumer) {
            throw WayfarersCompatHelper.createMixinException(RegistryDataInjection.class, "wayfarerscompat$setRegistryBuilderConsumer");
        }

        static <T> RegistryDataLoader.RegistryData<T> create(ResourceKey<? extends Registry<T>> key, Codec<T> elementCodec, boolean requiredNonEmpty, Consumer<RegistryBuilder<T>> builderConsumer) {
            var registryData = new RegistryDataLoader.RegistryData<>(key, elementCodec, requiredNonEmpty);
            registryData.wayfarerscompat$setRegistryBuilderConsumer(builderConsumer);
            return registryData;
        }
    }
}
