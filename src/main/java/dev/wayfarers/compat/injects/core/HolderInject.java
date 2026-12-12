// TRACKED HASH: ea9681f393c5ebdcf5011d9367e1033462ba9c4c
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.core;

import org.spongepowered.asm.mixin.Unique;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.extensions.IHolderExtension;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import dev.wayfarers.compat.injections.core.HolderLookupInjection;

import java.util.stream.Stream;

@Mixin(Holder.class)
public interface HolderInject<T> extends IHolderExtension<T> {
    @Shadow boolean is(TagKey<T> resourceKey);
    @Shadow Stream<TagKey<T>> tags();
    @Shadow T value();

    @Mixin(Holder.Reference.class)
    abstract class ReferenceInject<T> implements IHolderExtension<T> {
        @Shadow @Nullable private ResourceKey<T> key;
        @Shadow public abstract ResourceKey<T> key();
        @Shadow @Final private HolderOwner<T> owner;

        @Intrinsic
        @Override
        public <T1> @Nullable T1 getData(DataMapType<T, T1> type) {
            if (owner instanceof HolderLookup.RegistryLookup<T> lookup)
                return ((HolderLookupInjection.RegistryLookupInjection<T>) lookup).getData(type, this.key());

            return null;
        }

        @Intrinsic
        @Override
        public @Nullable ResourceKey<T> getKey() {
            return this.key;
        }

        @Unique private boolean wayfarerscompat$identityHashed;

        // Wayfarer's Compat: an unbound holder hashes by identity as in vanilla, and keeps that hash once a key is bound
        @Intrinsic
        @Override
        public int hashCode() {
            if (this.wayfarerscompat$identityHashed || this.key == null) {
                this.wayfarerscompat$identityHashed = true;
                return System.identityHashCode(this);
            }
            return this.key.hashCode();
        }

        @Intrinsic
        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;

            // Wayfarer's Compat: Neo's key equality exists for DeferredHolder interop. A Holder.Reference subclass is another
            // mod's own holder (Puffish Attributes' alias wrapper, Puzzles Lib's LazyHolder) written for vanilla
            // identity; equating it with the registry's Reference made Fabric's registry sync (a HashBiMap of
            // id -> holder) reject the alias as a duplicate value, so every client failed to join a server.
            if (obj instanceof Holder.Reference<?> && (obj.getClass() != Holder.Reference.class || ((Object) this).getClass() != Holder.Reference.class))
                return false;

            return this.key != null && obj instanceof Holder<?> h && h.kind() == Holder.Kind.REFERENCE && ((IHolderExtension<T>) h).getKey() == this.key;
        }

        @Intrinsic
        @Override
        public HolderLookup.@Nullable RegistryLookup<T> unwrapLookup() {
            return this.owner instanceof HolderLookup.RegistryLookup<T> rl ? rl : null;
        }
    }
}