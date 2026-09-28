package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * 1.2.5 Love Potion. Given to a Pony it starts breeding (handled by the Pony); drunk by the player it only leaves an
 * empty bottle, a hint and a lost half-heart.
 */
public class ItemLovePotion extends CreepsItem {
    public ItemLovePotion() {
        super("love_potion", "lovepotion");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.addChatMessage(new ChatComponentTranslation("item.morecreeps.love_potion.ponies"));
            world.playSoundAtEntity(player, CreepsSounds.ponyDrink, 1.0F, 1.0F);
            // 1.2.5 subtracted one health point directly; magic damage ignores armour the same way.
            player.attackEntityFrom(DamageSource.magic, 1.0F);
        }
        return new ItemStack(Items.glass_bottle);
    }
}
