/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.sounds;

import com.mojang.blaze3d.audio.Library;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

import java.util.UUID;

public interface ChannelAccessHandleInjection {
    void wayfarerscompat$setPool(Library.Pool pool);
    void wayfarerscompat$setSoundInstance(SoundInstance instance);
    void wayfarerscompat$setSoundEngine(SoundEngine engine);
}
