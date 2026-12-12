/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.loader.remap.fixers.mixin

import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.InsnList
import org.objectweb.asm.tree.MethodNode
import dev.wayfarers.compat.loader.mixin.modifications.WayfarersCompatMixinModifications
import dev.wayfarers.compat.loader.mixin.modifications.modifiers.InjectedShareAccessModifier
import dev.wayfarers.compat.loader.remap.MixinHelpers
import dev.wayfarers.compat.loader.remap.MixinTypes
import dev.wayfarers.compat.util.WayfarersCompatHelper
import dev.wayfarers.remap.Names

object MixinDirectModifierFixer {
    fun fixClass(classNode: ClassNode) {
        val targetClassNames = mixinTargets(classNode)
        val removedMethods = mutableListOf<MethodNode>()
        val addedMethods = mutableListOf<MethodNode>()

        for (targetClass in targetClassNames) {
            for (methodNode in classNode.methods) {
                val annotations = WayfarersCompatHelper.mergeNullableCollections(methodNode.visibleAnnotations, methodNode.invisibleAnnotations)
                for (annotation in annotations) {
                    val modifiers = WayfarersCompatMixinModifications.findMatchingModifiers(targetClass, annotation, methodNode.desc)
                    val shareAccessModifiers = modifiers.filterIsInstance<InjectedShareAccessModifier>()

                    for (modifier in shareAccessModifiers) {
                        // We want to conflict as little as possible, so we're doing this.
                        val copiedMethodName = $$"wayfarerscompat$modified_share_access$$${targetClass.split("/").last()}$$${methodNode.name}$$${annotation.desc.split("/").last().removeSuffix(";")}"

                        // Copy the original method entirely.
                        run {
                            val copiedMethod = MethodNode()
                            copiedMethod.name = copiedMethodName
                            copiedMethod.desc = methodNode.desc
                            copiedMethod.access = methodNode.access

                            copiedMethod.signature = methodNode.signature
                            copiedMethod.visibleAnnotations = methodNode.visibleAnnotations?.toMutableList()?.apply {
                                remove(annotation)
                            }
                            copiedMethod.invisibleAnnotations = methodNode.invisibleAnnotations?.toMutableList()?.apply {
                                remove(annotation)
                            }
                            copiedMethod.visibleTypeAnnotations = methodNode.visibleTypeAnnotations
                            copiedMethod.invisibleTypeAnnotations = methodNode.invisibleTypeAnnotations
                            copiedMethod.invisibleParameterAnnotations = methodNode.invisibleParameterAnnotations
                            copiedMethod.invisibleAnnotableParameterCount = methodNode.invisibleAnnotableParameterCount
                            copiedMethod.visibleAnnotableParameterCount = methodNode.visibleAnnotableParameterCount
                            copiedMethod.visibleLocalVariableAnnotations = methodNode.visibleLocalVariableAnnotations
                            copiedMethod.invisibleLocalVariableAnnotations = methodNode.invisibleLocalVariableAnnotations
                            copiedMethod.tryCatchBlocks = methodNode.tryCatchBlocks
                            copiedMethod.attrs = methodNode.attrs
                            copiedMethod.exceptions = methodNode.exceptions
                            copiedMethod.localVariables = methodNode.localVariables
                            copiedMethod.maxStack = methodNode.maxStack
                            copiedMethod.maxLocals = methodNode.maxLocals

                            copiedMethod.instructions = InsnList()
                            copiedMethod.instructions.insert(methodNode.instructions)

                            addedMethods.add(copiedMethod)
                        }

                        // Throw the handling over to our mixin modifier.
                        val newMethod = modifier.injectShareAccess(classNode, methodNode, annotation, copiedMethodName)

                        removedMethods.add(methodNode)
                        addedMethods.add(newMethod)
                    }
                }
            }
        }

        classNode.methods.removeAll(removedMethods)
        classNode.methods.addAll(addedMethods)
    }

    // In Mojang names. The names in strings are intermediary at this point.
    private fun mixinTargets(classNode: ClassNode): Collection<String> {
        val mixin = WayfarersCompatHelper.mergeNullableCollections(classNode.visibleAnnotations, classNode.invisibleAnnotations)
            .first { it.desc == MixinTypes.MIXIN.descriptor }
        val values = MixinHelpers.annotationValuesToMap(mixin.values)
        val classes = (values["value"] as? List<*>).orEmpty().map { (it as Type).internalName }
        val strings = (values["targets"] as? List<*>).orEmpty().map { Names.unmapClass((it as String).removeSurrounding("L", ";")) }
        return classes + strings
    }
}
