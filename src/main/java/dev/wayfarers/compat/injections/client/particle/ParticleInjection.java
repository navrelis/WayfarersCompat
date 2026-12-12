/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.particle;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface ParticleInjection {
    default AABB getRenderBoundingBox(float partialTicks) {
        throw WayfarersCompatHelper.createMixinException(ParticleInjection.class, "getRenderBoundingBox");
    }

    default Vec3 getPos() {
        throw WayfarersCompatHelper.createMixinException(ParticleInjection.class, "getPos");
    }
}
