/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.World
 *  net.minecraft.world.gen.feature.WorldGenerator
 */
package diversity.world;

import diversity.suppliers.EnumBlock;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenFungus
extends WorldGenerator {
    private int iwidth;
    private int kwidth;

    public WorldGenFungus(int iwidth, int kwidth) {
        this.iwidth = iwidth;
        this.kwidth = kwidth;
    }

    public boolean generate(World world, Random random, int x, int y, int z) {
        this.iwidth = this.iwidth * 2 - 1;
        this.kwidth = this.kwidth * 2 - 1;
        boolean flag = false;
        for (int tempX = this.iwidth; tempX != -this.iwidth; tempX -= this.iwidth) {
            for (int tempZ = this.kwidth; tempZ != -this.kwidth; tempZ -= this.kwidth) {
                if (!world.getBlock(x + tempX, y, z + tempZ).equals(Blocks.air)) continue;
                world.setBlock(x + tempX, y, z + tempZ, EnumBlock.fungus.block);
                flag = true;
            }
        }
        return flag;
    }
}

