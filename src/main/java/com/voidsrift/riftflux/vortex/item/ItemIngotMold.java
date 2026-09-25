package com.voidsrift.riftflux.vortex.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/** A Vortex-owned mold used by the Hellforge's ingot recipes. */
public class ItemIngotMold extends Item {
    public ItemIngotMold() {
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.tabMaterials);
    }
}
