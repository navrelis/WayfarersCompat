/*
 * Changed by the Wayfarer's Compat project on 2026-12-12: signature verification removed, every jar counts as unsigned; reads through the JDK's zip file system instead of a union file system.
 */
package cpw.mods.jarhandling.impl;

import cpw.mods.jarhandling.SecureJar;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.ClosedChannelException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.CodeSigner;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

public class Jar implements SecureJar {
    private final Path path;
    private final Manifest manifest;
    // Only for an archive, opened when the first path is asked for
    @Nullable
    private FileSystem filesystem;

    public Jar(Path path) {
        this.path = path.toAbsolutePath().normalize();
        try {
            this.manifest = readManifest();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + path, e);
        }
    }

    private Manifest readManifest() throws IOException {
        if (Files.isDirectory(path)) {
            var file = path.resolve(JarFile.MANIFEST_NAME);
            if (!Files.exists(file)) return new Manifest();
            try (var in = Files.newInputStream(file)) {
                return new Manifest(in);
            }
        }
        try (var jar = new JarFile(path.toFile())) {
            var manifest = jar.getManifest();
            return manifest == null ? new Manifest() : manifest;
        }
    }

    @Override
    public ModuleDataProvider moduleDataProvider() {
        return () -> manifest;
    }

    @Override
    public Path getPrimaryPath() {
        return path;
    }

    @Override
    @Nullable
    public CodeSigner[] getManifestSigners() {
        return null;
    }

    @Override
    public Status verifyPath(final Path path) {
        return Status.UNVERIFIED;
    }

    @Override
    public Path getPath(String first, String... rest) {
        var name = rest.length == 0 ? first : first + "/" + String.join("/", rest);
        return getRootPath().resolve(name.startsWith("/") ? name.substring(1) : name);
    }

    @Override
    public synchronized Path getRootPath() {
        if (Files.isDirectory(path)) return path;

        // An interrupted thread closes the channel it reads from, so the flag is put aside for the check below.
        boolean interrupted = Thread.interrupted();
        try {
            if (filesystem != null && isChannelClosed(filesystem)) close();
            // A file system opened from a path is private to this jar: closing it does not touch other readers of the file.
            if (filesystem == null) filesystem = FileSystems.newFileSystem(path);
            return filesystem.getPath("/");
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to open " + path, e);
        } finally {
            if (interrupted) Thread.currentThread().interrupt();
        }
    }

    /**
     * The zip file system stays "open" after an interrupted read closed its channel; only another read shows it.
     */
    private static boolean isChannelClosed(FileSystem zip) throws IOException {
        try (var files = Files.walk(zip.getPath("/"))) {
            var file = files.filter(Jar::hasContent).findFirst();
            if (file.isEmpty()) return false;
            try (var in = Files.newInputStream(file.get())) {
                in.read();
            }
            return false;
        } catch (ClosedChannelException e) {
            return true;
        }
    }

    private static boolean hasContent(Path file) {
        try {
            return Files.isRegularFile(file) && Files.size(file) > 0;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public synchronized void close() throws IOException {
        if (filesystem != null) {
            filesystem.close();
            filesystem = null;
        }
    }

    @Override
    public String toString() {
        return "Jar[" + path + "]";
    }
}
