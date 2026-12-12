/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity.vehicle;

import net.neoforged.neoforge.common.IMinecartCollisionHandler;
import dev.wayfarers.compat.mixin.AbstractMinecartAccessor;

public interface AbstractMinecartInjection extends io.github.fabricators_of_create.porting_lib.entity.injects.AbstractMinecartInjection {
    static void registerCollisionHandler(IMinecartCollisionHandler handler) {
        AbstractMinecartAccessor.wayfarerscompat$registerCollisionHandler(handler);
    }
}
