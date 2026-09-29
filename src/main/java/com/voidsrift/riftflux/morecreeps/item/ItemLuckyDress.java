package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.NewMobsBConfig;

/**
 * 1.2.5 Lucky Dress, crafted from wool and flowers. Right-clicked on an Old Lady who has not aged out, it dresses her:
 * lucky texture, never despawns, climbs onto slot machines without a player nearby and gets a second try at every
 * spin. The dressing itself is handled by {@code EntityOldLady#interact}, which runs before any item use.
 */
public class ItemLuckyDress extends CreepsItem {
    public ItemLuckyDress() {
        super("lucky_dress", "luckydress");
        setMaxStackSize(16);
        // Registers the Old Lady, Slot Machine and Raging Bull options while items register, before riftflux.cfg is saved.
        NewMobsBConfig.load();
    }
}
