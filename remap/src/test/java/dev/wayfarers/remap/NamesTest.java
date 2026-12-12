package dev.wayfarers.remap;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class NamesTest {
    @Test
    void mapsClassesBothWays() {
        assertEquals("net/minecraft/class_1297", Names.mapClass("net/minecraft/world/entity/Entity"));
        assertEquals("net/minecraft/class_1297", Names.mapClass("net.minecraft.world.entity.Entity"));
        assertEquals("net/minecraft/world/entity/Entity", Names.unmapClass("net/minecraft/class_1297"));
        assertEquals("net/minecraft/class_47$class_48", Names.mapClass("net/minecraft/world/level/storage/loot/LootContext$Builder"));
        assertEquals("net/minecraft/world/level/storage/loot/LootContext$Builder", Names.unmapClass("net/minecraft/class_47$class_48"));
    }

    @Test
    void anUnknownInnerClassFollowsItsOuterClass() {
        assertEquals("net/minecraft/class_1297$Unknown$1", Names.mapClass("net/minecraft/world/entity/Entity$Unknown$1"));
        assertEquals("net/minecraft/world/entity/Entity$Unknown$1", Names.unmapClass("net/minecraft/class_1297$Unknown$1"));
    }

    @Test
    void otherNamesStayAsTheyAre() {
        assertEquals("dev/wayfarers/compat/Thing$Inner", Names.mapClass("dev/wayfarers/compat/Thing$Inner"));
        assertEquals("dev/wayfarers/compat/Thing", Names.unmapClass("dev.wayfarers.compat.Thing"));
    }

    @Test
    void mapsEveryClassInADescriptor() {
        assertEquals("(I[Lnet/minecraft/class_1297;JLjava/lang/String;)Lnet/minecraft/class_1937;",
            Names.mapDescriptor("(I[Lnet/minecraft/world/entity/Entity;JLjava/lang/String;)Lnet/minecraft/world/level/Level;"));
        assertEquals("[[I", Names.mapDescriptor("[[I"));
        assertEquals("", Names.mapDescriptor(""));
    }
}
