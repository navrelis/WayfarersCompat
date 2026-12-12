/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.texture;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Map;
import java.util.Set;

public interface TextureAtlasInjection {
    default Map<ResourceLocation, TextureAtlasSprite> getTextures() {
        throw WayfarersCompatHelper.createMixinException(TextureAtlasInjection.class, "getTextures");
    }
}
