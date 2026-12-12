/*
 * Changed by the Wayfarer's Compat project on 2026-12-12: one path per jar, reduced to the methods FML calls.
 */
package cpw.mods.jarhandling;

import cpw.mods.jarhandling.impl.Jar;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.security.CodeSigner;
import java.util.jar.Manifest;

/**
 * The files of one mod: a {@code .jar} archive or a directory.
 */
public interface SecureJar {
    /**
     * Creates a jar from an archive or a directory.
     */
    static SecureJar from(Path path) {
        return new Jar(path);
    }

    ModuleDataProvider moduleDataProvider();

    /**
     * {@return the directory or archive file this jar was made from}
     */
    Path getPrimaryPath();

    /**
     * {@return the signers of the manifest, or {@code null} if the manifest is not signed}
     */
    @Nullable
    CodeSigner[] getManifestSigners();

    Status verifyPath(Path path);

    /**
     * {@return a path in the jar's own filesystem}
     * Don't keep it for long: if a thread is interrupted while it reads from an archive, the paths handed out before
     * stop working. A new call returns a working one.
     */
    Path getPath(String first, String... rest);

    /**
     * {@return the root path in the jar's own filesystem}
     * The same limit as for {@link #getPath} applies.
     */
    Path getRootPath();

    /**
     * Closes the underlying file system resources (if any).
     */
    void close() throws IOException;

    interface ModuleDataProvider {
        /**
         * {@return the manifest of the jar, empty if it has none}
         */
        Manifest getManifest();
    }

    enum Status {
        NONE, INVALID, UNVERIFIED, VERIFIED
    }
}
