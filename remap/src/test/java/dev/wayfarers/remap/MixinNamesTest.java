package dev.wayfarers.remap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

/** The names in mixins. */
public class MixinNamesTest {
    private static final String MIXIN = "Lorg/spongepowered/asm/mixin/";
    private static final String INJECTION = MIXIN + "injection/";
    private static final String PARTICLE = "Lnet/minecraft/core/particles/ParticleOptions;";
    private static final String CALLBACK = INJECTION + "callback/CallbackInfo;";

    @TempDir
    Path temp;
    private final TestJar.Step step = new TestJar.Step();

    private static ClassNode mixin(String target) {
        ClassNode node = TestJar.type("mod/TheMixin", "java/lang/Object");
        node.invisibleAnnotations = List.of(TestJar.annotation(MIXIN + "Mixin;", "value", List.of(Type.getObjectType(target))));
        return node;
    }

    private static void annotate(ClassNode mixin, String name, String descriptor, AnnotationNode annotation) {
        TestJar.method(mixin, name, descriptor).visibleAnnotations = List.of(annotation);
    }

    private ClassNode rename(ClassNode mixin) throws IOException {
        ClassNode level = TestJar.type("net/minecraft/class_1937", "java/lang/Object");
        TestJar.method(level, "method_8406", "(Lnet/minecraft/class_2394;DDDDDD)V");
        TestJar.method(level, "method_8466", "(Lnet/minecraft/class_2394;ZDDDDDD)V");
        List<ClassNode> classes = new ArrayList<>(TestJar.GAME);
        classes.add(level);
        Path game = TestJar.write(temp.resolve("game.jar"), classes.toArray(ClassNode[]::new));
        Path jar = TestJar.write(temp.resolve("mod.jar"), mixin);
        return TestJar.read(JarRenamer.create(List.of(game), temp.resolve("cache")).rename(jar, "renamed.jar", step), mixin.name);
    }

    private static Object value(ClassNode node, int method, int index) {
        return node.methods.get(method).visibleAnnotations.getFirst().values.get(index);
    }

    @Test
    void injectionTargets() throws IOException {
        List<String> targets = List.of("Lnet/minecraft/world/entity/LivingEntity;tick()V", "net.minecraft.world.entity.LivingEntity.tick()V", "tickCount:I",
            "net/minecraft/world/entity/Entity", "(I)Lnet/minecraft/world/entity/Entity;", "own()V");
        List<String> expected = List.of("Lnet/minecraft/class_1309;method_5773()V", "Lnet/minecraft/class_1309;method_5773()V", "field_6012:I",
            "net/minecraft/class_1297", "(I)Lnet/minecraft/class_1297;", "own()V");

        ClassNode mixin = mixin("net/minecraft/world/entity/LivingEntity");
        for (int i = 0; i < targets.size(); i++) {
            annotate(mixin, "handler" + i, "(" + CALLBACK + ")V", TestJar.annotation(INJECTION + "Inject;", "method", List.of("baseTick", "own"),
                "at", List.of(TestJar.annotation(INJECTION + "At;", "value", "INVOKE", "target", targets.get(i))),
                "slice", List.of(TestJar.annotation(INJECTION + "Slice;", "from", TestJar.annotation(INJECTION + "At;", "target", targets.get(i))))));
        }

        ClassNode renamed = rename(mixin);
        assertEquals(List.of("method_5670", "own"), value(renamed, 0, 1));
        for (int i = 0; i < expected.size(); i++) {
            AnnotationNode at = (AnnotationNode) ((List<?>) value(renamed, i, 3)).getFirst();
            assertEquals(List.of("value", "INVOKE", "target", expected.get(i)), at.values);
            AnnotationNode slice = (AnnotationNode) ((List<?>) value(renamed, i, 5)).getFirst();
            assertEquals(List.of("target", expected.get(i)), ((AnnotationNode) slice.values.get(1)).values);
        }
        assertTrue(step.warnings.isEmpty(), step.warnings::toString);
    }

    @Test
    void anInjectHandlerPicksTheOverload() throws IOException {
        ClassNode mixin = mixin("net/minecraft/world/level/Level");
        annotate(mixin, "a", "(" + PARTICLE + "DDDDDD" + CALLBACK + ")V", TestJar.annotation(INJECTION + "Inject;", "method", "addParticle"));
        annotate(mixin, "b", "(" + PARTICLE + "ZDDDDDD" + CALLBACK + ")V", TestJar.annotation(INJECTION + "Inject;", "method", "addParticle"));

        ClassNode renamed = rename(mixin);
        assertEquals(List.of("method_8406"), value(renamed, 0, 1));
        assertEquals(List.of("method_8466"), value(renamed, 1, 1));
    }

    @Test
    void accessorsAndInvokers() throws IOException {
        ClassNode mixin = mixin("net/minecraft/world/entity/LivingEntity");
        annotate(mixin, "getTickCount", "()I", TestJar.annotation(MIXIN + "gen/Accessor;"));
        annotate(mixin, "setIt", "(I)V", TestJar.annotation(MIXIN + "gen/Accessor;", "value", "tickCount"));
        annotate(mixin, "callTick", "()V", TestJar.annotation(MIXIN + "gen/Invoker;"));

        ClassNode renamed = rename(mixin);
        assertEquals("field_6012", value(renamed, 0, 1));
        assertEquals("field_6012", value(renamed, 1, 1));
        assertEquals("method_5773", value(renamed, 2, 1));
    }

    @Test
    void shadowsAndTheirUses() throws IOException {
        ClassNode mixin = mixin("net/minecraft/world/entity/LivingEntity");
        mixin.visitField(Opcodes.ACC_PUBLIC, "tickCount", "I", null, null).visitAnnotation(MIXIN + "Shadow;", true);
        mixin.visitField(Opcodes.ACC_PUBLIC, "own", "I", null, null);
        annotate(mixin, "tick", "()V", TestJar.annotation(MIXIN + "Shadow;"));
        var use = TestJar.method(mixin, "use", "()V");
        use.visitFieldInsn(Opcodes.GETFIELD, "mod/TheMixin", "tickCount", "I");
        use.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "mod/TheMixin", "tick", "()V", false);
        use.visitFieldInsn(Opcodes.GETFIELD, "mod/TheMixin", "own", "I");

        ClassNode renamed = rename(mixin);
        assertEquals(List.of("field_6012", "own"), renamed.fields.stream().map(it -> it.name).toList());
        assertEquals("method_5773", renamed.methods.getFirst().name);
        var code = renamed.methods.getLast().instructions;
        assertEquals("field_6012", ((FieldInsnNode) code.get(0)).name);
        assertEquals("method_5773", ((MethodInsnNode) code.get(1)).name);
        assertEquals("own", ((FieldInsnNode) code.get(2)).name);
    }

    @Test
    void targetsAsStringsAndWarnings() throws IOException {
        ClassNode mixin = TestJar.type("mod/TheMixin", "java/lang/Object");
        mixin.invisibleAnnotations = List.of(TestJar.annotation(MIXIN + "Mixin;", "targets", List.of("net.minecraft.world.entity.LivingEntity")));
        annotate(mixin, "a", "()V", TestJar.annotation(INJECTION + "ModifyArg;", "method", List.of("tick()V", "base*"),
            "at", TestJar.annotation(INJECTION + "At;", "desc", TestJar.annotation(INJECTION + "Desc;"))));

        ClassNode renamed = rename(mixin);
        assertEquals(List.of("targets", List.of("net/minecraft/class_1309")), renamed.invisibleAnnotations.getFirst().values);
        assertEquals(List.of("method_5773()V", "base*"), value(renamed, 0, 1));
        assertEquals(List.of("the wildcard selector \"base*\" in mod/TheMixin", "\"desc\" on an injection point in mod/TheMixin"), step.warnings);
    }
}
