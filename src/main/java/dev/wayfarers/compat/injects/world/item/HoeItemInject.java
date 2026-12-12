/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.item;

import net.neoforged.neoforge.event.level.BlockEvent;
import dev.wayfarers.compat.hook.Scope;
import dev.wayfarers.compat.hook.EventGate;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

@Mixin(HoeItem.class)
public abstract class HoeItemInject extends DiggerItem {
    public HoeItemInject(Tier tier, TagKey<Block> blocks, Properties properties) {
        super(tier, blocks, properties);
    }

    @Shadow public static Consumer<UseOnContext> changeIntoState(BlockState state) {
        throw new IllegalStateException();
    }

    @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0))
    private <K, V> V wayfarerscompat$tryGetForgeTillable(Map<K, V> instance, Object o, Operation<V> original, @Local Level level, @Local BlockPos pos, @Local(argsOnly = true) UseOnContext context) {
        var state = level.getBlockState(pos);
        // NeoForge's hardcoded results would replace Fabric's TillableBlockRegistry entries and skip vanilla's face check
        if (!EventGate.has(BlockEvent.BlockToolModificationEvent.class) && !Scope.isNeoObject(state.getBlock()))
            return original.call(instance, o);

        var modifiedState = state.getToolModifiedState(context, ItemAbilities.HOE_TILL, false);

        return modifiedState == null ? original.call(instance, o) : (V) Pair.<Predicate<UseOnContext>, Consumer<UseOnContext>>of(ctx -> true, changeIntoState(modifiedState));
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility toolAction) {
        return ItemAbilities.DEFAULT_HOE_ACTIONS.contains(toolAction);
    }
}
