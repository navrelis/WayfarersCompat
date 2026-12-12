/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.blaze3d.pipeline;

import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface RenderTargetInjection {
    default void enableStencil() {
        throw WayfarersCompatHelper.createMixinException(RenderTargetInjection.class, "enableStencil");
    }

    default boolean isStencilEnabled() {
        throw WayfarersCompatHelper.createMixinException(RenderTargetInjection.class, "isStencilEnabled");
    }
}
