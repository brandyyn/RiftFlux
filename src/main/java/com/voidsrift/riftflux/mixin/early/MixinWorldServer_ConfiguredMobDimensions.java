package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.spawning.ConfiguredMobSpawns;
import com.voidsrift.riftflux.spawning.HostileSpawnRules;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldServer.class)
public abstract class MixinWorldServer_ConfiguredMobDimensions {
    @Redirect(method = "spawnRandomCreature", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/WeightedRandom;getRandomItem(Ljava/util/Random;Ljava/util/Collection;)Lnet/minecraft/util/WeightedRandom$Item;"))
    private net.minecraft.util.WeightedRandom.Item riftflux$rollEligibleSpawns(
            java.util.Random random, java.util.Collection candidates,
            EnumCreatureType type, int x, int y, int z) {
        return ConfiguredMobSpawns.selectSpawn((WorldServer) (Object) this,
                (java.util.List<BiomeGenBase.SpawnListEntry>) candidates, x, y, z);
    }
    @Inject(method = "spawnRandomCreature", at = @At("RETURN"), cancellable = true)
    private void riftflux$filterConfiguredNaturalSpawn(
            EnumCreatureType creatureType,
            int x,
            int y,
            int z,
            CallbackInfoReturnable<BiomeGenBase.SpawnListEntry> cir
    ) {
        if (creatureType == EnumCreatureType.monster
                && !HostileSpawnRules.allowsNaturalHostileSpawning((WorldServer) (Object) this)) {
            cir.setReturnValue(null);
            return;
        }

        BiomeGenBase.SpawnListEntry entry = cir.getReturnValue();
        if (entry != null
                && !ConfiguredMobSpawns.allowsNaturalSpawn(
                        entry.entityClass,
                        (WorldServer) (Object) this,
                        x,
                        y,
                        z
                )) {
            cir.setReturnValue(null);
        }
    }
}
