/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.IWorldGenerator
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.IChunkProvider
 */
package tk.nukeduck.hearts.event;

import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.HeartCrystal;
import tk.nukeduck.hearts.registry.HeartsBlocks;

public class WorldGeneratorHearts
implements IWorldGenerator {
    private static final int SAFE_CHUNK_BORDER = 1;
    private static final int SAFE_CHUNK_WIDTH = 14;

    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0) {
            return;
        }
        this.generateSurface(world, random, chunkX * 16, chunkZ * 16);
    }

    private void generateSurface(World world, Random random, int chunkX, int chunkZ) {
        if (HeartCrystal.config == null) {
            return;
        }
        int chunkRarity = Math.max(0, HeartCrystal.config.getGenChunkRarity());
        int maxHeight = Math.min(world.getActualHeight(), Math.max(2, HeartCrystal.config.getGenHeight()));
        if (chunkRarity == 0 || maxHeight <= 1 || random.nextInt(chunkRarity) != 0) {
            return;
        }

        int x = chunkX + SAFE_CHUNK_BORDER + random.nextInt(SAFE_CHUNK_WIDTH);
        int z = chunkZ + SAFE_CHUNK_BORDER + random.nextInt(SAFE_CHUNK_WIDTH);
        int y = 1 + random.nextInt(maxHeight - 1);

        int candidateY = this.findCrystalFloor(world, x, y, z);
        if (candidateY < 1) {
            return;
        }

        Block ground = world.getBlock(x, candidateY - 1, z);
        // Plant materials such as flowers and saplings are non-solid, so crystals never sit on foliage; leaves stay valid.
        if (!ground.getMaterial().isSolid()) {
            return;
        }

        world.setBlock(x, candidateY, z, (Block)HeartsBlocks.crystal, 0, 2);
        TileEntity tileEntity = world.getTileEntity(x, candidateY, z);
        if (tileEntity instanceof TileEntityHeartCrystal) {
            TileEntityHeartCrystal crystal = (TileEntityHeartCrystal) tileEntity;
            crystal.setNaturallyGenerated(true);
            crystal.setHeartColor(HeartCrystal.config.getGeneratedHeartColor(random));
            tileEntity.markDirty();
        }
    }

    private int findCrystalFloor(World world, int x, int startY, int z) {
        // Scan down the column to the first open floor so attempts starting inside solid stone still reach caves below.
        for (int y = startY; y > 1; --y) {
            if (world.getBlock(x, y, z).isReplaceable((IBlockAccess)world, x, y, z)
                    && !world.getBlock(x, y - 1, z).isReplaceable((IBlockAccess)world, x, y - 1, z)) {
                return y;
            }
        }
        return -1;
    }
}
