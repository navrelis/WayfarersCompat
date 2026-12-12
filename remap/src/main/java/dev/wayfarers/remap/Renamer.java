/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.MethodRemapper;
import org.objectweb.asm.commons.Remapper;

/** Mojang to intermediary names for everything the bytecode itself refers to. Owners and descriptors are in Mojang names. */
final class Renamer extends Remapper {
    private static final String LIVING_ENTITY = "net/minecraft/world/entity/LivingEntity";

    final Members members = new Members();
    final Hierarchy hierarchy;

    Renamer(Hierarchy hierarchy) {
        super(Opcodes.ASM9);
        this.hierarchy = hierarchy;
    }

    @Override
    public String map(String name) {
        return Names.mapClass(name);
    }

    @Override
    public String mapFieldName(String owner, String name, String descriptor) {
        return find(members.fields, owner, name, descriptor, new HashSet<>());
    }

    @Override
    public String mapRecordComponentName(String owner, String name, String descriptor) {
        return mapFieldName(owner, name, descriptor);
    }

    @Override
    public String mapMethodName(String owner, String name, String descriptor) {
        // Cataclysm calls NeoForge's `self()` on entities, which Wayfarer's Compat has as `neoforge$self`.
        if (name.equals("self") && descriptor.equals("()L" + LIVING_ENTITY + ";") && isLivingEntity(owner))
            return "neoforge$self";
        return find(members.methods, owner, name, descriptor, new HashSet<>());
    }

    // The table names a member only in the class that declares it, so the parents are searched too.
    private String find(Map<String, Map<String, String>> table, String owner, String name, String descriptor, Set<String> seen) {
        if (!seen.add(owner))
            return name;
        String mapped = table.getOrDefault(owner, Map.of()).getOrDefault(name + descriptor, name);
        if (!mapped.equals(name))
            return mapped;
        for (String parent : hierarchy.parents(owner)) {
            mapped = find(table, parent, name, descriptor, seen);
            if (!mapped.equals(name))
                return mapped;
        }
        return name;
    }

    private boolean isLivingEntity(String name) {
        return name.equals(LIVING_ENTITY) || hierarchy.parents(name).stream().anyMatch(this::isLivingEntity);
    }

    /** Passes a class on to {@code target} in intermediary names. */
    ClassVisitor visitor(ClassVisitor target) {
        return new ClassRemapper(Opcodes.ASM9, target, this) {
            @Override
            protected MethodVisitor createMethodRemapper(MethodVisitor method) {
                return new LambdaRemapper(method, Renamer.this);
            }
        };
    }

    // A lambda's call site names the one method of the interface it returns, which ASM does not rename.
    private static final class LambdaRemapper extends MethodRemapper {
        LambdaRemapper(MethodVisitor method, Remapper renamer) {
            super(Opcodes.ASM9, method, renamer);
        }

        @Override
        public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrap, Object... arguments) {
            if (bootstrap.getOwner().equals("java/lang/invoke/LambdaMetafactory"))
                name = remapper.mapMethodName(Type.getReturnType(descriptor).getInternalName(), name, ((Type) arguments[0]).getDescriptor());
            super.visitInvokeDynamicInsn(name, descriptor, bootstrap, arguments);
        }
    }
}
