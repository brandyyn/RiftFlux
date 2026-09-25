package com.voidsrift.riftflux.vortex.hexxitgear.block;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.client.MoonlitVoidLotusRenderIds;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

/** Moonlit Void Lotus variant with a client-only petal glow at night. */
public final class BlockMoonlitVoidLotus extends BlockVoidLotus {
    @SideOnly(Side.CLIENT)
    private IIcon moonlitGlowIcon;

    public BlockMoonlitVoidLotus() {
        super(ModConfig.moonlitVoidLotusDropChancePercent);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        super.registerBlockIcons(iconRegister);
        moonlitGlowIcon = iconRegister.registerIcon("riftflux:moonlit_void_lotus_emissive");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getMoonlitGlowIcon() {
        return moonlitGlowIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canRenderInPass(int pass) {
        // Flowers use the normal cutout pass. Rendering this in the translucent
        // pass makes the crossed alpha planes sort and blend unlike other flowers.
        return pass == 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return MoonlitVoidLotusRenderIds.renderId;
    }

}
