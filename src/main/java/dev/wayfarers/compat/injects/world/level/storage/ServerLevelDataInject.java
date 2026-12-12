/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level.storage;

import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import dev.wayfarers.compat.injections.world.level.storage.ServerLevelDataInjection;

@Mixin(ServerLevelData.class)
public interface ServerLevelDataInject extends ServerLevelDataInjection {
}
