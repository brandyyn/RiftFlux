package com.voidsrift.riftflux.vortex.client;

import com.voidsrift.riftflux.vortex.client.texture.StarmetalTexture;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(Side.CLIENT)
public final class StarSparkleOverlayRenderer {
    private static final String OVERLAY_NAME = "riftflux:star_sparkle_overlay";
    private static boolean bootstrapped;
    private static volatile IIcon overlayIcon;
    // Client render thread only.
    private static final java.nio.ByteBuffer COLOR_MASK = org.lwjgl.BufferUtils.createByteBuffer(16);

    private StarSparkleOverlayRenderer() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(new StarSparkleOverlayRenderer());
    }

    @SubscribeEvent
    public void registerOverlay(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == 1) {
            overlayIcon = StarmetalTexture.registerOverlay(event.map, OVERLAY_NAME);
        }
    }

    public static boolean hasOverlay(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        IIcon baseIcon = stack.getIconIndex();
        return overlayIcon != null
                && StarSparkleContent.has(stack)
                && baseIcon != null
                && !StarmetalTexture.isCompositeIcon(baseIcon);
    }

    public static void renderInventoryOverlay(
            RenderItem renderer,
            TextureManager textureManager,
            ItemStack stack,
            int x,
            int y
    ) {
        if (!hasOverlay(stack)) {
            return;
        }
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        boolean[] mask = captureWriteMask();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_CURRENT_BIT);
        try {
            textureManager.bindTexture(TextureMap.locationItemsTexture);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glColorMask(false, false, false, true);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            renderer.renderIcon(x, y, stack.getIconIndex(), 16, 16);
            GL11.glColorMask(true, true, true, false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_DST_ALPHA, GL11.GL_ONE);
            renderer.renderIcon(x, y, overlayIcon, 16, 16);
        } finally {
            GL11.glPopAttrib();
            restoreWriteMask(mask);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    public static void renderHeldOverlay(Tessellator tessellator, ItemStack stack) {
        renderHeldOverlay(tessellator, 0, 0, 0.0625F, stack);
    }

    public static void renderHeldOverlay(Tessellator tessellator, int width, int height, float thickness, ItemStack stack) {
        if (!hasOverlay(stack)) {
            return;
        }
        IIcon baseIcon = stack.getIconIndex();
        if (baseIcon == null) {
            return;
        }
        width = baseIcon.getIconWidth();
        height = baseIcon.getIconHeight();
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(previousMatrixMode);
        boolean[] mask = captureWriteMask();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_CURRENT_BIT);
        try {
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDepthMask(false);
            GL11.glColorMask(false, false, false, true);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            // Match ItemRenderer's parameter order: maxU, minV, minU, maxV.
            ItemRenderer.renderItemIn2D(
                    tessellator,
                    baseIcon.getMaxU(),
                    baseIcon.getMinV(),
                    baseIcon.getMinU(),
                    baseIcon.getMaxV(),
                    width,
                    height,
                    thickness
            );
            GL11.glColorMask(true, true, true, false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_DST_ALPHA, GL11.GL_ONE);
            ItemRenderer.renderItemIn2D(
                    tessellator,
                    overlayIcon.getMaxU(),
                    overlayIcon.getMinV(),
                    overlayIcon.getMinU(),
                    overlayIcon.getMaxV(),
                    width,
                    height,
                    thickness
            );
        } finally {
            GL11.glPopAttrib();
            restoreWriteMask(mask);
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glPopMatrix();
            GL11.glMatrixMode(previousMatrixMode);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    /**
     * Angelica emulates the attribute stack and caches colour/depth write masks, so a
     * pop can leave RGB writes disabled and make later items and skins invisible or black.
     * Restore the masks explicitly instead of trusting the attribute stack.
     */
    private static boolean[] captureWriteMask() {
        COLOR_MASK.clear();
        GL11.glGetBoolean(GL11.GL_COLOR_WRITEMASK, COLOR_MASK);
        return new boolean[] {
                COLOR_MASK.get(0) != 0, COLOR_MASK.get(1) != 0, COLOR_MASK.get(2) != 0, COLOR_MASK.get(3) != 0,
                GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK)
        };
    }

    private static void restoreWriteMask(boolean[] mask) {
        GL11.glColorMask(mask[0], mask[1], mask[2], mask[3]);
        GL11.glDepthMask(mask[4]);
    }
}
