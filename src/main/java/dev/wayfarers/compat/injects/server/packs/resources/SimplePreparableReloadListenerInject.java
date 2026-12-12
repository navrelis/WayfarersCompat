/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.server.packs.resources;

import io.github.fabricators_of_create.porting_lib.resources.conditions.ICondition;
import io.github.fabricators_of_create.porting_lib.resources.extensions.ContextAwareReloadListenerExtension;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.neoforged.neoforge.resource.ContextAwareReloadListener;
import org.spongepowered.asm.mixin.*;
import dev.wayfarers.compat.helpers.mixin.Extends;
import dev.wayfarers.compat.workarounds.WrappedFabricConditionContext;
import dev.wayfarers.compat.workarounds.WrappedNeoConditionContext;
import dev.wayfarers.compat.workarounds.ContextAwareReloadListenerWorkaround;

@Extends(ContextAwareReloadListener.class)
@Mixin(SimplePreparableReloadListener.class)
public abstract class SimplePreparableReloadListenerInject implements ContextAwareReloadListenerWorkaround, ContextAwareReloadListenerExtension {
    // Wayfarer's Compat: Handle Porting Lib's contexts ourselves
    public ICondition.IContext port_lib$getContext() {
        return new WrappedNeoConditionContext(this.wayfarerscompat$asContextAware().getContext());
    }

    @Override
    public void injectContext(ICondition.IContext context, HolderLookup.Provider registryLookup) {
        this.wayfarerscompat$asContextAware().injectContext(new WrappedFabricConditionContext(context), registryLookup);
    }
}
