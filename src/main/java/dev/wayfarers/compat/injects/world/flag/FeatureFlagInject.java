/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.flag;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import dev.wayfarers.compat.helpers.mixin.CreateInitializer;
import dev.wayfarers.compat.injections.world.flag.FeatureFlagInjection;

import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagUniverse;

@Mixin(FeatureFlag.class)
public abstract class FeatureFlagInject implements FeatureFlagInjection {
    @Shadow @Final private FeatureFlagUniverse universe;
    @Shadow @Final private long mask;

    @Unique int extMaskIndex = -1;
    @Unique boolean modded = false;

    FeatureFlagInject(FeatureFlagUniverse universe, int mask) {}

    @CreateInitializer
    FeatureFlagInject(FeatureFlagUniverse universe, int mask, int offset, boolean modded) {
        this(universe, mask);
        this.extMaskIndex = offset - 1;
        this.modded = modded;
    }

    @Override
    public boolean isModded() {
        return modded;
    }

    @Override
    public void wayfarerscompat$setModded(boolean modded) {
        this.modded = modded;
    }

    @Override
    public int wayfarerscompat$extMaskIndex() {
        return this.extMaskIndex;
    }

    @Override
    public void wayfarerscompat$setExtMaskIndex(int index) {
        this.extMaskIndex = index;
    }

    @Override
    public FeatureFlagUniverse wayfarerscompat$universe() {
        return this.universe;
    }

    @Override
    public long wayfarerscompat$mask() {
        return this.mask;
    }
}
