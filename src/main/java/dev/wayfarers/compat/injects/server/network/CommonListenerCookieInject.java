/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.server.network;

import net.minecraft.server.network.CommonListenerCookie;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.spongepowered.asm.mixin.Mixin;
import dev.wayfarers.compat.injections.server.network.CommonListenerCookieInjection;

@Mixin(CommonListenerCookie.class)
public abstract class CommonListenerCookieInject implements CommonListenerCookieInjection {
    private ConnectionType connectionType = ConnectionType.OTHER;

    @Override
    public ConnectionType connectionType() {
        return this.connectionType;
    }

    @Override
    public void wayfarerscompat$setConnectionType(ConnectionType connectionType) {
        this.connectionType = connectionType;
    }
}
