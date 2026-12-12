/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.block;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockModelShaperInjection {
    default TextureAtlasSprite getTexture(BlockState state, Level level, BlockPos pos) {
        throw WayfarersCompatHelper.createMixinException(BlockModelShaperInjection.class, "getTexture");
    }
}
