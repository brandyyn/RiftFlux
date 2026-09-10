/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 */
package rpgVanillaShields;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgVanillaShields.ItemRpgInvShields;
import rpgVanillaShields.RpgVanillaShields;

public class VanillaEvents {
    public void damageItem(ItemStack item, PlayerRpgInventory inv, EntityPlayer p, int slot, int amount) {
        if (item.getMaxDamage() <= 0 || RpgInventoryMod.isDeveloper(p.getDisplayName())) {
            return;
        }
        if (item.getItemDamage() + amount >= item.getMaxDamage()) {
            item = null;
        } else {
            item.damageItem(amount, (EntityLivingBase)p);
        }
        inv.setInventorySlotContents(slot, item);
    }

    @SubscribeEvent
    public void PlayerDamage(LivingHurtEvent evt) {
        if (evt.entityLiving != null && evt.entityLiving instanceof EntityPlayer && evt.source != DamageSource.starve) {
            float damageReduction = 0.0f;
            EntityPlayer player = (EntityPlayer)evt.entityLiving;
            PlayerRpgInventory inv = PlayerRpgInventory.get(player);
            ItemStack shield = inv.getShield();
            if (shield != null && shield.getItem() instanceof ItemRpgInvShields) {
                if (shield.getItem() == RpgVanillaShields.shieldWood) {
                    damageReduction = 0.30f;
                } else if (shield.getItem() == RpgVanillaShields.shieldIron) {
                    damageReduction = 0.4f;
                } else if (shield.getItem() == RpgVanillaShields.shieldGold) {
                    damageReduction = 0.60f;
                } else if (shield.getItem() == RpgVanillaShields.shieldDiamond) {
                    damageReduction = 0.80f;
                }
                evt.ammount = Math.max(0.0f, evt.ammount * (1.0f - damageReduction));
            }
        }
    }
}
