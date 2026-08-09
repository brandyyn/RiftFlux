/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemArmor$ArmorMaterial
 *  net.minecraft.item.ItemStack
 */
package addonDread.items;

import addonDread.RpgDreadAddon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.AbstractArmor;

public class ItemNecroArmor
extends AbstractArmor {
    public ItemNecroArmor(ItemArmor.ArmorMaterial par2EnumArmorMaterial, int par3, int par4) {
        super(par3, par4, par2EnumArmorMaterial);
    }

    @Override
    public String armorClassName() {
        return RpgDreadAddon.CLASSNECRO;
    }

    @Override
    protected void get3DArmorModel(EntityLivingBase elb, ItemStack stack, int armorSlot) {
        if (stack != null && stack.getItem() instanceof ItemArmor) {
            int type = ((ItemArmor)stack.getItem()).armorType;
            this.armorModel = type == 1 || type == 3 ? RpgDreadAddon.proxy.getArmorModel(0) : RpgDreadAddon.proxy.getArmorModel(1);
        }
    }

    public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
        if (itemstack.getItem() == RpgDreadAddon.necroHood || itemstack.getItem() == RpgDreadAddon.necroChestplate || itemstack.getItem() == RpgDreadAddon.necroBoots) {
            return "armor:necro_1.png";
        }
        if (itemstack.getItem() == RpgDreadAddon.necroLeggings) {
            return "armor:necro_2.png";
        }
        return null;
    }
}


