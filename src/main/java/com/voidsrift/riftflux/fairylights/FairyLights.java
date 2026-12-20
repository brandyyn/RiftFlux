package com.voidsrift.riftflux.fairylights;

import net.minecraft.creativetab.CreativeTabs;

import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastener;
import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastenerFence;
import com.voidsrift.riftflux.fairylights.item.ItemConnection;
import com.voidsrift.riftflux.fairylights.item.ItemLight;
import com.voidsrift.riftflux.fairylights.network.FLNetworkManager;
import com.voidsrift.riftflux.fairylights.proxy.CommonProxy;
import com.voidsrift.riftflux.fairylights.util.CalendarEvent;

public final class FairyLights {
    public static final String MODID = "fairylights";

    public static final String NAME = "Fairy Lights";

    public static final String VERSION = "1.4.1";

    public static final int MAX_LENGTH = 20;

    public static CommonProxy proxy;

    public static FLNetworkManager networkManager;

    public static BlockConnectionFastener connectionFastener;

    public static BlockConnectionFastenerFence fastenerFence;

    public static ItemLight light;

    public static ItemConnection fairyLights;

    public static ItemConnection garland;

    public static ItemConnection tinsel;

    public static CreativeTabs fairyLightsTab;

    public static CalendarEvent christmas;

    public static boolean isShadersModInstalled = false;

    private FairyLights() {
    }
}
