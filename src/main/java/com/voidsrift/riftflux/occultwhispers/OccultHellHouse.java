package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

final class OccultHellHouse {
    // The 3.6 floor plan, with the old building-mob stopper replaced by its visible brick.
    private static final String[][] LAYERS = {
            {".SSSSS.", ".SHHHS.", ".SHHHS.", ".SHHHS.", ".SHHHS.", ".SHHHS.", ".SHHHS.", ".SSSSS."},
            {".SSSSS.", ".SSSSS.", ".SsHsS.", ".SA.AS.", ".SwAwS.", ".SAAAS.", ".SwAwS.", ".SSASS."},
            {".SSSSS.", ".SC.CS.", ".S.M.S.", ".S...S.", ".S...S.", ".S...S.", ".S...S.", ".SSASS."},
            {"sSSSSSs", "sS...Ss", "sS...Ss", "sS...Ss", "sS...Ss", "sS...Ss", "sS...Ss", "sSSASSs"},
            {".sSSSs.", ".s...s.", ".s...s.", ".s...s.", ".s...s.", ".s...s.", ".s...s.", ".sSSSs."},
            {"..sSs..", "..s.s..", "..s.s..", "..s.s..", "..s.s..", "..s.s..", "..s.s..", "..sSs.."},
            {"...s...", "...s...", "...s...", "...s...", "...s...", "...s...", "...s...", "...s..."},
    };

    private OccultHellHouse() {}

    static boolean place(World world, Block land, Block brick, int x, int z) {
        int center = world.getTopSolidOrLiquidBlock(x, z) - 1;
        if (center < 3 || center >= world.getActualHeight() - 8) {
            return false;
        }
        int y = center;
        for (int dz = -3; dz <= 4; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                int surface = world.getTopSolidOrLiquidBlock(x + dx, z + dz) - 1;
                Block ground = world.getBlock(x + dx, surface, z + dz);
                if (surface < center - 3 || surface > center + 2
                        || (ground != land && ground != Blocks.stone && ground != Blocks.grass)) {
                    return false;
                }
                y = Math.max(y, surface);
            }
        }
        for (int dz = -3; dz <= 4; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                if (!world.isAirBlock(x + dx, y + 1, z + dz)) return false;
            }
        }
        for (int layer = 0; layer < LAYERS.length; layer++) {
            for (int dz = 0; dz < 8; dz++) {
                String row = LAYERS[layer][dz];
                for (int dx = 0; dx < 7; dx++) {
                    Block block;
                    switch (row.charAt(dx)) {
                        case 'S': block = Blocks.stonebrick; break;
                        case 'H': block = brick; break;
                        case 'A': block = Blocks.air; break;
                        case 's': block = Blocks.stonebrick; break;
                        case 'w': block = Blocks.wooden_slab; break;
                        case 'M': block = OccultMunich.manual; break;
                        case 'C': block = OccultMunich.redCandle; break;
                        default: continue;
                    }
                    int bx = x + dx - 3;
                    int bz = z + dz - 3;
                    world.setBlock(bx, y + layer, bz, block, 0, 2);
                    if (layer == 0) {
                        for (int support = y - 1; support >= center - 3 && world.isAirBlock(bx, support, bz); support--) {
                            world.setBlock(bx, support, bz, brick, 0, 2);
                        }
                    }
                }
            }
        }
        return true;
    }
}
