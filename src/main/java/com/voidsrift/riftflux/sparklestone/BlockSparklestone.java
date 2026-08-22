package com.voidsrift.riftflux.sparklestone;

import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.ChunkCoordIntPair;

import java.util.Random;

public class BlockSparklestone extends Block {
    private static final int VISUAL_SEED_COUNT = 16;

    private final String textureName;
    private final IIcon[][][] overlayIcons = new IIcon[2][2][2];
    private IIcon inventoryOverlayIcon;
    private final ThreadLocal<Integer> renderPass = new ThreadLocal<Integer>() {
        @Override
        protected Integer initialValue() {
            return 0;
        }
    };

    public BlockSparklestone(String blockName, String textureName) {
        super(Material.rock);
        this.textureName = textureName;
        this.setBlockName(blockName);
        this.setHardness(2.25F);
        this.setResistance(36.0F);
        this.setStepSound(soundTypeStone);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(Constants.MODID + ":" + this.textureName);
        this.overlayIcons[0][0][0] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_a");
        this.inventoryOverlayIcon = this.overlayIcons[0][0][0];
        this.overlayIcons[0][1][0] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_b");
        this.overlayIcons[1][0][0] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_c");
        this.overlayIcons[1][1][0] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_d");
        this.overlayIcons[0][0][1] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_a2");
        this.overlayIcons[0][1][1] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_b2");
        this.overlayIcons[1][0][1] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_c2");
        this.overlayIcons[1][1][1] = register.registerIcon(Constants.MODID + ":Sparklestone_glow_d2");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        return this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getOverlayIcon(int side, int x, int y, int z, int pattern) {
        int column;
        int row;

        switch (side) {
            case 0:
            case 1:
                column = x;
                row = z;
                break;
            case 2:
            case 3:
                column = z;
                row = y;
                break;
            case 4:
            case 5:
                column = x;
                row = y;
                break;
            default:
                column = 0;
                row = 0;
        }

        int columnOffset = pattern >> 1 & 1;
        int rowOffset = pattern >> 2 & 1;
        int textureVariant = pattern & 1;
        return this.overlayIcons[
                Math.floorMod(row + rowOffset, 2)
        ][
                Math.floorMod(column + columnOffset, 2)
        ][
                1 - textureVariant
        ];
    }

    @SideOnly(Side.CLIENT)
    public IIcon getInventoryOverlayIcon() {
        return this.inventoryOverlayIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return SparklestoneRenderIds.sparklestoneRenderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canRenderInPass(int pass) {
        this.renderPass.set(pass);
        return pass <= 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }

    @SideOnly(Side.CLIENT)
    public int getCurrentRenderPass() {
        return this.renderPass.get();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        return this.blockIcon;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (!world.isRemote && world.getBlock(x, y, z) == this) {
            int visualSeed = ModConfig.randomizeSparklestoneTextureOnPlacement
                    ? world.rand.nextInt(VISUAL_SEED_COUNT)
                    : getDeterministicVariant(x, y, z);
            world.setBlockMetadataWithNotify(x, y, z, visualSeed, 3);
        }
    }

    private static int getDeterministicVariant(int x, int y, int z) {
        Random random = new Random(ChunkCoordIntPair.chunkXZ2Int(x, z) ^ (long) y);
        return random.nextInt(VISUAL_SEED_COUNT);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return ModConfig.sparklestoneLightLevel;
    }

    @Override
    public int getLightValue() {
        return ModConfig.sparklestoneLightLevel;
    }

    @Override
    public int damageDropped(int metadata) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ItemStack getPickBlock(
            MovingObjectPosition target,
            World world,
            int x,
            int y,
            int z,
            EntityPlayer player
    ) {
        return new ItemStack(this);
    }
}
