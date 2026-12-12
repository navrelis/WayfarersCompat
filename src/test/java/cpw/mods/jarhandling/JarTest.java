package cpw.mods.jarhandling;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.URI;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.ClosedChannelException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JarTest {
    private static final String FILE = "assets/test/file.txt";

    @TempDir
    Path dir;
    private Path file;
    private SecureJar jar;

    @BeforeEach
    void writeJar() throws IOException {
        file = dir.resolve("mod.jar");
        try (var zip = new ZipOutputStream(Files.newOutputStream(file))) {
            for (var entry : new String[][] {{"empty.txt", ""}, {"META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nTest: yes\n"}, {FILE, "content"}}) {
                zip.putNextEntry(new ZipEntry(entry[0]));
                zip.write(entry[1].getBytes());
                zip.closeEntry();
            }
        }
        jar = SecureJar.from(file);
    }

    @AfterEach
    void closeJar() throws IOException {
        Thread.interrupted();
        jar.close();
    }

    @Test
    void readsAnArchive() throws IOException {
        assertEquals(file, jar.getPrimaryPath());
        assertEquals("yes", jar.moduleDataProvider().getManifest().getMainAttributes().getValue("Test"));
        assertEquals("content", Files.readString(jar.getPath(FILE)));
        assertEquals("content", Files.readString(jar.getPath("/assets", "test", "file.txt")));
        assertEquals("content", Files.readString(jar.getRootPath().resolve(FILE)));
        assertFalse(Files.exists(jar.getPath("missing.txt")));
    }

    @Test
    void readsAFolder() throws IOException {
        var folder = Files.createDirectories(dir.resolve("classes"));
        Files.writeString(folder.resolve("file.txt"), "content");
        var folderJar = SecureJar.from(folder);
        assertEquals("content", Files.readString(folderJar.getPath("file.txt")));
        assertTrue(folderJar.moduleDataProvider().getManifest().getMainAttributes().isEmpty());
    }

    @Test
    void readsAgainAfterAReaderWasInterrupted() throws Exception {
        var kept = jar.getPath(FILE);
        var thrown = new Throwable[1];
        var reader = new Thread(() -> {
            Thread.currentThread().interrupt();
            thrown[0] = assertThrows(IOException.class, () -> Files.readString(kept));
        });
        reader.start();
        reader.join();

        assertInstanceOf(ClosedByInterruptException.class, thrown[0]);
        // The channel is closed for everybody who kept a path ...
        assertThrows(ClosedChannelException.class, () -> Files.readString(kept));
        // ... and a new lookup opens the jar again.
        assertEquals("content", Files.readString(jar.getPath(FILE)));
    }

    @Test
    void lookupByAnInterruptedThreadBreaksNothing() throws IOException {
        var kept = jar.getPath(FILE);
        Thread.currentThread().interrupt();
        var path = jar.getPath(FILE);
        assertTrue(Thread.interrupted(), "the interrupt flag is kept");
        assertEquals("content", Files.readString(path));
        assertEquals("content", Files.readString(kept));
    }

    @Test
    void sharesTheFileWithOtherReaders() throws IOException {
        var uri = URI.create("jar:" + file.toUri());
        try (var other = FileSystems.newFileSystem(uri, Map.of())) {
            assertEquals("content", Files.readString(jar.getPath(FILE)));
            jar.close();
            assertEquals("content", Files.readString(other.getPath(FILE)));
            assertSame(other, FileSystems.getFileSystem(uri));
        }
        assertEquals("content", Files.readString(jar.getPath(FILE)));
    }
}
