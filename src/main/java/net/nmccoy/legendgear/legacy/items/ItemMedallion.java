package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public abstract class ItemMedallion extends Item {

    public static final int MAX_DAMAGE = 51;
    public static final int THROW_TIME = 15;

    public ItemMedallion() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setMaxDamage(MAX_DAMAGE);
        this.setFull3D();
        this.setNoRepair();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:" + this.getUnlocalizedName().substring(5));
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return THROW_TIME;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (stack.getItemDamage() == 0) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public boolean isRepairable() {
        return false;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return stack.getItemDamage() == 0;
    }

    public void charge(ItemStack item, int amount) {
        item.setItemDamage(Math.max(item.getItemDamage() - amount, 0));
    }
}
