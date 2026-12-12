/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat;

import com.bawnorton.mixinsquared.MixinSquaredBootstrap;
import com.bawnorton.mixinsquared.ext.ExtensionRegistrar;
import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import fr.catcore.cursedmixinextensions.CursedMixinExtensions;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import dev.wayfarers.compat.helpers.mixin.MixinExtensionHelper;
import dev.wayfarers.compat.loader.EarlyClassPath;
import dev.wayfarers.compat.loader.asm.EnumExtensionLoader;
import dev.wayfarers.compat.loader.mixin.modifications.WayfarersCompatMixinModifier;

import java.util.List;
import java.util.Set;

public class WayfarersCompatMixinPlugin implements IMixinConfigPlugin {
    private String mixinPackage;

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPackage = mixinPackage;

        // Wayfarer's Compat: before any config's mixin targets are read, see EarlyClassPath.
        EarlyClassPath.INSTANCE.add();

        MixinExtrasBootstrap.init();

        ExtensionRegistrar.register(new WayfarersCompatMixinModifier());

        // MixinSquared, for our @TargetHandler hooks; its Fabric jar registers our canceller from fabric.mod.json.
        MixinSquaredBootstrap.init();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(mixinPackage)) {
            return true;
        }

        return MixinConditions.test(mixinClassName);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        MixinExtensionHelper.preApply(targetClassName, targetClass, mixinClassName, mixinInfo);
        EnumExtensionLoader.INSTANCE.preApplyEnum(targetClass, mixinInfo.getClassNode(0));
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        MixinExtensionHelper.postApply(targetClassName, targetClass, mixinClassName, mixinInfo);
        EnumExtensionLoader.INSTANCE.postApplyEnum(targetClass, mixinInfo.getClassNode(0));
        CursedMixinExtensions.postApply(targetClass);
    }
}
