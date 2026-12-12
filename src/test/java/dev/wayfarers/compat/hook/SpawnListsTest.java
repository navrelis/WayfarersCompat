package dev.wayfarers.compat.hook;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class SpawnListsTest {
    private static final List<String> VANILLA = List.of("minecraft:blaze", "minecraft:skeleton");

    @Test
    void keepsTheVanillaListWhenNoEntryIsInScope() {
        assertSame(VANILLA, SpawnLists.addScoped(VANILLA, List.of("minecraft:ghast", "fabricmod:imp"), id -> id.startsWith("cataclysm:")));
    }

    @Test
    void addsOnlyTheEntriesInScope() {
        assertEquals(List.of("minecraft:blaze", "minecraft:skeleton", "cataclysm:koboldiator"),
            SpawnLists.addScoped(VANILLA, List.of("minecraft:ghast", "cataclysm:koboldiator"), id -> id.startsWith("cataclysm:")));
    }
}
