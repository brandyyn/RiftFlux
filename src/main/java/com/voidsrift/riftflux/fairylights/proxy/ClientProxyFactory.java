package com.voidsrift.riftflux.fairylights.proxy;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Indirection so {@code FairyLightsContent} does not classload {@code ClientProxy} on dedicated servers. */
public final class ClientProxyFactory {
    private ClientProxyFactory() {
    }

    @SideOnly(Side.CLIENT)
    public static CommonProxy create() {
        return new ClientProxy();
    }
}
