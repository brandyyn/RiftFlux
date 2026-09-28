package com.voidsrift.riftflux.nei;

import codechicken.nei.event.NEIRegisterHandlerInfosEvent;
import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.HandlerInfo;
import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.vortex.hellforge.HellforgeContent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

/** Hellforge NEI handler metadata. */
public final class HellforgeNeiTheme {
    private static final HellforgeNeiTheme INSTANCE = new HellforgeNeiTheme();
    private static boolean handlerInfoListenerRegistered;

    private HellforgeNeiTheme() {
    }

    public static void registerHandlerInfoListener() {
        if (handlerInfoListenerRegistered) {
            return;
        }
        handlerInfoListenerRegistered = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    /** NEI sends its metadata event before some IConfigureNEI plugins load. Install immediately too. */
    public static void installHandlerInfo() {
        HandlerInfo info = createHandlerInfo();
        if (info != null) {
            GuiRecipeTab.handlerMap.put(RpgInventoryForgeRecipeHandler.class.getName(), info);
        }
    }

    @SubscribeEvent
    public void registerHandlerInfo(NEIRegisterHandlerInfosEvent event) {
        HandlerInfo info = createHandlerInfo();
        if (info != null) {
            event.registerHandlerInfo(info);
        }
    }

    private static HandlerInfo createHandlerInfo() {
        if (HellforgeContent.hellForgeBlock == null) {
            return null;
        }
        return new HandlerInfo.Builder(
                RpgInventoryForgeRecipeHandler.class, "RiftFlux", Constants.MODID)
                .setDisplayStack(new ItemStack(HellforgeContent.hellForgeBlock))
                .setWidth(166)
                .setHeight(100)
                .setMultipleWidgetsAllowed(true)
                .build();
    }

}
