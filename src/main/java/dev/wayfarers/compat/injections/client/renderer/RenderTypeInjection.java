/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer;

import net.minecraft.client.renderer.RenderType;
import dev.wayfarers.compat.processor.FabricInjectedInterface;

import java.util.concurrent.atomic.AtomicInteger;

@FabricInjectedInterface(RenderType.class)
public interface RenderTypeInjection {
    AtomicInteger wayfarerscompat$loadedChunkLayers = new AtomicInteger(0);

    default int getChunkLayerId() {
        throw new RuntimeException("mixin.");
    }

    default void setChunkLayerId(int id) {
        throw new RuntimeException("mixin.");
    }

    static void wayfarerscompat$initLoadedChunkLayers() {
        var layers = RenderType.chunkBufferLayers();
        if (layers.size() == wayfarerscompat$loadedChunkLayers.get())
            return;

        var i = 0;
        for (var layer : layers)
            layer.setChunkLayerId(i++);

        wayfarerscompat$loadedChunkLayers.set(layers.size());
    }
}
