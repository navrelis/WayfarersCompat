/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat

import com.google.gson.GsonBuilder
import net.fabricmc.api.ModInitializer
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import dev.wayfarers.compat.bridge.PlayerBridge
import dev.wayfarers.compat.bridge.ServerBridge
import dev.wayfarers.compat.client.WayfarersCompatClient
import dev.wayfarers.compat.loader.WayfarersCompatLoader

class WayfarersCompat : ModInitializer {
    override fun onInitialize() {
        PlayerBridge.register()
        ServerBridge.register()
    }

    companion object {
        /**
         * The Fabric mod ID of this jar (fabric.mod.json "id"). Also used as the Knit loader ID, as the namespace
         * for registry/tag/layer IDs and as the MixinExtras Share namespace.
         */
        const val MOD_ID = "wayfarers_compat"

        lateinit var instance: WayfarersCompat
        val logger: Logger = LoggerFactory.getLogger("Wayfarer's Compat")
        val loader: WayfarersCompatLoader
            get() = WayfarersCompatLoader.instance
        val gson = GsonBuilder().setPrettyPrinting().create()

        fun load(onServer: Boolean) {
            // config load should be here
            if (!onServer) {
                WayfarersCompatClient.lateRegisterEvents()
            }
        }
    }
}
