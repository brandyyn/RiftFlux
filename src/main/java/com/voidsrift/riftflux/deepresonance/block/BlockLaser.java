package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileLaser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

/** Infusing laser: side texture follows the beam colour stored in metadata bits 2-3. */
public class BlockLaser extends BlockDRMachine {
    private final IIcon[] colorIcons = new IIcon[4];

    public BlockLaser() {
        super(TileLaser::new, "laserBlockFront", null, "laserBlock", false, true);
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        super.registerBlockIcons(reg);
        colorIcons[1] = reg.registerIcon(DeepResonanceContent.tex("laserBlueBlock"));
        colorIcons[2] = reg.registerIcon(DeepResonanceContent.tex("laserRedBlock"));
        colorIcons[3] = reg.registerIcon(DeepResonanceContent.tex("laserGreenBlock"));
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        // Bits 2-3 are the beam colour here, not an active flag.
        if (side == DeepResonanceContent.facing(meta).ordinal()) {
            return iconFrontOff;
        }
        return side == 1 ? iconTop : side == 0 ? iconBottom : sideIcon(meta);
    }

    @Override
    protected IIcon sideIcon(int meta) {
        int color = (meta >> 2) & 3;
        return color == 0 ? iconSide : colorIcons[color];
    }
}
