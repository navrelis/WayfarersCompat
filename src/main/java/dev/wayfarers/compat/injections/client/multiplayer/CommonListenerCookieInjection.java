/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.multiplayer;

import net.neoforged.neoforge.network.connection.ConnectionType;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface CommonListenerCookieInjection {
    default ConnectionType connectionType() {
        throw WayfarersCompatHelper.createMixinException(CommonListenerCookieInjection.class, "connectionType");
    }

    default void wayfarerscompat$setConnectionType(ConnectionType connectionType) {
        throw WayfarersCompatHelper.createMixinException(CommonListenerCookieInjection.class, "wayfarerscompat$setConnectionType");
    }
}
