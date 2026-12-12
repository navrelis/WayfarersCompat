/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import dev.wayfarers.compat.mixin.CreativeModeTabAccessor;
import dev.wayfarers.compat.mixin.world.item.CreativeModeTabBuilderAccessor;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;

public interface CreativeModeTabInjection {
    static CreativeModeTab create(CreativeModeTab.Builder builder) {
        var tab = CreativeModeTabAccessor.createCreativeModeTab(((CreativeModeTabBuilderAccessor) builder).getRow(), ((CreativeModeTabBuilderAccessor) builder).getColumn(), ((CreativeModeTabBuilderAccessor) builder).getType(), ((CreativeModeTabBuilderAccessor) builder).getDisplayName(), ((CreativeModeTabBuilderAccessor) builder).getIconGenerator(), ((CreativeModeTabBuilderAccessor) builder).getDisplayItemsGenerator());
        tab.wayfarerscompat$assignValues(builder);

        return tab;
    }

    static CreativeModeTab.Builder builder() {
        return new CreativeModeTab.Builder(CreativeModeTab.Row.TOP, 0);
    }

    // Helper method for both create() here and <init> in the mixin
    default void wayfarerscompat$assignValues(CreativeModeTab.Builder builder) {}
    default void wayfarerscompat$setScrollerSprite(ResourceLocation location) {}

    default ResourceLocation getScrollerSprite() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "getScrollerSprite");
    }

    default boolean hasSearchBar() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "hasSearchBar");
    }

    default int getSearchBarWidth() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "getSearchBarWidth");
    }

    default ResourceLocation getTabsImage() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "getTabsImage");
    }

    default int getLabelColor() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "getLabelColor");
    }

    default int getSlotColor() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "");
    }

    default List<ResourceLocation> wayfarerscompat$getTabsBefore() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "wayfarerscompat$getTabsBefore");
    }

    default List<ResourceLocation> wayfarerscompat$getTabsAfter() {
        throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.class, "wayfarerscompat$getTabsAfter");
    }

    interface BuilderInjection {
        default CreativeModeTab.Builder withScrollBarSpriteLocation(ResourceLocation location) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withScrollBarSpriteLocation");
        }

        default CreativeModeTab.Builder withSearchBar() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withSearchBar");
        }

        default CreativeModeTab.Builder withSearchBar(int searchBarWidth) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withSearchBar");
        }

        default CreativeModeTab.Builder withTabsImage(ResourceLocation tabsImage) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withTabsImage");
        }

        default CreativeModeTab.Builder withLabelColor(int labelColor) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withLabelColor");
        }

        default CreativeModeTab.Builder withSlotColor(int slotColor) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withSlotColor");
        }

        default CreativeModeTab.Builder withTabFactory(Function<CreativeModeTab.Builder, CreativeModeTab> factory) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withTabFactory");
        }

        default CreativeModeTab.Builder withTabsBefore(ResourceKey<CreativeModeTab>... tabs) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withTabsBefore");
        }

        default CreativeModeTab.Builder withTabsAfter(ResourceKey<CreativeModeTab>... tabs) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withTabsAfter");
        }

        default CreativeModeTab.Builder withTabsBefore(ResourceLocation... tabs) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withTabsBefore");
        }

        default CreativeModeTab.Builder withTabsAfter(ResourceLocation... tabs) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "withTabsAfter");
        }

        default CreativeModeTab.Builder displayItems(Collection<? extends Holder<? extends ItemLike>> collection) {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "displayItems");
        }

        default boolean wayfarerscompat$hasSearchBar() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$hasSearchBar");
        }

        default int wayfarerscompat$searchBarWidth() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$searchBarWidth");
        }

        default ResourceLocation wayfarerscompat$getTabsImage() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$getTabsImage");
        }

        default int wayfarerscompat$labelColor() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$labelColor");
        }

        default int wayfarerscompat$slotColor() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$slotColor");
        }

        default Function<CreativeModeTab.Builder, CreativeModeTab> wayfarerscompat$getTabFactory() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$getTabFactory");
        }

        default List<ResourceLocation> wayfarerscompat$getTabsBefore() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$getTabsBefore");
        }

        default List<ResourceLocation> wayfarerscompat$getTabsAfter() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$getTabsAfter");
        }

        default ResourceLocation wayfarerscompat$scrollerSpriteLocation() {
            throw WayfarersCompatHelper.createMixinException(CreativeModeTabInjection.BuilderInjection.class, "wayfarerscompat$scrollerSpriteLocation");
        }
    }
}
