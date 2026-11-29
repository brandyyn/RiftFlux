package com.voidsrift.riftflux.amethyst;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Budding amethyst (ported from Et Futurum Requiem); metadata is the colour. Random ticks grow buds of its colour on
 * free faces, and grow existing RiftFlux buds on those faces to the next stage in the bud's own colour.
 */
public class BlockRFBuddingAmethyst extends BlockRFAmethyst {
    public BlockRFBuddingAmethyst() {
        super("budding_amethyst");
        setTickRandomly(true);
    }

    @Override
    public int getMobilityFlag() {
        return AmethystConfig.buddingMode == 0 ? 1 : 0;
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int metadata) {
        return AmethystConfig.buddingMode != 0;
    }

    @Override
    public int quantityDropped(Random random) {
        return AmethystConfig.buddingMode == 2 ? 1 : 0;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return AmethystConfig.buddingMode == 2 ? super.getItemDropped(meta, random, fortune) : null;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (random.nextInt(5) != 0) {
            return;
        }
        ForgeDirection facing = ForgeDirection.VALID_DIRECTIONS[random.nextInt(6)];
        int bx = x + facing.offsetX;
        int by = y + facing.offsetY;
        int bz = z + facing.offsetZ;
        Block block = world.getBlock(bx, by, bz);
        if (block instanceof BlockRFAmethystCluster) {
            int meta = world.getBlockMetadata(bx, by, bz);
            if (meta % 6 != facing.ordinal()) {
                return;
            }
            BlockRFAmethystCluster cluster = (BlockRFAmethystCluster) block;
            if (meta < 6) {
                world.setBlockMetadataWithNotify(bx, by, bz, meta + 6, 3);
            } else if (cluster.pair == 0) {
                world.setBlock(bx, by, bz, AmethystContent.clusters[1][cluster.color], meta - 6, 3);
            }
            return;
        }
        Material material = block.getMaterial();
        if (material == Material.air || material == Material.water) {
            int color = AmethystColor.clamp(world.getBlockMetadata(x, y, z));
            world.setBlock(bx, by, bz, AmethystContent.clusters[0][color], facing.ordinal(), 3);
        }
    }
}
