package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemLolly}: food worth 3, a wolf treat. */
public class ItemLolly extends CreepsItemFood {
    public ItemLolly() {
        super("lolly", "lolly", 3, 0.6F, true);
        setMaxStackSize(64);
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.lollySound, 1.0F, 1.0F);
        return super.onEaten(stack, world, player);
    }
}
