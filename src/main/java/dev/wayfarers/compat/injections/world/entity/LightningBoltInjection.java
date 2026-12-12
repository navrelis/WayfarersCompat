/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface LightningBoltInjection {
    default void setDamage(float damage) {
        throw WayfarersCompatHelper.createMixinException(LightningBoltInjection.class, "setDamage");
    }

    default float getDamage() {
        throw WayfarersCompatHelper.createMixinException(LightningBoltInjection.class, "getDamage");
    }
}
