<!-- Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md. -->
<!-- Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1. -->

# Wayfarer's Compat Compatibility Modules
This folder contains the compatibility layers Wayfarer's Compat 1.0.0 keeps. The bridges for Forge Energy,
Trinkets, other Forge mods, Create and most other Fabric mods were removed: they served mods that are
not targets of Wayfarer's Compat 1.0.0.

## Supported Bridges
| Mods                                                                                | Bridge                                            |
|-------------------------------------------------------------------------------------|---------------------------------------------------|
| NeoForge `ModConfigSpec` users (Cataclysm, Curios), Forge Config API Port (Fabric)  | Wayfarer's Compat: NeoForge Config API (`forge-config-api`) |
| Sophisticated Core (Fabric port), run as a Fabric mod                              | Wayfarer's Compat: Fabric Mods Compat (`fabric-compats`)    |
