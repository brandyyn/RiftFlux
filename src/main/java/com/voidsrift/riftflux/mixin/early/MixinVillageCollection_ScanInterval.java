package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.village.VillageCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code VillageDoorScanInterval}: vanilla takes one queued villager position and scans for doors around it every
 * tick. Take one every N ticks instead. Villagers queue their position every 70-119 ticks and doors expire after 1200
 * ticks without a scan, so small intervals keep villages intact; the queue holds 65 positions, and positions offered
 * while it is full are dropped, as in vanilla. Registered only for intervals above 1.
 */
@Mixin(VillageCollection.class)
public abstract class MixinVillageCollection_ScanInterval {
    @Shadow private int tickCounter;

    @Shadow
    private void dropOldestVillagerPosition() {
        throw new AssertionError();
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/village/VillageCollection;dropOldestVillagerPosition()V"), require = 1, allow = 1)
    private void riftflux$scanEveryInterval(VillageCollection self) {
        if (this.tickCounter % ModConfig.villageDoorScanInterval == 0) {
            this.dropOldestVillagerPosition();
        }
    }
}
