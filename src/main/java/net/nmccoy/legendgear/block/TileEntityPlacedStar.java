package net.nmccoy.legendgear.block;

import com.voidsrift.riftflux.vortex.block.TileEntityGlint;

/** Placed star pieces may carry a Glint Rune colour, used for tinting and starbeam linking. */
public class TileEntityPlacedStar extends TileEntityGlint {

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 65536.0;
    }
}
