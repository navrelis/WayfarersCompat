/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public interface RecipeTypeInjection {
    static <T extends Recipe<?>> RecipeType<T> simple(ResourceLocation name) {
        var serialized = name.toString();

        return new RecipeType<T>() {
            @Override
            public String toString() {
                return serialized;
            }
        };
    }
}
