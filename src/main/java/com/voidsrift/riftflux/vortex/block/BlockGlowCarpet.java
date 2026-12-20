package com.voidsrift.riftflux.vortex.block;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * Glow carpet. In the legacy layout each texture is its own block ({@code variant >= 0}) and metadata
 * holds only the rotation. In the metadata layout ({@code variant == -1}, EndlessIDs extended metadata)
 * one block holds every texture: {@code meta = textureVariant << 2 | rotation}. Item damage carries the
 * texture bits only, so it equals the placed metadata with rotation 0.
 */
public class BlockGlowCarpet extends Block {

    private static final int ROTATION_MASK = 3;

    /** Fixed texture index of this legacy block, or -1 when metadata selects the texture. */
    private final int variant;
    @SideOnly(Side.CLIENT)
    private IIcon[] variantIcons;

    public BlockGlowCarpet(int variant) {
        super(Material.cloth);
        this.variant = variant;
    }

    private boolean usesMetadata() {
        return this.variant < 0;
    }

    static int textureVariant(int meta) {
        return (meta >>> 2) % ModBlocks.GLOW_CARPET_VARIANTS;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return usesMetadata() ? meta & ~ROTATION_MASK : 0;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (world.isRemote || world.getBlock(x, y, z) != this || this != ModBlocks.glowCarpet) {
            return;
        }

        int rotation = ModConfig.randomizeGlowCarpetRotation ? world.rand.nextInt(4) : 0;
        int current = world.getBlockMetadata(x, y, z);
        if (usesMetadata()) {
            int texture = textureVariant(current);
            // Only the base texture randomizes, matching the legacy layout where only the base block did.
            if (texture == 0 && ModConfig.randomizeGlowCarpetTextureOnPlacement) {
                texture = world.rand.nextInt(ModBlocks.GLOW_CARPET_VARIANTS);
            }
            int metadata = texture << 2 | rotation;
            if (current != metadata) {
                world.setBlockMetadataWithNotify(x, y, z, metadata, 3);
            }
            return;
        }

        Block block = ModConfig.randomizeGlowCarpetTextureOnPlacement
                ? ModBlocks.getRandomGlowCarpetVariant(world.rand)
                : this;
        if (block != this) {
            world.setBlock(x, y, z, block, rotation, 3);
        } else if (current != rotation) {
            world.setBlockMetadataWithNotify(x, y, z, rotation, 3);
        }
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Item.getItemFromBlock(ModBlocks.glowCarpet);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return usesMetadata() ? world.getBlockMetadata(x, y, z) & ~ROTATION_MASK : 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(ModBlocks.glowCarpet);
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        return new ItemStack(ModBlocks.glowCarpet, 1, getDamageValue(world, x, y, z));
    }

    @SideOnly(Side.CLIENT)
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        // Only the base texture is listed in both layouts; the others come from placement randomization.
        list.add(new ItemStack(item, 1, 0));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        if (!usesMetadata()) {
            return;
        }
        this.variantIcons = new IIcon[ModBlocks.GLOW_CARPET_VARIANTS];
        for (int i = 0; i < this.variantIcons.length; ++i) {
            this.variantIcons[i] = i == 0 ? this.blockIcon : register.registerIcon("riftflux:glow_carpet" + i);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return usesMetadata() ? this.variantIcons[textureVariant(meta)] : this.blockIcon;
    }

    @Override
    public int getRenderType() {
        if (ModConfig.randomizeGlowCarpetRotation && ModBlocks.glowCarpetRenderId >= 0) {
            return ModBlocks.glowCarpetRenderId;
        }
        return super.getRenderType();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return ModConfig.glowCarpetLightLevel;
    }

    @Override
    public int getLightValue() {
        return ModConfig.glowCarpetLightLevel;
    }
}
