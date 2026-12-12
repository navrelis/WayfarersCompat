package dev.wayfarers.compat.loader.asm;

import net.neoforged.fml.common.asm.enumextension.EnumParameters;
import net.neoforged.fml.common.asm.enumextension.EnumPrototype;
import net.neoforged.fml.common.asm.enumextension.ExtensionInfo;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The bytecode edit of {@link EnumExtensionLoader} on a small enum. */
class EnumConstantsTest {
    public enum Small {
        FIRST(1, "first"), SECOND(2, "second");

        private final int id;
        private final String label;

        Small(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return name() + "=" + id + "," + label + "," + ordinal();
        }

        public static ExtensionInfo getExtensionInfo() {
            return null;
        }
    }

    private static final String NAME = Type.getInternalName(Small.class);
    private static final String DESC = Type.getDescriptor(Small.class);

    @AfterEach
    void clear() {
        EnumExtensionLoader.INSTANCE.getEnumExtensions().clear();
    }

    @Test
    void addsConstants() throws Exception {
        assertEquals("[FIRST=1,first,0, SECOND=2,second,1, MOD_A=7,a,2, MOD_B=8,b,3]", extend(false));
    }

    @Test
    void leavesRoomForAForeignConstantAddedTheAethersWay() throws Exception {
        assertEquals("[FIRST=1,first,0, SECOND=2,second,1, AETHER=9,x,2, MOD_A=7,a,3, MOD_B=8,b,4]", extend(true));
    }

    private static String extend(boolean foreign) throws Exception {
        add("MOD_B", 8, "b");
        add("MOD_A", 7, "a");

        ClassNode node = new ClassNode();
        try (InputStream in = Small.class.getResourceAsStream("EnumConstantsTest$Small.class")) {
            new ClassReader(in).accept(node, 0);
        }
        ClassNode mixin = new ClassNode();
        mixin.interfaces = List.of(Type.getInternalName(IExtensibleEnum.class));

        EnumExtensionLoader.INSTANCE.preApplyEnum(node, mixin);
        if (foreign)
            addTheAethersWay(node);
        EnumExtensionLoader.INSTANCE.postApplyEnum(node, mixin);

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        node.accept(writer);
        Class<?> extended = new ClassLoader(Small.class.getClassLoader()) {
            Class<?> define(byte[] bytes) {
                return defineClass(Small.class.getName(), bytes, 0, bytes.length);
            }
        }.define(writer.toByteArray());

        var values = extended.getMethod("values");
        values.setAccessible(true);
        return Arrays.toString((Object[]) values.invoke(null));
    }

    private static void add(String name, int id, String label) {
        EnumExtensionLoader.INSTANCE.getEnumExtensions().add(new EnumPrototype("mod", NAME, name,
            "(ILjava/lang/String;)V", "(Ljava/lang/String;IILjava/lang/String;)V", new EnumParameters.Constant(List.of(id, label))));
    }

    /** Like me.shedaniel.mm: the constant before the call of $values(), and a longer array inside $values(). */
    private static void addTheAethersWay(ClassNode node) {
        node.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL, "AETHER", DESC, null, null));

        MethodNode values = method(node, "$values");
        for (AbstractInsnNode insn : values.instructions.toArray()) {
            if (insn.getOpcode() == Opcodes.ANEWARRAY) {
                AbstractInsnNode size = insn.getPrevious();
                int old = size instanceof IntInsnNode push ? push.operand : size.getOpcode() - Opcodes.ICONST_0;
                values.instructions.set(size, new IntInsnNode(Opcodes.BIPUSH, old + 1));
                InsnList store = new InsnList();
                store.add(new InsnNode(Opcodes.DUP));
                store.add(new IntInsnNode(Opcodes.BIPUSH, old));
                store.add(new FieldInsnNode(Opcodes.GETSTATIC, NAME, "AETHER", DESC));
                store.add(new InsnNode(Opcodes.AASTORE));
                for (AbstractInsnNode end : values.instructions.toArray())
                    if (end.getOpcode() == Opcodes.ARETURN)
                        values.instructions.insertBefore(end, store);
            }
        }
        values.maxStack = 4;

        MethodNode clinit = method(node, "<clinit>");
        for (AbstractInsnNode insn : clinit.instructions.toArray()) {
            if (insn instanceof MethodInsnNode call && call.name.equals("$values")) {
                InsnList construct = new InsnList();
                construct.add(new TypeInsnNode(Opcodes.NEW, NAME));
                construct.add(new InsnNode(Opcodes.DUP));
                construct.add(new LdcInsnNode("AETHER"));
                construct.add(new InsnNode(Opcodes.ICONST_2));
                construct.add(new IntInsnNode(Opcodes.BIPUSH, 9));
                construct.add(new LdcInsnNode("x"));
                construct.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, NAME, "<init>", "(Ljava/lang/String;IILjava/lang/String;)V"));
                construct.add(new FieldInsnNode(Opcodes.PUTSTATIC, NAME, "AETHER", DESC));
                clinit.instructions.insertBefore(call, construct);
            }
        }
        clinit.maxStack = Math.max(clinit.maxStack, 6);
    }

    private static MethodNode method(ClassNode node, String name) {
        return node.methods.stream().filter(method -> method.name.equals(name)).findFirst().orElseThrow();
    }
}
