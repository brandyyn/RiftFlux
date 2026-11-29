package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import com.voidsrift.riftflux.deepresonance.generator.TileEnergyCollector;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystalizer;
import com.voidsrift.riftflux.deepresonance.tile.TileLaser;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

/** Client registration: one block renderer, three small TESRs and the liquid crystal icon. */
public final class DeepResonanceClient {
    private static ObjModel crystal;
    private static ObjModel collector;
    private static ObjModel lens;

    private DeepResonanceClient() {
    }

    public static void init() {
        DeepResonanceContent.renderId = RenderingRegistry.getNextAvailableRenderId();
        MinecraftForge.EVENT_BUS.register(new DeepResonanceClient.Icons());
        if (com.voidsrift.riftflux.deepresonance.DeepResonanceConfig.radiation) {
            MinecraftForge.EVENT_BUS.register(new RadiationOverlay());
        }
        ClientRegistry.bindTileEntitySpecialRenderer(TileEnergyCollector.class, new CollectorRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileLaser.class, new LaserRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileCrystalizer.class, new CrystalizerRenderer());
        RenderingRegistry.registerBlockHandler(new DeepResonanceBlockRenderer(DeepResonanceContent.renderId));
    }

    // Models load with the block atlas (main thread, resources ready); Angelica and Beddium may mesh chunks on worker threads.
    private static void loadModels() {
        crystal = ObjModel.load(new ResourceLocation("riftflux", "models/deepresonance/crystal.obj"));
        collector = ObjModel.load(new ResourceLocation("riftflux", "models/deepresonance/collector.obj"));
        lens = ObjModel.load(new ResourceLocation("riftflux", "models/deepresonance/lens.obj"));
    }

    static ObjModel crystal() {
        return crystal;
    }

    static ObjModel collector() {
        return collector;
    }

    static ObjModel lens() {
        return lens;
    }

    public static final class Icons {
        @SubscribeEvent
        public void onStitch(TextureStitchEvent.Pre event) {
            if (event.map.getTextureType() == 0) {
                loadModels();
                if (LiquidCrystal.fluid != null) {
                    IIcon icon = event.map.registerIcon(DeepResonanceContent.tex("rclfluid"));
                    LiquidCrystal.fluid.setIcons(icon, icon);
                }
            }
        }
    }
}
