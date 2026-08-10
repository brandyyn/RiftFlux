package com.voidsrift.riftflux.bubblewand.client;

import com.voidsrift.riftflux.bubblewand.TileEntityBubble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class RenderBubbleBlock extends TileEntitySpecialRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("riftflux", "textures/blocks/bubble_block.png");

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityBubble bubble = (TileEntityBubble) tile;
        int brightness = bubble.getWorldObj().getLightBrightnessForSkyBlocks(
                bubble.xCoord,
                bubble.yCoord,
                bubble.zCoord,
                0
        );
        renderBubble(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                bubble.getScale(partialTicks),
                bubble.getWorldObj().getTotalWorldTime(),
                bubble.xCoord,
                bubble.yCoord,
                bubble.zCoord,
                partialTicks,
                brightness
        );
    }

    static void renderBubble(
            double x,
            double y,
            double z,
            float scale,
            long ticks,
            int blockX,
            int blockY,
            int blockZ,
            float partialTicks,
            int brightness
    ) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glTranslated(x, y, z);
            GL11.glScalef(scale, scale, scale);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDepthMask(false);

            int lightU = brightness & 0xFFFF;
            int lightV = brightness >>> 16;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightU, lightV);

            float time = (Math.floorMod(blockX * 7L + blockY * 9L + blockZ * 13L + ticks, 100L)
                    + partialTicks) / 100.0F;
            drawCube(time);
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    private static void drawCube(float time) {
        final float amplitude = 0.02F;
        final float half = (1.0F - 2.0F * amplitude) / 2.0F;
        float[] offsets = new float[4];
        for (int i = 0; i < offsets.length; i++) {
            offsets[i] = amplitude * (float) Math.cos(Math.PI * 2.0D * (time + i * 0.25F));
        }

        float[][] corners = {
                {-half - offsets[0], half + offsets[0], -half - offsets[0]},
                {half + offsets[1], half + offsets[1], -half - offsets[1]},
                {half + offsets[2], half + offsets[2], half + offsets[2]},
                {-half - offsets[3], half + offsets[3], half + offsets[3]},
                {-half - offsets[2], -half - offsets[2], -half - offsets[2]},
                {half + offsets[3], -half - offsets[3], -half - offsets[3]},
                {half + offsets[0], -half - offsets[0], half + offsets[0]},
                {-half - offsets[1], -half - offsets[1], half + offsets[1]}
        };
        float[] phases = {0.0F, 0.15F, 0.55F, 0.35F, 0.45F, 0.85F, 1.0F, 0.65F};
        int[][] faces = {
                {3, 2, 1, 0},
                {4, 5, 6, 7},
                {5, 4, 0, 1},
                {4, 7, 3, 0},
                {7, 6, 2, 3},
                {6, 5, 1, 2}
        };
        double[][] uv = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};
        float[] color = new float[3];
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (int[] face : faces) {
            for (int i = 0; i < face.length; i++) {
                int corner = face[i];
                BubbleColors.sample(time + phases[corner], color);
                tessellator.setColorRGBA_F(color[0], color[1], color[2], 0.72F);
                tessellator.addVertexWithUV(
                        corners[corner][0],
                        corners[corner][1],
                        corners[corner][2],
                        uv[i][0],
                        uv[i][1]
                );
            }
        }
        tessellator.draw();
    }
}
