/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.level.block;

import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.function.Consumer;

public interface BlockInjection {
    default void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        throw WayfarersCompatHelper.createMixinException(BlockInjection.class, "initializeClient");
    }
}
