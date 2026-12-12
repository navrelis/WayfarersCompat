package dev.wayfarers.compat.hook;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Adds the spawners of NeoForge mods to a vanilla spawn list. */
public final class SpawnLists {
    private SpawnLists() {
    }

    /** {@code vanilla} followed by the entries of {@code others} that are in scope; {@code vanilla} itself when there are none. */
    public static <T> List<T> addScoped(List<T> vanilla, List<T> others, Predicate<? super T> scoped) {
        List<T> added = others.stream().filter(scoped).toList();
        if (added.isEmpty()) return vanilla;

        List<T> all = new ArrayList<>(vanilla);
        all.addAll(added);
        return all;
    }
}
