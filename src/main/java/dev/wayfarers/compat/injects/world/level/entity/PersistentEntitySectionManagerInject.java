/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level.entity;

import java.util.concurrent.atomic.AtomicBoolean;

import dev.wayfarers.compat.hook.EventGate;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.wayfarers.compat.injections.world.level.entity.PersistentEntitySectionManagerInjection;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerInject<T extends EntityAccess> implements PersistentEntitySectionManagerInjection<T> {

    @Unique private final AtomicBoolean wayfarerscompat$callWithoutEvent = new AtomicBoolean(false);

    @Override
    public void wayfarerscompat$markWithoutEvent() {
        this.wayfarerscompat$callWithoutEvent.set(true);
    }

    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void wayfarerscompat$callEntityJoinLevelEvent(T entity, boolean worldGenSpawned, CallbackInfoReturnable<Boolean> cir) {
        // Yes, this should in fact be inverted. We want the event to be fired when wayfarerscompat$callWithoutEvent is set to false.
        if (!this.wayfarerscompat$callWithoutEvent.getAndSet(false) && entity instanceof Entity e && EventGate.has(EntityJoinLevelEvent.class) && NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(e, e.level(), worldGenSpawned)).isCanceled())
            cir.setReturnValue(false);
    }

}
