package dev.wayfarers.compat.loader

import com.electronwill.nightconfig.core.CommentedConfig
import com.electronwill.nightconfig.toml.TomlParser
import java.util.jar.JarEntry
import java.util.jar.JarFile
import java.util.zip.ZipInputStream

/**
 * Wayfarer's Compat: what is read from a NeoForge mod jar, apart from anything that needs the game. NeoForge only reads
 * `META-INF/neoforge.mods.toml`: a `META-INF/mods.toml` next to it (Astral Dimension has one) is stale Forge metadata.
 */
internal object ModJars {
    private const val MODS_TOML = "META-INF/neoforge.mods.toml"
    private const val DEFAULT_ACCESS_TRANSFORMER = "META-INF/accesstransformer.cfg"

    fun modsToml(jar: JarFile): JarEntry? = jar.getJarEntry(MODS_TOML)

    /**
     * The mod ids of this jar's neoforge.mods.toml, empty without one. Null if the file can't be read (broken, or a template
     * left unfilled) and it isn't a supported mod's: for a supported mod that is an error.
     */
    fun modIds(jar: JarFile): List<String>? {
        val toml = modsToml(jar) ?: return emptyList()
        val bytes = jar.getInputStream(toml).use { it.readAllBytes() }
        return try {
            parseModIds(bytes)
        } catch (e: Exception) {
            val supported = declaredModIds(bytes.decodeToString()).filter { it in ModLock.ALLOWED_NEOFORGE_MODS }
            if (supported.isNotEmpty())
                throw IllegalStateException("${jar.name}: $MODS_TOML of NeoForge mod ${supported.joinToString()} is broken: ${e.message}", e)
            null
        }
    }

    private fun parseModIds(toml: ByteArray): List<String> =
        TomlParser().parse(toml.inputStream(), Charsets.UTF_8)
            .get<List<CommentedConfig>>("mods").orEmpty().mapNotNull { it.get<String>("modId") }

    // The mod ids of the [[mods]] tables of a file that doesn't parse, without the ids it only depends on.
    private fun declaredModIds(toml: String): List<String> =
        Regex("""(?m)^\s*\[\[\s*mods\s*]][^\n]*\n((?:(?!\s*\[)[^\n]*\n?)*)""").findAll(toml)
            .flatMap { Regex("""(?m)^\s*modId\s*=\s*["']([^"']*)["']""").findAll(it.groupValues[1]) }
            .map { it.groupValues[1] }.toList()

    /**
     * The NeoForge mods nested in this jar, at any depth, as (path, mod id). [jarName] starts each path. [onBroken] gets the path
     * of a nested jar whose neoforge.mods.toml can't be read.
     */
    fun nestedMods(jar: JarFile, jarName: String, onBroken: (String) -> Unit): List<Pair<String, String>> {
        return jar.entries().asSequence().filter { it.name.endsWith(".jar") }.flatMap { entry ->
            jar.getInputStream(entry).use { nestedMods(ZipInputStream(it), "$jarName!/${entry.name}", onBroken) }
        }.toList()
    }

    private fun nestedMods(zip: ZipInputStream, path: String, onBroken: (String) -> Unit): List<Pair<String, String>> {
        val found = mutableListOf<Pair<String, String>>()

        while (true) {
            val entry = zip.nextEntry ?: return found

            if (entry.name == MODS_TOML) {
                val bytes = zip.readAllBytes()
                try {
                    parseModIds(bytes).mapTo(found) { path to it }
                } catch (e: Exception) {
                    onBroken(path)
                }
            } else if (entry.name.endsWith(".jar")) {
                found += nestedMods(ZipInputStream(zip.readAllBytes().inputStream()), "$path!/${entry.name}", onBroken)
            }
        }
    }

    /**
     * The default path is read even when the mods.toml has no `[[accessTransformers]]` (Astral Dimension, Curios), and only
     * once when it also lists it (Cataclysm, Lionfish API).
     */
    fun readAccessTransformers(jar: JarFile, declared: List<String>, onMissing: (String) -> Unit): List<ByteArray> {
        return (listOf(DEFAULT_ACCESS_TRANSFORMER) + declared).distinct().mapNotNull { path ->
            val entry = jar.getJarEntry(path)
            if (entry == null && path != DEFAULT_ACCESS_TRANSFORMER)
                onMissing(path)

            entry?.let { jar.getInputStream(it).use { input -> input.readAllBytes() } }
        }
    }
}
