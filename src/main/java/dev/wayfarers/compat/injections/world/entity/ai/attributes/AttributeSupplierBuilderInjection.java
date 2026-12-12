/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.entity.ai.attributes;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import dev.wayfarers.compat.mixin.AttributeSupplierAccessor;
import dev.wayfarers.compat.mixin.AttributeSupplierBuilderAccessor;
import dev.wayfarers.compat.processor.FabricInjectedInterface;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

@FabricInjectedInterface(AttributeSupplier.Builder.class)
public interface AttributeSupplierBuilderInjection {
    static AttributeSupplier.Builder create(AttributeSupplier attributeMap) {
        var builder = new AttributeSupplier.Builder();
        ((AttributeSupplierBuilderAccessor) builder).getBuilder().putAll(((AttributeSupplierAccessor) attributeMap).getInstances());

        return builder;
    }

    default void combine(AttributeSupplier.Builder other) {
        throw WayfarersCompatHelper.createMixinException(AttributeSupplierBuilderInjection.class, "combine");
    }

    default boolean hasAttribute(Holder<Attribute> attribute) {
        throw WayfarersCompatHelper.createMixinException(AttributeSupplierBuilderInjection.class, "hasAttribute");
    }
}
