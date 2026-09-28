package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemMedicine}: a dose heals half a heart, at most one dose per second. Sick Ponies are cured
 * by the Pony itself when fed Medicine.
 */
public class ItemMedicine extends CreepsItem {
    private static final int healAmount = 1;
    private static final String COOLDOWN_TAG = "MoreCreepsMedicine";

    public ItemMedicine() {
        super("medicine", "medicine");
        setMaxStackSize(64);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // 1.2.5 kept the delay on the shared item; it is per player here.
        if (tryUse(player, world, COOLDOWN_TAG, ItemsConfig.MEDICINE_COOLDOWN_TICKS)) {
            player.swingItem();
            player.playSound(CreepsSounds.medicine, 1.0F, 1.0F);
            stack.stackSize--;
            player.heal(healAmount);
        }
        return stack;
    }
}
