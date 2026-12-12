/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.workarounds;

import net.minecraft.resources.RegistryOps;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.resource.ContextAwareReloadListener;

public interface ContextAwareReloadListenerWorkaround {
    default ContextAwareReloadListener wayfarerscompat$asContextAware() {
        return (ContextAwareReloadListener) this;
    }

    default <T> ConditionalOps<T> wayfarerscompat$makeConditionalOps(RegistryOps<T> original) {
        return new ConditionalOps<>(original, this.wayfarerscompat$asContextAware().getContext());
    }
}
