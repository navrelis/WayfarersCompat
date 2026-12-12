package dev.wayfarers.compat.util;

import fr.catcore.cursedmixinextensions.CursedMixinExtensions;
import fr.catcore.cursedmixinextensions.annotations.ChangeSuperClass;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ChangeSuperClassTest {
    private static final String NAME = "dev/wayfarers/compat/util/ChangedSuper";
    private static final String OBJECT = "java/lang/Object";

    public static class Base {
    }

    @Test
    void newObjectsStayAndSuperCallMoves() throws Exception {
        ClassNode node = new ClassNode();
        node.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, NAME, null, OBJECT, null);
        AnnotationNode annotation = new AnnotationNode(Type.getDescriptor(ChangeSuperClass.class));
        annotation.values = List.of("value", Type.getType(Base.class));
        node.visibleAnnotations = new java.util.ArrayList<>(List.of(annotation));
        node.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "shared", "Ljava/lang/Object;", null, null));
        node.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "own", "Ljava/lang/Object;", null, null));

        MethodNode clinit = method(node, Opcodes.ACC_STATIC, "<clinit>", "()V");
        newObject(clinit);
        clinit.instructions.add(new FieldInsnNode(Opcodes.PUTSTATIC, NAME, "shared", "Ljava/lang/Object;"));
        clinit.instructions.add(new InsnNode(Opcodes.RETURN));

        MethodNode init = method(node, Opcodes.ACC_PUBLIC, "<init>", "()V");
        newObject(init);
        init.instructions.add(new InsnNode(Opcodes.POP));
        init.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        init.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, OBJECT, "<init>", "()V"));
        init.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        newObject(init);
        init.instructions.add(new FieldInsnNode(Opcodes.PUTFIELD, NAME, "own", "Ljava/lang/Object;"));
        init.instructions.add(new InsnNode(Opcodes.RETURN));

        MethodNode make = method(node, Opcodes.ACC_PUBLIC, "make", "()Ljava/lang/Object;");
        newObject(make);
        make.instructions.add(new InsnNode(Opcodes.ARETURN));

        CursedMixinExtensions.postApply(node);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        byte[] bytes = writer.toByteArray();

        Class<?> changed = new ClassLoader(ChangeSuperClassTest.class.getClassLoader()) {
            Class<?> define() {
                return defineClass(NAME.replace('/', '.'), bytes, 0, bytes.length);
            }
        }.define();
        Object instance = changed.getConstructor().newInstance();

        assertEquals(Base.class, changed.getSuperclass());
        assertNotNull(changed.getField("shared").get(null));
        assertNotNull(changed.getField("own").get(instance));
        assertEquals(Object.class, changed.getMethod("make").invoke(instance).getClass());
    }

    private static MethodNode method(ClassNode node, int access, String name, String desc) {
        MethodNode method = new MethodNode(access, name, desc, null, null);
        node.methods.add(method);
        return method;
    }

    private static void newObject(MethodNode method) {
        method.instructions.add(new TypeInsnNode(Opcodes.NEW, OBJECT));
        method.instructions.add(new InsnNode(Opcodes.DUP));
        method.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, OBJECT, "<init>", "()V"));
    }
}
