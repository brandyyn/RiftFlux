package com.voidsrift.riftflux.minecart.pattern;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/**
 * Takes liveries off carts: sneak-right-click a cart to remove its pattern (returned as a sticker), then its paint
 * (returned as dye). Stickers are cut at the Pattern Press. The work happens in {@link CartPatterns}.
 */
public class ItemPatternScissors extends Item {
    public ItemPatternScissors() {
        setUnlocalizedName("riftflux.pattern_scissors");
        setTextureName("riftflux:minecart/pattern_scissors");
        setMaxStackSize(1);
        setMaxDamage(100);
        setCreativeTab(CreativeTabs.tabTools);
    }
}
