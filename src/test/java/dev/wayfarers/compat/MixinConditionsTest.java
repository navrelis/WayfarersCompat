/*
 * Added by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MixinConditionsTest {
    private static final List<String> CONFIGS = List.of(
            "src/main/resources/wayfarers_compat.mixins.json",
            "src/main/resources/wayfarers_compat_neo_injects.mixins.json",
            "src/main/resources/wayfarers_compat_neo_modifications.mixins.json",
            "compat/fabric-compats/src/main/resources/wayfarers_compat_fabric_compats.mixins.json",
            "compat/forge-config-api/src/main/resources/wayfarers_compat_neo_config_compat.mixins.json"
    );

    /** The conditions of the former mixinconstraints annotations. */
    private static Map<String, String> expected() {
        var expected = new TreeMap<String, String>();
        var mixin = "dev.wayfarers.compat.mixin.";
        var compat = mixin + "compat.";
        var client = "dev.wayfarers.compat.injects.client.";
        var fabric = "dev.wayfarers.compat.compat.fabric.mixin.sophisticatedcore.";

        expected.put(mixin + "WorldSliceAccessor", "sodium");
        expected.put(compat + "accessories_compat_layer.CuriosEntityManagerOrderMixin", "accessories_compat_layer");
        expected.put(compat + "astral_dimension.FieryCowRendererMixin", "astral_dimension");
        expected.put(compat + "iris.HumanoidArmorLayerMixin", "iris");

        for (var name : List.of("FabricDataMapRegistryMixin", "NeoForgeDataPackExtensionsFabricClientMixin", "NeoForgeDataPackExtensionsFabricMixin"))
            expected.put(compat + "neoforgedatapackextensions." + name, "neoforgedatapackextensions");

        for (var name : List.of("NitrogenDataMapAttributeMixin", "NitrogenKeyMappingMixin", "NitrogenNeoForgeIdsMixin"))
            expected.put(compat + "nitrogen." + name, "nitrogen_internals");

        for (var name : List.of("AuxiliaryLightManagerMixin", "FabricBlockAccessMixin", "FabricModelAccessMixin", "ItemRendererMixin", "LevelSliceMixin", "ModelDataMixin"))
            expected.put(compat + "sodium." + name, "sodium");

        // Former method annotations, their methods are now in mixins of their own.
        expected.put(client + "renderer.block.ModelBlockRendererSodiumInject", "sodium <=0.6.0");
        expected.put(client + "resources.model.MultiPartBakedModelNoSodiumInject", "!sodium");
        expected.put(client + "resources.model.MultiPartBakedModelSodiumInject", "sodium >=0.6.0");

        for (var name : List.of("IForgeBlockMixin", "IForgeBlockStateMixin", "IForgeItemMixin", "IForgeItemStackMixin"))
            expected.put(fabric + name, "sophisticatedcore");

        expected.put("dev.wayfarers.compat.compat.neoconfig.mixin.ModConfigMixin", "forgeconfigapiport");

        return expected;
    }

    private static List<String> mixins() throws IOException {
        var mixins = new ArrayList<String>();

        for (var config : CONFIGS) {
            var json = JsonParser.parseString(Files.readString(Path.of(config))).getAsJsonObject();

            for (var side : List.of("mixins", "client", "server")) {
                if (json.has(side))
                    json.getAsJsonArray(side).forEach(name -> mixins.add(json.get("package").getAsString() + "." + name.getAsString()));
            }
        }

        return mixins;
    }

    @Test
    public void everyCompatMixinHasACondition() throws IOException {
        var missing = mixins().stream().filter(name -> name.startsWith("dev.wayfarers.compat.mixin.compat.") || name.startsWith("dev.wayfarers.compat.compat."))
                .filter(name -> MixinConditions.find(name) == null).toList();

        assertEquals(List.of(), missing);
    }

    @Test
    public void conditionsAreTheFormerOnes() throws IOException {
        var actual = new TreeMap<String, String>();

        for (var name : mixins()) {
            var condition = MixinConditions.find(name);

            if (condition != null && condition.mod() != null)
                actual.put(name, (condition.absent() ? "!" : "") + condition.mod() + (condition.version() == null ? "" : " " + condition.version()));
        }

        assertEquals(expected(), actual);
    }
}
