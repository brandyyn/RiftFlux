package de.sanandrew.mods.claysoldiers.util;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Creates the client proxies. Their types appear only here, so the server never loads them: a conditional that
 * constructs a {@code @SideOnly(CLIENT)} class inline makes the bytecode verifier load that class to check it against
 * the field type, even on the branch the server never takes.
 */
@SideOnly(Side.CLIENT)
final class ClaySoldiersClientProxies {
    private ClaySoldiersClientProxies() {
    }

    static CommonProxy proxy() {
        return new de.sanandrew.mods.claysoldiers.client.util.ClientProxy();
    }

    static de.sanandrew.core.manpack.mod.CommonProxy networkProxy() {
        return new ClaySoldiersNetworkClientProxy();
    }
}
