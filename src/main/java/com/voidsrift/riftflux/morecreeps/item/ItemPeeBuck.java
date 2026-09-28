package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemPeeBucket}: taking a sip costs half a heart. The bucket is kept (1.12.2 used it up); it
 * is a crafting ingredient.
 */
public class ItemPeeBuck extends CreepsItem {
    public ItemPeeBuck() {
        super("pee_bucket", "peebucket");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        if (!world.isRemote) {
            world.playSoundEffect(player.posX, player.posY, player.posZ, CreepsSounds.ponyDrink, 1.0F,
                    (itemRand.nextFloat() - itemRand.nextFloat()) * 0.2F + 1.0F);
            player.attackEntityFrom(DamageSource.starve, ItemsConfig.PEE_BUCKET_DAMAGE);
        }
        return stack;
    }
}
