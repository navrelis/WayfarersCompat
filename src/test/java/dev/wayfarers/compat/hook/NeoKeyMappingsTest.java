package dev.wayfarers.compat.hook;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NeoKeyMappingsTest {
    @Test
    void lastForeignMappingOnTheKeyOwnsIt() {
        var all = List.of("w:attack", "w:map", "s:jump", "w:neo");

        assertEquals("w:map", NeoKeyMappings.foreignOwner(all, m -> m.startsWith("w:"), m -> m.endsWith("neo")));
    }

    @Test
    void noOwnerWhenOnlyNeoForgeMappingsHoldTheKey() {
        assertNull(NeoKeyMappings.foreignOwner(List.of("w:neo", "s:jump"), m -> m.startsWith("w:"), m -> m.endsWith("neo")));
    }
}
