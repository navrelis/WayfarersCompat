package dev.wayfarers.remap;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.tree.ClassNode;

/** The cache folder and the written jar. */
public class JarRenamerTest {
    @TempDir
    Path temp;
    private final TestJar.Step step = new TestJar.Step();

    private JarRenamer renamer() {
        return JarRenamer.create(List.of(), temp.resolve("cache"));
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private List<String> cached() throws IOException {
        if (!Files.exists(temp.resolve("cache")))
            return List.of();
        try (var files = Files.list(temp.resolve("cache"))) {
            return files.map(it -> it.getFileName().toString()).sorted().toList();
        }
    }

    private Path jar(Map<String, byte[]> others) throws IOException {
        return TestJar.write(temp.resolve("mod.jar"), List.of(TestJar.type("mod/A", "java/lang/Object")), others);
    }

    @Test
    void namesOutsideTheFolderAreRefused() throws IOException {
        Path jar = jar(Map.of());
        for (String name : List.of("../x", "..", "", "sub/x", "x/../../y", temp.resolve("x").toString()))
            assertThrows(IllegalArgumentException.class, () -> renamer().rename(jar, name, step), name);
        assertThrows(IllegalArgumentException.class, () -> renamer().rename(jar, JarRenamer.cacheName("../x", "1", jar), step));
        assertEquals(List.of(), cached());
    }

    @Test
    void anEntryNamedDotDotStaysInTheJar() throws IOException {
        renamer().rename(jar(Map.of("../x", bytes("x"))), "out.jar", step);
        assertEquals(List.of("out.jar"), cached());
        assertFalse(Files.exists(temp.resolve("x")));
    }

    @Test
    void aCachedJarIsUsedAsItIs() throws IOException {
        Files.createDirectories(temp.resolve("cache"));
        Path cached = Files.writeString(temp.resolve("cache/out.jar"), "cached");
        assertEquals(cached, renamer().rename(temp.resolve("missing.jar"), "out.jar", step));
        assertEquals("cached", Files.readString(cached));
    }

    @Test
    void aHalfFileIsReplaced() throws IOException {
        Files.createDirectories(temp.resolve("cache"));
        Files.writeString(temp.resolve("cache/out.jar.tmp"), "half");
        assertEquals("mod/A", TestJar.read(renamer().rename(jar(Map.of()), "out.jar", step), "mod/A").name);
        assertEquals(List.of("out.jar"), cached());
    }

    @Test
    void aBrokenClassFailsTheJarAndLeavesNothing() throws IOException {
        Path jar = jar(Map.of("mod/Broken.class", bytes("no class")));
        var failure = assertThrows(RuntimeException.class, () -> renamer().rename(jar, "out.jar", step));
        assertTrue(failure.getMessage().contains("mod/Broken.class"), failure.getMessage());
        assertEquals(List.of(), cached());

        // The jar is closed again: Windows would not delete it otherwise.
        Files.delete(jar);
    }

    @Test
    void aFailingStepFailsTheJar() throws IOException {
        Path jar = jar(Map.of());
        var failure = assertThrows(RuntimeException.class, () -> renamer().rename(jar, "out.jar", new TestJar.Step() {
            @Override public void after(ClassNode node) { throw new IllegalStateException("test"); }
        }));
        assertTrue(failure.getMessage().contains("mod/A.class"), failure.getMessage());
        assertEquals("test", failure.getCause().getMessage());
        assertEquals(List.of(), cached());
    }

    @Test
    void onlyItsOwnStaleFilesAreDeleted() throws IOException {
        Pattern own = Pattern.compile("curios_\\d+_.*\\.(jar|tmp)");
        renamer().deleteStale(Set.of(), own); // no folder yet

        Files.createDirectories(temp.resolve("cache"));
        for (String name : List.of("curios_1_old.jar", "curios_1_old.jar.tmp", "curios_2_new.jar", "notes.txt", "someone.jar"))
            Files.writeString(temp.resolve("cache").resolve(name), name);
        renamer().deleteStale(Set.of("curios_2_new.jar"), own);
        assertEquals(List.of("curios_2_new.jar", "notes.txt", "someone.jar"), cached());
    }

    @Test
    void theCacheNameIsTheDigestOfTheWholeJar() throws Exception {
        byte[] content = new byte[1_000_003];
        new Random(1).nextBytes(content);
        Path jar = Files.write(temp.resolve("big.jar"), content);
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        String name = JarRenamer.cacheName("curios", "258_1.0.0", jar);
        assertEquals("curios_258_1.0.0_" + digest.substring(0, 32) + ".jar", name);

        // Same size and time, other content.
        var time = Files.getLastModifiedTime(jar);
        content[500_000]++;
        Files.setLastModifiedTime(Files.write(jar, content), time);
        assertNotEquals(name, JarRenamer.cacheName("curios", "258_1.0.0", jar));
    }

    @Test
    void theJarIsTheSameOnEveryPc() throws IOException {
        Path jar = jar(Map.of("META-INF/", new byte[0], "META-INF/MANIFEST.MF", bytes("Manifest-Version: 1.0\r\n\r\n"), "a/z.json", bytes("z"),
            "a/ä.json", bytes("umlaut"), "a/B.txt", new byte[0]));
        byte[] expected = Files.readAllBytes(renamer().rename(jar, "out.jar", step));

        TimeZone zone = TimeZone.getDefault();
        Locale locale = Locale.getDefault();
        try {
            for (String id : List.of("Europe/Vienna", "America/Los_Angeles", "Pacific/Kiritimati")) {
                for (String tag : List.of("de-AT", "tr-TR", "th-TH-u-ca-buddhist")) {
                    TimeZone.setDefault(TimeZone.getTimeZone(id));
                    Locale.setDefault(Locale.forLanguageTag(tag));
                    Files.delete(temp.resolve("cache/out.jar"));
                    assertArrayEquals(expected, Files.readAllBytes(renamer().rename(jar, "out.jar", step)), id + " " + tag);
                }
            }
        } finally {
            TimeZone.setDefault(zone);
            Locale.setDefault(locale);
        }

        try (var zip = new ZipFile(temp.resolve("cache/out.jar").toFile())) {
            List<? extends ZipEntry> entries = zip.stream().toList();
            assertEquals(List.of("META-INF/MANIFEST.MF", "META-INF/", "a/B.txt", "a/z.json", "a/ä.json", "mod/A.class"),
                entries.stream().map(ZipEntry::getName).toList());
            for (ZipEntry entry : entries) {
                assertEquals(ZipEntry.STORED, entry.getMethod(), entry.getName());
                assertEquals(LocalDateTime.of(1980, 2, 1, 0, 0), entry.getTimeLocal(), entry.getName());
                assertNull(entry.getExtra(), entry.getName());
            }
            assertArrayEquals(bytes("umlaut"), zip.getInputStream(zip.getEntry("a/ä.json")).readAllBytes());
        }
    }

    @Test
    void whatIsNotConvertedIsReported() throws IOException {
        List<ClassNode> mixins = List.of(TestJar.type("mod/M1", "java/lang/Object"), TestJar.type("mod/M2", "mod/M1"));
        for (ClassNode mixin : mixins)
            mixin.invisibleAnnotations = List.of(TestJar.annotation("Lorg/spongepowered/asm/mixin/Mixin;", "value", List.of()));
        Path jar = TestJar.write(temp.resolve("mod.jar"), mixins, Map.of("mod.refmap.json", bytes("{}"), "META-INF/KEY.SF", bytes("x")));

        renamer().rename(jar, "out.jar", step);
        assertEquals(List.of("the mixin refmap mod.refmap.json", "a signed jar (META-INF/KEY.SF)", "a mixin that extends another mixin (mod/M2)"), step.warnings);
    }
}
