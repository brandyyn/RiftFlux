/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.ItemArmor$ArmorMaterial
 *  net.minecraft.item.ItemStack
 */
package addonBasic.items.armor;

import addonBasic.RpgBaseAddon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.AbstractArmor;

public class ItemArcherArmor
extends AbstractArmor {
    public ItemArcherArmor(ItemArmor.ArmorMaterial arm, int par3, int par4) {
        super(par3, par4, arm);
    }

    @Override
    public String armorClassName() {
        return RpgBaseAddon.CLASSARCHER;
    }

    @Override
    protected void get3DArmorModel(EntityLivingBase elb, ItemStack stack, int armorSlot) {
        this.armorModel = null;
    }

    public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
        if (itemstack.getItem() == RpgBaseAddon.archerboots || itemstack.getItem() == RpgBaseAddon.archerchest || itemstack.getItem() == RpgBaseAddon.archerhood) {
            return "armor:arch_1.png";
        }
        if (itemstack.getItem() == RpgBaseAddon.archerpants) {
            return "armor:arch_2.png";
        }
        return super.getArmorTexture(itemstack, entity, slot, type);
    }
}

