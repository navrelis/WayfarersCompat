/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.client.multiplayer;

import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import java.util.List;

public interface SessionSearchTreesInjection {
    default void updateCreativeTags(List<ItemStack> items, SessionSearchTrees.Key key) {
        throw WayfarersCompatHelper.createMixinException(SessionSearchTreesInjection.class, "updateCreativeTags");
    }

    default SearchTree<ItemStack> creativeTagSearch(SessionSearchTrees.Key key) {
        throw WayfarersCompatHelper.createMixinException(SessionSearchTreesInjection.class, "creativeTagSearch");
    }

    default void updateCreativeTooltips(HolderLookup.Provider provider, List<ItemStack> items, SessionSearchTrees.Key key) {
        throw WayfarersCompatHelper.createMixinException(SessionSearchTreesInjection.class, "updateCreativeTooltips");
    }

    default SearchTree<ItemStack> creativeNameSearch(SessionSearchTrees.Key key) {
        throw WayfarersCompatHelper.createMixinException(SessionSearchTreesInjection.class, "creativeNameSearch");
    }
}
