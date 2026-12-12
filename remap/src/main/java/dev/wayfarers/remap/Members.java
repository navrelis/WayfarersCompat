/*
 * Added by the Wayfarer's Compat project. Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.util.HashMap;
import java.util.Map;

/** The field and method names of the table: Mojang class name -> (Mojang name + descriptor -> intermediary name). */
final class Members {
    final Map<String, Map<String, String>> fields = new HashMap<>();
    final Map<String, Map<String, String>> methods = new HashMap<>();

    Members() {
        String[] owner = new String[1];
        Names.readTable(line -> {
            String[] parts = line.split("\t");
            if (line.startsWith("c\t"))
                owner[0] = parts[1];
            else if (line.startsWith("\tf\t"))
                fields.computeIfAbsent(owner[0], k -> new HashMap<>()).put(parts[3] + parts[2], parts[4]);
            else if (line.startsWith("\tm\t"))
                methods.computeIfAbsent(owner[0], k -> new HashMap<>()).put(parts[3] + parts[2], parts[4]);
        });
    }
}
