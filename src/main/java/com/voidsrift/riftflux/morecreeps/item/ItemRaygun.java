package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityRay;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemRayGun}: fires a ray, one use each, 64 uses. Held like a normal item (1.2.5 did not
 * render it full 3D). Holding right click repeats the shot, as it did in 1.2.5.
 */
public class ItemRaygun extends CreepsItem {
    public ItemRaygun() {
        super("raygun", "raygun");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.RAYGUN_DURABILITY);
        setFull3D();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        stack.damageItem(1, player);
        player.playSound(CreepsSounds.raygunSound, getSoundVolume(), getSoundPitch());
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityRay(world, player));
        }
        return stack;
    }
}
