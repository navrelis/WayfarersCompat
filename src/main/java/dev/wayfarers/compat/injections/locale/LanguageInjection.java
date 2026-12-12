/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.locale;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public interface LanguageInjection {
    ThreadLocal<Map<String, Component>> wayfarerscompat$componentMap = ThreadLocal.withInitial(HashMap::new);
    ThreadLocal<BiConsumer<String, Component>> wayfarerscompat$componentOutput = new ThreadLocal<>();

    static void loadFromJson(InputStream stream, BiConsumer<String, String> output, BiConsumer<String, Component> componentOutput) {
        wayfarerscompat$componentOutput.set(componentOutput);
        Language.loadFromJson(stream, output);
        wayfarerscompat$componentOutput.remove();
    }

    default Map<String, String> getLanguageData() {
        throw WayfarersCompatHelper.createMixinException(LanguageInjection.class, "getLanguageData");
    }

    default @Nullable Component getComponent(String key) {
        throw WayfarersCompatHelper.createMixinException(LanguageInjection.class, "getComponent");
    }
}
