/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader.remap.fixers

import dev.wayfarers.compat.loader.remap.MixinHelpers
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.api.EnvironmentInterface
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.api.distmarker.OnlyIns
import dev.wayfarers.compat.util.DistUtil
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.AnnotationNode
import org.objectweb.asm.tree.ClassNode

/** Turns NeoForge's `@OnlyIn(Dist)` into Fabric's `@Environment(EnvType)`, the only one of the two Fabric Loader acts on. */
object EnvironmentRemapper {
    // Public: WayfarersCompatEarlyRiser looks for these to decide which NeoForge classes need this fixer.
    val ONLYIN_TYPE: Type = Type.getType(OnlyIn::class.java)
    val ONLYINS_TYPE: Type = Type.getType(OnlyIns::class.java)
    private val ONLYIN = ONLYIN_TYPE.descriptor
    private val ENVIRONMENT = Type.getType(Environment::class.java).descriptor
    private val ENVIRONMENT_INTERFACE = Type.getType(EnvironmentInterface::class.java).descriptor
    private val ENVTYPE = Type.getType(EnvType::class.java).descriptor

    /** `@OnlyIn` twice on one element is stored as `@OnlyIns`, which this does not convert. */
    fun hasOnlyIns(classNode: ClassNode): Boolean {
        val lists = listOf(classNode.visibleAnnotations, classNode.invisibleAnnotations) +
            classNode.fields.flatMap { listOf(it.visibleAnnotations, it.invisibleAnnotations) } +
            classNode.methods.flatMap { listOf(it.visibleAnnotations, it.invisibleAnnotations) }
        return lists.any { list -> list.orEmpty().any { it.desc == ONLYINS_TYPE.descriptor } }
    }

    fun remapClass(classNode: ClassNode) {
        replace(classNode.visibleAnnotations) { classNode.visibleAnnotations = it }
        replace(classNode.invisibleAnnotations) { classNode.invisibleAnnotations = it }

        for (field in classNode.fields) {
            replace(field.visibleAnnotations) { field.visibleAnnotations = it }
            replace(field.invisibleAnnotations) { field.invisibleAnnotations = it }
        }

        for (method in classNode.methods) {
            replace(method.visibleAnnotations) { method.visibleAnnotations = it }
            replace(method.invisibleAnnotations) { method.invisibleAnnotations = it }
        }
    }

    // The new annotations go to the end of the list.
    private fun replace(annotations: List<AnnotationNode>?, setter: (MutableList<AnnotationNode>) -> Unit) {
        if (annotations?.any { it.desc == ONLYIN } != true)
            return

        val (onlyIns, others) = annotations.partition { it.desc == ONLYIN }
        setter((others + onlyIns.map(::environment)).toMutableList())
    }

    @Suppress("UNCHECKED_CAST")
    private fun environment(onlyIn: AnnotationNode): AnnotationNode {
        // An enum value is stored as [descriptor, constant name].
        val old = MixinHelpers.annotationValuesToMap(onlyIn.values)
        val dist = old.getValue("value") as Array<String>
        val value = arrayOf(ENVTYPE, DistUtil.distToEnvType(Dist.valueOf(dist[1])).name)

        // With `_interface` it is not the class that exists on one side only but its `implements`: Astral's projectiles.
        val itf = old["_interface"]
        return AnnotationNode(Opcodes.ASM9, if (itf == null) ENVIRONMENT else ENVIRONMENT_INTERFACE).apply {
            values = MixinHelpers.mapToAnnotationValues(if (itf == null) mapOf("value" to value) else mapOf("value" to value, "itf" to itf))
        }
    }
}
