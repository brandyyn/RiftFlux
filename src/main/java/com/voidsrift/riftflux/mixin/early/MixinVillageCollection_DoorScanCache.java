package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.VillageDoorScan;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageDoorInfo;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code CachedVillageDoorScan}: the door search around a villager position walks cached door positions instead of
 * reading 8192 blocks; see {@link VillageDoorScan}. Doors are visited in vanilla's x, y, z loop order and handled by
 * vanilla's own code, so village membership, new villages and door timestamps come out the same. Cancelling at HEAD
 * also skips Hodgepodge's per-block wrap in {@code isWoodenDoorAt}, whose unloaded-chunk rule is kept.
 */
@Mixin(VillageCollection.class)
public abstract class MixinVillageCollection_DoorScanCache {
    @Shadow private World worldObj;
    @Shadow private int tickCounter;

    @Shadow
    private VillageDoorInfo getVillageDoorAt(int x, int y, int z) {
        throw new AssertionError();
    }

    @Shadow
    private void addDoorToNewListIfAppropriate(int x, int y, int z) {
        throw new AssertionError();
    }

    /** Per collection; village ticks run on the server thread. */
    @Unique private final long[] riftflux$doorBits = new long[VillageDoorScan.BOX_WORDS];

    @Inject(method = "addUnassignedWoodenDoorsAroundToNewDoorsList", at = @At("HEAD"), cancellable = true)
    private void riftflux$scanCachedDoors(ChunkCoordinates position, CallbackInfo ci) {
        ci.cancel();
        long[] bits = this.riftflux$doorBits;
        if (!VillageDoorScan.collectDoors(this.worldObj, position.posX, position.posY, position.posZ, bits)) {
            return;
        }
        int minX = position.posX - 16;
        int minY = position.posY - 4;
        int minZ = position.posZ - 16;
        for (int word = 0; word < bits.length; word++) {
            long remaining = bits[word];
            while (remaining != 0L) {
                int bit = (word << 6) | Long.numberOfTrailingZeros(remaining);
                remaining &= remaining - 1L;
                int x = minX + (bit >> 8);
                int y = minY + ((bit >> 5) & 7);
                int z = minZ + (bit & 31);
                VillageDoorInfo door = this.getVillageDoorAt(x, y, z);
                if (door == null) {
                    this.addDoorToNewListIfAppropriate(x, y, z);
                } else {
                    door.lastActivityTimestamp = this.tickCounter;
                }
            }
        }
    }
}
