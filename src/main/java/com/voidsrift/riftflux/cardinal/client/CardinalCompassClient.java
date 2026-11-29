package com.voidsrift.riftflux.cardinal.client;

import com.voidsrift.riftflux.cardinal.CardinalCompassPacket;
import net.minecraft.client.Minecraft;

/** Client entry point for the Cardinal Compass screen. */
public final class CardinalCompassClient {
    private CardinalCompassClient() {
    }

    public static void open(CardinalCompassPacket packet) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiCardinalCompass(packet));
    }
}
