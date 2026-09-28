package com.voidsrift.riftflux.nei;

import codechicken.nei.event.NEIRegisterHandlerInfosEvent;
import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.HandlerInfo;
import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.terraarts.TerraArtsContent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import terraWorld.terraArts.Common.Registry.BlockRegistry;

/** Handler metadata for the Terra Arts Tinker's Table tab. */
public final class TerraArtsCombineryNeiTheme {
    private static final TerraArtsCombineryNeiTheme INSTANCE = new TerraArtsCombineryNeiTheme();
    private static boolean handlerInfoListenerRegistered;

    private TerraArtsCombineryNeiTheme() {
    }

    public static void registerHandlerInfoListener() {
        if (handlerInfoListenerRegistered) {
            return;
        }
        handlerInfoListenerRegistered = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    public static void installHandlerInfo() {
        HandlerInfo info = createHandlerInfo();
        if (info != null) {
            GuiRecipeTab.handlerMap.put(TerraArtsCombineryRecipeHandler.class.getName(), info);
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
        if (!TerraArtsContent.isEnabled()
                || BlockRegistry.tt == null
                || terraWorld.terraArts.API.TAApi.combineryRecipes.isEmpty()) {
            return null;
        }
        return new HandlerInfo.Builder(
                TerraArtsCombineryRecipeHandler.class, "Terra Arts", Constants.MODID)
                .setDisplayStack(new ItemStack(BlockRegistry.tt))
                .setWidth(166)
                .setHeight(82)
                .setMultipleWidgetsAllowed(true)
                .build();
    }
}
