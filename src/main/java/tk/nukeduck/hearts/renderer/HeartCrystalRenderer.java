/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.IIcon
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL12
 */
package tk.nukeduck.hearts.renderer;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.HeartCrystal;
import tk.nukeduck.hearts.block.TileEntityHeartLantern;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.registry.HeartsBlocks;

public class HeartCrystalRenderer
extends TileEntitySpecialRenderer {
    static final float TOOLTIP_PREVIEW_CRYSTAL_SCALE = 1.35f;
    static final float TOOLTIP_PREVIEW_LANTERN_SCALE = 1.4f;
    static final float TOOLTIP_PREVIEW_LANTERN_Y_OFFSET = 0.5f;
    private static final String WDMLA_ROOT = "com.gtnewhorizons.wdmla.";
    private static final String WAILA_ROOT = "mcp.mobius.waila.";
    private static final float FRAME_ITEM_SCALE = 0.5128205f;
    private static final float FRAME_ITEM_Y_OFFSET = -0.05f;
    private static final float FRAME_ITEM_HALF_WIDTH = 0.5f;
    private static final float FRAME_ITEM_BASE_Y = 0.25f;
    private static final float FRAME_ITEM_DEPTH = 0.0625f;
    private static final float FRAME_ITEM_BOB_Y = 0.1f;
    private static final float MODERN_CRYSTAL_Y_OFFSET = 0.1125f;
    private static final float MODERN_CRYSTAL_Z_OFFSET = 0.03125f;
    private static final float MODERN_CRYSTAL_XY_SCALE = 1.75f;
    private static final float MODERN_CRYSTAL_Z_SCALE = 7.0f;
    private static final float LANTERN_MODERN_CRYSTAL_Y_OFFSET = -1.41875f;
    private static final float LANTERN_MODERN_CRYSTAL_Z_OFFSET = 0.0f;
    private static final float LANTERN_MODERN_CRYSTAL_XY_SCALE = 0.7f;
    private static final float LANTERN_MODERN_CRYSTAL_Z_SCALE = 5.0f;
    protected static final ResourceLocation oldTexture = new ResourceLocation("hearts", "textures/models/heart_crystal.png");
    private static final ResourceLocation ENCHANTED_ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private final ItemStack crystalStack;
    private final ModelHeart model;

    public HeartCrystalRenderer() {
        this.crystalStack = new ItemStack(HeartsBlocks.crystal);
        this.model = new ModelHeart();
    }

    public void renderTileEntityAt(TileEntity tileentity, double d0, double d1, double d2, float f) {
        if (!(tileentity instanceof TileEntityHeartCrystal)) {
            return;
        }
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            if (HeartCrystal.config.getOldModel()) {
                this.renderOldCrystal(tileentity, d0, d1, d2, f);
                return;
            }
            this.renderModernCrystal(tileentity, d0, d1, d2, f);
        } finally {
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    protected void renderModernCrystal(TileEntity tileentity, double x, double y, double z, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslated((double)(x + 0.5), (double)(y + (double)MODERN_CRYSTAL_Y_OFFSET), (double)(z + 0.5));
        if (isTooltipPreviewRender()) {
            GL11.glScalef((float)TOOLTIP_PREVIEW_CRYSTAL_SCALE, (float)TOOLTIP_PREVIEW_CRYSTAL_SCALE, (float)TOOLTIP_PREVIEW_CRYSTAL_SCALE);
        }
        GL11.glRotatef((float)this.getRotation(tileentity, partialTicks), (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glTranslatef((float)0.0f, (float)0.0f, (float)MODERN_CRYSTAL_Z_OFFSET);
        GL11.glScalef((float)MODERN_CRYSTAL_XY_SCALE, (float)MODERN_CRYSTAL_XY_SCALE, (float)MODERN_CRYSTAL_Z_SCALE);
        this.renderModernCrystalGeometry(this.getTileRenderStack(tileentity), FRAME_ITEM_DEPTH * 0.5f);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    protected void renderModernCrystalInLantern(TileEntity tileentity, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)0.0f, (float)LANTERN_MODERN_CRYSTAL_Y_OFFSET, (float)LANTERN_MODERN_CRYSTAL_Z_OFFSET);
        GL11.glRotatef((float)this.getRotation(tileentity, partialTicks), (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glScalef((float)LANTERN_MODERN_CRYSTAL_XY_SCALE, (float)LANTERN_MODERN_CRYSTAL_XY_SCALE, (float)LANTERN_MODERN_CRYSTAL_Z_SCALE);
        this.renderModernCrystalGeometry(this.getTileRenderStack(tileentity), FRAME_ITEM_DEPTH * 0.5f);
        GL11.glPopMatrix();
    }

    protected void renderOldCrystalInLantern(TileEntity tileentity, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
        GL11.glTranslated((double)0.0, (double)-0.85, (double)0.0);
        GL11.glScaled((double)0.4, (double)0.4, (double)0.4);
        GL11.glRotatef((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        GL11.glRotatef((float)this.getRotation(tileentity, partialTicks), (float)0.0f, (float)1.0f, (float)0.0f);
        this.renderOldCrystalGeometry(this.getTileHeartColor(tileentity), 0.5f);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void renderOldCrystal(TileEntity tileentity, double x, double y, double z, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
        GL11.glTranslatef((float)((float)x + 0.5f), (float)((float)y + 1.5f), (float)((float)z + 0.5f));
        if (isTooltipPreviewRender()) {
            GL11.glScalef((float)TOOLTIP_PREVIEW_CRYSTAL_SCALE, (float)TOOLTIP_PREVIEW_CRYSTAL_SCALE, (float)TOOLTIP_PREVIEW_CRYSTAL_SCALE);
        }
        GL11.glRotatef((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        GL11.glRotatef((float)this.getRotation(tileentity, partialTicks), (float)0.0f, (float)1.0f, (float)0.0f);
        this.renderOldCrystalGeometry(this.getTileHeartColor(tileentity), 0.5f);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void renderModernCrystalGeometry(ItemStack stack, float zOffset) {
        ItemStack renderStack = this.getRenderStack(stack);
        if (renderStack.getItem() == null) {
            return;
        }
        IIcon icon = renderStack.getItem().getIcon(renderStack, 0);
        if (icon == null) {
            return;
        }
        TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
        ResourceLocation itemTexture = textureManager.getResourceLocation(renderStack.getItemSpriteNumber());
        textureManager.bindTexture(itemTexture);
        int heartColor = HeartColorData.getColor(renderStack);
        IIcon bakedIcon = BakedHeartCrystalTextures.getBlockIcon(heartColor);
        GL11.glPushMatrix();
        GL11.glEnable((int)GL12.GL_RESCALE_NORMAL);
        GL11.glTranslatef((float)0.0f, (float)FRAME_ITEM_BOB_Y, (float)0.0f);
        GL11.glScalef((float)FRAME_ITEM_SCALE, (float)FRAME_ITEM_SCALE, (float)FRAME_ITEM_SCALE);
        GL11.glTranslatef((float)0.0f, (float)FRAME_ITEM_Y_OFFSET, (float)0.0f);
        GL11.glRotatef((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glTranslatef((float)(0.0f - FRAME_ITEM_HALF_WIDTH), (float)(0.0f - FRAME_ITEM_BASE_Y), (float)zOffset);
        if (bakedIcon != null) {
            textureManager.bindTexture(TextureMap.locationBlocksTexture);
            ItemRenderer.renderItemIn2D(
                    Tessellator.instance,
                    bakedIcon.getMaxU(),
                    bakedIcon.getMinV(),
                    bakedIcon.getMinU(),
                    bakedIcon.getMaxV(),
                    bakedIcon.getIconWidth(),
                    bakedIcon.getIconHeight(),
                    FRAME_ITEM_DEPTH
            );
        } else if (heartColor == HeartColorData.NO_TINT
                || renderStack.getItem() instanceof tk.nukeduck.hearts.item.ItemHeartCrystal) {
            textureManager.bindTexture(itemTexture);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            ItemRenderer.renderItemIn2D(
                    (Tessellator)Tessellator.instance,
                    (float)icon.getMaxU(),
                    (float)icon.getMinV(),
                    (float)icon.getMinU(),
                    (float)icon.getMaxV(),
                    (int)icon.getIconWidth(),
                    (int)icon.getIconHeight(),
                    (float)FRAME_ITEM_DEPTH
            );
        } else {
            HeartTintRenderer.renderItemIn2D(
                    textureManager,
                    itemTexture,
                    icon,
                    heartColor,
                    FRAME_ITEM_DEPTH
            );
        }
        if (this.shouldRenderEnchantmentGlint()) {
            this.renderModernCrystalGlint(textureManager);
        }
        GL11.glDisable((int)GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private void renderModernCrystalGlint(TextureManager textureManager) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(768, 1, 1, 0);
        GL11.glColor4f(0.38f, 0.19f, 0.61f, 1.0f);
        textureManager.bindTexture(ENCHANTED_ITEM_GLINT);
        this.renderModernGlintPass(-50.0f, 3000L, 1.0f);
        this.renderModernGlintPass(10.0f, 4873L, -1.0f);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopAttrib();
    }

    private void renderModernGlintPass(float rotation, long period, float direction) {
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glScalef(0.125f, 0.125f, 0.125f);
        float scroll = (float)(Minecraft.getSystemTime() % period) / (float)period * 8.0f * direction;
        GL11.glTranslatef(scroll, 0.0f, 0.0f);
        GL11.glRotatef(rotation, 0.0f, 0.0f, 1.0f);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        ItemRenderer.renderItemIn2D(Tessellator.instance, 0.0f, 0.0f, 1.0f, 1.0f, 256, 256, FRAME_ITEM_DEPTH);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
    }

    private void renderOldCrystalGeometry(int color, float alpha) {
        this.bindOldCrystalTexture();
        if (color == HeartColorData.NO_TINT) {
            GL11.glColor4f(1.0f, 1.0f, 1.0f, alpha);
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        } else {
            this.renderOldHeartTint(color, alpha);
        }
        if (!this.shouldRenderEnchantmentGlint()) {
            return;
        }

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(768, 1, 1, 0);
        GL11.glColor4f(0.38f, 0.19f, 0.61f, 1.0f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(ENCHANTED_ITEM_GLINT);
        this.renderOldGlintPass(-50.0f, 3000L, 1.0f);
        this.renderOldGlintPass(10.0f, 4873L, -1.0f);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopAttrib();
    }

    private void renderOldHeartTint(int color, float alpha) {
        ResourceLocation bakedTexture = BakedHeartCrystalTextures.getModelTexture(color);
        Minecraft.getMinecraft().getTextureManager().bindTexture(
                bakedTexture == null ? oldTexture : bakedTexture
        );
        GL11.glColor4f(1.0f, 1.0f, 1.0f, alpha);
        this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
    }

    private void renderOldGlintPass(float rotation, long period, float direction) {
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glScalef(0.125f, 0.125f, 0.125f);
        float scroll = (float)(Minecraft.getSystemTime() % period) / (float)period * 8.0f * direction;
        GL11.glTranslatef(scroll, 0.0f, 0.0f);
        GL11.glRotatef(rotation, 0.0f, 0.0f, 1.0f);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
    }

    private boolean shouldRenderEnchantmentGlint() {
        return HeartCrystal.config != null && HeartCrystal.config.isEnchantmentGlintEnabled();
    }

    private ItemStack getRenderStack(ItemStack stack) {
        return stack != null ? stack : this.crystalStack;
    }

    private ItemStack getTileRenderStack(TileEntity tileEntity) {
        return this.getCrystalStackForColor(this.getTileHeartColor(tileEntity));
    }

    private ItemStack getCrystalStackForColor(int color) {
        ItemStack stack = this.crystalStack.copy();
        HeartColorData.setColor(stack, color);
        return stack;
    }

    private int getTileHeartColor(TileEntity tileEntity) {
        if (tileEntity instanceof TileEntityHeartCrystal) {
            return ((TileEntityHeartCrystal)tileEntity).getHeartColor();
        }
        if (tileEntity instanceof TileEntityHeartLantern) {
            return ((TileEntityHeartLantern)tileEntity).getHeartColor();
        }
        return HeartColorData.NO_TINT;
    }

    private void bindOldCrystalTexture() {
        Minecraft.getMinecraft().getTextureManager().bindTexture(oldTexture);
    }

    static boolean isTooltipPreviewRender() {
        // WAILA/WDMLA previews draw from the HUD after the world pass closes. Skipping the
        // stack walk during world rendering removes a per-TESR, per-frame stack capture.
        if (com.voidsrift.riftflux.client.WorldRenderPass.isActive()) {
            return false;
        }
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stack) {
            String className = element.getClassName();
            if (className == null) {
                continue;
            }
            if (className.startsWith(WDMLA_ROOT) || className.startsWith(WAILA_ROOT)) {
                return true;
            }
        }
        return false;
    }

    protected float getRotation(TileEntity tileentity, float partialTicks) {
        long ticks = 0L;
        if (Minecraft.getMinecraft().theWorld != null) {
            ticks = Minecraft.getMinecraft().theWorld.getTotalWorldTime();
        } else if (tileentity.getWorldObj() != null) {
            ticks = tileentity.getWorldObj().getTotalWorldTime();
        }
        long seed = (long)tileentity.xCoord * 31L + (long)tileentity.yCoord * 17L + (long)tileentity.zCoord * 13L;
        return (float)((ticks * 2L + seed) % 360L) + partialTicks * 2.0f;
    }
}
