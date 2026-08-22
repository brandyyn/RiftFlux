package com.voidsrift.riftflux.util;

import net.minecraft.creativetab.CreativeTabs;

/**
 * Operations for the vanilla creative-tab registry used by integrated modules.
 */
public final class CreativeTabRegistry {
    private CreativeTabRegistry() {
    }

    public static void unregister(CreativeTabs tab) {
        if (tab == null) {
            return;
        }

        int index = tab.getTabIndex();
        if (index >= 0 && index < CreativeTabs.creativeTabArray.length
                && CreativeTabs.creativeTabArray[index] == tab) {
            CreativeTabs.creativeTabArray[index] = null;
        }
    }
}
