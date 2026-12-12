/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.damagesource;

import net.minecraft.world.damagesource.DamageScaling;
import net.neoforged.neoforge.common.damagesource.IScalingFunction;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

@FabricInjectedInterface(DamageScaling.class)
public interface DamageScalingInjection {
    default IScalingFunction getScalingFunction() {
        throw WayfarersCompatHelper.createMixinException(DamageScalingInjection.class, "getScalingFunction");
    }
}
