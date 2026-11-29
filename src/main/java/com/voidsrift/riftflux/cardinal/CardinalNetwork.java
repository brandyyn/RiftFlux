package com.voidsrift.riftflux.cardinal;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayerMP;

/** Cardinal Biomes network channel; registered only while the module is enabled. */
final class CardinalNetwork {
    private static final String CHANNEL_NAME = "RFCardinal";
    private static SimpleNetworkWrapper channel;

    private CardinalNetwork() {
    }

    static void init() {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        channel.registerMessage(CardinalCompassPacket.Handler.class, CardinalCompassPacket.class, 0, Side.CLIENT);
    }

    static void send(CardinalCompassPacket packet, EntityPlayerMP player) {
        channel.sendTo(packet, player);
    }
}
