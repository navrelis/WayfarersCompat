package dev.wayfarers.compat.loader.asm

import net.fabricmc.loader.api.FabricLoader
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.service.MixinService
import org.spongepowered.asm.util.Annotations
import dev.wayfarers.compat.WayfarersCompat
import kotlin.io.path.readBytes

/**
 * Wayfarer's Compat: Fabric mods bundle their own copies of NeoForge classes under the names Wayfarer's Compat ships (Forge Config API
 * Port's config classes, NeoForge Data Pack Extensions' data maps). Knot looks classes up in the order of the mod IDs, so a mod whose
 * ID sorts before `wayfarers_compat` wins, and Wayfarer's Compat's own NeoForge code then runs against a foreign, incompatible copy.
 *
 * The classes are the targets of `ForeignNeoForgeClassMixin` (which makes Mixin process them); the Mixin extension
 * WayfarersCompatMixinModifier puts Wayfarer's Compat's own class in before any mixin of the class is prepared. A plugin's preApply is
 * too late for that: Mixin has already compared the other mixins' `@Unique` members with the foreign copy by then.
 */
object ForeignNeoForgeClasses {
    private val targets: Set<String> by lazy {
        val mixin = MixinService.getService().bytecodeProvider.getClassNode("dev.wayfarers.compat.mixin.ForeignNeoForgeClassMixin")
        Annotations.getValue<List<String>>(Annotations.getInvisible(mixin, Mixin::class.java), "targets").map { it.replace('.', '/') }.toSet()
    }

    fun replaceIfTarget(node: ClassNode) {
        if (node.name !in targets)
            return

        val wayfarersCompat = FabricLoader.getInstance().getModContainer(WayfarersCompat.MOD_ID).orElseThrow()
        val own = ClassNode(Opcodes.ASM9)
        ClassReader(wayfarersCompat.findPath("${node.name}.class").orElseThrow().readBytes()).accept(own, 0)

        node.version = own.version
        node.access = own.access
        node.name = own.name
        node.signature = own.signature
        node.superName = own.superName
        node.interfaces = own.interfaces
        node.sourceFile = own.sourceFile
        node.sourceDebug = own.sourceDebug
        node.module = own.module
        node.outerClass = own.outerClass
        node.outerMethod = own.outerMethod
        node.outerMethodDesc = own.outerMethodDesc
        node.visibleAnnotations = own.visibleAnnotations
        node.invisibleAnnotations = own.invisibleAnnotations
        node.visibleTypeAnnotations = own.visibleTypeAnnotations
        node.invisibleTypeAnnotations = own.invisibleTypeAnnotations
        node.attrs = own.attrs
        node.innerClasses = own.innerClasses
        node.nestHostClass = own.nestHostClass
        node.nestMembers = own.nestMembers
        node.permittedSubclasses = own.permittedSubclasses
        node.recordComponents = own.recordComponents
        node.fields = own.fields
        node.methods = own.methods
    }
}
