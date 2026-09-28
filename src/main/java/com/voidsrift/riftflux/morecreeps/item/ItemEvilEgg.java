package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityEvilEgg;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemEvilEgg extends CreepsItem {
    public ItemEvilEgg() {
        super("evil_egg", "evilegg");
        setMaxStackSize(44);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        stack.stackSize--;
        player.swingItem();
        player.playSound(CreepsSounds.evilEggCluckSound, 1.0F, 1.0F);
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityEvilEgg(world, player));
        }
        return stack;
    }
}
