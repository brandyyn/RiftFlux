package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemBandAid}: heals two hearts when the player is hurt. */
public class ItemBandaid extends CreepsItem {
    private static final int healAmount = 4;

    public ItemBandaid() {
        super("bandaid", "bandaid");
        setMaxStackSize(24);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.getHealth() < player.getMaxHealth()) {
            player.playSound(CreepsSounds.bandaidSound, 1.0F, 1.0F);
            stack.stackSize--;
            player.heal(healAmount);
        }
        return stack;
    }
}
