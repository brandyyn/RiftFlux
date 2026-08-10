package com.voidsrift.riftflux.bubblewand;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

public final class BlockSoap extends Block {
    public BlockSoap() {
        super(Material.clay);
        this.setBlockName("riftflux.soap_block");
        this.setBlockTextureName("riftflux:soap_block");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setHardness(1.25F);
        this.setResistance(4.0F);
        this.setStepSound(soundTypeCloth);
        this.slipperiness = 0.94F;
    }
}
