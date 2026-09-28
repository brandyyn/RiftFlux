package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityArmyGuy;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** 1.2.5 Army Guy Gem: each use calls a loyal Army Guy in front of the player (16 uses). */
public class ItemArmyGem extends CreepsItem {

    public ItemArmyGem() {
        super("army_gem", "armygem");
        setMaxStackSize(1);
        setMaxDamage(16);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        if (world.isRemote) {
            return stack;
        }

        // 1.2.5 played "creepsounds.armygem" here, a sound the mod never shipped.

        double xHeading = -MathHelper.sin(player.rotationYaw * (float) Math.PI / 180.0F);
        double zHeading = MathHelper.cos(player.rotationYaw * (float) Math.PI / 180.0F);
        EntityArmyGuy guy = new EntityArmyGuy(world);
        guy.setLocationAndAngles(player.posX + xHeading, player.posY + 1.0D, player.posZ + zHeading, player.rotationYaw, 0.0F);
        guy.setLoyal(true);
        guy.determineBaseTexture();
        guy.setInitialHealth();
        world.spawnEntityInWorld(guy);

        stack.damageItem(1, player);
        return stack;
    }
}
