/*
 * Added by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

import java.util.LinkedHashMap;
import java.util.Map;

/** Which mixins of all Wayfarer's Compat mixin configs only apply with (or without) another mod. */
public final class MixinConditions {
    /** @param mod null = always applies; @param version a Fabric version predicate, or null for any version. */
    public record Condition(String mod, String version, boolean absent) {
        boolean test() {
            if (mod == null)
                return true;

            var container = FabricLoader.getInstance().getModContainer(mod);
            var matches = container.isPresent();

            if (matches && version != null) {
                try {
                    matches = VersionPredicate.parse(version).test(container.get().getMetadata().getVersion());
                } catch (VersionParsingException e) {
                    throw new IllegalStateException(e);
                }
            }

            return matches != absent;
        }
    }

    /** Keys are mixin class names; a key that ends with a dot covers its whole package. */
    public static final Map<String, Condition> TABLE = new LinkedHashMap<>();

    static {
        var mixin = "dev.wayfarers.compat.mixin.";
        var compat = mixin + "compat.";
        var injects = "dev.wayfarers.compat.injects.client.";

        loaded(mixin + "WorldSliceAccessor", "sodium");
        loaded(compat + "accessories_compat_layer.", "accessories_compat_layer");
        loaded(compat + "astral_dimension.", "astral_dimension");
        loaded(compat + "iris.", "iris");
        loaded(compat + "neoforgedatapackextensions.", "neoforgedatapackextensions");
        loaded(compat + "nitrogen.", "nitrogen_internals");
        loaded(compat + "sodium.", "sodium");
        // Fabric API and Porting Lib are always there.
        always(compat + "fabric_api.");
        always(compat + "porting_lib.");

        TABLE.put(injects + "renderer.block.ModelBlockRendererSodiumInject", new Condition("sodium", "<=0.6.0", false));
        TABLE.put(injects + "resources.model.MultiPartBakedModelNoSodiumInject", new Condition("sodium", null, true));
        TABLE.put(injects + "resources.model.MultiPartBakedModelSodiumInject", new Condition("sodium", ">=0.6.0", false));

        loaded("dev.wayfarers.compat.compat.fabric.mixin.sophisticatedcore.", "sophisticatedcore");
        loaded("dev.wayfarers.compat.compat.neoconfig.mixin.ModConfigMixin", "forgeconfigapiport");
    }

    private static void loaded(String key, String mod) {
        TABLE.put(key, new Condition(mod, null, false));
    }

    private static void always(String key) {
        TABLE.put(key, new Condition(null, null, false));
    }

    /** The condition of the mixin, or null if it has none. */
    public static Condition find(String mixinClassName) {
        for (var entry : TABLE.entrySet()) {
            var key = entry.getKey();

            if (key.endsWith(".") ? mixinClassName.startsWith(key) : mixinClassName.equals(key))
                return entry.getValue();
        }

        return null;
    }

    public static boolean test(String mixinClassName) {
        var condition = find(mixinClassName);
        return condition == null || condition.test();
    }
}
