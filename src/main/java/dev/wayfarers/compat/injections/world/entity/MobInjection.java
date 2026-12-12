/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity;

import net.minecraft.world.entity.MobSpawnType;

public interface MobInjection {
    boolean isSpawnCancelled();
    void setSpawnCancelled(boolean cancel);

    MobSpawnType getSpawnType();
}
