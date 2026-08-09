/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent
 */
package addonArchmage;

import addonArchmage.RpgArchmageAddon;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import rpgInventory.RpgInventoryMod;

public class MageEvents {
    @SubscribeEvent
    public void PlayerUpdate(LivingEvent.LivingUpdateEvent evt) {
        try {
            EntityPlayer p;
            ItemStack weapon;
            if (evt.entityLiving instanceof EntityPlayer && (weapon = (p = (EntityPlayer)evt.entityLiving).getCurrentEquippedItem()) != null && (RpgInventoryMod.playerHasClass(p, RpgArchmageAddon.CLASSARCHMAGESHIELD) || RpgInventoryMod.isDeveloper(p.getDisplayName()))) {
                if ((weapon.getItem().equals(RpgArchmageAddon.fireStaff) || weapon.getItem().equals(RpgArchmageAddon.ultimateStaff)) && p.isBurning()) {
                    if (p.getHealth() < 6.0f) {
                        p.setHealth(6.0f);
                    }
                    p.extinguish();
                }
                if (weapon.getItem().equals(RpgArchmageAddon.windStaff) || weapon.getItem().equals(RpgArchmageAddon.ultimateStaff)) {
                    p.fallDistance = 0.0f;
                }
                if ((weapon.getItem().equals(RpgArchmageAddon.frostStaff) || weapon.getItem().equals(RpgArchmageAddon.ultimateStaff)) && p.getAir() < 20) {
                    p.setAir(20);
                }
                if (weapon.getItem().equals(RpgArchmageAddon.earthStaff) || weapon.getItem().equals(RpgArchmageAddon.ultimateStaff)) {
                    p.curePotionEffects(new ItemStack(Items.milk_bucket, 1));
                }
            }
        }
        catch (Exception e) {
            FMLLog.getLogger().info("[WARNING] could not execute ArchMage Event Effects ! Please report to mod author.");
        }
    }
}
