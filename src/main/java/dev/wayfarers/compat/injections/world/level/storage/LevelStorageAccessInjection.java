/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.storage;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.nio.file.Path;

public interface LevelStorageAccessInjection {
    default void readAdditionalLevelSaveData(boolean fallback) {
        throw WayfarersCompatHelper.createMixinException(LevelStorageAccessInjection.class, "readAdditionalLevelSaveData");
    }

    default Path getWorldDir() {
        throw WayfarersCompatHelper.createMixinException(LevelStorageAccessInjection.class, "getWorldDir");
    }
}
