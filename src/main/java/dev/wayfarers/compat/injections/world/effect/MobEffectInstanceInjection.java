/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.effect;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.EffectCure;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MobEffectInstanceInjection {
    default Set<EffectCure> neoforge$getCures() {
        throw WayfarersCompatHelper.createMixinException(MobEffectInstanceInjection.class, "neoforge$getCures");
    }

    interface DetailsInjection {
        Optional<Set<EffectCure>> cures();
        void wayfarerscompat$setCures(Optional<Set<EffectCure>> cures);
    }
}
