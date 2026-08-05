/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.World
 *  net.minecraft.world.gen.feature.WorldGenerator
 */
package diversity.world;

import diversity.suppliers.EnumBlock;
import diversity.world.WorldGenBlueVine;
import diversity.world.WorldGenFungus;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenPhosMushroom
extends WorldGenerator {
    private final int radius = 5;

    public boolean generate(World world, Random random, int x, int y, int z) {
        int b = random.nextInt(6);
        int j = b + 15;
        if (this.canGenerate(world, random, x, y, z, j)) {
            this.generateMushroomCap(world, random, x, y, z, j);
            for (int height = 0; height <= j - 5; ++height) {
                for (int iwidth = 0; iwidth <= 1; ++iwidth) {
                    for (int kwidth = 0; kwidth <= 1; ++kwidth) {
                        this.setBlockAndNotifyAdequately(world, iwidth + x, height + y, kwidth + z, EnumBlock.phos_mushroom_cap.block, 10);
                        if (random.nextInt(10) != 0 || height <= 2 || height >= j - 5) continue;
                        WorldGenFungus worldGenFungus = new WorldGenFungus(iwidth, kwidth);
                        worldGenFungus.generate(world, random, iwidth + x, height + y, kwidth + z);
                    }
                }
            }
            return true;
        }
        return false;
    }

    public boolean canGenerate(World world, Random random, int par3, int par4, int par5, int j) {
        int kwidth;
        int iwidth;
        int height;
        Block block = world.getBlock(par3, par4 - 1, par5);
        if (!block.equals(EnumBlock.fungal.block)) {
            return false;
        }
        block = world.getBlock(par3 + 1, par4 - 1, par5);
        if (!block.equals(EnumBlock.fungal.block)) {
            return false;
        }
        block = world.getBlock(par3 + 1, par4 - 1, par5 + 1);
        if (!block.equals(EnumBlock.fungal.block)) {
            return false;
        }
        block = world.getBlock(par3, par4 - 1, par5 + 1);
        if (!block.equals(EnumBlock.fungal.block)) {
            return false;
        }
        boolean flag = true;
        if (par4 < 1 || par4 + j + 1 >= 256) {
            return false;
        }
        for (int k = par4; k <= par4 + j; ++k) {
            int byte0 = 3;
            if (k == par4) {
                byte0 = 0;
            }
            for (int j1 = 0; j1 <= 2 && flag; ++j1) {
                for (int i2 = 0; i2 <= 2 && flag; ++i2) {
                    if (k >= 0 && k < 256) {
                        block = world.getBlock(j1 - 1 + par3, k, i2 - 1 + par5);
                        if (block.equals(Blocks.air) || block.getMaterial().equals(Material.leaves) || block.equals(EnumBlock.phos_mushroom_cap.block)) continue;
                        flag = false;
                        continue;
                    }
                    flag = false;
                }
            }
        }
        for (height = j - 1; height >= j - 5; --height) {
            for (iwidth = -6; iwidth <= 6; ++iwidth) {
                for (kwidth = -6; kwidth <= 6; ++kwidth) {
                    if (world.getBlock(iwidth + par3 + 1, height + par4, kwidth + par5 + 1).equals(Blocks.air) || world.getBlock(iwidth + par3 + 1, height + par4, kwidth + par5 + 1).equals(EnumBlock.phos_mushroom_cap.block) || world.getBlock(iwidth + par3 + 1, height + par4, kwidth + par5 + 1).equals(EnumBlock.phos_mushroom.block)) continue;
                    return false;
                }
            }
        }
        for (height = -3; height >= 3; ++height) {
            for (iwidth = -7; iwidth <= 7; ++iwidth) {
                for (kwidth = -7; kwidth <= 7; ++kwidth) {
                    if (!world.getBlock(iwidth + par3 + 1, height + par4, kwidth + par5 + 1).equals(EnumBlock.phos_mushroom_cap.block)) continue;
                    return false;
                }
            }
        }
        if (!flag) {
            return false;
        }
        return EnumBlock.fungal.block.canPlaceBlockAt(world, par3, par4, par5);
    }

    public void generateMushroomCap(World world, Random random, int par3, int par4, int par5, int j) {
        int modi = 0;
        int modk = 0;
        for (int height = j - 1; height >= j - 5; --height) {
            for (int iwidth = -5; iwidth <= 5; ++iwidth) {
                for (int kwidth = -5; kwidth <= 5; ++kwidth) {
                    if (iwidth == 0) {
                        iwidth = 1;
                    }
                    if (kwidth == 0) {
                        kwidth = 1;
                    }
                    modk = kwidth > 0 ? 1 : 0;
                    modi = iwidth > 0 ? 1 : 0;
                    if (height != j - 5) {
                        if (height != j - 1) {
                            if (height != j - 4) {
                                if (!(Math.pow(iwidth, 2.0) + Math.pow(kwidth, 2.0) < Math.pow(5 - height + j - 3, 2.0))) continue;
                                this.setBlockAndNotifyAdequately(world, iwidth + par3 + 1 - modi, height + par4, kwidth + par5 + 1 - modk, EnumBlock.phos_mushroom_cap.block, 14);
                                continue;
                            }
                            if (!(Math.pow(iwidth, 2.0) + Math.pow(kwidth, 2.0) < Math.pow(5 - height + j - 3, 2.0)) || Math.abs(iwidth) + Math.abs(kwidth) == 8) continue;
                            this.setBlockAndNotifyAdequately(world, iwidth + par3 + 1 - modi, height + par4, kwidth + par5 + 1 - modk, EnumBlock.phos_mushroom_cap.block, 14);
                            continue;
                        }
                        if (!(Math.pow(iwidth, 2.0) + Math.pow(kwidth, 2.0) < Math.pow(5 - height + j - 3, 2.0)) || Math.abs(iwidth) + Math.abs(kwidth) == 4) continue;
                        this.setBlockAndNotifyAdequately(world, iwidth + par3 + 1 - modi, height + par4, kwidth + par5 + 1 - modk, EnumBlock.phos_mushroom_cap.block, 14);
                        continue;
                    }
                    if (!(Math.pow(iwidth, 2.0) + Math.pow(kwidth, 2.0) < Math.pow(5 - height + j - 5, 2.0))) continue;
                    if (Math.abs(iwidth) + Math.abs(kwidth) == 6 || Math.abs(kwidth) > 3 || Math.abs(iwidth) > 3) {
                        this.setBlockAndNotifyAdequately(world, iwidth + par3 + 1 - modi, height + par4, kwidth + par5 + 1 - modk, EnumBlock.phos_mushroom_cap.block, 14);
                        if (random.nextInt(6) == 0) continue;
                        WorldGenBlueVine worldgenbluevine = new WorldGenBlueVine(j);
                        worldgenbluevine.generate(world, random, iwidth + par3 + 1 - modi, height + par4 - 1, kwidth + par5 + 1 - modk);
                        continue;
                    }
                    world.setBlockMetadataWithNotify(iwidth + par3 + 1 - modi, height + par4 + 1, kwidth + par5 + 1 - modk, 0, 3);
                }
            }
        }
    }
}

