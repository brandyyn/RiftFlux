package com.voidsrift.riftflux.client.worldtooltips;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(Side.CLIENT)
public final class WorldTooltip {
    private static final float SCALE = 0.016666668F;
    private static final int ATTRIB_MASK = GL11.GL_ENABLE_BIT
            | GL11.GL_COLOR_BUFFER_BIT
            | GL11.GL_CURRENT_BIT
            | GL11.GL_DEPTH_BUFFER_BIT
            | GL11.GL_LIGHTING_BIT
            | GL11.GL_TEXTURE_BIT;

    private final EntityItem entity;
    private final Item item;
    private final int itemDamage;
    private final int stackSize;
    private final String displayName;
    private final EnumChatFormatting rarityFormatting;
    private final String firstLine;
    private final String secondLine;
    private final int lineCount;
    private final int backgroundColor;
    private final int overrideOutlineColor;
    private final int alphaBits;
    private final boolean overrideOutline;
    private final boolean includeModName;
    private final int width;
    private final int height;

    public WorldTooltip(EntityItem entity) {
        this.entity = entity;
        this.overrideOutline = ModConfig.worldTooltipsOverrideOutline;
        this.alphaBits = ((int) (clamp(ModConfig.worldTooltipsTransparency, 0.0F, 1.0F) * 255.0F) & 0xFF) << 24;
        this.backgroundColor = ModConfig.worldTooltipsBackgroundColor & 0xFFFFFF;
        this.overrideOutlineColor = ModConfig.worldTooltipsOutlineColor & 0xFFFFFF;

        ItemStack stack = entity != null ? entity.getEntityItem() : null;
        if (stack == null || stack.getItem() == null) {
            this.item = null;
            this.itemDamage = 0;
            this.stackSize = 0;
            this.displayName = null;
            this.rarityFormatting = EnumChatFormatting.WHITE;
            this.firstLine = null;
            this.secondLine = null;
            this.lineCount = 0;
            this.includeModName = false;
            this.width = 0;
            this.height = 0;
            return;
        }

        this.item = stack.getItem();
        this.itemDamage = stack.getItemDamage();
        this.stackSize = stack.stackSize;
        this.displayName = stack.getDisplayName();
        this.rarityFormatting = resolveRarityFormatting(stack);
        this.includeModName = !ModConfig.worldTooltipsHideModName && !WorldTooltipClient.shouldHideModName();
        this.firstLine = stack.stackSize > 1 ? stack.stackSize + " x " + displayName : displayName;
        this.secondLine = includeModName
                ? EnumChatFormatting.BLUE.toString() + EnumChatFormatting.ITALIC + WorldTooltipClient.getModName(item) + EnumChatFormatting.RESET
                : null;
        this.lineCount = includeModName ? 2 : 1;

        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer fontRenderer = mc.fontRenderer;
        int maxWidth = Math.max(4, fontRenderer.getStringWidth(firstLine));
        if (secondLine != null) {
            maxWidth = Math.max(maxWidth, fontRenderer.getStringWidth(secondLine));
        }
        this.width = maxWidth;
        this.height = computeHeight(lineCount);
    }

    public boolean isRenderable() {
        return entity != null && !entity.isDead && lineCount > 0 && width > 0 && height > 0;
    }

    public boolean isStillValid(EntityItem currentEntity) {
        if (currentEntity == null || currentEntity != entity || currentEntity.isDead) {
            return false;
        }

        ItemStack stack = currentEntity.getEntityItem();
        if (stack == null || stack.getItem() == null || stack.getItem() != item) {
            return false;
        }

        if (stack.getItemDamage() != itemDamage
                || stack.stackSize != stackSize
                || !safeEquals(displayName, stack.getDisplayName())
                || resolveRarityFormatting(stack) != rarityFormatting) {
            return false;
        }

        if (ModConfig.worldTooltipsOverrideOutline != overrideOutline
                || (((int) (clamp(ModConfig.worldTooltipsTransparency, 0.0F, 1.0F) * 255.0F) & 0xFF) << 24) != alphaBits
                || (ModConfig.worldTooltipsBackgroundColor & 0xFFFFFF) != backgroundColor
                || (ModConfig.worldTooltipsOutlineColor & 0xFFFFFF) != overrideOutlineColor) {
            return false;
        }

        return includeModName == (!ModConfig.worldTooltipsHideModName && !WorldTooltipClient.shouldHideModName());
    }

    public int size() {
        return lineCount;
    }

    public String getLine(int index) {
        if (index == 0) {
            return firstLine;
        }
        if (index == 1 && secondLine != null) {
            return secondLine;
        }
        throw new IndexOutOfBoundsException("Invalid world tooltip line index: " + index);
    }

    public EnumChatFormatting getRarityFormatting() {
        return rarityFormatting;
    }

    public void render(Minecraft mc, float partialTicks) {
        float textScale = clamp(ModConfig.worldTooltipsTextScale, 0.25F, 4.0F);
        int outlineRgb = overrideOutline
                ? overrideOutlineColor
                : WorldTooltipClient.getRarityColor(rarityFormatting, overrideOutlineColor);
        int outlinePrimary = withAlpha((outlineRgb & 0xFEFEFE) >> 1, alphaBits);
        int outlineSecondary = withAlpha(((outlinePrimary & 0xFFFFFF) & 0xFEFEFE) >> 1, alphaBits);

        double x = interpolate(entity.prevPosX, entity.posX, partialTicks) - RenderManager.renderPosX;
        double y = interpolate(entity.prevPosY, entity.posY, partialTicks) - RenderManager.renderPosY
                + ModConfig.worldTooltipsVerticalOffset;
        double z = interpolate(entity.prevPosZ, entity.posZ, partialTicks) - RenderManager.renderPosZ;
        int drawX = -width / 2;
        int drawY = -height;

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        // Preserve only the state this renderer mutates so the tooltip is isolated without the overhead of GL_ALL_ATTRIB_BITS.
        GL11.glPushAttrib(ATTRIB_MASK);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x, y, z);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-RenderManager.instance.playerViewY + 180.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(SCALE * textScale, -SCALE * textScale, SCALE * textScale);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

            drawTooltipBackground(
                    drawX,
                    drawY,
                    width,
                    height,
                    withAlpha(backgroundColor, alphaBits),
                    outlinePrimary,
                    outlineSecondary
            );
            drawTooltipText(mc.fontRenderer, drawX, drawY, alphaBits);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTextureBinding);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    private void drawTooltipText(FontRenderer fontRenderer, int drawX, int drawY, int alphaBits) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        for (int i = 0; i < size(); i++) {
            String line = getLine(i);
            if (i == 0) {
                line = rarityFormatting + line;
            }
            fontRenderer.drawString(line, drawX, drawY, 0xFFFFFF | alphaBits, true);
            if (i == 0) {
                drawY += 2;
            }
            drawY += 10;
        }
    }

    private static void drawTooltipBackground(int x, int y, int width, int height, int colorPrimary, int colorOutline, int colorSecondary) {
        drawGradientRect(x - 3, y - 4, width + 6, 1, colorPrimary, colorPrimary);
        drawGradientRect(x - 3, y + height + 3, width + 6, 1, colorPrimary, colorPrimary);
        drawGradientRect(x - 3, y - 3, width + 6, height + 6, colorPrimary, colorPrimary);
        drawGradientRect(x - 4, y - 3, 1, height + 6, colorPrimary, colorPrimary);
        drawGradientRect(x + width + 3, y - 3, 1, height + 6, colorPrimary, colorPrimary);
        drawGradientRect(x - 3, y - 2, 1, height + 4, colorOutline, colorSecondary);
        drawGradientRect(x + width + 2, y - 2, 1, height + 4, colorOutline, colorSecondary);
        drawGradientRect(x - 3, y - 3, width + 6, 1, colorOutline, colorOutline);
        drawGradientRect(x - 3, y + height + 2, width + 6, 1, colorSecondary, colorSecondary);
    }

    private static void drawGradientRect(int x, int y, int width, int height, int colorTop, int colorBottom) {
        int right = x + width;
        int bottom = y + height;
        float alphaTop = (float) (colorTop >> 24 & 0xFF) / 255.0F;
        float redTop = (float) (colorTop >> 16 & 0xFF) / 255.0F;
        float greenTop = (float) (colorTop >> 8 & 0xFF) / 255.0F;
        float blueTop = (float) (colorTop & 0xFF) / 255.0F;
        float alphaBottom = (float) (colorBottom >> 24 & 0xFF) / 255.0F;
        float redBottom = (float) (colorBottom >> 16 & 0xFF) / 255.0F;
        float greenBottom = (float) (colorBottom >> 8 & 0xFF) / 255.0F;
        float blueBottom = (float) (colorBottom & 0xFF) / 255.0F;

        Tessellator tessellator = Tessellator.instance;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(redTop, greenTop, blueTop, alphaTop);
        tessellator.addVertex(right, y, 0.0D);
        tessellator.addVertex(x, y, 0.0D);
        tessellator.setColorRGBA_F(redBottom, greenBottom, blueBottom, alphaBottom);
        tessellator.addVertex(x, bottom, 0.0D);
        tessellator.addVertex(right, bottom, 0.0D);
        tessellator.draw();

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private static int computeHeight(int lineCount) {
        if (lineCount <= 0) {
            return 0;
        }
        return lineCount == 1 ? 8 : 8 + 2 + (lineCount - 1) * 10;
    }

    private static int withAlpha(int rgb, int alphaBits) {
        return (rgb & 0xFFFFFF) | alphaBits;
    }

    private static EnumChatFormatting resolveRarityFormatting(ItemStack stack) {
        if (stack == null || stack.getRarity() == null || stack.getRarity().rarityColor == null) {
            return EnumChatFormatting.WHITE;
        }
        return stack.getRarity().rarityColor;
    }

    private static boolean safeEquals(String left, String right) {
        return left == null ? right == null : left.equals(right);
    }

    private static double interpolate(double previous, double current, float partialTicks) {
        return previous + (current - previous) * partialTicks;
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }
}
