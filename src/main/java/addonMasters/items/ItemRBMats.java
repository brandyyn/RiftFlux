/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.item.ItemStack
 */
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import rpgInventory.item.ItemMats;

public class ItemRBMats
extends ItemMats {
    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack is, int par2) {
        if (is.getItem() == RpgMastersAddon.beastLeather) {
            return 758029;
        }
        if (is.getItem() == RpgMastersAddon.rogueLeather) {
            return 11411425;
        }
        return 0xFFFFFF;
    }
}

