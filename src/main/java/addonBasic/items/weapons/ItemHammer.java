/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.world.World
 */
package addonBasic.items.weapons;

import addonBasic.RpgBaseAddon;
import java.util.Random;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.ItemRpgSword;

public class ItemHammer
extends ItemRpgSword {
    Random rand = new Random();

    public ItemHammer(Item.ToolMaterial mat) {
        super(mat);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer player) {
        if (PlayerRpgInventory.get(player).isBlocking()) {
            return par1ItemStack;
        }
        if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSBERSERKER)) {
            if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSBERSERKERSHIELD)) {
                if (player.getFoodStats().getFoodLevel() < 3 || player.getHealth() < 3.0f) {
                    player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 200, 2));
                } else if (player.getFoodStats().getFoodLevel() < 6 || player.getHealth() < 6.0f) {
                    player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 200, 1));
                }
            } else if (player.getFoodStats().getFoodLevel() < 4 || player.getHealth() < 4.0f) {
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 100, 1));
            }
        }
        par1ItemStack.damageItem(1, (EntityLivingBase)player);
        if (par1ItemStack.getItemDamage() > par1ItemStack.getMaxDamage()) {
            par1ItemStack = null;
        }
        return par1ItemStack;
    }
}
