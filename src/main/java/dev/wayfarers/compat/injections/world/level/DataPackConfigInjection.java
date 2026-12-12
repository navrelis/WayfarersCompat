/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level;

import net.minecraft.world.level.DataPackConfig;
import dev.wayfarers.compat.processor.FabricInjectedInterface;

import java.util.List;

@FabricInjectedInterface(DataPackConfig.class)
public interface DataPackConfigInjection {
    default void addModPacks(List<String> modPacks) {
        throw new IllegalStateException();
    }
}
