package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemBattery}: licking the battery sparks and costs half a heart. It is not used up. */
public class ItemBattery extends CreepsItem {
    /** 1.2.5 took the health directly, ignoring armor. */
    public static final DamageSource SPARK = new DamageSource("morecreeps.spark").setDamageBypassesArmor();

    public ItemBattery() {
        super("battery", "battery");
        setMaxStackSize(16);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.sparkSound, 1.0F, 1.0F);
        if (!world.isRemote) {
            player.attackEntityFrom(SPARK, ItemsConfig.BATTERY_DAMAGE);
        }
        return stack;
    }
}
