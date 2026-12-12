/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader.remap.fixers

import net.fabricmc.api.Environment
import org.objectweb.asm.Handle
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.InvokeDynamicInsnNode
import java.lang.invoke.LambdaMetafactory

/**
 * Copies `@Environment` from a method to the lambda bodies it creates. Fabric Loader strips the method on the other side but would
 * keep the lambda body, which then refers to classes that are not there.
 * Modified from Quilt - https://github.com/QuiltMC/quilt-loader/blob/develop/src/main/java/org/quiltmc/loader/impl/transformer/LambdaStripCalculator.java
 */
object EnvironmentLambdaFixer {
    private val METAFACTORY = Type.getInternalName(LambdaMetafactory::class.java)
    private val ENVIRONMENT = Type.getType(Environment::class.java).descriptor

    fun fixClass(classNode: ClassNode) {
        for (method in classNode.methods.toList()) {
            val environment = (method.visibleAnnotations.orEmpty() + method.invisibleAnnotations.orEmpty())
                .firstOrNull { it.desc == ENVIRONMENT } ?: continue

            val lambdas = method.instructions.filterIsInstance<InvokeDynamicInsnNode>()
                .filter { it.bsm.owner == METAFACTORY && it.bsm.name == "metafactory" }
                .map { it.bsmArgs[1] as Handle }
                .filter { it.owner == classNode.name }
                .map { it.name to it.desc }
                .toSet()

            for (lambda in classNode.methods.filter { (it.name to it.desc) in lambdas })
                lambda.visibleAnnotations = (lambda.visibleAnnotations.orEmpty() + environment).toMutableList()
        }
    }
}
