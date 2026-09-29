package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityGrow;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSItemGrowRay}: fires a grow bolt, one use each. 64 uses. */
public class ItemGrowRay extends CreepsItem {
    public ItemGrowRay() {
        super("grow_ray", "growray");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.GROW_RAY_DURABILITY);
        setFull3D();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.growRaySound, getSoundVolume(), getSoundPitch());
        stack.damageItem(1, player);
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityGrow(world, player));
        }
        return stack;
    }
}
