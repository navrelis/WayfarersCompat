/*
 * Added by the Wayfarer's Compat project. Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * The one place that creates, writes and deletes files: only files directly in the folder, so that no name taken from a mod jar can
 * reach anything else, written under a temporary name first, so that there is never half a jar under the real one.
 */
final class JarCache {
    // Not 1980-01-01: for that one, ZipEntry adds a second time stamp that depends on the time zone.
    private static final LocalDateTime ENTRY_TIME = LocalDateTime.of(1980, 2, 1, 0, 0);

    interface Content {
        byte[] read(String entry) throws IOException;
    }

    private final Path folder;

    JarCache(Path folder) {
        this.folder = folder.toAbsolutePath().normalize();
    }

    Path resolve(String name) {
        Path file = folder.resolve(name).normalize();
        if (!folder.equals(file.getParent()))
            throw new IllegalArgumentException(name + " is not a file in the cache folder " + folder);
        return file;
    }

    /**
     * Writes a jar so that the same entries always give the same file, on every PC: servers may check the hash of every mod file of
     * a player. {@code content} is asked for one entry after the other, so only one of them is in memory.
     */
    void write(String name, Collection<String> entries, Content content) throws IOException {
        Path target = resolve(name);
        Path temporary = resolve(name + ".tmp");
        // JarInputStream only finds a manifest at the start.
        List<String> sorted = entries.stream().sorted(Comparator.comparing((String it) -> !it.equals(JarFile.MANIFEST_NAME)).thenComparing(it -> it)).toList();

        Files.createDirectories(folder);
        try {
            try (var zip = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(temporary)))) {
                for (String entry : sorted)
                    put(zip, entry, content.read(entry));
            }
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void put(ZipOutputStream zip, String name, byte[] data) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(data);
        // Not compressed: the result of the compression depends on the zlib of the JVM or the OS.
        ZipEntry entry = new ZipEntry(name);
        entry.setTimeLocal(ENTRY_TIME);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(data.length);
        entry.setCrc(crc.getValue());
        zip.putNextEntry(entry);
        zip.write(data);
        zip.closeEntry();
    }

    void deleteStale(Set<String> keep, Pattern own) throws IOException {
        if (!Files.isDirectory(folder))
            return;
        List<Path> files;
        try (var all = Files.list(folder)) {
            files = all.toList();
        }
        for (Path file : files) {
            String name = file.getFileName().toString();
            if (!keep.contains(name) && own.matcher(name).matches())
                Files.deleteIfExists(file);
        }
    }
}
