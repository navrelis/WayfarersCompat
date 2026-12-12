// TRACKED HASH: 6e5ff0663e40cf957dd3b217b0541c32bd378ce0
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.blaze3d.vertex;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.neoforge.client.extensions.IVertexConsumerExtension;
import org.spongepowered.asm.mixin.Mixin;

// Wayfarer's Compat: NeoForge applies a quad's alpha and baked light in putBulkData. None of the four mods has such quads, so
//  putBulkData stays vanilla.
@Mixin(VertexConsumer.class)
public interface VertexConsumerInject extends IVertexConsumerExtension {
}
