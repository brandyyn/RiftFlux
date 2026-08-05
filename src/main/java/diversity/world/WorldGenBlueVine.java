/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.world.World
 *  net.minecraft.world.gen.feature.WorldGenerator
 */
package diversity.world;

import diversity.suppliers.EnumBlock;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenBlueVine
extends WorldGenerator {
    private int height;

    public WorldGenBlueVine(int height) {
        this.height = height;
    }

    public WorldGenBlueVine() {
        this(0);
    }

    public boolean generate(World world, Random random, int x, int y, int z) {
        if (this.height == 0) {
            for (int tempHeight = 0; tempHeight < 1 + random.nextInt(4); ++tempHeight) {
                if (!world.getBlock(x, y - tempHeight, z).getMaterial().equals(Material.air)) continue;
                world.setBlock(x, y - tempHeight, z, EnumBlock.blue_vine.block);
            }
        } else {
            for (int tempHeight = 0; tempHeight < this.height; ++tempHeight) {
                if (!world.getBlock(x, y - tempHeight, z).getMaterial().equals(Material.air)) continue;
                world.setBlock(x, y - tempHeight, z, EnumBlock.blue_vine.block);
            }
        }
        return true;
    }
}

