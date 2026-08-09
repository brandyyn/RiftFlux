/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemArmor$ArmorMaterial
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.utils;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import rpgInventory.item.RpgInventoryTooltips;

public abstract class AbstractArmor
extends ItemArmor {
    public ModelBiped armorModel;
    public static final int BOOTS = 36;
    public static final int LEGS = 37;
    public static final int CHEST = 38;
    public static final int HELM = 39;

    public AbstractArmor(int par1, int par2, ItemArmor.ArmorMaterial mats) {
        super(mats, par1, par2);
    }

    public abstract String armorClassName();

    @SideOnly(value=Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        RpgInventoryTooltips.addClassSetBonus(list, this.armorClassName());
    }

    @SideOnly(value=Side.CLIENT)
    protected abstract void get3DArmorModel(EntityLivingBase var1, ItemStack var2, int var3);

    @SideOnly(value=Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
        if (itemStack != null) {
            this.get3DArmorModel(entityLiving, itemStack, armorSlot);
            if (this.armorModel != null) {
                this.armorModel.bipedHead.showModel = armorSlot == 0;
                this.armorModel.bipedHeadwear.showModel = armorSlot == 0;
                this.armorModel.bipedBody.showModel = armorSlot == 1 || armorSlot == 2;
                this.armorModel.bipedRightArm.showModel = armorSlot == 1;
                this.armorModel.bipedLeftArm.showModel = armorSlot == 1;
                this.armorModel.bipedRightLeg.showModel = armorSlot == 2 || armorSlot == 3;
                this.armorModel.bipedLeftLeg.showModel = armorSlot == 2 || armorSlot == 3;
                this.armorModel.isSneak = entityLiving.isSneaking();
                this.armorModel.isRiding = entityLiving.isRiding();
                this.armorModel.isChild = entityLiving.isChild();
                int n = this.armorModel.heldItemRight = entityLiving.getEquipmentInSlot(0) != null ? 1 : 0;
                if (entityLiving instanceof EntityPlayer) {
                    this.armorModel.aimedBow = ((EntityPlayer)entityLiving).getItemInUseDuration() > 2;
                }
                return this.armorModel;
            }
        }
        return null;
    }

    public Item setTextureName(String s) {
        String itemName = this.getUnlocalizedName().substring(this.getUnlocalizedName().lastIndexOf(".") + 1);
        this.iconString = "rpginventorymod:" + itemName;
        return this;
    }
}
