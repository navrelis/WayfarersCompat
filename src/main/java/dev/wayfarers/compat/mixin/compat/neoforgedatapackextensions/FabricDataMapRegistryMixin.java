package dev.wayfarers.compat.mixin.compat.neoforgedatapackextensions;

import net.minecraft.core.Holder;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.IWithData;
import dev.wayfarers.compat.helpers.ForeignDataMapTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Routes the library's public API to Wayfarer's Compat's NeoForge data maps, see NeoForgeDataPackExtensionsFabricMixin. */
@Pseudo
@Mixin(targets = "fuzs.neoforgedatapackextensions.fabric.impl.services.FabricDataMapRegistry", remap = false)
public class FabricDataMapRegistryMixin {
    @Redirect(method = "register(Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)Lfuzs/neoforgedatapackextensions/api/v1/DataMapToken;",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/registries/RegistryManager;registerDataMap(Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)V"), require = 1)
    private void wayfarerscompat$register(DataMapType<?, ?> type) {
        ForeignDataMapTypes.register(type);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Redirect(method = "getData", at = @At(value = "INVOKE", target = "neoforgedatapackextensions$getData(Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)Ljava/lang/Object;"), require = 1)
    private Object wayfarerscompat$getData(Holder<?> holder, DataMapType<?, ?> type) {
        return ((IWithData) holder).getData((DataMapType) type);
    }
}
