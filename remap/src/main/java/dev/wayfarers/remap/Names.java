/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The class names, Mojang and intermediary. They are needed on every start, so they are read without the members, which only a
 * jar that has to be made needs (see {@link Members}).
 */
public final class Names {
    private static final Map<String, String> INTERMEDIARY = new HashMap<>();
    private static final Map<String, String> MOJANG = new HashMap<>();

    static {
        readTable(line -> {
            // Members are indented.
            if (line.startsWith("c\t")) {
                String[] parts = line.split("\t");
                INTERMEDIARY.put(parts[1], parts[2]);
                MOJANG.put(parts[2], parts[1]);
            }
        });
    }

    private Names() {}

    /** The intermediary name of a Mojang class name, with slashes. Other names come back unchanged. */
    public static String mapClass(String name) {
        return lookup(INTERMEDIARY, name.replace('.', '/'));
    }

    /** The Mojang name of an intermediary class name, with slashes. Other names come back unchanged. */
    public static String unmapClass(String name) {
        return lookup(MOJANG, name.replace('.', '/'));
    }

    /** Replaces every class name in a descriptor by its intermediary name. */
    public static String mapDescriptor(String descriptor) {
        StringBuilder mapped = new StringBuilder(descriptor.length() + 16);
        int index = 0;
        while (index < descriptor.length()) {
            char c = descriptor.charAt(index);
            int end = c == 'L' ? descriptor.indexOf(';', index) : -1;
            if (end == -1) {
                mapped.append(c);
                index++;
            } else {
                mapped.append('L').append(mapClass(descriptor.substring(index + 1, end))).append(';');
                index = end + 1;
            }
        }
        return mapped.toString();
    }

    // An inner class without an entry of its own follows its outer class.
    private static String lookup(Map<String, String> names, String name) {
        String found = names.get(name);
        if (found != null)
            return found;
        int inner = name.lastIndexOf('$');
        return inner == -1 ? name : lookup(names, name.substring(0, inner)) + name.substring(inner);
    }

    /** Reads the table line by line. It is a tiny v2 file made from Mojang's mappings and Fabric's intermediary. */
    static void readTable(Consumer<String> line) {
        try (var reader = new BufferedReader(new InputStreamReader(Names.class.getResourceAsStream("/moj_intermediary.tiny"), StandardCharsets.UTF_8))) {
            for (String next; (next = reader.readLine()) != null; )
                line.accept(next);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read moj_intermediary.tiny", e);
        }
    }
}
