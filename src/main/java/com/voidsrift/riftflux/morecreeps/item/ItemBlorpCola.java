package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemBlorpCola}: drink for one heart; ten cans earn Cola Chugger. Held like a normal item. */
public class ItemBlorpCola extends CreepsItem {
    private static final int healAmount = 2;
    /** Saved per-player drink counter (1.2.5 kept one global counter). */
    public static final String COUNT_COLA = "BlorpColaDrinks";
    private static final int[] COLA_TIERS = {10};

    public ItemBlorpCola() {
        super("blorp_cola", "blorpcola");
        setMaxStackSize(24);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        player.playSound(CreepsSounds.blorpColaSound, 1.0F, 1.0F);
        stack.stackSize--;
        if (!world.isRemote) {
            MoreCreepsAchievements.progress(player, COUNT_COLA, COLA_TIERS, MoreCreepsAchievements.chugCola);
        }
        player.heal(healAmount);
        return stack;
    }
}
