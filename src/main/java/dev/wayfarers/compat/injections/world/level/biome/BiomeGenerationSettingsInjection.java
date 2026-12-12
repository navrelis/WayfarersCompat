/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.biome;

import net.minecraft.world.level.levelgen.GenerationStep;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Set;

public interface BiomeGenerationSettingsInjection {
    default Set<GenerationStep.Carving> getCarvingStages() {
        throw WayfarersCompatHelper.createMixinException(BiomeGenerationSettingsInjection.class, "getCarvingStages");
    }
}
