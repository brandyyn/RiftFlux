package com.voidsrift.riftflux.campfire.client;

import com.voidsrift.riftflux.campfire.common.CommonProxy;

/**
 * Creates the client proxy. Kept in its own class so the common entry point's bytecode never names
 * {@link ClientProxy}, which references client-only classes.
 */
public final class ClientProxyFactory {
    private ClientProxyFactory() {
    }

    public static CommonProxy create() {
        return new ClientProxy();
    }
}
