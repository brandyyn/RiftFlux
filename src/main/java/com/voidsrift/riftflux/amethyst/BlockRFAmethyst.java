package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Block of amethyst (ported from Et Futurum Requiem); metadata is the colour. */
public class BlockRFAmethyst extends Block {
    private final String texture;
    @SideOnly(Side.CLIENT)
    private IIcon naturalIcon;
    @SideOnly(Side.CLIENT)
    private IIcon greyIcon;

    public BlockRFAmethyst(String texture) {
        super(Material.rock);
        this.texture = texture;
        setHardness(1.5F);
        setResistance(1.5F);
        setStepSound(AmethystSounds.BLOCK);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        return AmethystRecolor.apply(world, x, y, z, player);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (AmethystSounds.AVAILABLE && !world.isRemote && entity instanceof IProjectile) {
            entity.playSound("minecraft_1.21:block.amethyst_block.hit", 1.0F, 0.5F + world.rand.nextFloat() * 1.2F);
            entity.playSound("minecraft_1.21:block.amethyst_block.chime", 1.0F, 0.5F + world.rand.nextFloat() * 1.2F);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        naturalIcon = register.registerIcon("riftflux:amethyst/" + texture);
        greyIcon = register.registerIcon("riftflux:amethyst/" + texture + "_grey");
        blockIcon = naturalIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return AmethystColor.isNatural(AmethystColor.clamp(meta)) ? naturalIcon : greyIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int meta) {
        return AmethystColor.tint(meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return AmethystColor.tint(world.getBlockMetadata(x, y, z));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < AmethystColor.COUNT; color++) {
            list.add(new ItemStack(item, 1, color));
        }
    }
}
