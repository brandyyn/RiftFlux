/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.world.World
 */
package addonArchmage.weapons;

import addonArchmage.EntityElementalBlock;
import addonArchmage.RpgArchmageAddon;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.item.ItemRpgSword;

public class ItemElementalStaff
extends ItemRpgSword {
    protected boolean hasAttacked = false;
    public int type = 1;
    public int maxUse = 150;

    public ItemElementalStaff(int type, int maxUse) {
        super(Item.ToolMaterial.WOOD);
        this.type = type;
        this.maxUse = maxUse;
    }

    public void addInformation(ItemStack stack, EntityPlayer p1, List list, boolean yesno) {
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) {
            stack.setTagCompound(this.baseNBT());
        }
        if ((nbt = stack.getTagCompound()).getBoolean("ReCharging")) {
            list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.recharging"));
        }
        list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.overflow_s_s", Math.floor(nbt.getFloat("EnergyCharge")), this.maxUse));
    }

    public NBTTagCompound baseNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setFloat("EnergyCharge", 0.0f);
        nbt.setBoolean("ReCharging", false);
        return nbt;
    }

    public EnumAction getItemUseAction(ItemStack par1ItemStack) {
        return EnumAction.bow;
    }

    public int getMaxItemUseDuration(ItemStack par1ItemStack) {
        return 72000;
    }

    public int getStrenght(EntityPlayer p) {
        return p.experienceLevel == 0 ? 1 : p.experienceLevel;
    }

    public boolean hitEntity(ItemStack par1ItemStack, EntityLivingBase par2EntityLiving, EntityLivingBase par3EntityLiving) {
        return true;
    }

    public boolean onBlockDestroyed(ItemStack par1ItemStack, World par2World, Block b, int par4, int par5, int par6, EntityLivingBase par7EntityLiving) {
        if ((double)b.getBlockHardness(par2World, par4, par5, par6) != 0.0) {
            // empty if block
        }
        return true;
    }

    public void onCreated(ItemStack stack, World world, EntityPlayer p) {
        stack.setTagCompound(this.baseNBT());
    }

    public ItemStack onItemRightClick(ItemStack is, World par2World, EntityPlayer p) {
        if (RpgInventoryMod.playerHasClass(p, RpgArchmageAddon.CLASSARCHMAGE) || RpgInventoryMod.isDeveloper(p.getDisplayName())) {
            p.setItemInUse(is, this.getMaxItemUseDuration(is));
        }
        return is;
    }

    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer p, int count) {
    }

    public void onUpdate(ItemStack stack, World w, Entity e, int par4, boolean par5) {
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) {
            stack.setTagCompound(this.baseNBT());
        }
        if ((nbt = stack.getTagCompound()).getBoolean("ReCharging")) {
            nbt.setFloat("EnergyCharge", nbt.getFloat("EnergyCharge") - 0.05f);
        } else {
            nbt.setFloat("EnergyCharge", nbt.getFloat("EnergyCharge") - 0.025f);
        }
        if (nbt.getFloat("EnergyCharge") <= 0.0f) {
            nbt.setBoolean("ReCharging", false);
            nbt.setFloat("EnergyCharge", 0.0f);
        }
        stack.setTagCompound(nbt);
    }

    public void onUsingTick(ItemStack stack, EntityPlayer p, int count) {
        int time = this.getMaxItemUseDuration(stack) - count;
        NBTTagCompound nbt = stack.getTagCompound();
        if (!p.worldObj.isRemote) {
            if (nbt.getFloat("EnergyCharge") < (float)this.maxUse && !nbt.getBoolean("ReCharging")) {
                float var7 = (float)time / 20.0f;
                var7 = (var7 * var7 + var7 * 2.0f) / 3.0f;
                int limit = "unjustice".equalsIgnoreCase(p.getDisplayName()) ? 35 : (this.type == 5 ? 10 : 7);
                EntityElementalBlock var9 = new EntityElementalBlock(p.worldObj, (EntityLivingBase)p, var7 * 2.0f, this.type, limit);
                p.worldObj.spawnEntityInWorld((Entity)var9);
                if (!RpgInventoryMod.isDeveloper(p.getDisplayName())) {
                    nbt.setFloat("EnergyCharge", nbt.getFloat("EnergyCharge") + 1.0f);
                }
            } else {
                if (!nbt.getBoolean("ReCharging")) {
                    stack.damageItem(5, (EntityLivingBase)p);
                }
                nbt.setBoolean("ReCharging", true);
                p.stopUsingItem();
            }
        }
        stack.setTagCompound(nbt);
    }
}
