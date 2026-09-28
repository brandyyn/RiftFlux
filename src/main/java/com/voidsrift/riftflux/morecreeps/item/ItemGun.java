package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityBullet;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemGun}: needs no ammo, 64 uses, one per shot. It fires once per click: the client
 * ignores the repeated use while right click stays held ({@code CreepsItemInputHandler}), and the server enforces
 * {@link ItemsConfig#GUN_COOLDOWN_TICKS} between shots of one player.
 */
public class ItemGun extends CreepsItem {
    private static final String COOLDOWN_TAG = "MoreCreepsGunShot";

    public ItemGun() {
        super("gun", "gun2");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.GUN_DURABILITY);
        setFull3D();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!tryUse(player, world, COOLDOWN_TAG, ItemsConfig.GUN_COOLDOWN_TICKS)) {
            return stack;
        }
        player.playSound(CreepsSounds.bulletSound, getSoundVolume(), getSoundPitch());
        stack.damageItem(1, player);
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityBullet(world, player));
        }
        return stack;
    }
}
