/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemArmor$ArmorMaterial
 *  net.minecraft.item.ItemStack
 */
package addonArchmage;

import addonArchmage.RpgArchmageAddon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.AbstractArmor;

public class ItemMageARmor
extends AbstractArmor {
    public ItemMageARmor(ItemArmor.ArmorMaterial enumArmorMaterial, int par3, int par4) {
        super(par3, par4, enumArmorMaterial);
    }

    @Override
    public String armorClassName() {
        return RpgArchmageAddon.CLASSARCHMAGE;
    }

    @Override
    protected void get3DArmorModel(EntityLivingBase elb, ItemStack stack, int armorSlot) {
        int type = ((ItemArmor)stack.getItem()).armorType;
        this.armorModel = type == 1 || type == 3 ? RpgArchmageAddon.proxy.getArmorModel(0) : RpgArchmageAddon.proxy.getArmorModel(1);
    }

    public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
        if (itemstack.getItem() == RpgArchmageAddon.archmageHood || itemstack.getItem() == RpgArchmageAddon.archmageChest || itemstack.getItem() == RpgArchmageAddon.archMageBoots) {
            return "armor:archMage_1.png";
        }
        if (itemstack.getItem() == RpgArchmageAddon.archmageLegs) {
            return "armor:archMage_2.png";
        }
        return super.getArmorTexture(itemstack, entity, slot, type);
    }
}

