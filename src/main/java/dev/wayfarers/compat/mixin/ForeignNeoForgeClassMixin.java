package dev.wayfarers.compat.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** Wayfarer's Compat's own NeoForge classes replace the copies Fabric mods bundle, see ForeignNeoForgeClasses. */
@Mixin(targets = {
    // Forge Config API Port
    "net.neoforged.fml.config.ConfigTracker",
    "net.neoforged.fml.config.ConfigWatcher",
    "net.neoforged.fml.config.IConfigSpec",
    "net.neoforged.fml.config.LoadedConfig",
    "net.neoforged.fml.config.ModConfig",
    "net.neoforged.fml.config.ModConfigs",
    "net.neoforged.neoforge.client.gui.ConfigurationScreen",
    "net.neoforged.neoforge.common.ModConfigSpec",
    "net.neoforged.neoforge.common.ModConfigSpec$BooleanValue",
    "net.neoforged.neoforge.common.ModConfigSpec$Builder",
    "net.neoforged.neoforge.common.ModConfigSpec$BuilderContext",
    "net.neoforged.neoforge.common.ModConfigSpec$ConfigValue",
    "net.neoforged.neoforge.common.ModConfigSpec$DoubleValue",
    "net.neoforged.neoforge.common.ModConfigSpec$EnumValue",
    "net.neoforged.neoforge.common.ModConfigSpec$IntValue",
    "net.neoforged.neoforge.common.ModConfigSpec$ListValueSpec",
    "net.neoforged.neoforge.common.ModConfigSpec$LongValue",
    "net.neoforged.neoforge.common.ModConfigSpec$RestartType",
    "net.neoforged.neoforge.common.ModConfigSpec$Range",
    "net.neoforged.neoforge.common.ModConfigSpec$ValueSpec",
    "net.neoforged.neoforge.common.TranslatableEnum",
    // NeoForge Data Pack Extensions
    "net.neoforged.neoforge.network.configuration.RegistryDataMapNegotiation",
    "net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload",
    "net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload$KnownDataMap",
    "net.neoforged.neoforge.network.payload.KnownRegistryDataMapsReplyPayload",
    "net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload",
    "net.neoforged.neoforge.registries.ClientRegistryManager",
    "net.neoforged.neoforge.registries.ClientRegistryManager$1MandatoryEntry",
    "net.neoforged.neoforge.registries.DataMapLoader",
    "net.neoforged.neoforge.registries.DataMapLoader$1WithSource",
    "net.neoforged.neoforge.registries.DataMapLoader$LoadResult",
    "net.neoforged.neoforge.registries.IRegistryExtension",
    "net.neoforged.neoforge.registries.RegistryManager",
    "net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType",
    "net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType$Builder",
    "net.neoforged.neoforge.registries.datamaps.DataMapEntry",
    "net.neoforged.neoforge.registries.datamaps.DataMapEntry$Removal",
    "net.neoforged.neoforge.registries.datamaps.DataMapFile",
    "net.neoforged.neoforge.registries.datamaps.DataMapType",
    "net.neoforged.neoforge.registries.datamaps.DataMapType$Builder",
    "net.neoforged.neoforge.registries.datamaps.DataMapValueMerger",
    "net.neoforged.neoforge.registries.datamaps.DataMapValueRemover$Default",
    "net.neoforged.neoforge.registries.datamaps.IWithData",
}, remap = false)
public interface ForeignNeoForgeClassMixin {
}
