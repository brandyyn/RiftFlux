/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 */
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import addonMasters.models.DaggerShield;
import addonMasters.models.LionHead;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.models.MainShield;

public class ItemRpgInvArmorRB
extends ItemRpgInvArmor {
    private LionHead lion = new LionHead();
    private DaggerShield dagger = new DaggerShield();

    public ItemRpgInvArmorRB(int par4, int maxDamage, String name, String resourcelocation) {
        super(par4, maxDamage, -1, resourcelocation);
    }

    @Override
    public String bindShieldToArmorClass() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return RpgMastersAddon.CLASSBEASTMASTER;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return RpgMastersAddon.CLASSROGUE;
        }
        return super.bindShieldToArmorClass();
    }

    @Override
    public MainShield getShieldModel() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return this.lion;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return this.dagger;
        }
        return super.getShieldModel();
    }

    public boolean hitEntity(ItemStack par1ItemStack, EntityLivingBase par2EntityLiving, EntityLivingBase par3EntityLiving) {
        EntityPlayer player = (EntityPlayer)par3EntityLiving;
        PlayerRpgInventory.get(player);
        if (player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == RpgMastersAddon.daggers) {
            if (RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSROGUESHIELDED)) {
                par2EntityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
            } else if (RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSROGUE)) {
                par2EntityLiving.addPotionEffect(new PotionEffect(Potion.poison.id, 30, 0));
                if (player.worldObj.isDaytime()) {
                    par2EntityLiving.attackEntityFrom(DamageSource.causePlayerDamage(player), 10.0f);
                }
            }
            if (player.worldObj.isDaytime()) {
                par2EntityLiving.attackEntityFrom(DamageSource.causePlayerDamage(player), 10.0f);
            } else {
                par2EntityLiving.attackEntityFrom(DamageSource.causePlayerDamage(player), 6.0f);
            }
        }
        return false;
    }

    @Override
    public String shieldClass() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return RpgMastersAddon.CLASSBEASTMASTERSHIELDED;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return RpgMastersAddon.CLASSROGUESHIELDED;
        }
        return super.shieldClass();
    }

    @Override
    public int getBlockChance() {
        if (((Object)((Object)this)).equals(RpgMastersAddon.beastShield)) {
            return 60;
        }
        if (((Object)((Object)this)).equals(RpgMastersAddon.daggers)) {
            return 35;
        }
        return super.getBlockChance();
    }
}
