package com.voidsrift.riftflux.morecreeps.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemLifeGem extends CreepsItem {
    public ItemLifeGem() {
        super("life_gem", "lifegem");
        setMaxStackSize(16);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        return stack;
    }
}
