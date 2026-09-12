package com.voidsrift.riftflux.fishing;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/** Standalone Toontown fishing material intended for future loot and crafting uses. */
public final class ItemJellybeanPile extends Item {
    public ItemJellybeanPile() {
        this.setCreativeTab(CreativeTabs.tabFood);
        this.setUnlocalizedName("riftflux.jellybean_pile");
        this.setTextureName("riftflux:jellybean_pile");
    }
}
