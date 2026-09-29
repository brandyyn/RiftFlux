package com.voidsrift.riftflux.aquaticabyss.item;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent;
import net.minecraft.item.Item;

/** Crafting material dropped by billfish; three short spikes make a long one, two long ones make a Spike Sword. */
public class ItemBillfishSpike extends Item {
    public ItemBillfishSpike() {
        setTextureName(AquaticAbyssContent.MODID + ":billfishspike");
        setCreativeTab(AquaticAbyssContent.CREATIVE_TAB);
    }
}
