/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.item.ItemStack
 */
package addonDread.items;

import addonDread.RpgDreadAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import rpgInventory.item.ItemMats;

public class ItemNecroPaladinMats
extends ItemMats {
    public ItemNecroPaladinMats(int par1) {
    }

    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack is, int par2) {
        if (is.getItem() == RpgDreadAddon.necroleather) {
            return 15601181;
        }
        if (is.getItem() == RpgDreadAddon.paladinSteel) {
            return 16382245;
        }
        return 0xFFFFFF;
    }
}


