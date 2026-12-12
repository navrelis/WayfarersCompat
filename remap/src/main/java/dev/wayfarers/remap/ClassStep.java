/*
 * Added by the Wayfarer's Compat project. Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import org.objectweb.asm.tree.ClassNode;

/** What the caller does to each class of a jar besides the renaming, and where it hears about what the renaming cannot do. */
public interface ClassStep {
    /** The class in Mojang names. In a {@code mixin} the names in annotations and the shadows are intermediary already. */
    void before(ClassNode node, boolean mixin);

    /** The class in intermediary names, as it will be written. */
    void after(ClassNode node);

    /** The jar holds something that is not converted, so a part of the mod may not work. */
    void unsupported(String what);
}
