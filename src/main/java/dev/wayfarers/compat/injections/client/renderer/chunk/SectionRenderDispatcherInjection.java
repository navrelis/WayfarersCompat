/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.renderer.chunk;

import java.util.List;

import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

public interface SectionRenderDispatcherInjection {
    interface RenderSectionInjection {
        interface RebuildTaskInjection {
            default void wayfarerscompat$setAdditionalRenderers(List<AddSectionGeometryEvent.AdditionalSectionRenderer> renderers) {
                throw WayfarersCompatHelper.createMixinException(RebuildTaskInjection.class, "wayfarerscompat$setAdditionalRenderers");
            }
        }
    }
}
