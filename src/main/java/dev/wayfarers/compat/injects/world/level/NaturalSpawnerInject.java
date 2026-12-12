// TRACKED HASH: 463588f2acf28725b91608efe6c2270022c2dde9
/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.injects.world.level;

import net.minecraft.world.entity.EntityType;
import dev.wayfarers.compat.hook.SpawnLists;
import dev.wayfarers.compat.hook.Scope;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.neoforged.neoforge.event.EventHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerInject {

    @ModifyExpressionValue(method = "mobsAt", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/NetherFortressStructure;FORTRESS_ENEMIES:Lnet/minecraft/util/random/WeightedRandomList;"))
    private static WeightedRandomList<MobSpawnSettings.SpawnerData> wayfarerscompat$tryUseNeoMonsterSpawns(WeightedRandomList<MobSpawnSettings.SpawnerData> original, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) MobCategory category, @Local(argsOnly = true) BlockPos pos) {
        // Wayfarer's Compat: vanilla's list, plus what NeoForge mods added to the fortress through the structure registry
        var monsterSpawns = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .getOrThrow(BuiltinStructures.FORTRESS)
            .spawnOverrides()
            .get(MobCategory.MONSTER);
        var spawns = original;

        if (monsterSpawns != null) {
            var all = SpawnLists.addScoped(original.unwrap(), monsterSpawns.spawns().unwrap(), data -> Scope.isNeoObject(EntityType.getKey(data.type)));
            if (all != original.unwrap()) {
                spawns = WeightedRandomList.create(all);
            }
        }

        return EventHooks.getPotentialSpawns(level, category, pos, spawns);
    }
}