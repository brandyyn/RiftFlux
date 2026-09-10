/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.init.Items
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.IIcon
 *  net.minecraft.world.World
 */
package addonBasic.items.weapons;

import addonBasic.RpgBaseAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.RpgInventoryTooltips;

public class ItemArcherBow
extends Item {
    public static final String[] ItemNameArray = new String[]{"elmBow", "elmBow2", "elmBow3", "elmBow4"};
    public int usingItem = 72000;
    @SideOnly(value=Side.CLIENT)
    private IIcon[] IconArray;

    public ItemArcherBow() {
        this.maxStackSize = 1;
        this.setMaxDamage(1000);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        if (stack == usingItem && usingItem != null && usingItem.getItem() == RpgBaseAddon.elfbow) {
            if (useRemaining > 21) {
                return this.IconArray[3];
            }
            if (useRemaining > 14) {
                return this.IconArray[2];
            }
            if (useRemaining > 7) {
                return this.IconArray[1];
            }
        }
        return this.IconArray[0];
    }

    public IIcon getIconFromDamage(int par1) {
        return this.IconArray[0];
    }

    public int getItemEnchantability() {
        return -1;
    }

    @SideOnly(value=Side.CLIENT)
    public IIcon getItemIconForUseDuration(int par1) {
        return this.IconArray[par1];
    }

    public EnumAction getItemUseAction(ItemStack par1ItemStack) {
        return EnumAction.bow;
    }

    public int getMaxItemUseDuration(ItemStack par1ItemStack) {
        return 72000;
    }

    public boolean getShareTag() {
        return true;
    }

    public ItemStack onEaten(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        return par1ItemStack;
    }

    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer player) {
        player.setItemInUse(par1ItemStack, this.getMaxItemUseDuration(par1ItemStack));
        return par1ItemStack;
    }

    public void onPlayerStoppedUsing(ItemStack stack, World par2World, EntityPlayer player, int par4) {
        super.onPlayerStoppedUsing(stack, par2World, player, par4);
        this.usingItem = 72000;
        PlayerRpgInventory inv = PlayerRpgInventory.get(player);
        ItemStack shield = inv.getJewelInSlot(1);
        int j = this.getMaxItemUseDuration(stack) - par4;
        if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSARCHER)) {
            boolean flag;
            boolean bl = flag = shield != null && shield.getItem() == RpgBaseAddon.archerShield || player.capabilities.isCreativeMode;
            if (player.inventory.hasItem(Items.arrow) || flag) {
                float f = (float)j / 20.0f;
                if ((double)(f = (f * f + f * 2.0f) / 3.0f) < 0.5) {
                    return;
                }
                EntityArrow entityarrow = new EntityArrow(par2World, (EntityLivingBase)player, f * 2.0f);
                boolean crit = new Random().nextInt(10) == 0;
                entityarrow.setIsCritical(crit);
                if (f >= 1.0f && f < 1.5f) {
                    entityarrow.setIsCritical(true);
                }
                if (f > 1.0f) {
                    f = 1.0f;
                }
                entityarrow.setDamage(entityarrow.getDamage() + (flag ? 2.0 : 1.0));
                entityarrow.setKnockbackStrength(1);
                entityarrow.setFire(5);
                if (flag) {
                    entityarrow.canBePickedUp = 2;
                } else {
                    player.inventory.consumeInventoryItem(Items.arrow);
                }
                if (!par2World.isRemote) {
                    par2World.spawnEntityInWorld((Entity)entityarrow);
                }
                stack.damageItem(1, (EntityLivingBase)player);
                par2World.playSoundAtEntity((Entity)player, "random.bow", 1.0f, 1.0f / (itemRand.nextFloat() * 0.4f + 1.2f) + f * 0.5f);
            }
        }
    }

    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        player.setItemInUse(stack, count);
        this.usingItem = count;
    }

    public void registerIcons(IIconRegister par1IconRegister) {
        this.IconArray = new IIcon[ItemNameArray.length];
        for (int i = 0; i < this.IconArray.length; ++i) {
            String prefix = "rpginventorymod:";
            this.IconArray[i] = par1IconRegister.registerIcon(prefix + ItemNameArray[i]);
        }
        this.itemIcon = this.IconArray[0];
    }

    public boolean requiresMultipleRenderPasses() {
        return false;
    }

    @SideOnly(value=Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        RpgInventoryTooltips.addWeaponInformation(list, this);
    }
}
