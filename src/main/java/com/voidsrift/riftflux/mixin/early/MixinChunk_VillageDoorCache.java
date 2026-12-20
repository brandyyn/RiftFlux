package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.IVillageDoorChunk;
import com.voidsrift.riftflux.optimization.ChunkBlockRevision;
import com.voidsrift.riftflux.optimization.VillageDoorScan;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Per-section wooden-door cache for {@code CachedVillageDoorScan}; see {@link VillageDoorScan}. Valid while the chunk
 * block revision ({@code MixinChunk_BlockRevision}, registered with this option) is unchanged and each section is the
 * same storage object, so a replaced storage array is rescanned too. Server thread only (village ticks).
 */
@Mixin(Chunk.class)
public abstract class MixinChunk_VillageDoorCache implements IVillageDoorChunk {
    @Shadow private ExtendedBlockStorage[] storageArrays;

    @Unique private short[][] riftflux$doorSections;
    @Unique private ExtendedBlockStorage[] riftflux$doorStorages;
    @Unique private int riftflux$doorRevision;

    @Override
    public short[] riftflux$getWoodenDoors(int sectionY) {
        ExtendedBlockStorage[] storages = this.storageArrays;
        if (sectionY < 0 || sectionY >= storages.length) {
            return VillageDoorScan.NO_DOORS;
        }
        int revision = ((ChunkBlockRevision) this).riftflux$getBlockRevision();
        short[][] sections = this.riftflux$doorSections;
        if (sections == null || sections.length != storages.length) {
            sections = new short[storages.length][];
            this.riftflux$doorSections = sections;
            this.riftflux$doorStorages = new ExtendedBlockStorage[storages.length];
            this.riftflux$doorRevision = revision;
        } else if (this.riftflux$doorRevision != revision) {
            java.util.Arrays.fill(sections, null);
            this.riftflux$doorRevision = revision;
        }
        ExtendedBlockStorage storage = storages[sectionY];
        short[] doors = sections[sectionY];
        if (doors == null || this.riftflux$doorStorages[sectionY] != storage) {
            doors = VillageDoorScan.findWoodenDoors(storage);
            sections[sectionY] = doors;
            this.riftflux$doorStorages[sectionY] = storage;
        }
        return doors;
    }
}
