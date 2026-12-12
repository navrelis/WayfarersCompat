/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.item;

import dev.wayfarers.compat.hook.Scope;
import dev.wayfarers.compat.hook.NeoFluids;
import java.util.Optional;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.common.extensions.IBucketPickupExtension;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import dev.wayfarers.compat.injections.world.item.BucketItemInjection;
import dev.wayfarers.compat.util.WayfarersCompatHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(BucketItem.class)
public abstract class BucketItemInject extends Item implements BucketItemInjection {
    // Wayfarer's Compat: canBlockContainFluid is protected, so ofDeclared: Class.getMethod (what hasMethodOverride uses) only finds public methods
    //  and would never see an override. Both injectors below run on every bucket use, so resolve the check only once.
    @Unique private static final WayfarersCompatHelper.MethodOverrideCheck wayfarerscompat$CAN_BLOCK_CONTAIN_FLUID_OVERRIDE = WayfarersCompatHelper.MethodOverrideCheck.ofDeclared(BucketItem.class, "canBlockContainFluid", Player.class, Level.class, BlockPos.class, BlockState.class);

    @Shadow public Fluid content;
    @Shadow public abstract boolean emptyContents(@Nullable Player player, Level level, BlockPos pos, @Nullable BlockHitResult result);

    public BucketItemInject(Properties properties) {
        super(properties);
    }

    @WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BucketPickup;getPickupSound()Ljava/util/Optional;"))
    private Optional<SoundEvent> wayfarerscompat$tryUseStateAwarePickupSound(BucketPickup instance, Operation<Optional<SoundEvent>> original, @Local BlockState state) {
        if (WayfarersCompatHelper.INSTANCE.hasMethodOverride(instance.getClass(), IBucketPickupExtension.class, "getPickupSound", BlockState.class)) {
            return instance.getPickupSound(state);
        }

        return original.call(instance);
    }

    @Definition(id = "blockState", local = @Local(type = BlockState.class))
    @Definition(id = "getBlock", method = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;")
    @Definition(id = "LiquidBlockContainer", type = LiquidBlockContainer.class)
    @Expression("blockState.getBlock() instanceof LiquidBlockContainer")
    @ModifyExpressionValue(method = "use", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean wayfarerscompat$tryCheckContainsFluid(boolean original, @Local(argsOnly = true) Player player, @Local(argsOnly = true) Level level, @Local(ordinal = 0) BlockPos pos, @Local BlockState state) {
        if (wayfarerscompat$CAN_BLOCK_CONTAIN_FLUID_OVERRIDE.test(this.getClass())) {
            return this.canBlockContainFluid(player, level, pos, state);
        }

        return original;
    }

    @Definition(id = "content", field = "Lnet/minecraft/world/item/BucketItem;content:Lnet/minecraft/world/level/material/Fluid;")
    @Definition(id = "WATER", field = "Lnet/minecraft/world/level/material/Fluids;WATER:Lnet/minecraft/world/level/material/FlowingFluid;")
    @Expression("this.content == WATER")
    @ModifyExpressionValue(method = "use", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean wayfarerscompat$tryUseAlternativeFluidCheck(boolean original, @Local(argsOnly = true) Player player, @Local(argsOnly = true) Level level, @Local(ordinal = 0) BlockPos pos, @Local BlockState state) {
        if (wayfarerscompat$CAN_BLOCK_CONTAIN_FLUID_OVERRIDE.test(this.getClass())) {
            return true;
        }

        // vanilla places a non-water fluid next to such a block; only NeoForge content goes into it
        if (original || !(NeoFluids.isNeo(this.content.defaultFluidState()) || Scope.isNeoObject(state.getBlock())))
            return original;

        return ((LiquidBlockContainer) state.getBlock()).canPlaceLiquid(player, level, pos, state, this.content);
    }

    @Override
    public boolean emptyContents(@Nullable Player player, Level level, BlockPos pos, @Nullable BlockHitResult result, @Nullable ItemStack container) {
        return this.emptyContents(player, level, pos, result);
    }

    protected boolean canBlockContainFluid(@Nullable Player player, Level level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof LiquidBlockContainer && ((LiquidBlockContainer) state.getBlock()).canPlaceLiquid(player, level, pos, state, this.content);
    }
}
