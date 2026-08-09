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
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.AbstractArmor;

public class ItemBeastMasterArmor
extends AbstractArmor {
    public ItemBeastMasterArmor(ItemArmor.ArmorMaterial enumArmorMaterial, int par3, int par4) {
        super(par3, par4, enumArmorMaterial);
    }

    @Override
    public String armorClassName() {
        return RpgMastersAddon.CLASSBEASTMASTER;
    }

    @Override
    protected void get3DArmorModel(EntityLivingBase elb, ItemStack stack, int armorSlot) {
        if (stack != null && stack.getItem() instanceof ItemArmor) {
            int type = ((ItemArmor)stack.getItem()).armorType;
            this.armorModel = type == 1 || type == 3 ? RpgMastersAddon.proxy.getArmorModel(2) : RpgMastersAddon.proxy.getArmorModel(3);
        }
    }

    public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
        if (itemstack.getItem() == RpgMastersAddon.beastBoots || itemstack.getItem() == RpgMastersAddon.beastChest || itemstack.getItem() == RpgMastersAddon.beastHood) {
            return "armor:beast_1.png";
        }
        if (itemstack.getItem() == RpgMastersAddon.beastLegs) {
            return "armor:beast_2.png";
        }
        return super.getArmorTexture(itemstack, entity, slot, type);
    }
}

