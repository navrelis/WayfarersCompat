package dev.wayfarers.compat.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * {@link ModLock}: which NeoForge mods Wayfarer's Compat loads. Plain unit test, no game classes.
 */
public class ModLockTest {
    @Test
    void theFourAreLoadedInAnyVersionWithNoNytheriaMod() {
        assertEquals(Set.of("cataclysm", "astral_dimension", "lionfishapi", "curios"), ModLock.ALLOWED_NEOFORGE_MODS);
        // Only ids decide: neither the version nor the other installed mods are asked.
        for (String id : ModLock.ALLOWED_NEOFORGE_MODS)
            assertTrue(ModLock.INSTANCE.isSupported(List.of(id)), id);
    }

    @Test
    void anotherModIsIgnored() {
        assertFalse(ModLock.INSTANCE.isSupported(List.of("extra_mod")));
        assertFalse(ModLock.INSTANCE.isSupported(List.of()));
        assertTrue(ModLock.INSTANCE.ignoredText("extra-1.0.jar", "extra_mod").startsWith("extra-1.0.jar: NeoForge mod extra_mod is not supported"));
    }

    @Test
    void onlyAstralDimensionWithoutGeckoLibStopsTheGame() {
        var astral = List.of("curios", "astral_dimension");
        assertTrue(ModLock.INSTANCE.missingGeckoLibText(astral, false).startsWith("Astral Dimension needs GeckoLib for Fabric."));
        assertNull(ModLock.INSTANCE.missingGeckoLibText(astral, true));
        assertNull(ModLock.INSTANCE.missingGeckoLibText(List.of("curios"), false));
        assertNull(ModLock.INSTANCE.missingGeckoLibText(List.of("curios"), true));
    }

    @Test
    void aMissingModStopsTheGame() {
        assertNull(ModLock.INSTANCE.missingModsText(ModLock.ALLOWED_NEOFORGE_MODS));
        assertEquals("Wayfarer's Compat needs all four mods. Missing: Curios API. Put the NeoForge 1.21.1 jar into the mods folder.",
            ModLock.INSTANCE.missingModsText(List.of("cataclysm", "astral_dimension", "lionfishapi")));
        assertTrue(ModLock.INSTANCE.missingModsText(List.of()).contains(
            "Missing: L_Ender's Cataclysm, Astral Dimension, Lionfish API, Curios API. Put the NeoForge 1.21.1 jars"));
    }

    @Test
    void aJarWithSeveralModsIsLoadedWhenOneIsSupported() {
        assertTrue(ModLock.INSTANCE.isSupported(List.of("extra_mod", "curios")));
    }

    @Test
    void onlyAClientNeedsWayfarersWelcome() {
        assertTrue(ModLock.INSTANCE.missingWelcomeText(true, false).contains("wayfarerswelcome"));
        assertNull(ModLock.INSTANCE.missingWelcomeText(true, true));
        assertNull(ModLock.INSTANCE.missingWelcomeText(false, false));
    }
}
