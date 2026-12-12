/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.mixin.client.sounds;

import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.Library;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import dev.wayfarers.compat.hook.EventGate;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.wayfarers.compat.helpers.SoundConsumerStorage;
import dev.wayfarers.compat.injections.client.sounds.ChannelAccessHandleInjection;

import java.util.function.Consumer;

@Mixin(ChannelAccess.ChannelHandle.class)
public abstract class ChannelAccessHandleMixin implements ChannelAccessHandleInjection {
    @Shadow @Nullable private Channel channel;
    @Unique private Library.Pool wayfarerscompat$pool;
    @Unique private SoundEngine wayfarerscompat$soundEngine;
    @Unique private SoundInstance wayfarerscompat$soundInstance;

    @Override
    public void wayfarerscompat$setPool(Library.Pool pool) {
        this.wayfarerscompat$pool = pool;
    }

    @Override
    public void wayfarerscompat$setSoundEngine(SoundEngine engine) {
        this.wayfarerscompat$soundEngine = engine;
    }

    @Override
    public void wayfarerscompat$setSoundInstance(SoundInstance instance) {
        this.wayfarerscompat$soundInstance = instance;
    }

    @Inject(method = "method_19737", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
    private void wayfarerscompat$callPlaySoundEvents(Consumer<Channel> consumer, CallbackInfo ci) {
        if (this.channel != null && wayfarerscompat$soundEngine != null && wayfarerscompat$soundInstance != null && SoundConsumerStorage.soundConsumerChannels.remove(consumer)) {
            if (wayfarerscompat$pool == Library.Pool.STATIC) {
                if (EventGate.has(PlaySoundSourceEvent.class)) NeoForge.EVENT_BUS.post(new PlaySoundSourceEvent(wayfarerscompat$soundEngine, wayfarerscompat$soundInstance, this.channel));
            } else if (wayfarerscompat$pool == Library.Pool.STREAMING) {
                if (EventGate.has(PlayStreamingSourceEvent.class)) NeoForge.EVENT_BUS.post(new PlayStreamingSourceEvent(wayfarerscompat$soundEngine, wayfarerscompat$soundInstance, this.channel));
            }
        }
    }
}
