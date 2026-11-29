package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystalizer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/** Small crystal inside the crystalizer: spins while growing, still once finished, nothing when empty. */
public final class CrystalizerRenderer extends TileEntitySpecialRenderer {
    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        int state = ((TileCrystalizer) te).getRenderState();
        if (state == 0) {
            return;
        }
        bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.3D, z + 0.5D);
        if (state == 1) {
            GL11.glRotatef((te.getWorldObj().getTotalWorldTime() % 200L + partialTicks) * 1.8F, 0.0F, 1.0F, 0.0F);
        }
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setBrightness(te.getWorldObj().getLightBrightnessForSkyBlocks(te.xCoord, te.yCoord, te.zCoord, 0));
        DeepResonanceClient.crystal().render(t, DeepResonanceContent.crystal.icon(DRColor.NATURAL, false), 0.0D, 0.0D, 0.0D, 0.4F, 0,
                1.0F, 1.0F, 1.0F, 1.0F);
        t.draw();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }
}
