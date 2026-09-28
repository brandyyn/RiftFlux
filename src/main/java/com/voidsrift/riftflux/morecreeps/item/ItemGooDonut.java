package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityGooDonut;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemGooDonut extends CreepsItem {
    public ItemGooDonut() {
        super("goo_donut", "goodonut");
        setMaxStackSize(16);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        stack.stackSize--;
        player.swingItem();
        player.playSound("random.bow", getSoundVolume(), getSoundPitch());
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityGooDonut(world, player));
        }
        return stack;
    }
}
