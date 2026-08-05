/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.Direction
 *  net.minecraft.util.Facing
 *  net.minecraft.world.World
 */
package diversity.world;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

public class WorldGenUnderGroundVine {
    public boolean generate(World world, Random random, int x, int y, int z, int h) {
        int l = x;
        int i1 = z;
        while (y < h) {
            if (world.isAirBlock(x, y, z)) {
                for (int j1 = 2; j1 <= 5; ++j1) {
                    if (!Blocks.vine.canPlaceBlockOnSide(world, x, y, z, j1)) continue;
                    world.setBlock(x, y, z, Blocks.vine, 1 << Direction.facingToDirection[Facing.oppositeSide[j1]], 2);
                    break;
                }
            } else {
                x = l + random.nextInt(4) - random.nextInt(4);
                z = i1 + random.nextInt(4) - random.nextInt(4);
            }
            ++y;
        }
        return true;
    }
}

