/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.texture;

import io.github.fabricators_of_create.porting_lib.extensions.client.AbstractTextureExtension;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface AbstractTextureInjection extends AbstractTextureExtension {
    default void setBlurMipmap(boolean blur, boolean mipmap) {
        throw WayfarersCompatHelper.createMixinException(AbstractTextureInjection.class, "setBlurMipmap");
    }

    default void restoreLastBlurMipmap() {
        throw WayfarersCompatHelper.createMixinException(AbstractTextureInjection.class, "restoreLastBlurMipmap");
    }
}
