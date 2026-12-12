/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.network;

import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import net.minecraft.network.ProtocolInfo;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;


@FabricInjectedInterface(Connection.class)
public interface ConnectionInjection {
    default Channel channel() {
        throw new RuntimeException("mixin, why didn't you add this");
    }

    default ProtocolInfo<?> getInboundProtocol() {
        throw WayfarersCompatHelper.createMixinException(ConnectionInjection.class, "getInboundProtocol");
    }
}
