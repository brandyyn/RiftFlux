package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LaserCatalysts;
import com.voidsrift.riftflux.deepresonance.tile.TileLaser;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

/** Infusing laser beam into the lens, coloured by the catalyst (blue, red, green or yellow). */
public final class LaserRenderer extends TileEntitySpecialRenderer {
    private static final ResourceLocation[] BEAMS = {
            null,
            new ResourceLocation("riftflux", "textures/effects/deepresonance/blueLaserbeam.png"),
            new ResourceLocation("riftflux", "textures/effects/deepresonance/redLaserbeam.png"),
            new ResourceLocation("riftflux", "textures/effects/deepresonance/greenLaserbeam.png"),
            new ResourceLocation("riftflux", "textures/effects/deepresonance/yellowLaserbeam.png")
    };

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        int color = ((TileLaser) te).getColor();
        if (color < LaserCatalysts.BLUE || color > LaserCatalysts.YELLOW) {
            return;
        }
        ForgeDirection dir = DeepResonanceContent.facing(te.getBlockMetadata());
        double sx = x + 0.5D, sy = y + 0.5D, sz = z + 0.5D;
        Tessellator t = Tessellator.instance;
        BeamRenderer.begin();
        bindTexture(BEAMS[color]);
        t.startDrawingQuads();
        t.setBrightness(240);
        t.setColorRGBA(255, 255, 255, 128);
        BeamRenderer.beam(t, sx, sy, sz, sx + dir.offsetX * 2.5D, sy, sz + dir.offsetZ * 2.5D, 0.2D);
        t.draw();
        BeamRenderer.end();
    }
}
