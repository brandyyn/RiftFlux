/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.item.Item
 */
package rpgInventory.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import rpgInventory.RpgInventoryMod;

public class RpgInventoryTab
extends CreativeTabs {
    public RpgInventoryTab(int par1, String par2Str) {
        super(par1, par2Str);
    }

    @SideOnly(value=Side.CLIENT)
    public Item getTabIconItem() {
        return RpgInventoryMod.ringem;
    }

    public String getTranslatedTabLabel() {
        return super.getTranslatedTabLabel();
    }
}
