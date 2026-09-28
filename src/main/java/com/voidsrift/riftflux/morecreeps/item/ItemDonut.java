package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemDonut}: food worth 4, a wolf treat. */
public class ItemDonut extends CreepsItemFood {
    public ItemDonut() {
        super("donut", "donut", 4, 0.6F, true);
        setMaxStackSize(64);
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.chewSound, 1.0F, 1.0F);
        return super.onEaten(stack, world, player);
    }
}
