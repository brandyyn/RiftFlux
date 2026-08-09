/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.item.Item
 */
package addonArchmage;

import addonArchmage.RpgArchmageAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public class MageTab
extends CreativeTabs {
    public MageTab(int par1, String label) {
        super(par1, label);
    }

    @SideOnly(value=Side.CLIENT)
    public Item getTabIconItem() {
        return RpgArchmageAddon.archmageHood;
    }

    public String getTranslatedTabLabel() {
        return super.getTranslatedTabLabel();
    }
}
