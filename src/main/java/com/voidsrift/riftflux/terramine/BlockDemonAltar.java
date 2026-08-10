package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.gravestone.GravestoneContent;
import com.voidsrift.riftflux.riftflux;
import gravestone.core.GSGuiHandler;
import gravestone.tileentity.TileEntityGSAltar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockDemonAltar extends BlockTerraModel {
    public BlockDemonAltar() {
        super(Material.rock);
        setBlockName("demon_altar");
        setBlockTextureName("riftflux:demon_altar");
        setStepSound(soundTypeStone);
        setHardness(5.0F);
        setResistance(2000.0F);
        setLightOpacity(0);
        setCreativeTab(CreativeTabs.tabDecorations);
        setBlockBounds(0.075F, 0.0F, 0.075F, 0.925F, 0.85F, 0.925F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityDemonAltar();
    }

    @Override
    public boolean onBlockActivated(
            World world,
            int x,
            int y,
            int z,
            EntityPlayer player,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!GravestoneContent.isEnabled() || !(tile instanceof TileEntityGSAltar) || player.isSneaking()) {
            return false;
        }
        if (!world.isRemote) {
            player.openGui(riftflux.instance, GSGuiHandler.ALTAR_GUI_ID, world, x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityGSAltar) {
            ((TileEntityGSAltar)tile).dropCorpse();
        }
        super.breakBlock(world, x, y, z, block, metadata);
    }
}
