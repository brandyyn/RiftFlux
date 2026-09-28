package com.voidsrift.riftflux.morecreeps.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 More Creeps foods ({@code CREEPSItem*} extending ItemFood with the wolf flag set): eaten only when hungry,
 * liked by wolves, and played their own eating sound next to the vanilla burp.
 */
class NewMobsFood extends CreepsItemFood {
    private final String eatSound;

    NewMobsFood(String itemName, String textureName, int healAmount, String eatSound) {
        super(itemName, textureName, healAmount, 0.6F, true);
        this.eatSound = eatSound;
        setMaxStackSize(64);
    }

    /** {@link CreepsItemFood} is always edible; these 1.2.5 foods were not. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.canEat(false)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        world.playSoundAtEntity(player, eatSound, 1.0F, 1.0F);
    }
}
