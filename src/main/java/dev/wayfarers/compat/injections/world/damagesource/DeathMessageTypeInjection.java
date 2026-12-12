/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.damagesource;

import net.minecraft.world.damagesource.DeathMessageType;
import net.neoforged.neoforge.common.damagesource.IDeathMessageProvider;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

@FabricInjectedInterface(DeathMessageType.class)
public interface DeathMessageTypeInjection {
    default IDeathMessageProvider getMessageFunction() {
        throw WayfarersCompatHelper.createMixinException(DeathMessageTypeInjection.class, "getMessageFunction");
    }
}
