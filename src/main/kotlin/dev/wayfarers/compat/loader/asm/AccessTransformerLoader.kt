/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader.asm

import org.slf4j.LoggerFactory
import java.util.regex.Pattern

// A reimplementation of NeoForge's Access Transformers.
// The specification can be found here: https://github.com/neoforged/AccessTransformers/blob/main/FMLAT.md
object AccessTransformerLoader {
    // the vanilla AT lines wayfarers_compat.classtweaker covers, written by tools/accesswidener/neo-mods-widener.py
    private const val COVERED_LINES = "/wayfarers_compat.at-covered.txt"

    private val logger = LoggerFactory.getLogger("Wayfarer's Compat Access Transformers")

    private val whitespace = Pattern.compile("[ \t]+")

    /**
     * Wayfarer's Compat: classes are widened statically in wayfarers_compat.classtweaker (ModLock fixes the mods), nothing is transformed
     * here; a line it does not cover is only reported. [transformers]: the access transformers per mod ID.
     */
    fun convertTransformers(transformers: List<Pair<String, List<ByteArray>>>) {
        val covered = javaClass.getResourceAsStream(COVERED_LINES)!!.bufferedReader().use { it.readLines().toSet() }

        for ((modId, files) in transformers) {
            val uncovered = files.flatMap { String(it).lines() }
                .map { it.substringBefore('#').trim().split(whitespace).joinToString(" ") }
                .filter { it.isNotEmpty() && it !in covered }

            if (uncovered.isNotEmpty())
                logger.warn("No static widening in wayfarers_compat.classtweaker for these access transformer lines of $modId: ${uncovered.joinToString("; ")}")
        }
    }
}
