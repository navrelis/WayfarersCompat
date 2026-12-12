/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.storage;

import net.minecraft.world.level.storage.PlayerDataStorage;
import dev.wayfarers.compat.processor.FabricInjectedInterface;

import java.io.File;

@FabricInjectedInterface(PlayerDataStorage.class)
public interface PlayerDataStorageInjection {
    default File getPlayerDir() {
        throw new RuntimeException("mixin, why didn't you add this");
    }
}