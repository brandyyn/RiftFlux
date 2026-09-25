package com.voidsrift.riftflux.battlegear.client;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import mods.battlegear2.client.ClientProxy;
import mods.battlegear2.client.utils.BattlegearRenderHelper;

/** Releases Battlegear client-only references before Minecraft replaces a client world. */
public final class BattlegearClientStateCleanup {

    private static final String DYNAMIC_LIGHT_CLASS = "mods.battlegear2.client.utils.DualHeldLight";

    private BattlegearClientStateCleanup() {
    }

    public static void clearWorldReferences() {
        // The original sheathed-item renderer still needs this field; clear it instead of removing the renderer.
        BattlegearRenderHelper.dummyEntity = null;
        ClientProxy.heldCache = null;
        clearDynamicLightSource();
    }

    public static void shutdown() {
        clearWorldReferences();
        QuiverVboRenderer.delete();
    }

    private static void clearDynamicLightSource() {
        if (!com.voidsrift.riftflux.util.ModPresence.isLoaded("DynamicLights_thePlayer")) {
            return;
        }

        // DynamicLights is optional and absent from RiftFlux's compile classpath. Battlegear itself resolves this
        // exact method reflectively, so use the same narrow boundary only during world teardown.
        try {
            Class<?> type = Class.forName(DYNAMIC_LIGHT_CLASS);
            Method refresh = type.getMethod("refresh", net.minecraft.entity.player.EntityPlayer.class, int.class,
                    int.class);
            refresh.invoke(null, null, 0, 0);
        } catch (ReflectiveOperationException ignored) {
            // The optional integration was not initialized; there is no cache to release.
        }
    }
}
