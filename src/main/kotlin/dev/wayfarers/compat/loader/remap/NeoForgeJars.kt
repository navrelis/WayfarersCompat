/*
 * Added by the Wayfarer's Compat project. Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader.remap

import dev.wayfarers.compat.loader.ModLock
import dev.wayfarers.compat.loader.WayfarersCompatLoader
import dev.wayfarers.compat.loader.remap.fixers.EnvironmentLambdaFixer
import dev.wayfarers.compat.loader.remap.fixers.EnvironmentRemapper
import dev.wayfarers.compat.loader.remap.fixers.EventClassVisibilityFixer
import dev.wayfarers.compat.loader.remap.fixers.mixin.MixinDirectModifierFixer
import dev.wayfarers.compat.util.WayfarersCompatHelper
import dev.wayfarers.compat.util.WayfarersCompatTimings
import dev.wayfarers.remap.ClassStep
import dev.wayfarers.remap.JarRenamer
import net.fabricmc.loader.api.FabricLoader
import org.objectweb.asm.tree.ClassNode
import org.slf4j.LoggerFactory
import xyz.bluspring.knit.loader.mod.ModDefinition
import java.nio.file.Path
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.name
import kotlin.time.measureTime

/**
 * The copies of the NeoForge jars in the names the game runs on, made by [JarRenamer] and kept in the cache folder. What the mod changes
 * in their classes besides the names is in [Step].
 */
object NeoForgeJars {
    private val logger = LoggerFactory.getLogger("Wayfarer's Compat Remapper")

    /**
     * Points every mod to its remapped jar, making the jars that are not there yet, and returns how many that were. Everything happens on
     * the calling thread: [dev.wayfarers.compat.loader.EarlyClassPath] calls this while Mixin's transformer lock is held, and a class
     * loaded on another thread would wait for that lock.
     */
    fun remap(mods: Collection<ModDefinition>): Int {
        val folder = WayfarersCompatLoader.wayfarersCompatCacheDir / "remappedMods"
        val version = "${JarRenamer.VERSION}_${FabricLoader.getInstance().getModContainer("wayfarers_compat").orElseThrow().metadata.version.friendlyString}"
        val targets = mods.filter { !it.isBuiltin }.map { it to folder / JarRenamer.cacheName(it.id, version, it.path) }
        val missing = targets.filter { (_, target) -> !target.exists() }

        if (missing.isNotEmpty()) {
            // Not kept: it holds the big name table.
            val renamer = JarRenamer.create(hierarchy(mods), folder)
            WayfarersCompatTimings.time("stale remap cache sweep") { deleteStale(renamer, targets.map { it.second.name }.toSet()) }

            logger.info("Remapping NeoForge mods...")
            for ((mod, target) in missing) {
                try {
                    logger.info("Remapping ${mod.displayName} (${mod.id})")
                    val ms = measureTime { renamer.rename(mod.path, target.name, Step(mod.path)) }.inWholeMilliseconds
                    logger.info("Remapped ${mod.displayName} (${mod.id}) [took ${ms}ms]")
                } catch (e: Exception) {
                    logger.error("Failed to remap ${mod.displayName} (${mod.id})", e)
                    throw RuntimeException("Failed to remap NeoForge mods in Wayfarer's Compat!", e)
                }
            }
            logger.info("Finished remapping mods!")
        }

        targets.forEach { (mod, target) -> mod.path = target }
        return missing.size
    }

    // The order counts, the first hit wins. The NeoForge jars are in it because mods use each other without declaring it.
    private fun hierarchy(mods: Collection<ModDefinition>): List<Path> =
        listOf(minecraftJar()) + WayfarersCompatHelper.getWayfarersCompatPaths() +
            FabricLoader.getInstance().allMods.flatMap { it.rootPaths } + mods.map { it.path }

    // The game jar in intermediary names, as Fabric Loader runs it.
    private fun minecraftJar(): Path {
        val loader = FabricLoader.getInstance()
        return loader.getModContainer("minecraft").orElse(null)?.origin?.paths
            ?.firstOrNull { it.exists() && it.fileName.toString().endsWith("-intermediary.jar") }
            // Not the first choice: on servers this is the obfuscated jar.
            ?: loader.objectShare.get("fabric-loader:inputGameJar") as Path
    }

    private fun deleteStale(renamer: JarRenamer, keep: Set<String>) {
        renamer.deleteStale(keep, Regex("(${ModLock.ALLOWED_NEOFORGE_MODS.joinToString("|")})_\\d+_.*\\.(jar|tmp)").toPattern())
        // Earlier versions kept a copy of Minecraft in Mojang names.
        JarRenamer.create(emptyList(), WayfarersCompatLoader.wayfarersCompatCacheDir)
            .deleteStale(emptySet(), Regex("minecraft_.*-mojang_\\d+\\.jar(\\.tmp)?").toPattern())
    }

    private class Step(private val jar: Path) : ClassStep {
        override fun before(node: ClassNode, mixin: Boolean) {
            if (mixin)
                MixinDirectModifierFixer.fixClass(node)
        }

        override fun after(node: ClassNode) {
            EventClassVisibilityFixer.fixClass(node)
            if (EnvironmentRemapper.hasOnlyIns(node))
                unsupported("a repeated @OnlyIn in ${node.name}")
            EnvironmentRemapper.remapClass(node)
            EnvironmentLambdaFixer.fixClass(node)
        }

        override fun unsupported(what: String) =
            logger.warn("{}: {} is not supported by Wayfarer's Compat, parts of this mod may not work", jar.fileName, what)
    }
}
