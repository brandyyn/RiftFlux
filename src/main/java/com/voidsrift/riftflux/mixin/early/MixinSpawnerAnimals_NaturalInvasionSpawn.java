package com.voidsrift.riftflux.mixin.early;

import invmod.common.mod_Invasion;
import java.util.HashMap;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpawnerAnimals.class)
public abstract class MixinSpawnerAnimals_NaturalInvasionSpawn {
    @Shadow
    private HashMap eligibleChunksForSpawning;

    @Inject(method = "findChunksForSpawning", at = @At("RETURN"), remap = false)
    private void riftflux$spawnNaturalInvasionMobs(
            WorldServer world,
            boolean hostile,
            boolean peaceful,
            boolean animals,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (hostile) {
            mod_Invasion.spawnNaturalNightMobs(world, this.eligibleChunksForSpawning);
        }
    }
}
