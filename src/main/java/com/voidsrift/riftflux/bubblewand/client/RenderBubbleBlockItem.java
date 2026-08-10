package com.voidsrift.riftflux.bubblewand.client;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public final class RenderBubbleBlockItem implements IItemRenderer {
    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return helper == ItemRendererHelper.ENTITY_BOBBING
                || helper == ItemRendererHelper.ENTITY_ROTATION
                || helper == ItemRendererHelper.INVENTORY_BLOCK;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        try {
            float scale = type == ItemRenderType.INVENTORY ? 0.9F : 0.65F;
            GL11.glScalef(scale, scale, scale);
            RenderBubbleBlock.renderBubble(
                    0.0D,
                    0.0D,
                    0.0D,
                    1.0F,
                    System.currentTimeMillis() / 50L,
                    0,
                    0,
                    0,
                    0.0F,
                    0x00F000F0
            );
        } finally {
            GL11.glPopMatrix();
        }
    }
}
