/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.entity.ai.village.poi;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.GameData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Mixin(PoiTypes.class)
public abstract class PoiTypesInject {
    @Unique
    private static final Map<BlockState, Holder<PoiType>> wayfarerscompat$forgeTypeByState = GameData.getBlockStatePointOfInterestTypeMap();

    @ModifyReturnValue(method = "forState", at = @At("RETURN"))
    private static Optional<Holder<PoiType>> wayfarerscompat$tryGetByForge(Optional<Holder<PoiType>> original, BlockState state) {
        return original.or(() -> Optional.ofNullable(wayfarerscompat$forgeTypeByState.get(state)));
    }
}
