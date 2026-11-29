package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityFrisbee;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemFrisbee extends CreepsItem {
    public ItemFrisbee() {
        super("frisbee", "frisbee");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        stack.stackSize--;
        player.playSound("random.bow", getSoundVolume(), getSoundPitch());
        if (!world.isRemote) {
            EntityFrisbee frisbee = new EntityFrisbee(world, player);
            world.spawnEntityInWorld(frisbee);
            com.voidsrift.riftflux.pets.EntityAIFetchFrisbee.onThrown(frisbee, player);
        }
        return stack;
    }
}
