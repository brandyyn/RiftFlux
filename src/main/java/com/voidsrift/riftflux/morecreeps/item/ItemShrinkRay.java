package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityShrink;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemShrinkRay}: fires a shrink bolt, one use each. 128 uses. */
public class ItemShrinkRay extends CreepsItem {
    public ItemShrinkRay() {
        super("shrink_ray", "shrinkray");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.SHRINK_RAY_DURABILITY);
        setFull3D();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.shrinkRaySound, getSoundVolume(), getSoundPitch());
        stack.damageItem(1, player);
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityShrink(world, player));
        }
        return stack;
    }
}
