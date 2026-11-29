package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.generator.TileEnergyCollector;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Energy collector: OBJ model drawn by the module ISBRH; its TESR only draws beams and halos while active. */
public class BlockCollector extends BlockDRTile {
    public BlockCollector() {
        super(Material.iron);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.86F, 1.0F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEnergyCollector();
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon(DeepResonanceContent.tex("energyCollector"));
    }

    @Override
    public int getRenderType() {
        return DeepResonanceContent.renderId;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEnergyCollector) {
            ((TileEnergyCollector) te).onRemoved();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
