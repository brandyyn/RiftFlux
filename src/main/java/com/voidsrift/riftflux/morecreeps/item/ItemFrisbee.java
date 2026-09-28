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
            world.spawnEntityInWorld(new EntityFrisbee(world, player));
        }
        return stack;
    }
}
