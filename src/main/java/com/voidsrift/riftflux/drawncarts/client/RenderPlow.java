package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import com.voidsrift.riftflux.drawncarts.entity.EntityPlow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Port of AstikorCarts' {@code PlowRenderer}: the tools sit at the ends of the blade shafts. */
public final class RenderPlow extends RenderDrawn {
    public static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/entity/drawncarts/plow.png");
    private static final float SCALE = 0.0625F;

    public RenderPlow() {
        super(new ModelPlow(), TEXTURE);
    }

    @Override
    protected void renderContents(EntityDrawn cart, float delta) {
        EntityPlow plow = (EntityPlow) cart;
        ModelPlow model = (ModelPlow) this.model;
        for (int i = 0; i < EntityPlow.TOOL_SLOTS; i++) {
            ItemStack stack = plow.getToolStack(i);
            if (stack == null) {
                continue;
            }
            GL11.glPushMatrix();
            model.body.postRender(SCALE);
            model.parts.postRender(SCALE);
            model.shaftUpper[i].postRender(SCALE);
            model.shaftLower[i].postRender(SCALE);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.25F, 0.0625F, 0.0F);
            if (isBlock3d(stack)) {
                GL11.glTranslatef(0.0F, -0.1F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            }
            renderItem(cart.worldObj, stack);
            GL11.glPopMatrix();
        }
    }
}
