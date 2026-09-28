package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemSundae}: food worth 3 (1.12.2 made it worth nothing), a wolf treat. */
public class ItemSundae extends CreepsItemFood {
    public ItemSundae() {
        super("sundae", "sundae", 3, 0.6F, true);
        setMaxStackSize(64);
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.guineaPigEatSound, 1.0F, 1.0F);
        return super.onEaten(stack, world, player);
    }
}
