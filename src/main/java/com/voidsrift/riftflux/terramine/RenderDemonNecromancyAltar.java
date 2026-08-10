package com.voidsrift.riftflux.terramine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.renderer.entity.RenderAltar;
import gravestone.tileentity.TileEntityGSAltar;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public final class RenderDemonNecromancyAltar extends RenderTerraModelTileEntity {
    public RenderDemonNecromancyAltar(ResourceLocation texture) {
        super(texture, new ModelDemonAltar(), 270.0F, 90.0F, 0.0F, 180.0F);
    }

    @Override
    public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
        super.renderTileEntityAt(tileEntity, x, y, z, partialTicks);
        RenderAltar.renderFloatingCorpse((TileEntityGSAltar)tileEntity, x, y, z, partialTicks);
    }
}
