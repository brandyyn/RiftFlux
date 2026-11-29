package com.voidsrift.riftflux.carvablepumpkins.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.carvablepumpkins.CarvablePumpkinsContent;
import com.voidsrift.riftflux.carvablepumpkins.PumpkinOpenPacket;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraft.item.Item;
import com.voidsrift.riftflux.carvablepumpkins.TileEntityCarvablePumpkin;

public final class PumpkinClient {
    private PumpkinClient() {}
    // Weak tile keys release editor drafts when their chunk/world unloads.
    private static final java.util.WeakHashMap<TileEntityCarvablePumpkin,PumpkinEditor[]> EDITORS=new java.util.WeakHashMap<TileEntityCarvablePumpkin,PumpkinEditor[]>();
    public static void init() {
        if (!ModConfig.enableCarvablePumpkinsModule) return;
        CarvablePumpkinsContent.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new PumpkinRenderer());
        PumpkinItemRenderer items = new PumpkinItemRenderer();
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(CarvablePumpkinsContent.pumpkin),items);
        MinecraftForge.EVENT_BUS.register(new PumpkinPresets());
    }
    public static void open(PumpkinOpenPacket packet) {
        Minecraft mc=Minecraft.getMinecraft();
        TileEntityCarvablePumpkin tile=CarvablePumpkinsContent.tile(mc.theWorld,packet.x,packet.y,packet.z);
        if(tile==null) return;
        PumpkinEditor[] faces=EDITORS.get(tile);
        if(faces==null) { faces=new PumpkinEditor[4];EDITORS.put(tile,faces); }
        PumpkinEditor editor=faces[packet.side-2];
        if(editor==null) faces[packet.side-2]=editor=new PumpkinEditor(packet);
        else editor.reopen(packet);
        mc.displayGuiScreen(editor);
    }
    public static void synchronise(TileEntityCarvablePumpkin tile) {
        net.minecraft.client.gui.GuiScreen screen=Minecraft.getMinecraft().currentScreen;
        if(screen instanceof PumpkinEditor) ((PumpkinEditor)screen).synchronise(tile);
    }
    public static void presetsReloaded(int previousCount) {
        net.minecraft.client.gui.GuiScreen screen=Minecraft.getMinecraft().currentScreen;
        if(screen instanceof PumpkinEditor) ((PumpkinEditor)screen).presetsReloaded(previousCount);
    }
}
