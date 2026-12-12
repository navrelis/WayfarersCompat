/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.server.level;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.OptionalInt;
import java.util.function.Consumer;

public interface ServerPlayerInjection {
    default String getLanguage() {
        throw WayfarersCompatHelper.createMixinException(ServerPlayerInjection.class, "getLanguage");
    }

    default Component getTabListHeader() {
        throw WayfarersCompatHelper.createMixinException(ServerPlayerInjection.class, "getTabListHeader");
    }

    default void setTabListHeader(Component header) {
        throw WayfarersCompatHelper.createMixinException(ServerPlayerInjection.class, "setTabListHeader");
    }

    default Component getTabListFooter() {
        throw WayfarersCompatHelper.createMixinException(ServerPlayerInjection.class, "getTabListFooter");
    }

    default void setTabListFooter(Component footer) {
        throw WayfarersCompatHelper.createMixinException(ServerPlayerInjection.class, "setTabListFooter");
    }

    default void setTabListHeaderFooter(Component header, Component footer) {
        throw WayfarersCompatHelper.createMixinException(ServerPlayerInjection.class, "setTabListHeaderFooter");
    }
}
