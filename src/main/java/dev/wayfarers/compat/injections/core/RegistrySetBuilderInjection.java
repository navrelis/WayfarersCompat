/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.core;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.resources.ResourceKey;
import dev.wayfarers.compat.processor.FabricInjectedInterface;

import java.util.List;

@FabricInjectedInterface(RegistrySetBuilder.class)
public interface RegistrySetBuilderInjection {
    List<? extends ResourceKey<? extends Registry<?>>> getEntryKeys();
}
