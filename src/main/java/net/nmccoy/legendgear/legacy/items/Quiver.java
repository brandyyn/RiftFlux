package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.Arrays;

public class Quiver extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon[] digitIcons;
    @SideOnly(Side.CLIENT)
    private IIcon blankIcon;

    public Quiver() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("quiver");
        this.setFull3D();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:quiver");
        this.blankIcon = iconRegister.registerIcon("legendgear:legacy/count_blank");
        this.digitIcons = new IIcon[10];
        for (int i = 0; i < this.digitIcons.length; i++) {
            this.digitIcons[i] = iconRegister.registerIcon("legendgear:legacy/count_" + i);
        }
    }

    @Override
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    public boolean hasContainerItem() {
        return !LegendGear.enableCraftyLoading;
    }

    @Override
    public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemStack) {
        return new ItemStack(LegendGear.quiver, 1, Math.max(itemStack.getItemDamage() - Items.arrow.getItemStackLimit(), 0));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        if (pass == 0) {
            return this.itemIcon;
        }
        if (pass == 1) {
            return this.digitIcons[damage % 10];
        }
        if (pass == 2) {
            return damage < 10 ? this.blankIcon : this.digitIcons[(damage / 10) % 10];
        }
        return damage < 100 ? this.blankIcon : this.digitIcons[(damage / 100) % 10];
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (pass == 1 && stack.getItemDamage() == 0) {
            return 0xAAAAAA;
        }
        if (pass > 0 && stack.getItemDamage() >= LegendGear.maxQuiverCapacity) {
            return 0xFFFF55;
        }
        return 0xFFFFFF;
    }

    @Override
    public int getRenderPasses(int metadata) {
        return 4;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.isSneaking()) {
            ItemStack[] inv = player.inventory.mainInventory;
            ItemStack moreArrows = null;
            int index = -1;
            for (int i = 0; i < inv.length; i++) {
                if (inv[i] != null && inv[i].getItem() == Items.arrow) {
                    moreArrows = inv[i];
                    index = i;
                    break;
                }
            }
            if (moreArrows != null) {
                int absorb = Math.min(moreArrows.stackSize, LegendGear.maxQuiverCapacity - stack.getItemDamage());
                stack.setItemDamage(stack.getItemDamage() + absorb);
                moreArrows.stackSize -= absorb;
                if (moreArrows.stackSize <= 0) {
                    inv[index] = null;
                }
                if (absorb > 0) {
                    stack.animationsToGo = 5;
                }
            }
        } else {
            int total = Math.min(stack.getItemDamage(), 64);
            if (total > 0) {
                ItemStack dumpedArrows = new ItemStack(Items.arrow, total);
                stack.setItemDamage(stack.getItemDamage() - dumpedArrows.stackSize);
                player.inventory.addItemStackToInventory(dumpedArrows);
                stack.setItemDamage(stack.getItemDamage() + dumpedArrows.stackSize);
                stack.animationsToGo = 5;
            }
        }
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (stack.getItemDamage() == 0 || !(entity instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        ItemStack equipped = player.getCurrentEquippedItem();
        if (equipped != null && Arrays.binarySearch(LegendGear.quiverLeakBows, Item.getIdFromItem(equipped.getItem())) >= 0) {
            if (!player.inventory.hasItem(Items.arrow)) {
                if (player.inventory.addItemStackToInventory(new ItemStack(Items.arrow))) {
                    stack.setItemDamage(stack.getItemDamage() - 1);
                }
            }
        }
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }
}
