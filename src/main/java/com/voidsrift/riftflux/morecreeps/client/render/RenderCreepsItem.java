package com.voidsrift.riftflux.morecreeps.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Renders an entity as a camera-facing item sprite (1.2.5 {@code CREEPSRenderMoreCreepsItems}): half-size, facing
 * the camera. The sprite is either an item's icon or a {@link CreepsProjectileIcons.Sprite}.
 */
@SideOnly(Side.CLIENT)
public class RenderCreepsItem extends Render {
    protected final Item item;
    protected final CreepsProjectileIcons.Sprite sprite;

    public RenderCreepsItem(Item item, float shadowSize) {
        this.item = item;
        this.sprite = null;
        this.shadowSize = shadowSize;
    }

    public RenderCreepsItem(Item item) {
        this(item, 0.0F);
    }

    public RenderCreepsItem(CreepsProjectileIcons.Sprite sprite) {
        this.item = null;
        this.sprite = sprite;
        this.shadowSize = 0.0F;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationItemsTexture;
    }

    /** Icon to draw for {@code entity}: the sprite, else the item's damage-0 icon. */
    protected IIcon getIcon(Entity entity) {
        return sprite != null ? sprite.getIcon() : item.getIconFromDamage(0);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        IIcon icon = getIcon(entity);
        if (icon == null) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        bindEntityTexture(entity);

        float minU = icon.getMinU();
        float maxU = icon.getMaxU();
        float minV = icon.getMinV();
        float maxV = icon.getMaxV();

        GL11.glRotatef(180.0F - renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-renderManager.playerViewX, 1.0F, 0.0F, 0.0F);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        tessellator.addVertexWithUV(-0.5D, -0.25D, 0.0D, minU, maxV);
        tessellator.addVertexWithUV(0.5D, -0.25D, 0.0D, maxU, maxV);
        tessellator.addVertexWithUV(0.5D, 0.75D, 0.0D, maxU, minV);
        tessellator.addVertexWithUV(-0.5D, 0.75D, 0.0D, minU, minV);
        tessellator.draw();

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }
}
