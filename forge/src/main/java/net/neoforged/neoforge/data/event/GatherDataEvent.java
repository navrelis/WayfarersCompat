/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

/*
 * Changed by the Wayfarer's Compat project on 2026-12-12; see docs/CHANGES.md.
 * Based on NeoForge by NeoForged, as ported by KiltMC (see VENDORED.md). Licensed under the GNU LGPL 2.1.
 */

package net.neoforged.neoforge.data.event;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Wayfarer's Compat: never fired, there is no data generation. It exists so that a mod's listener class still loads.
 */
public class GatherDataEvent extends Event implements IModBusEvent {
    private final ModContainer modContainer;
    private final DataGenerator dataGenerator;
    private final ExistingFileHelper existingFileHelper;
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;

    private GatherDataEvent(ModContainer modContainer, DataGenerator dataGenerator, ExistingFileHelper existingFileHelper,
            CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this.modContainer = modContainer;
        this.dataGenerator = dataGenerator;
        this.existingFileHelper = existingFileHelper;
        this.lookupProvider = lookupProvider;
    }

    public ModContainer getModContainer() {
        return this.modContainer;
    }

    public DataGenerator getGenerator() {
        return this.dataGenerator;
    }

    public ExistingFileHelper getExistingFileHelper() {
        return this.existingFileHelper;
    }

    public CompletableFuture<HolderLookup.Provider> getLookupProvider() {
        return this.lookupProvider;
    }

    public boolean includeServer() {
        return false;
    }

    public boolean includeClient() {
        return false;
    }

    public boolean includeDev() {
        return false;
    }

    public boolean includeReports() {
        return false;
    }
}
