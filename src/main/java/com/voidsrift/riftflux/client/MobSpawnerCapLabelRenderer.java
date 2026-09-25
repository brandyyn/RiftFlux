package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.spawner.MobSpawnerCapState;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(Side.CLIENT)
public final class MobSpawnerCapLabelRenderer {
    private static final MobSpawnerCapLabelRenderer INSTANCE = new MobSpawnerCapLabelRenderer();
    private static final float LABEL_SCALE = 0.02666667F;
    private static final int ATTRIB_MASK = GL11.GL_ENABLE_BIT
            | GL11.GL_CURRENT_BIT
            | GL11.GL_COLOR_BUFFER_BIT
            | GL11.GL_DEPTH_BUFFER_BIT
            | GL11.GL_LIGHTING_BIT
            | GL11.GL_TEXTURE_BIT;
    private static boolean bootstrapped;

    private MobSpawnerCapLabelRenderer() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    @SubscribeEvent
    public void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
        if (event.target == null || event.target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }

        TileEntity tile = event.player.worldObj.getTileEntity(
                event.target.blockX,
                event.target.blockY,
                event.target.blockZ
        );
        if (!(tile instanceof TileEntityMobSpawner)) {
            return;
        }

        MobSpawnerBaseLogic logic = ((TileEntityMobSpawner) tile).func_145881_a();
        if (!(logic instanceof MobSpawnerCapState)) {
            return;
        }
        MobSpawnerCapState state = (MobSpawnerCapState) logic;
        int cap = state.riftflux$getSyncedSpawnCap();
        String text = cap == 0
                ? "Infinite"
                : Math.max(0, cap - state.riftflux$getSpawnedMobCount()) + "/" + cap;
        this.renderLabel(event.player, event.partialTicks, text, tile.xCoord, tile.yCoord, tile.zCoord);
    }

    private void renderLabel(
            EntityPlayer player,
            float partialTicks,
            String text,
            int blockX,
            int blockY,
            int blockZ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        FontRenderer font = minecraft.fontRenderer;
        RenderManager renderManager = RenderManager.instance;
        double cameraX = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
        double cameraY = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
        double cameraZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;

        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushAttrib(ATTRIB_MASK);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(
                    blockX + 0.5D - cameraX,
                    blockY + 1.0D + ModConfig.mobSpawnerCapTextHeightOffset - cameraY,
                    blockZ + 0.5D - cameraZ
            );
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-LABEL_SCALE, -LABEL_SCALE, LABEL_SCALE);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

            int halfWidth = font.getStringWidth(text) / 2;
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            if (ModConfig.showMobSpawnerCapTextBackground) {
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                Tessellator tessellator = Tessellator.instance;
                tessellator.startDrawingQuads();
                tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.35F);
                tessellator.addVertex(-halfWidth - 2, -2, 0.0D);
                tessellator.addVertex(-halfWidth - 2, 9, 0.0D);
                tessellator.addVertex(halfWidth + 2, 9, 0.0D);
                tessellator.addVertex(halfWidth + 2, -2, 0.0D);
                tessellator.draw();
                GL11.glEnable(GL11.GL_TEXTURE_2D);
            }
            font.drawString(text, -halfWidth, 0, 0x80FFFFFF);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            font.drawString(text, -halfWidth, 0, 0xFFFFFFFF);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY
            );
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }
}
