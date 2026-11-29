package net.nmccoy.legendgear.legacy.entities;

import com.voidsrift.riftflux.vortex.block.TileEntityGlint;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.blocks.BlockGrindNode;

/** Reads the Glint Rune colour of a starbeam node, or {@link TileEntityGlint#NONE}. */
public final class StarNodeGlint {
    private StarNodeGlint() {
    }

    public static int get(World world, int x, int y, int z, Block block) {
        if (block instanceof BlockGrindNode) {
            // Rail colours are separate blocks; no world lookup needed.
            return ((BlockGrindNode) block).glint;
        }
        if (!EntityGrindStar.isStarbeamNode(block)) {
            return TileEntityGlint.NONE;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityGlint ? ((TileEntityGlint) tile).getGlint() : TileEntityGlint.NONE;
    }
}
