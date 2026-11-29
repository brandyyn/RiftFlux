package com.voidsrift.riftflux.carvablepumpkins.client;

import com.voidsrift.riftflux.carvablepumpkins.CarvablePumpkinsContent;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinCarvingStyle;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinFaceData;
import com.voidsrift.riftflux.carvablepumpkins.TileEntityCarvablePumpkin;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

/** Opaque atlas geometry changes vertex attributes, never global world-render GL state. */
public final class PumpkinRenderer implements ISimpleBlockRenderingHandler {
    @Override public int getRenderId() { return CarvablePumpkinsContent.renderId; }
    @Override public boolean shouldRender3DInInventory(int modelId) { return true; }
    @Override public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        if (renderer.hasOverrideBlockTexture()) return renderer.renderStandardBlock(block,x,y,z);
        net.minecraft.tileentity.TileEntity tile = world.getTileEntity(x,y,z);
        if (!(tile instanceof TileEntityCarvablePumpkin)) return renderer.renderStandardBlock(block,x,y,z);
        PumpkinFaceData data = ((TileEntityCarvablePumpkin)tile).data;
        // Vanilla selects AO using the block's static light value. Our light is
        // per tile, so explicitly select the same path as emissive Chisel and
        // vanilla jack-o'-lantern blocks without changing unlit pumpkins.
        boolean rendered=data.lit?renderer.renderStandardBlockWithColorMultiplier(block,x,y,z,1,1,1)
                :renderer.renderStandardBlock(block,x,y,z);
        if (data.isEmpty()) return rendered;
        renderCarvings(data,world,block,x,y,z);
        return true;
    }
    public static void renderCarvings(PumpkinFaceData data,IBlockAccess world,Block block,double x,double y,double z) {
        IIcon icon = PumpkinPresets.tintIcon;
        if (icon == null) return;
        Tessellator t = Tessellator.instance;
        int brightness=0xF000F0;
        if(world!=null&&!data.lit) {
            int sky=0,light=0;
            // Share one surrounding-light result across all carved sides. This
            // reuses the four samples without adding axis-dependent shading.
            for(int side=2;side<=5;side++) {
                int dx=side==4?-1:side==5?1:0,dz=side==2?-1:side==3?1:0;
                int sample=block.getMixedBrightnessForBlock(world,(int)x+dx,(int)y,(int)z+dz);
                sky=Math.max(sky,(sample>>>16)&65535);light=Math.max(light,sample&65535);
            }
            brightness=(sky<<16)|light;
        }
        for (int side=2;side<=5;side++) {
            int dx=side==4?-1:side==5?1:0, dz=side==2?-1:side==3?1:0;
            if (world!=null && !block.shouldSideBeRendered(world,(int)x+dx,(int)y,(int)z+dz,side)) continue;
            if (world!=null) t.setBrightness(brightness);
            t.setNormal(dx,0,dz);
            int[] rows=data.face(side);
            float shade=1F;
            for (int v=0;v<16;v++) for(int u=0;u<16;u++) {
                if ((rows[v] & (1<<u))==0) continue;
                double l=u/16D,r=(u+1)/16D,top=v/16D,bottom=(v+1)/16D;
                int rgb=PumpkinCarvingStyle.pixel(rows,u,v,data.lit,data.tint,data.orangeOutline,data.outlineDisabled);
                quad(t,icon,side,x,y,z,l,top,r,bottom,rgb,shade);
            }
        }
    }
    private static void quad(Tessellator t,IIcon icon,int side,double x,double y,double z,double l,double top,double r,double bottom,int rgb,float shade) {
        t.setColorOpaque_F(((rgb>>16)&255)/255F*shade,((rgb>>8)&255)/255F*shade,(rgb&255)/255F*shade);
        double tu=icon.getInterpolatedU(8),tv=icon.getInterpolatedV(8);
        vertex(t,side,x,y,z,l,top,tu,tv);vertex(t,side,x,y,z,l,bottom,tu,tv);
        vertex(t,side,x,y,z,r,bottom,tu,tv);vertex(t,side,x,y,z,r,top,tu,tv);
    }
    private static void vertex(Tessellator t,int side,double x,double y,double z,double u,double v,double tu,double tv) {
        double px=side==2?1-u:side==3?u:side==4?-.0005:1.0005;
        double pz=side==2?-.0005:side==3?1.0005:side==4?u:1-u;
        t.addVertexWithUV(x+px,y+1-v,z+pz,tu,tv);
    }
    @Override public void renderInventoryBlock(Block block,int metadata,int modelId,RenderBlocks renderer) {
        Tessellator t=Tessellator.instance;
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(-.5,-.5,-.5);
            for(int side=0;side<6;side++) {
                t.startDrawingQuads();IIcon icon=block.getIcon(side,metadata);
                switch(side) {
                    case 0:t.setNormal(0,-1,0);renderer.renderFaceYNeg(block,0,0,0,icon);break;
                    case 1:t.setNormal(0,1,0);renderer.renderFaceYPos(block,0,0,0,icon);break;
                    case 2:t.setNormal(0,0,-1);renderer.renderFaceZNeg(block,0,0,0,icon);break;
                    case 3:t.setNormal(0,0,1);renderer.renderFaceZPos(block,0,0,0,icon);break;
                    case 4:t.setNormal(-1,0,0);renderer.renderFaceXNeg(block,0,0,0,icon);break;
                    default:t.setNormal(1,0,0);renderer.renderFaceXPos(block,0,0,0,icon);
                }
                t.draw();
            }
        } finally { GL11.glPopMatrix(); }
    }
}

