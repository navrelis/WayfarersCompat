/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.network;

import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface PacketEncoderInjection<T extends PacketListener> {
    default ProtocolInfo<T> getProtocolInfo() {
        throw WayfarersCompatHelper.createMixinException(PacketEncoderInjection.class, "getProtocolInfo");
    }
}
