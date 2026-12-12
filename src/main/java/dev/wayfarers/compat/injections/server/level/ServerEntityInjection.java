/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.server.level;

import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;

public interface ServerEntityInjection {
    default void sendPairingData(ServerPlayer player, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        throw WayfarersCompatHelper.createMixinException(ServerEntityInjection.class, "sendPairingData");
    }
}
