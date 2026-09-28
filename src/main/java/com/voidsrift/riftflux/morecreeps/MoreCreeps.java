package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/** Shared constants for the native More Creeps and Weirdos port. */
public final class MoreCreeps {
    /** Resource and registry namespace kept from the 1.12.2 revival so assets and lang keys stay unchanged. */
    public static final String MODID = "morecreeps";

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs("creepsTab") {
        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return CreepsItems.achievementIcon;
        }
    };

    private MoreCreeps() {
    }

    public static String prefix(String name) {
        return MODID + ":" + name;
    }

    public static boolean isBlackFriday() {
        LocalDate now = LocalDate.now();
        return LocalDate.of(now.getYear(), 11, 1)
                .with(TemporalAdjusters.dayOfWeekInMonth(4, DayOfWeek.THURSDAY))
                .with(TemporalAdjusters.next(DayOfWeek.FRIDAY))
                .equals(now);
    }
}
