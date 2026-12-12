/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.workarounds

import net.minecraft.world.phys.Vec3

data class InterimCalculation(
    var fluidHeight: Double = 0.0,
    var flowVector: Vec3 = Vec3.ZERO,
    var blockCount: Int = 0
)
