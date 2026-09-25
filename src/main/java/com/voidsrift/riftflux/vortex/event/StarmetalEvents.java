package com.voidsrift.riftflux.vortex.event;

import com.voidsrift.riftflux.vortex.entity.EntityStarSparkle;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.item.StarmetalStarHelper;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.nmccoy.legendgear.entity.EntityFallingStar;
import net.nmccoy.legendgear.legacy.LegendGear;

/** Handles magic-powder conversion of grounded natural falling stars. */
public final class StarmetalEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onFallenStarInteract(EntityInteractEvent event) {
        if (!(event.target instanceof EntityFallingStar)
                || event.target instanceof EntityStarSparkle) {
            return;
        }

        EntityFallingStar star = (EntityFallingStar) event.target;
        if (!StarmetalStarHelper.canConvert(star) || StarmetalStarHelper.isMarked(star)) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        ItemStack powder = player.getCurrentEquippedItem();
        if (powder == null || powder.getItem() != LegendGear.itemMagicPowder) {
            return;
        }

        if (ModItems.starmetalLumps == null) {
            return;
        }

        event.setCanceled(true);
        playTransformationEffects(star, player);
        if (star.worldObj.isRemote) {
            return;
        }
        EntityItem lump = new EntityItem(
                star.worldObj,
                star.posX,
                star.posY,
                star.posZ,
                new ItemStack(ModItems.starmetalLumps));
        lump.delayBeforeCanPickup = 10;
        star.worldObj.spawnEntityInWorld(lump);
        if (!player.capabilities.isCreativeMode) {
            --powder.stackSize;
        }
        star.setDead();
    }

    private static void playTransformationEffects(EntityFallingStar star, EntityPlayer player) {
        if (star.worldObj.isRemote) {
            star.worldObj.spawnParticle(
                    "largeexplode",
                    star.posX,
                    star.posY + star.height / 2.0F,
                    star.posZ,
                    0.0D,
                    0.0D,
                    0.0D);
            for (int i = 0; i < 20; i++) {
                LegendGear.proxy.addSparkleParticle(
                        star.worldObj,
                        star.posX + player.getRNG().nextGaussian() * 0.5D,
                        star.posY + 0.5D + player.getRNG().nextGaussian() * 0.5D,
                        star.posZ + player.getRNG().nextGaussian() * 0.5D,
                        0.0D,
                        -0.02D,
                        0.0D,
                        1.0F);
            }
        } else {
            star.playSound(
                    "random.pop",
                    0.2F,
                    ((player.getRNG().nextFloat() - player.getRNG().nextFloat()) * 0.7F + 1.0F)
                            * 2.0F);
            star.worldObj.playSoundAtEntity(player, "legendgear:starcaught", 2.0F, 1.0F);
            star.worldObj.playSoundAtEntity(star, "legendgear:sprinkle", 0.2F, 1.0F);
            star.worldObj.playSoundAtEntity(
                    star,
                    "legendgear:transform",
                    1.0F,
                    0.7F + player.getRNG().nextFloat() * 0.5F);
        }
    }
}
