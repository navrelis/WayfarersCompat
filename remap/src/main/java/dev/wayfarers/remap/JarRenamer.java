/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

/**
 * Writes copies of NeoForge mod jars in which the Mojang names are replaced by the intermediary names the game runs on. NeoForge mods
 * are compiled against Mojang names, so nothing in them would be found without this.
 *
 * <p>Everything happens on the calling thread: the caller may hold Mixin's transformer lock, and a class loaded on another thread
 * would wait for that lock while the caller waits for the thread. Not thread safe.
 *
 * <p>The name table of the members is big. It is loaded for the first jar that has to be made and goes away with this object, so
 * keep no reference to it once loading is done.
 */
public final class JarRenamer {
    /** Belongs into the version given to {@link #cacheName}: it is raised when the output changes, so cached jars are made again. */
    public static final int VERSION = 259;

    private final Hierarchy hierarchy;
    private final JarCache cache;
    private Renamer renamer;

    private JarRenamer(Hierarchy hierarchy, JarCache cache) {
        this.hierarchy = hierarchy;
        this.cache = cache;
    }

    /**
     * Opens and reads nothing yet.
     *
     * @param hierarchy where superclasses are looked up, the first hit wins: the game jar in intermediary names, our jar, the root
     *                  paths of the Fabric mods, the NeoForge jars as they are. Jar files, folders, or paths in an open zip file system
     * @param cacheFolder the only folder this writes to or deletes from
     */
    public static JarRenamer create(List<Path> hierarchy, Path cacheFolder) {
        return new JarRenamer(new Hierarchy(hierarchy), new JarCache(cacheFolder));
    }

    /**
     * Returns the renamed copy of {@code modJar}, which is made if the cache folder has no file {@code cacheName}.
     *
     * @throws RuntimeException if that fails; it names the class, and no file is left behind
     */
    public Path rename(Path modJar, String cacheName, ClassStep step) {
        Path target = cache.resolve(cacheName);
        if (Files.exists(target))
            return target;

        try (hierarchy; JarFile jar = new JarFile(modJar.toFile())) {
            if (renamer == null)
                renamer = new Renamer(hierarchy);

            Set<String> entries = new LinkedHashSet<>();
            jar.stream().forEach(it -> entries.add(it.getName()));
            checkSupported(jar, entries, step);

            // Mixin -> its superclass and interfaces.
            Map<String, List<String>> mixins = new HashMap<>();
            cache.write(cacheName, entries, entry -> {
                byte[] data;
                try (InputStream input = jar.getInputStream(jar.getEntry(entry))) {
                    data = input.readAllBytes();
                }
                if (!entry.endsWith(".class"))
                    return data;
                try {
                    return renameClass(data, step, mixins);
                } catch (Throwable e) {
                    throw new RuntimeException("Failed to remap " + entry, e);
                }
            });

            mixins.forEach((mixin, parents) -> {
                if (parents.stream().anyMatch(mixins::containsKey))
                    step.unsupported("a mixin that extends another mixin (" + mixin + ")");
            });
            return target;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to remap " + modJar, e);
        }
    }

    // Nothing the four jars need today. A later version that does gets a warning, not a silently broken jar.
    private static void checkSupported(JarFile jar, Set<String> entries, ClassStep step) {
        if (entries.size() != jar.size())
            step.unsupported("a jar with two entries of the same name (only the first is used)");
        entries.stream().filter(it -> it.endsWith(".refmap.json")).findFirst().ifPresent(it -> step.unsupported("the mixin refmap " + it));
        entries.stream().filter(it -> it.startsWith("META-INF/") && it.toUpperCase(Locale.ROOT).matches(".*\\.(SF|RSA)")).findFirst()
            .ifPresent(it -> step.unsupported("a signed jar (" + it + ")"));
    }

    private byte[] renameClass(byte[] data, ClassStep step, Map<String, List<String>> mixins) {
        ClassNode node = new ClassNode(Opcodes.ASM9);
        new ClassReader(data).accept(node, 0);

        // Mixins name their targets in strings, which the general renaming below does not see, so they are rewritten first.
        boolean mixin = MixinNames.isMixin(node);
        if (mixin) {
            List<String> parents = new ArrayList<>(node.interfaces);
            parents.add(node.superName);
            mixins.put(node.name, parents);
            MixinNames.rename(node, renamer, what -> step.unsupported(what + " in " + node.name));
        }
        step.before(node, mixin);

        ClassNode renamed = new ClassNode(Opcodes.ASM9);
        node.accept(renamer.visitor(renamed));
        step.after(renamed);

        ClassWriter writer = new ClassWriter(0);
        renamed.accept(writer);
        return writer.toByteArray();
    }

    /** Deletes the files in the cache folder whose names match {@code own} and are not in {@code keep}. */
    public void deleteStale(Set<String> keep, Pattern own) {
        try {
            cache.deleteStale(keep, own);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete old remapped jars", e);
        }
    }

    /** The name a renamed jar is cached under: it changes with the jar's content and with {@code version}. */
    public static String cacheName(String modId, String version, Path jar) {
        try (var input = new DigestInputStream(Files.newInputStream(jar), MessageDigest.getInstance("SHA-256"))) {
            input.transferTo(OutputStream.nullOutputStream());
            return modId + "_" + version + "_" + HexFormat.of().formatHex(input.getMessageDigest().digest()).substring(0, 32) + ".jar";
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + jar, e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // every JVM has SHA-256
        }
    }
}
