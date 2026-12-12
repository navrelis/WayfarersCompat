/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.resources.language;

import net.minecraft.client.resources.language.LanguageManager;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.Locale;

@FabricInjectedInterface(LanguageManager.class)
public interface LanguageManagerInjection {
    default Locale getJavaLocale() {
        throw WayfarersCompatHelper.createMixinException(LanguageManagerInjection.class, "getJavaLocale");
    }
}
