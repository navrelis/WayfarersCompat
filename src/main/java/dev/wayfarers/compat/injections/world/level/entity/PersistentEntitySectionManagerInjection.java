/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.entity;

import net.minecraft.world.level.entity.EntityAccess;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface PersistentEntitySectionManagerInjection<T extends EntityAccess> {
    default void wayfarerscompat$markWithoutEvent() {
        throw WayfarersCompatHelper.createMixinException(PersistentEntitySectionManagerInjection.class, "wayfarerscompat$markWithoutEvent");
    }

}
