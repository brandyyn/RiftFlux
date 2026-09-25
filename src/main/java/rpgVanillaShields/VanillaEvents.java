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
                damageReduction = (float)(((ItemRpgInvShields)shield.getItem())
                        .getInnateDamageReductionPercent(evt.source) / 100.0D);
                evt.ammount = Math.max(0.0f, evt.ammount * (1.0f - damageReduction));
            }
        }
    }
}
