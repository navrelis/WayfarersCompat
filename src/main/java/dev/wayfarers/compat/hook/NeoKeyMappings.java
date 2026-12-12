package dev.wayfarers.compat.hook;

import net.minecraft.client.KeyMapping;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * The key mappings of NeoForge mods. A {@link KeyMapping} is a vanilla class, so {@link Scope} cannot tell whose it is;
 * a NeoForge mod hands its mappings to {@code RegisterKeyMappingsEvent}, which only NeoForge mods listen to. Key handling
 * is NeoForge's (several bindings per key, conflict contexts) only for a key with such a mapping; any other key is vanilla's.
 */
public final class NeoKeyMappings {
    // KeyMapping has no equals or hashCode of its own, so this is an identity set.
    private static final Set<KeyMapping> MAPPINGS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private NeoKeyMappings() {
    }

    public static void add(KeyMapping mapping) {
        MAPPINGS.add(mapping);
    }

    public static boolean contains(KeyMapping mapping) {
        return MAPPINGS.contains(mapping);
    }

    /**
     * Vanilla keeps one mapping per key and the last one wins. When that is a NeoForge mapping, this is the one that would hold
     * the key without the NeoForge mods: the last of {@code all} on the key that is not theirs, or null.
     */
    public static <T> T foreignOwner(Iterable<T> all, Predicate<T> onKey, Predicate<T> neo) {
        T owner = null;

        for (T mapping : all) {
            if (onKey.test(mapping) && !neo.test(mapping)) owner = mapping;
        }

        return owner;
    }

    public static boolean isEmpty() {
        return MAPPINGS.isEmpty();
    }
}
