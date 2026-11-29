package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class RenderMunichBook extends TileEntitySpecialRenderer {
    private static final ResourceLocation BROKEN = new ResourceLocation("riftflux",
            "textures/blocks/occultwhispers/munich_model.png");
    private static final ResourceLocation RESTORED = new ResourceLocation("riftflux",
            "textures/blocks/occultwhispers/munich_restored_model.png");
    private final ModelRenderer[] parts;
    private final Block restored;

    public RenderMunichBook(Block restored) {
        this.restored = restored;
        ModelBase book = new ModelBase() {};
        book.textureWidth = 64;
        book.textureHeight = 32;
        parts = new ModelRenderer[]{part(book, -7, 16.5F, 6, 14, 7, 1),
                part(book, -7, 23, -7, 14, 1, 13), part(book, -7, 16, -7, 14, 1, 13),
                part(book, -6.5F, 17, -6.5F, 13, 6, 13)};
    }

    private static ModelRenderer part(ModelBase book, float x, float y, float z, int width, int height, int depth) {
        ModelRenderer part = new ModelRenderer(book, 0, 0);
        part.mirror = true;
        part.addBox(0, 0, 0, width, height, depth);
        part.setRotationPoint(x, y, z);
        return part;
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float ticks) {
        bindTexture(tile.getBlockType() == restored ? RESTORED : BROKEN);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y + 1.5, z + 0.5);
        GL11.glRotatef(180, 0, 0, 1);
        GL11.glRotatef(90 * (tile.getBlockMetadata() & 3), 0, 1, 0);
        for (ModelRenderer part : parts) {
            part.render(0.0625F);
        }
        GL11.glPopMatrix();
    }
}
