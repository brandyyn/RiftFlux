package net.nmccoy.legendgear.legacy.render;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.nmccoy.legendgear.legacy.items.Quiver;
import org.lwjgl.opengl.GL11;
import zairus.worldexplorer.core.helpers.ColorHelper;

/** Draws the arrow type stored by a legacy LegendGear quiver in inventory slots. */
@SideOnly(Side.CLIENT)
public final class QuiverItemRenderer implements IItemRenderer {
    private static final RenderItem RENDER_ITEM = new RenderItem();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        if (stack == null || stack.getItem() == null) {
            return;
        }

        boolean lightingEnabled = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean alphaTestEnabled = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            int count = Quiver.getArrowCount(stack);
            renderIcon(stack, 0, 0, 0);
            if (count >= 100) {
                renderIcon(stack, 3, -10, 0);
            }
            if (count >= 10) {
                renderIcon(stack, 2, -5, 0);
            }
            renderIcon(stack, 1, 0, 0);
            renderArrowOverlayAt(stack, 0, 0);

        } finally {
            if (lightingEnabled) {
                GL11.glEnable(GL11.GL_LIGHTING);
            } else {
                GL11.glDisable(GL11.GL_LIGHTING);
            }
            if (alphaTestEnabled) {
                GL11.glEnable(GL11.GL_ALPHA_TEST);
            } else {
                GL11.glDisable(GL11.GL_ALPHA_TEST);
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** Draw the stored arrow over a quiver at the supplied GUI origin. */
    public static void renderArrowOverlayAt(ItemStack quiverStack, int originX, int originY) {
        if (quiverStack == null || !(quiverStack.getItem() instanceof Quiver)) {
            return;
        }
        ItemStack arrow = Quiver.getStoredArrow(quiverStack);
        if (arrow == null || arrow.getItem() == null) {
            return;
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glTranslatef(originX + ModConfig.legendGearLegacyQuiverArrowIconX,
                    originY + ModConfig.legendGearLegacyQuiverArrowIconY, 0.0F);
            GL11.glScalef(0.5F, 0.5F, 1.0F);
            RenderItem renderItem = RenderItem.getInstance();
            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft != null) {
                renderStoredArrowIcon(renderItem, minecraft, arrow);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static void renderStoredArrowIcon(RenderItem renderItem, Minecraft minecraft, ItemStack arrow) {
        Item item = arrow.getItem();
        int renderPasses = Math.max(1, item.getRenderPasses(arrow.getItemDamage()));
        for (int pass = 0; pass < renderPasses; pass++) {
            IIcon icon = item.getIconFromDamageForRenderPass(arrow.getItemDamage(), pass);
            if (icon == null) {
                continue;
            }
            minecraft.getTextureManager().bindTexture(
                    arrow.getItemSpriteNumber() == 0
                            ? TextureMap.locationBlocksTexture
                            : TextureMap.locationItemsTexture
            );
            ColorHelper.glSetColor(item.getColorFromItemStack(arrow, pass), 1.0F);
            renderItem.renderIcon(0, 0, icon, 16, 16);
        }
    }

    private static void renderIcon(ItemStack stack, int pass, int x, int y) {
        IIcon icon = stack.getItem().getIconFromDamageForRenderPass(stack.getItemDamage(), pass);
        if (icon == null) {
            return;
        }
        ColorHelper.glSetColor(stack.getItem().getColorFromItemStack(stack, pass), 1.0F);
        RENDER_ITEM.renderIcon(x, y, icon, 16, 16);
    }

}
