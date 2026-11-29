package com.voidsrift.riftflux.kimchi;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
final class RenderKimchiCage extends TileEntitySpecialRenderer {
    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        long tick = tile.getWorldObj().getTotalWorldTime();
        int seed = tile.xCoord * 73471 ^ tile.yCoord * 19349663 ^ tile.zCoord * 83492791;
        float phase = ((tick % 4000L) + partialTicks) * 0.13F;
        ModelKimchi.render(x + 0.5D, y + 0.48D + MathHelper.sin(phase) * 0.045D, z + 0.5D,
                ModelKimchi.yawTowardViewer(x + 0.5D, z + 0.5D, 0.0F), phase, 0.66F, tick, seed);
    }
}
