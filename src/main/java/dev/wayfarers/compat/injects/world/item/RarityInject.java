// TRACKED HASH: ad9e0035fc910cb9d79f74951b83b361e6bd1ba9
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.wayfarers.compat.helpers.mixin.CreateInitializer;
import dev.wayfarers.compat.helpers.mixin.CreateStatic;
import dev.wayfarers.compat.injections.world.item.RarityInjection;

import java.util.function.UnaryOperator;

@IndexedEnum
@NamedEnum(1)
@NetworkedEnum(NetworkedEnum.NetworkCheck.BIDIRECTIONAL)
@Mixin(Rarity.class)
public class RarityInject implements RarityInjection, IExtensibleEnum {
    private UnaryOperator<Style> styleModifier;

    @Unique
    private boolean wayfarerscompat$hasCustomStyleModifier;

    RarityInject(String fieldName, int ordinal, int id, String name, ChatFormatting color) {}

    @Inject(method = "<init>(Ljava/lang/String;IILjava/lang/String;Lnet/minecraft/ChatFormatting;)V", at = @At("RETURN"))
    public void wayfarerscompat$setupDefaultStyleModifier(String string, int i, int id, String name, ChatFormatting color, CallbackInfo ci) {
        this.styleModifier = style -> style.withColor(color);
        this.wayfarerscompat$hasCustomStyleModifier = false;
    }

    @CreateInitializer
    RarityInject(String fieldName, int ordinal, int id, String name, UnaryOperator<Style> styleModifier) {
        this(fieldName, ordinal, id, name, ChatFormatting.BLACK);
        this.styleModifier = styleModifier;
        this.wayfarerscompat$hasCustomStyleModifier = true;
    }

    @Override
    public UnaryOperator<Style> getStyleModifier() {
        return styleModifier;
    }

    @Override
    public boolean wayfarerscompat$hasCustomStyleModifier() {
        return wayfarerscompat$hasCustomStyleModifier;
    }

    @CreateStatic
    private static ExtensionInfo getExtensionInfo() {
        return ExtensionInfo.nonExtended(Rarity.class);
    }
}
