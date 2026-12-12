package dev.wayfarers.remap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** Jars of small generated classes. */
final class TestJar {
    /** Entity and LivingEntity, as they are in the game jar. */
    static final List<ClassNode> GAME = List.of(type("net/minecraft/class_1297", "java/lang/Object"), type("net/minecraft/class_1309", "net/minecraft/class_1297"));

    /** A step that does nothing and collects the warnings. */
    static class Step implements ClassStep {
        final List<String> warnings = new ArrayList<>();

        @Override public void before(ClassNode node, boolean mixin) {}
        @Override public void after(ClassNode node) {}
        @Override public void unsupported(String what) { warnings.add(what); }
    }

    static ClassNode type(String name, String parent, String... interfaces) {
        ClassNode node = new ClassNode();
        node.visit(Opcodes.V21, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, name, null, parent, interfaces);
        return node;
    }

    static MethodNode method(ClassNode owner, String name, String descriptor) {
        MethodNode method = (MethodNode) owner.visitMethod(Opcodes.ACC_PUBLIC, name, descriptor, null, null);
        method.visitMaxs(8, 16);
        return method;
    }

    static AnnotationNode annotation(String type, Object... values) {
        AnnotationNode node = new AnnotationNode(type);
        node.values = new ArrayList<>(List.of(values));
        return node;
    }

    static Path write(Path file, List<ClassNode> classes, Map<String, byte[]> others) throws IOException {
        Map<String, byte[]> entries = new TreeMap<>(others);
        for (ClassNode node : classes) {
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            entries.put(node.name + ".class", writer.toByteArray());
        }
        try (var zip = new ZipOutputStream(Files.newOutputStream(file))) {
            for (var entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue());
                zip.closeEntry();
            }
        }
        return file;
    }

    static Path write(Path file, ClassNode... classes) throws IOException {
        return write(file, List.of(classes), Map.of());
    }

    static ClassNode read(Path jar, String name) throws IOException {
        try (var zip = new ZipFile(jar.toFile())) {
            ClassNode node = new ClassNode();
            new ClassReader(zip.getInputStream(zip.getEntry(name + ".class"))).accept(node, 0);
            return node;
        }
    }
}
