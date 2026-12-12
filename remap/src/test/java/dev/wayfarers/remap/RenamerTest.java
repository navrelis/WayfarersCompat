package dev.wayfarers.remap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

/** The names in the bytecode of ordinary classes. */
public class RenamerTest {
    private static final Handle METAFACTORY = new Handle(Opcodes.H_INVOKESTATIC, "java/lang/invoke/LambdaMetafactory", "metafactory",
        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", false);

    @TempDir
    Path temp;

    private ClassNode rename(ClassNode node, List<Path> hierarchy) throws IOException {
        Path jar = TestJar.write(temp.resolve("mod.jar"), node);
        Files.deleteIfExists(temp.resolve("cache/renamed.jar"));
        // The jar itself belongs to the hierarchy too: its classes extend each other.
        hierarchy = new ArrayList<>(hierarchy);
        hierarchy.add(jar);
        return TestJar.read(JarRenamer.create(hierarchy, temp.resolve("cache")).rename(jar, "renamed.jar", new TestJar.Step()), node.name);
    }

    private Path game() throws IOException {
        return TestJar.write(temp.resolve("game.jar"), TestJar.GAME.toArray(ClassNode[]::new));
    }

    private static ClassNode user() {
        ClassNode user = TestJar.type("mod/User", "java/lang/Object");
        var use = TestJar.method(user, "use", "(Lmod/Sub;)V");
        use.visitFieldInsn(Opcodes.GETFIELD, "mod/Sub", "tickCount", "I");
        use.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "mod/Sub", "tick", "()V", false);
        use.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "mod/Sub", "self", "()Lnet/minecraft/world/entity/LivingEntity;", false);
        use.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "mod/Other", "tick", "()V", false);
        return user;
    }

    private static void assertInherited(ClassNode user) {
        var code = user.methods.getFirst().instructions;
        assertEquals("field_6012", ((FieldInsnNode) code.get(0)).name);
        assertEquals("method_5773", ((MethodInsnNode) code.get(1)).name);
        assertEquals("neoforge$self", ((MethodInsnNode) code.get(2)).name);
        assertEquals("()Lnet/minecraft/class_1309;", ((MethodInsnNode) code.get(2)).desc);
        // A class that is not an entity keeps its own method.
        assertEquals("tick", ((MethodInsnNode) code.get(3)).name);
    }

    @Test
    void inheritedMembersAreFoundThroughOtherJars() throws IOException {
        Path library = TestJar.write(temp.resolve("library.jar"), TestJar.type("mod/Sub", "net/minecraft/world/entity/LivingEntity"));
        assertInherited(rename(user(), List.of(game(), library)));
    }

    @Test
    void rootsCanBeFoldersAndOpenZipFileSystems() throws IOException {
        Path folder = Files.createDirectories(temp.resolve("folder/mod"));
        Path library = TestJar.write(temp.resolve("library.jar"), TestJar.type("mod/Sub", "net/minecraft/class_1309"));
        try (var zip = FileSystems.newFileSystem(library)) {
            Files.copy(zip.getPath("mod/Sub.class"), folder.resolve("Sub.class"));
            assertInherited(rename(user(), List.of(game(), zip.getPath("/"))));
            assertTrue(zip.isOpen());
        }
        assertInherited(rename(user(), List.of(game(), folder.getParent(), temp.resolve("missing"))));
    }

    @Test
    void theFirstRootWins() throws IOException {
        Path first = TestJar.write(temp.resolve("first.jar"), TestJar.type("mod/Sub", "net/minecraft/class_1309"));
        Path second = TestJar.write(temp.resolve("second.jar"), TestJar.type("mod/Sub", "java/lang/Object"));
        assertInherited(rename(user(), List.of(game(), first, second)));
    }

    @Test
    void overridesLambdasAndSignaturesAreRenamed() throws IOException {
        ClassNode node = TestJar.type("mod/Mob", "net/minecraft/world/entity/LivingEntity");
        TestJar.method(node, "tick", "()V");
        TestJar.method(node, "tick", "(I)V");
        TestJar.method(node, "lambda", "()V").visitInvokeDynamicInsn("getSerializedName", "()Lnet/minecraft/util/StringRepresentable;", METAFACTORY,
            Type.getMethodType("()Ljava/lang/String;"), new Handle(Opcodes.H_INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "tick", "()V", false),
            Type.getMethodType("()Ljava/lang/String;"));
        node.visitField(0, "entity", "Lnet/minecraft/world/entity/Entity;", "Ljava/util/List<Lnet/minecraft/world/entity/Entity;>;", null);
        node.visitInnerClass("net/minecraft/world/level/storage/loot/LootContext$Builder", "net/minecraft/world/level/storage/loot/LootContext", "Builder", 0);

        ClassNode renamed = rename(node, List.of(game()));
        assertEquals("net/minecraft/class_1309", renamed.superName);
        assertEquals(List.of("method_5773", "tick", "lambda"), renamed.methods.stream().map(it -> it.name).toList());
        var lambda = (InvokeDynamicInsnNode) renamed.methods.getLast().instructions.getFirst();
        assertEquals("method_15434", lambda.name);
        assertEquals("method_5773", ((Handle) lambda.bsmArgs[1]).getName());
        assertEquals("Ljava/util/List<Lnet/minecraft/class_1297;>;", renamed.fields.getFirst().signature);
        assertEquals("class_48", renamed.innerClasses.getFirst().innerName);
    }
}
