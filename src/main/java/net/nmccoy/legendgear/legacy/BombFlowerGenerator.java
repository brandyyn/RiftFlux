package net.nmccoy.legendgear.legacy;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import java.util.Random;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import cpw.mods.fml.common.IWorldGenerator;

public class BombFlowerGenerator implements IWorldGenerator {
	private static final int SPREAD = 9;
	private static final int SPREAD_RADIUS = SPREAD / 2;
	private static final int PROBE_RADIUS = 1;
	private static final int SAFE_CHUNK_BORDER = SPREAD_RADIUS + PROBE_RADIUS;
	private static final int SAFE_CHUNK_SPAN = 16 - SAFE_CHUNK_BORDER * 2;

	@Override
	public void generate(Random random, int chunkX, int chunkZ, World world,
			IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		// TODO Auto-generated method stub
		if(!ModConfig.isLegendGearBombFlowerDimensionAllowed(world.provider.dimensionId))
			return;

		int tries = 8;
		int spread = SPREAD;
		float spreadchance = 0.5f;
		for(int i = 0; i < tries; i++)
		{
			// The 9x9 patch reaches four blocks and each placement probe reaches
			// one more. Keep the complete patch and probes in this chunk.
			int x = chunkX*16 + SAFE_CHUNK_BORDER + random.nextInt(SAFE_CHUNK_SPAN);
			int z = chunkZ*16 + SAFE_CHUNK_BORDER + random.nextInt(SAFE_CHUNK_SPAN);
			int y;
	        for (y=1; !world.isAirBlock(x, y, z); ++y)
	        {
	            ;
	        }

			if(canGenerateBombFlowerAt(world, x, y, z))
			{
				for(int xo = 0; xo < spread; xo++)
					for(int zo = 0; zo < spread; zo++)
					{
						int nx = x+xo-spread/2;
						int nz = z+zo-spread/2;
						if(canGenerateBombFlowerAt(world, nx, y, nz) &&
								random.nextFloat() < spreadchance)
							world.setBlock(nx, y, nz, LegendGear.bombFlower, 0, 2);
					}
			}
		}
	}

	private static boolean canGenerateBombFlowerAt(World world, int x, int y, int z) {
		if (world == null || y <= 0 || !world.isAirBlock(x, y, z)) {
			return false;
		}
		if (world.getBlock(x, y + 1, z).getMaterial() != Material.air) {
			return false;
		}
		Block support = world.getBlock(x, y - 1, z);
		if (support != Blocks.stone && support != Blocks.netherrack) {
			return false;
		}
		for (int scanX = x - 1; scanX <= x + 1; ++scanX) {
			for (int scanZ = z - 1; scanZ <= z + 1; ++scanZ) {
				if (world.getBlock(scanX, y, scanZ).getMaterial() == Material.air
						&& world.getBlock(scanX, y - 1, scanZ).getMaterial() == Material.lava) {
					return true;
				}
			}
		}
		return false;
	}

}


