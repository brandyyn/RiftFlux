package net.nmccoy.legendgear.legacy;

import java.util.Random;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import cpw.mods.fml.common.IWorldGenerator;

public class ShrubGenerator implements IWorldGenerator {
	private static final int CLUSTER_RADIUS = 3;
	private static final int SAFE_CHUNK_SPAN = 16 - CLUSTER_RADIUS * 2;

	@Override
	public void generate(Random random, int chunkX, int chunkZ, World world,
			IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		// TODO Auto-generated method stub
		if(ModConfig.isLegendGearMysticShrubDimensionAllowed(world.provider.dimensionId) && random.nextInt(LegendGear.shrubRarity) == 0)
		{
			// Clusters reach three blocks from their origin.  Keep the full
			// cluster in the generating chunk instead of loading a neighbor at an
			// edge.
			int x = chunkX*16 + CLUSTER_RADIUS + random.nextInt(SAFE_CHUNK_SPAN);
			int z = chunkZ*16 + CLUSTER_RADIUS + random.nextInt(SAFE_CHUNK_SPAN);
			int biome = world.provider.getBiomeGenForCoords(x, z).biomeID;
			if(containsBiome(LegendGear.shrubBiomeBlacklist, biome)) return;
			if(LegendGear.shrubBiomeWhitelist.length > 0 && !containsBiome(LegendGear.shrubBiomeWhitelist, biome)) return;
			generateShrubCluster(world, random, x, z);
		}

	}

	private static void generateShrubCluster(World world, Random random, int x, int z) {
		int y = world.getTopSolidOrLiquidBlock(x, z);
		if(random.nextDouble() < LegendGear.shrubGenStarChance)
		{
			buildShrubStar(world, x, y, z);
		}
		else
		{
			putShrub(world, x, y, z+1);
			putShrub(world, x+1, y, z+1);
			for(int i=-1; i<3; i++) putShrub(world, x+i, y, z);
			for(int i=-1; i<3; i++) putShrub(world, x+i, y, z-1);
			putShrub(world, x, y, z-2);
			putShrub(world, x+1, y, z-2);
		}

		if(LegendGear.debugShrubs)
		{
			if((x >= 0) && (x < 256) && (z >= 0) && (z < 256))
			{
				++LegendGear.shrubcount;
			}
		}

		world.func_147451_t(x, y, z);
	}

	private static boolean putShrub(World world, int x, int y, int z)
	{
		return putShrub(world, x, y, z, 0);
	}

	private static boolean putShrub(World world, int x, int y, int z, int meta)
	{
		Block shrub = LegendGear.mysticShrub;
		if (shrub.canPlaceBlockAt(world, x, y, z) && shrub.canBlockStay(world, x, y, z))
		{
			world.setBlock(x, y, z, shrub, meta, 2);
			return true;
		}
		return false;
	}

	private static void buildShrubStar(World world, int x, int y, int z)
	{
		buildShrubStar(world, x, y, z, 0);
	}

	private static void buildShrubStar(World world, int x, int y, int z, int meta)
	{
		putShrub(world, x-1, y, z, meta);
		putShrub(world, x, y, z-1, meta);
		putShrub(world, x+1, y, z, meta);
		putShrub(world, x, y, z+1, meta);
		putShrub(world, x-3, y, z, meta);
		putShrub(world, x, y, z-3, meta);
		putShrub(world, x+3, y, z, meta);
		putShrub(world, x, y, z+3, meta);
		putShrub(world, x-2, y, z-2, meta);
		putShrub(world, x+2, y, z-2, meta);
		putShrub(world, x+2, y, z+2, meta);
		putShrub(world, x-2, y, z+2, meta);
	}

	private static boolean containsBiome(int[] biomes, int biome) {
		if(biomes == null) return false;
		for(int i=0; i < biomes.length; i++)
			if(biome == biomes[i]) return true;
		return false;
	}

}


