package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class HeartPickup extends Item {

    public HeartPickup() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("heartPickup");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:heart_pickup");
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            for (int i = 0; i < 7; i++) {
                double vx = itemRand.nextGaussian() * 0.02D;
                double vy = itemRand.nextGaussian() * 0.02D;
                double vz = itemRand.nextGaussian() * 0.02D;
                world.spawnParticle("heart", player.posX + itemRand.nextGaussian(), player.posY + itemRand.nextGaussian(), player.posZ + itemRand.nextGaussian(), vx, vy, vz);
            }
        }
        return stack;
    }
}
