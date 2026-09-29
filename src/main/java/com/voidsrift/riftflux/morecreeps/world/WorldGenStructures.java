package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessagePlayPyramidDiscoveredSound;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.List;
import java.util.Random;

/**
 * Pyramid and Battle Castle generation (1.12.2 {@code WorldGenStructures}).
 *
 * <p>Like vanilla 1.7.10 decorators, the start position is offset by +8 into the chunk. The Battle Castle is a
 * {@link SlicedStructure}: each populating chunk builds only its own 16x16 population window from a plan saved per
 * dimension, so castles and pyramids appear at the configured rarity without cascading chunk generation.</p>
 */
public class WorldGenStructures implements IWorldGenerator {
    /** 1.12.2 notified players within an AABB grown by 256 around the structure start. */
    private static final double NOTIFY_RANGE = 256.0D;

    public WorldGenStructures() {
    }

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        generateStructures(world, rand, chunkX, chunkZ);
    }

    private void generateStructures(World world, Random rand, int chunkX, int chunkZ) {
        // Both structures are built slice by slice from saved plans (see SlicedStructure): each populating chunk writes
        // only its own window, so neither needs its whole area loaded and neither causes cascading chunk generation.
        WorldGenPyramid.get().populate(world, chunkX, chunkZ);

        WorldGenCastle castle = WorldGenCastle.get();
        if (castle != null) {
            castle.populate(world, chunkX, chunkZ);
        }
    }

    static void notifyPlayers(World world, int x, int y, int z, IMessage message) {
        @SuppressWarnings("unchecked")
        List<Object> players = world.playerEntities;
        for (Object entry : players) {
            if (!(entry instanceof EntityPlayerMP)) {
                continue;
            }
            EntityPlayerMP player = (EntityPlayerMP) entry;
            if (Math.abs(player.posX - (x + 0.5D)) <= NOTIFY_RANGE + 0.5D
                    && Math.abs(player.posY - (y + 0.5D)) <= NOTIFY_RANGE + 0.5D
                    && Math.abs(player.posZ - (z + 0.5D)) <= NOTIFY_RANGE + 0.5D) {
                CreepsNetwork.CHANNEL.sendTo(message, player);
            }
        }
    }

    /** Configured placement rules; built on first generation, after config and biome registration. */
    static final class Rules {
        static final StructurePlacementRules PYRAMID = new StructurePlacementRules(
                MoreCreepsConfig.pyramidBiomeWhitelist, MoreCreepsConfig.pyramidBiomeBlacklist,
                MoreCreepsConfig.pyramidDimensionWhitelist, MoreCreepsConfig.pyramidDimensionBlacklist);
        static final StructurePlacementRules CASTLE = new StructurePlacementRules(
                MoreCreepsConfig.castleBiomeWhitelist, MoreCreepsConfig.castleBiomeBlacklist,
                MoreCreepsConfig.castleDimensionWhitelist, MoreCreepsConfig.castleDimensionBlacklist);
        /** Only its biome whitelist is used: the preferred castle biomes (option CastlePreferredBiomes). */
        static final StructurePlacementRules CASTLE_PREFERRED = new StructurePlacementRules(
                MoreCreepsConfig.castlePreferredBiomes, new String[0], new int[0], new int[0]);

        private Rules() {
        }
    }
}
