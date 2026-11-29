/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.settings.GameSettings
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.StatCollector
 *  net.minecraft.world.World
 */
package addonBasic.items.weapons;

import addonBasic.RpgBaseAddon;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.ItemRpgSword;

public class ItemLunarStaff
extends ItemRpgSword {
    protected boolean hasAttacked = false;

    public ItemLunarStaff(Item.ToolMaterial mat) {
        super(mat);
    }

    public void addInformation(ItemStack stack, EntityPlayer p1, List list, boolean yesno) {
        list.add(StatCollector.translateToLocalFormatted("text.riftflux.heal_hold_and_release_s", GameSettings.getKeyDisplayString((int)Minecraft.getMinecraft().gameSettings.keyBindUseItem.getKeyCode())));
        list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.group_heal_press_the_rpg_special_ability_key"));
    }

    public EnumAction getItemUseAction(ItemStack par1ItemStack) {
        return EnumAction.bow;
    }

    public int getMaxItemUseDuration(ItemStack par1ItemStack) {
        return 72000;
    }

    public ItemStack onItemRightClick(ItemStack is, World par2World, EntityPlayer p) {
        PlayerRpgInventory.get(p);
        if (RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSALCHEMIST) || RpgInventoryMod.playerHasClass(p, "archMage")) {
            p.setItemInUse(is, this.getMaxItemUseDuration(is));
        }
        return is;
    }

    public void onPlayerStoppedUsing(ItemStack par1ItemStack, World par2World, EntityPlayer p, int par4) {
        int time = this.getMaxItemUseDuration(par1ItemStack) - par4;
        if (!par2World.isRemote && time > 0) {
            int heal;
            double var6;
            double var4;
            double var2;
            if (time > 0 && time <= 100) {
                var2 = p.worldObj.rand.nextGaussian() * 0.02;
                var4 = p.worldObj.rand.nextGaussian() * 0.02;
                var6 = p.worldObj.rand.nextGaussian() * 0.02;
                p.worldObj.spawnParticle("heart", p.posX + (double)(p.worldObj.rand.nextFloat() * p.width * 2.0f) - (double)p.width, p.posY + 0.5 + (double)(p.worldObj.rand.nextFloat() * p.height), p.posZ + (double)(p.worldObj.rand.nextFloat() * p.width * 2.0f) - (double)p.width, var2, var4, var6);
                heal = Math.max(1, time / 50);
                if (p.getHealth() + (float)heal <= p.getMaxHealth()) {
                    p.heal((float)heal);
                } else {
                    p.setHealth(p.getMaxHealth());
                }
            }
            if (time > 100) {
                var2 = p.worldObj.rand.nextGaussian() * 0.02;
                var4 = p.worldObj.rand.nextGaussian() * 0.02;
                var6 = p.worldObj.rand.nextGaussian() * 0.02;
                p.worldObj.spawnParticle("heart", p.posX + (double)(p.worldObj.rand.nextFloat() * p.width * 2.0f) - (double)p.width, p.posY + 0.5 + (double)(p.worldObj.rand.nextFloat() * p.height), p.posZ + (double)(p.worldObj.rand.nextFloat() * p.width * 2.0f) - (double)p.width, var2, var4, var6);
                heal = Math.min(10, time / 30);
                if (p.getHealth() + (float)heal <= p.getMaxHealth()) {
                    p.heal((float)heal);
                } else {
                    p.setHealth(p.getMaxHealth());
                }
            }
        }
    }
}
