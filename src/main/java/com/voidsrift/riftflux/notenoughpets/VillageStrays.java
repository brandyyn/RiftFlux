package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.material.Material;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.Village;
import net.minecraft.world.World;

/**
 * Villages slowly gain untamed stray cats and dogs of random breeds (NotEnoughPets). Strays are vanilla ocelots and
 * wolves with a breed texture, so every other wolf and cat system applies to them.
 */
final class VillageStrays {
    /** Checked every 1.5 seconds per world, as NotEnoughPets did: villages have no event for "room for a stray". */
    private static final int INTERVAL = 30;
    /** Blocks around a village's radius that still count towards its strays. */
    private static final int BUFFER = 32;
    private static final float BLOCKS_PER_STRAY = 500.0F;
    /** A player must be this far outside the village area or closer for it to gain strays. */
    private static final int PLAYER_RANGE = 64;

    private VillageStrays() {
    }

    static boolean allowsDimension(int dimension) {
        for (int id : ModConfig.nepStrayDimensions) {
            if (id == dimension) return true;
        }
        return false;
    }

    static void tick(World world) {
        // Stagger worlds so several stray dimensions do not all scan on the same tick.
        if ((world.getTotalWorldTime() + world.provider.dimensionId) % INTERVAL != 0) return;
        if (!allowsDimension(world.provider.dimensionId) || world.villageCollectionObj == null) return;
        boolean cats = ModConfig.nepCatBreeds && ModConfig.nepVillageStrayCapCat > 0 && PetBreeds.hasCats();
        boolean dogs = ModConfig.nepDogBreeds && ModConfig.nepVillageStrayCapDog > 0 && PetBreeds.hasDogs();
        if (!cats && !dogs) return;
        for (Object entry : world.villageCollectionObj.getVillageList()) {
            if (world.rand.nextInt(100) >= ModConfig.nepVillageStrayRatePercent) continue;
            Village village = (Village) entry;
            boolean cat = cats && (!dogs || world.rand.nextFloat() < ModConfig.nepStrayCatFraction);
            trySpawn(world, village, cat, cats && dogs);
        }
    }

    private static void trySpawn(World world, Village village, boolean cat, boolean both) {
        ChunkCoordinates centre = village.getCenter();
        int radius = village.getVillageRadius();
        // Only villages whose centre is loaded; strays never load or generate terrain.
        if (!world.blockExists(centre.posX, centre.posY, centre.posZ)) return;
        float fraction = !both ? 1.0F : cat ? ModConfig.nepStrayCatFraction : 1.0F - ModConfig.nepStrayCatFraction;
        float sizeLimit = ModConfig.nepStrayCapFromVillageRadius
                ? radius * radius / BLOCKS_PER_STRAY
                : Math.min(village.getNumVillagers(), village.getNumVillageDoors() / 4);
        int cap = Math.min(Math.round(sizeLimit * fraction), cat ? ModConfig.nepVillageStrayCapCat : ModConfig.nepVillageStrayCapDog);
        if (cap <= 0) return;
        int reach = radius + BUFFER;
        // Villages only kept loaded by chunk loaders gain no strays: nobody is there to meet them.
        if (world.getClosestPlayer(centre.posX, centre.posY, centre.posZ, reach + PLAYER_RANGE) == null) return;
        Class<? extends EntityTameable> type = cat ? EntityOcelot.class : EntityWolf.class;
        if (countAround(world, type, centre, reach, cap) >= cap) return;

        for (int attempt = 0; attempt < 4; attempt++) {
            int x = centre.posX + world.rand.nextInt(radius * 2 + 1) - radius;
            int z = centre.posZ + world.rand.nextInt(radius * 2 + 1) - radius;
            if (!world.blockExists(x, centre.posY, z)) continue;
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (Math.abs(y - centre.posY) > BUFFER) continue;
            Material ground = world.getBlock(x, y - 1, z).getMaterial();
            if (!ground.isSolid() || ground.isLiquid() || !world.isAirBlock(x, y, z) || !world.isAirBlock(x, y + 1, z)) {
                continue;
            }
            EntityTameable stray;
            if (cat) {
                EntityOcelot ocelot = new EntityOcelot(world);
                ocelot.setTameSkin(PetBreeds.randomCat(world.rand));
                stray = ocelot;
            } else {
                EntityWolf wolf = new EntityWolf(world);
                WolfBreed.set(wolf, PetBreeds.randomDog(world.rand));
                stray = wolf;
            }
            stray.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
            // Half are kittens or puppies of some age, as NotEnoughPets spawned them.
            stray.setGrowingAge(Math.min(24000 - world.rand.nextInt(48001), 0));
            // Untamed ocelots despawn; a stray belongs to its village.
            stray.func_110163_bv();
            world.spawnEntityInWorld(stray);
            // Adult strays may arrive with kittens (OcelotBehaviour); the breed is already set.
            if (cat && ModConfig.nepOcelotBehaviour && !stray.isChild()) ((OcelotKittens) stray).riftflux$scheduleKittens();
            return;
        }
    }


    /**
     * Counts {@code type} around a village straight from the loaded chunks' entity lists, stopping at {@code cap},
     * without building a result list. Unloaded chunks are skipped, never loaded.
     */
    private static int countAround(World world, Class<?> type, ChunkCoordinates centre, int reach, int cap) {
        int minY = centre.posY - BUFFER;
        int maxY = centre.posY + BUFFER;
        int minX = centre.posX - reach;
        int maxX = centre.posX + reach;
        int minZ = centre.posZ - reach;
        int maxZ = centre.posZ + reach;
        int minSlice = Math.max(0, minY >> 4);
        int count = 0;
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                if (!world.getChunkProvider().chunkExists(cx, cz)) continue;
                Chunk chunk = world.getChunkFromChunkCoords(cx, cz);
                int maxSlice = Math.min(chunk.entityLists.length - 1, maxY >> 4);
                for (int slice = minSlice; slice <= maxSlice; slice++) {
                    List<?> entities = chunk.entityLists[slice];
                    for (int i = 0, n = entities.size(); i < n; i++) {
                        Entity entity = (Entity) entities.get(i);
                        if (!type.isInstance(entity) || entity.isDead) continue;
                        if (entity.posX < minX || entity.posX > maxX || entity.posZ < minZ || entity.posZ > maxZ
                                || entity.posY < minY || entity.posY > maxY) continue;
                        if (++count >= cap) return count;
                    }
                }
            }
        }
        return count;
    }
}
