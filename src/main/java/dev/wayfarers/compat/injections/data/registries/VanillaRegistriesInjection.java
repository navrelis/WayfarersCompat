/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.data.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import dev.wayfarers.compat.injections.core.RegistrySetBuilderInjection;
import dev.wayfarers.compat.mixin.data.registries.VanillaRegistriesAccessor;

import java.util.List;

public interface VanillaRegistriesInjection {
    List<? extends ResourceKey<? extends Registry<?>>> DATAPACK_REGISTRY_KEYS = ((RegistrySetBuilderInjection) VanillaRegistriesAccessor.getBuilder()).getEntryKeys();
}
