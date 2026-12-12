/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.gui.components;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface AbstractWidgetInjection {
    int UNSET_FG_COLOR = -1;

    default int getFGColor() {
        throw WayfarersCompatHelper.createMixinException(AbstractWidgetInjection.class, "getFGColor");
    }

}
