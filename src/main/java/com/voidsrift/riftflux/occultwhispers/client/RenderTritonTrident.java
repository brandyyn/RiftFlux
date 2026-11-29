package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public final class RenderTritonTrident implements IItemRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("riftflux", "textures/items/occultwhispers/trident_model.png");
    private final ModelTritonTrident model = new ModelTritonTrident();

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(0.91F, 0.05F, -1.03F);
            GL11.glRotatef(10.0F, 0.0F, -1.0F, 0.0F);
            GL11.glRotatef(60.0F, 0.0F, 0.0F, -1.0F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
            model.render(null, 0, 0, 0, 0, 0, 0.0625F);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
