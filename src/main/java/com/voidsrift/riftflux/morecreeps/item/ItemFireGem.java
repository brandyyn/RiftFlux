package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.entity.EntityGuineaPig;
import com.voidsrift.riftflux.morecreeps.entity.EntityHotdog;
import com.voidsrift.riftflux.morecreeps.entity.EntityHunchback;
import com.voidsrift.riftflux.morecreeps.entity.EntityPreacher;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 {@code CREEPSItemFireGem}: sets every creature within 10 blocks on fire, hurts it and pops it into the
 * air. Players, Hotdogs, Guinea Pigs, Hunchbacks, Preachers and any tamed pet are spared. 64 uses.
 */
public class ItemFireGem extends CreepsItem {
    private static final double RANGE = 10.0D;

    public ItemFireGem() {
        super("fire_gem", "gem1");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.FIRE_GEM_DURABILITY);
    }

    private static boolean isSpared(EntityLivingBase entity) {
        return entity instanceof EntityPlayer || entity instanceof EntityHotdog || entity instanceof EntityGuineaPig
                || entity instanceof EntityHunchback || entity instanceof EntityPreacher
                || (entity instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) entity).isTamed());
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.fireGemSound, 1.0F, 1.0F);
        stack.damageItem(1, player);
        player.swingItem();

        double feetY = player.boundingBox.minY;
        @SuppressWarnings("unchecked")
        List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(player.posX - RANGE, feetY - RANGE, player.posZ - RANGE,
                        player.posX + 1.0D + RANGE, feetY + 1.0D + RANGE, player.posZ + 1.0D + RANGE));
        for (EntityLivingBase entity : entities) {
            if (isSpared(entity)) {
                continue;
            }

            if (world.isRemote) {
                for (int i = 0; i < 10; i++) {
                    world.spawnParticle("smoke", entity.posX + itemRand.nextFloat() * 1.5F,
                            entity.boundingBox.minY + 0.5D + itemRand.nextFloat() * 2.5F,
                            entity.posZ + itemRand.nextFloat() * 1.5F,
                            itemRand.nextGaussian() * 0.02D, itemRand.nextGaussian() * 0.02D, itemRand.nextGaussian() * 0.02D);
                }
            } else {
                // Credited to the player so kills count; not fire damage, so fire-immune creatures are hurt as in 1.2.5.
                entity.attackEntityFrom(DamageSource.causePlayerDamage(player), ItemsConfig.FIRE_GEM_DAMAGE);
                entity.motionY += 0.5D;
                entity.velocityChanged = true;
                entity.setFire(15);
            }
        }
        return stack;
    }
}
