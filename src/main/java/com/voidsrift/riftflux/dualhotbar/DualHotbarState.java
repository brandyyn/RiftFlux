package com.voidsrift.riftflux.dualhotbar;

import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.entity.player.EntityPlayer;

public final class DualHotbarState {
    public static volatile boolean installedOnServer;
    private static int configuredHotbarSize = 9;
    private static volatile int clientHotbarSize = 9;
    private static int serverHotbarSize = 9;

    private DualHotbarState() {
    }

    public static void applyConfigDefaults() {
        configuredHotbarSize = DualHotbarConfig.enable ? 9 * DualHotbarConfig.numHotbars : 9;
        applyServerConfig();
    }

    public static void applyServerConfig() {
        clientHotbarSize = Math.min(configuredHotbarSize, serverHotbarSize);
    }

    public static void setServerHotbarSize(int size) {
        serverHotbarSize = size == 18 ? 18 : 9;
        installedOnServer = serverHotbarSize > 9;
        applyServerConfig();
    }

    public static int getHotbarSize(EntityPlayer player) {
        return player.worldObj.isRemote ? clientHotbarSize : configuredHotbarSize;
    }

    public static int getHotbarSize() {
        return FMLCommonHandler.instance().getEffectiveSide().isClient() ? clientHotbarSize : configuredHotbarSize;
    }

    public static int getConfiguredHotbarSize() {
        return configuredHotbarSize;
    }

    public static int getClientHotbarSize() {
        return clientHotbarSize;
    }
}
