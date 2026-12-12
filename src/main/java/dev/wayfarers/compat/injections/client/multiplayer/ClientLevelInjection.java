/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.multiplayer;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.neoforged.neoforge.entity.PartEntity;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ClientLevelInjection {
    default Int2ObjectMap<PartEntity<?>> wayfarerscompat$getPartEntitiesMap() {
        throw WayfarersCompatHelper.createMixinException(ClientLevelInjection.class, "wayfarerscompat$getPartEntitiesMap");
    }
}
