/*
 * Changed by the Wayfarer's Compat project on 2026-12-12: only the type that FML's loading SPI names is left, without an implementation.
 */
package cpw.mods.jarhandling;

import org.jetbrains.annotations.ApiStatus;

import java.io.Closeable;
import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.jar.Manifest;

/**
 * Access to the contents of a jar. Wayfarer's Compat has no mod locators, so nothing creates one.
 */
@ApiStatus.NonExtendable
public interface JarContents extends Closeable {
    /**
     * @see SecureJar#getPrimaryPath()
     */
    Path getPrimaryPath();

    /**
     * Looks for a file in the jar.
     */
    Optional<URI> findFile(String name);

    /**
     * {@return the manifest of the jar}
     * Empty if no manifest is present in the jar.
     */
    Manifest getManifest();

    /**
     * {@return all the packages in the jar}
     * (Every folder containing a {@code .class} file is considered a package.)
     */
    Set<String> getPackages();

    /**
     * {@return all the packages in the jar, with some root packages excluded}
     *
     * <p>This can be used to skip scanning of folders that are known to not contain code,
     * but would be expensive to go through.
     */
    Set<String> getPackagesExcluding(String... excludedRootPackages);
}
