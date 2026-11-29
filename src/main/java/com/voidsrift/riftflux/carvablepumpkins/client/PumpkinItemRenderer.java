package com.voidsrift.riftflux.carvablepumpkins.client;

import com.voidsrift.riftflux.carvablepumpkins.CarvablePumpkinsContent;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinFaceData;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/** Reuses scratch data; reads current item NBT without caching mutable item state. */
public final class PumpkinItemRenderer implements IItemRenderer {
    private final PumpkinFaceData appearance = new PumpkinFaceData();
    private final NBTTagCompound blank = new NBTTagCompound();
    private final PumpkinRenderer renderer = new PumpkinRenderer();
    private final RenderBlocks blocks = new RenderBlocks();
    public PumpkinItemRenderer() {
        // This renderer owns a fixed full-cube RenderBlocks instance; initialise
        // its bounds once rather than leaving the default zero-volume bounds.
        blocks.setRenderBounds(0,0,0,1,1,1);
    }
    @Override public boolean handleRenderType(ItemStack item,ItemRenderType type) { return type!=ItemRenderType.FIRST_PERSON_MAP; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack item,ItemRendererHelper helper) { return true; }
    @Override public void renderItem(ItemRenderType type,ItemStack item,Object... context) {
        if (!appearance.readFromItem(item)) appearance.read(blank);
        // Scope only the texture binding owned by this draw. The compatibility
        // accessor uses Angelica's tracked state and valid core texture enums
        // on vanilla/Beddium; no lighting or attribute-stack queries are needed.
        int previousTexture=GlTextureStateCompat.bindingForUnit(GlTextureStateCompat.activeTexture());
        GL11.glPushMatrix();
        try {
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            if(type==ItemRenderType.EQUIPPED||type==ItemRenderType.EQUIPPED_FIRST_PERSON) GL11.glTranslated(.5,.5,.5);
            if(type==ItemRenderType.INVENTORY) {
                // Present an actually carved side in the inventory thumbnail;
                // a single drawing on the back must not look like a blank item.
                int front=-1;
                for(int side=2;side<=5&&front<0;side++) for(int row:appearance.face(side)) if(row!=0) { front=side;break; }
                // Forge's inventory helper reflects Z before its X/Y rotations;
                // the visible front is SOUTH, unlike the dropped-item camera.
                if(front==2) GL11.glRotated(180,0,1,0);
                else if(front==4) GL11.glRotated(90,0,1,0);
                else if(front==5) GL11.glRotated(-90,0,1,0);
            }
            renderer.renderInventoryBlock(CarvablePumpkinsContent.pumpkin,0,renderer.getRenderId(),blocks);
            if (!appearance.isEmpty()) {
                Tessellator.instance.startDrawingQuads();
                PumpkinRenderer.renderCarvings(appearance,null,CarvablePumpkinsContent.pumpkin,-.5,-.5,-.5);
                Tessellator.instance.draw();
            }
        } finally { GL11.glPopMatrix();GlTextureStateCompat.bind(previousTexture); }
    }
}
