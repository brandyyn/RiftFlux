package com.voidsrift.riftflux.bubblewand.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

public final class BubbleParticleIcons {
    static final IIcon[] SUDS = new IIcon[4];
    static final IIcon[] POP = new IIcon[7];

    private static boolean registered;

    private BubbleParticleIcons() {
    }

    public static void bootstrap() {
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(new BubbleParticleIcons());
        }
    }

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) {
            return;
        }
        TextureMap map = event.map;
        for (int i = 0; i < SUDS.length; i++) {
            SUDS[i] = map.registerIcon("riftflux:particles/suds_" + i);
        }
        for (int i = 0; i < POP.length; i++) {
            POP[i] = map.registerIcon("riftflux:particles/bubble_block_pop_" + i);
        }
    }
}
