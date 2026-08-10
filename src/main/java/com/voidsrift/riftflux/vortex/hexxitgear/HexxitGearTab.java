package com.voidsrift.riftflux.vortex.hexxitgear;

import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.StatCollector;

public final class HexxitGearTab extends CreativeTabs {
    public static final HexxitGearTab INSTANCE = new HexxitGearTab();

    private HexxitGearTab() {
        super("riftflux.hexxitgear");
    }

    @Override
    public Item getTabIconItem() {
        return HexxitGearItems.tribalHelmet;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getTranslatedTabLabel() {
        return StatCollector.translateToLocal("gui.hexxitgear.creativetab");
    }
}
