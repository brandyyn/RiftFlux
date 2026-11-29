package com.voidsrift.riftflux.dualhotbar;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

public final class DualHotbarClient {
    private DualHotbarClient() {
    }

    public static void init() {
        if (!DualHotbarConfig.enable) {
            return;
        }
        RenderHandler renderHandler = new RenderHandler();
        DualHotbarInput.selectKey = new KeyBinding(
                "Hold + Number for second hotbar",
                Keyboard.KEY_NONE,
                "RiftFlux"
        );
        ClientRegistry.registerKeyBinding(DualHotbarInput.selectKey);

        MinecraftForge.EVENT_BUS.register(renderHandler);
        DualHotbarClientEvents events = new DualHotbarClientEvents();
        FMLCommonHandler.instance().bus().register(events);
        MinecraftForge.EVENT_BUS.register(events);
    }
}
