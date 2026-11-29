package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class OccultModelBlock extends Block {
    OccultModelBlock(Material material) {
        super(material);
        setLightOpacity(0);
    }

    static void registerTile() {
        GameRegistry.registerTileEntity(Decoration.class, "riftflux.occultwhispers.ritual_decoration");
    }

    @Override public int getRenderType() { return -1; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public boolean hasTileEntity(int metadata) { return true; }
    @Override public TileEntity createTileEntity(World world, int metadata) { return new Decoration(); }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        if (!world.isRemote) {
            world.setBlockMetadataWithNotify(x, y, z, MathHelper.floor_float(player.rotationYaw * 4F / 360F + 0.5F) & 3, 2);
        }
    }

    static Block candle(String color) {
        OccultModelBlock candle = new OccultModelBlock(Material.circuits);
        candle.setBlockName("riftflux.occultwhispers." + color + "_candle");
        candle.setBlockTextureName("riftflux:occultwhispers/" + color + "candle");
        candle.setBlockBounds(0.375F, 0, 0.375F, 0.625F, 0.625F, 0.625F);
        candle.setCreativeTab(CreativeTabs.tabDecorations);
        candle.setLightLevel(0.6F);
        return candle;
    }

    public static class Decoration extends TileEntity {
        private AxisAlignedBB renderBounds;
        @Override public boolean canUpdate() { return false; }
        @Override public double getMaxRenderDistanceSquared() { return 2304; }

        @Override
        public AxisAlignedBB getRenderBoundingBox() {
            if (renderBounds == null) {
                renderBounds = AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1,
                        xCoord + 2, yCoord + 3, zCoord + 2);
            }
            return renderBounds;
        }
    }
}
