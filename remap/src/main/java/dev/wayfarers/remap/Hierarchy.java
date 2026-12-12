/*
 * Added by the Wayfarer's Compat project. Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.objectweb.asm.ClassReader;

/**
 * Finds the superclass and the interfaces of a class. A mod may name an inherited member through a subclass, and the table only
 * knows the class that declares it. Classes are looked up by name when somebody asks, in the order of the roots, the first hit wins.
 */
final class Hierarchy implements AutoCloseable {
    private final List<Path> roots;
    // The roots as folders, and the zip file systems opened for that; null while closed.
    private List<Path> folders;
    private final List<FileSystem> opened = new ArrayList<>();
    // Package -> the indices of the folders that have it: with hundreds of mods, asking each of them for every class takes seconds.
    private final Map<String, List<Integer>> packages = new HashMap<>();
    private final Map<String, List<String>> parents = new HashMap<>();

    /** @param roots jar files, folders, or folders in a zip file system that stays open */
    Hierarchy(List<Path> roots) {
        this.roots = List.copyOf(roots);
    }

    /** The superclass, then the interfaces, all in Mojang names; nothing for a class that is not there. */
    List<String> parents(String mojangName) {
        List<String> known = parents.get(mojangName);
        if (known == null) {
            byte[] bytes = read(mojangName);
            known = bytes == null ? List.of() : readParents(new ClassReader(bytes));
            parents.put(mojangName, known);
        }
        return known;
    }

    private static List<String> readParents(ClassReader reader) {
        List<String> names = new ArrayList<>();
        if (reader.getSuperName() != null)
            names.add(Names.unmapClass(reader.getSuperName()));
        for (String name : reader.getInterfaces())
            names.add(Names.unmapClass(name));
        return names;
    }

    /** The class file, or null. Minecraft's classes are in the jars under their intermediary names. */
    byte[] read(String mojangName) {
        String name = Names.mapClass(mojangName);
        // The JDK is not among the roots.
        if (name.startsWith("java/") || name.startsWith("["))
            return null;
        try {
            int slash = name.lastIndexOf('/');
            for (int folder : foldersWith(slash == -1 ? "" : name.substring(0, slash))) {
                Path file = folders.get(folder).resolve(name + ".class");
                if (Files.exists(file))
                    return Files.readAllBytes(file);
            }
            return null;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + name, e);
        }
    }

    private List<Integer> foldersWith(String name) throws IOException {
        if (folders == null)
            open();
        return packages.computeIfAbsent(name, k -> IntStream.range(0, folders.size()).filter(i -> Files.isDirectory(folders.get(i).resolve(k))).boxed().toList());
    }

    private void open() throws IOException {
        folders = new ArrayList<>();
        for (Path root : roots) {
            if (Files.isRegularFile(root)) {
                FileSystem zip = FileSystems.newFileSystem(root);
                opened.add(zip);
                folders.add(zip.getPath("/"));
            } else {
                folders.add(root);
            }
        }
    }

    /** Closes the jars opened here. What is known about classes stays, and the next question for an unknown one opens them again. */
    @Override
    public void close() throws IOException {
        for (FileSystem zip : opened)
            zip.close();
        opened.clear();
        folders = null;
    }
}
