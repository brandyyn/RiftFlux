package com.voidsrift.riftflux.client;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;

/** Invalidates derived render metadata when resource packs or language resources change. */
public final class RenderClassificationResources implements IResourceManagerReloadListener {
    private static int generation;
    public static int generation() { return generation; }
    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        generation++;
        com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment.invalidateBossBarName();
    }
}
