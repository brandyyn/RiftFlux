package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemHealingGem extends CreepsItem {
    private static final int healAmount = 5;

    public ItemHealingGem() {
        super("healing_gem", "gem4");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.HEALING_GEM_DURABILITY);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.getHealth() < player.getMaxHealth()) {
            player.playSound(CreepsSounds.healingGemSound, 1.0F, 1.0F);
            stack.damageItem(1, player);
            player.swingItem();
            if (world.isRemote) {
                // 1.12.2 posY is the feet height, which is boundingBox.minY on the 1.7.10 client.
                double feetY = player.boundingBox.minY;
                for (int i = 0; i < 20; i++) {
                    double d = itemRand.nextGaussian() * 0.02D;
                    double d1 = itemRand.nextGaussian() * 0.02D;
                    double d2 = itemRand.nextGaussian() * 0.02D;
                    world.spawnParticle("explode",
                            (player.posX + itemRand.nextGaussian() * 0.5D) - itemRand.nextGaussian() * 0.5D,
                            ((feetY - 0.5D) + itemRand.nextGaussian() * 0.5D) - itemRand.nextGaussian() * 0.5D,
                            (player.posZ + itemRand.nextGaussian() * 0.5D) - itemRand.nextGaussian() * 0.5D, d, d1, d2);
                    world.spawnParticle("heart",
                            (player.posX + itemRand.nextGaussian() * 0.5D) - itemRand.nextGaussian() * 0.5D,
                            ((feetY - 0.5D) + itemRand.nextGaussian() * 0.5D) - itemRand.nextGaussian() * 0.5D,
                            (player.posZ + itemRand.nextGaussian() * 0.5D) - itemRand.nextGaussian() * 0.5D, d, d1, d2);
                }
            }
            player.heal(healAmount);
        }
        return stack;
    }
}
