/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.mixin.workarounds.named_draw_layers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.GuiLayerManager;
import dev.wayfarers.compat.hook.EventGate;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.wayfarers.compat.injections.client.gui.LayeredDrawInjection;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

@Mixin(LayeredDraw.class)
public abstract class LayeredDrawMixin implements LayeredDrawInjection {
    @Shadow @Final private List<LayeredDraw.Layer> layers;

    @Unique private final GuiLayerManager wayfarerscompat$layerManager = new GuiLayerManager();
    @Unique private final List<ResourceLocation> wayfarerscompat$orderedLayerIds = new ArrayList<>();
    @Unique private final Map<ResourceLocation, LayeredDraw.Layer> wayfarerscompat$layerMap = new HashMap<>();
    @Unique private final List<LayeredDraw> wayfarerscompat$innerDraws = new ArrayList<>();

    @Override
    public GuiLayerManager wayfarerscompat$getLayerManager() {
        return this.wayfarerscompat$layerManager;
    }

    @Override
    public void wayfarerscompat$addVanilla(ResourceLocation id, LayeredDraw.Layer layer) {
        this.wayfarerscompat$orderedLayerIds.add(id);
        this.wayfarerscompat$layerManager.wayfarerscompat$addVanilla(id, layer);
        this.wayfarerscompat$layerMap.put(id, layer);
    }

    @Override
    public void wayfarerscompat$add(ResourceLocation id) {
        var layer = GuiLayerManager.wayfarerscompat$newEmptyLayer();
        this.wayfarerscompat$orderedLayerIds.add(id);
        this.wayfarerscompat$layerManager.wayfarerscompat$addVanilla(id, layer);
        this.wayfarerscompat$layerMap.put(id, layer);
        this.layers.add(layer);
    }

    @Override
    public Collection<LayeredDraw> wayfarerscompat$getInnerDraws() {
        return this.wayfarerscompat$innerDraws;
    }

    @Override
    public Collection<ResourceLocation> wayfarerscompat$getOrderedLayerIds() {
        return this.wayfarerscompat$orderedLayerIds;
    }

    @Override
    public Map<ResourceLocation, LayeredDraw.Layer> wayfarerscompat$getNamedLayers() {
        return this.wayfarerscompat$layerMap;
    }

    @Override
    public void wayfarerscompat$updateInternalLayers() {
        for (LayeredDraw innerDraw : this.wayfarerscompat$innerDraws) {
            innerDraw.wayfarerscompat$updateInternalLayers();
        }

        var existing = this.wayfarerscompat$layerManager.wayfarerscompat$getLayers();

        int currentLayerIndex = 0;
        for (GuiLayerManager.NamedLayer namedLayer : existing) {
            // Set the index of where to start adding layers.
            var actualLayer = this.wayfarerscompat$layerMap.get(namedLayer.name());
            if (actualLayer != null) {
                var index = this.layers.indexOf(actualLayer);
                if (index != -1) {
                    currentLayerIndex = index + 1;
                    continue;
                }
            }

            // Avoid double-adding Vanilla layers
            if (this.layers.contains(namedLayer.layer()))
                continue;

            // Otherwise, let's add the layer after <index>.
            if (currentLayerIndex < this.layers.size()) {
                this.layers.add(currentLayerIndex, namedLayer.layer());
            } else {
                this.layers.add(namedLayer.layer());
            }
        }
    }

    @Inject(method = "add(Lnet/minecraft/client/gui/LayeredDraw;Ljava/util/function/BooleanSupplier;)Lnet/minecraft/client/gui/LayeredDraw;", at = @At("HEAD"))
    private void wayfarerscompat$registerInternalLayerManagerToOurs(LayeredDraw layeredDraw, BooleanSupplier renderInner, CallbackInfoReturnable<LayeredDraw> cir) {
        var externalManager = layeredDraw.wayfarerscompat$getLayerManager();
        this.wayfarerscompat$layerManager.add(externalManager, renderInner);
        this.wayfarerscompat$layerMap.putAll(layeredDraw.wayfarerscompat$getNamedLayers());
        this.wayfarerscompat$innerDraws.addAll(layeredDraw.wayfarerscompat$getInnerDraws());
        this.wayfarerscompat$innerDraws.add(layeredDraw);
        this.wayfarerscompat$orderedLayerIds.addAll(layeredDraw.wayfarerscompat$getOrderedLayerIds());
    }

    @Unique
    private static boolean wayfarerscompat$hasAnyInnerDraw(ResourceLocation id, Collection<LayeredDraw> draws) {
        for (LayeredDraw draw : draws) {
            if (draw.wayfarerscompat$getOrderedLayerIds().contains(id))
                return true;

            if (wayfarerscompat$hasAnyInnerDraw(id, draw.wayfarerscompat$getInnerDraws()))
                return true;
        }

        return false;
    }

    @Override
    public int wayfarerscompat$getLayerCount() {
        int count = this.layers.size();

        for (LayeredDraw draw : this.wayfarerscompat$innerDraws) {
            count += draw.wayfarerscompat$getLayerCount();
        }

        return count;
    }

    @WrapOperation(method = "renderInner", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/LayeredDraw$Layer;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void wayfarerscompat$tryRenderLayer(LayeredDraw.Layer instance, GuiGraphics guiGraphics, DeltaTracker deltaTracker, Operation<Void> original) {
        var layerManager = this.wayfarerscompat$getLayerManager();
        var named = layerManager.wayfarerscompat$findNamedLayer(instance);

        if (named != null) {
            // Locate named layer in child draws
            if (wayfarerscompat$hasAnyInnerDraw(named.name(), this.wayfarerscompat$innerDraws)) {
                // Negate the translation that occurs afterward, we can't exactly wrap blocks of code.
                guiGraphics.pose().translate(0f, 0f, -LayeredDraw.Z_SEPARATION);
                return;
            }

            if (!(EventGate.has(RenderGuiLayerEvent.Pre.class) && NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Pre(guiGraphics, deltaTracker, named.name(), instance)).isCanceled())) {
                original.call(instance, guiGraphics, deltaTracker);
                if (EventGate.has(RenderGuiLayerEvent.Post.class)) NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Post(guiGraphics, deltaTracker, named.name(), instance));
            }
        } else {
            original.call(instance, guiGraphics, deltaTracker);
        }
    }
}
