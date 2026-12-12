/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injections.world.item.alchemy;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import net.neoforged.neoforge.common.brewing.BrewingRecipeRegistry;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.Ingredient;

public interface PotionBrewingInjection {
    AtomicReference<RegistryAccess> wayfarerscompat$registryAccess = new AtomicReference<>(RegistryAccess.EMPTY);

    static PotionBrewing bootstrap(FeatureFlagSet enabledFeatures, RegistryAccess registryAccess) {
        wayfarerscompat$registryAccess.set(registryAccess);
        return PotionBrewing.bootstrap(enabledFeatures);
    }

    default boolean isInput(ItemStack stack) {
        throw WayfarersCompatHelper.createMixinException(PotionBrewingInjection.class, "isInput");
    }

    default List<IBrewingRecipe> neoforge$getRecipes() {
        throw WayfarersCompatHelper.createMixinException(PotionBrewingInjection.class, "getRecipes");
    }

    default void wayfarerscompat$setBrewingRegistry(BrewingRecipeRegistry registry) {
        throw WayfarersCompatHelper.createMixinException(PotionBrewingInjection.class, "wayfarerscompat$setBrewingRegistry");
    }

    interface BuilderInjection {
        default void addRecipe(Ingredient input, Ingredient ingredient, ItemStack output) {
            throw WayfarersCompatHelper.createMixinException(BuilderInjection.class, "addRecipe");
        }

        default void addRecipe(IBrewingRecipe recipe) {
            throw WayfarersCompatHelper.createMixinException(BuilderInjection.class, "addRecipe");
        }
    }
}
