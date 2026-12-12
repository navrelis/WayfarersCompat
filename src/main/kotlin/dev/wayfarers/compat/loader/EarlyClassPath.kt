package dev.wayfarers.compat.loader

import dev.wayfarers.compat.loader.remap.NeoForgeJars
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import xyz.bluspring.knit.loader.fabric.KnitLoaderFabric
import xyz.bluspring.knit.loader.mod.ModDefinition
import xyz.bluspring.knit.loader.mod.ModVersion
import java.nio.file.Path
import java.util.jar.JarFile
import kotlin.io.path.div
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries

/**
 * Wayfarer's Compat: puts the remapped jars of the NeoForge mods [ModLock] allows on the class path, called from WayfarersCompatMixinPlugin.onLoad.
 * Mixin calls the plugin onLoad of every config it selects (MixinProcessor.selectConfigs -> MixinConfig.onSelect) before it prepares any of
 * them (MixinProcessor.prepareConfigs -> MixinInfo reads the targets), so Fabric mods that mix into these mods (Accessories into Curios) find
 * their targets. A cached jar is used when its name (mod jar content and our version) matches; otherwise the mods are remapped here, on
 * this thread. The Knit scan at preLaunch finds the same cache files, and KnitLoaderFabric does not add a path twice.
 */
object EarlyClassPath {
    private val logger = LoggerFactory.getLogger("Wayfarer's Compat")
    private var done = false

    fun add() {
        if (done)
            return
        done = true

        val start = System.nanoTime()
        val mods = (FabricLoader.getInstance().gameDir / "mods").listDirectoryEntries("*.jar").filter { it.isRegularFile() }
            .flatMap { jar -> supportedModIds(jar).map { id -> ModDefinition(path = jar, id = id, displayName = id, version = ModVersion.EMPTY, license = "") } }
        val remapped = NeoForgeJars.remap(mods)

        mods.forEach { KnitLoaderFabric.addToClassPath(it.path) }
        logger.info("Wayfarer's Compat: {} remapped NeoForge mod jars on the class path before Mixin ({} remapped now) in {} ms",
            mods.size, remapped, (System.nanoTime() - start) / 1_000_000)
    }

    // The ids of a jar the loader will load, see ModLock. A jar with a fabric.mod.json is left to the scan.
    private fun supportedModIds(jar: Path): List<String> {
        JarFile(jar.toFile()).use { file ->
            if (file.getEntry("fabric.mod.json") != null)
                return emptyList()
            return ModJars.modIds(file)?.takeIf(ModLock::isSupported).orEmpty()
        }
    }
}
