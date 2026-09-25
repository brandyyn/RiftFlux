package com.voidsrift.riftflux.nei;

import codechicken.nei.event.NEIRegisterHandlerInfosEvent;
import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.HandlerInfo;
import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pistonpress.SmallPlatePresserLogic;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

/** Handler metadata for the piston-only small plate presser tab. */
public final class SmallPlatePresserNeiTheme {
    private static final SmallPlatePresserNeiTheme INSTANCE = new SmallPlatePresserNeiTheme();
    private static final ItemStack PISTON_DISPLAY_STACK = new ItemStack(Blocks.piston, 1, 0);
    private static boolean handlerInfoListenerRegistered;

    private SmallPlatePresserNeiTheme() {
    }

    public static void registerHandlerInfoListener() {
        if (handlerInfoListenerRegistered) {
            return;
        }
        handlerInfoListenerRegistered = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    /** NEI can emit its metadata event before IConfigureNEI plugins load. */
    public static void installHandlerInfo() {
        HandlerInfo info = createHandlerInfo();
        if (info != null) {
            GuiRecipeTab.handlerMap.put(SmallPlatePresserRecipeHandler.class.getName(), info);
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
        if (!ModConfig.enableSmallPlatePresser || !SmallPlatePresserLogic.hasRecipes()) {
            return null;
        }
        return new HandlerInfo.Builder(
                SmallPlatePresserRecipeHandler.class, "RiftFlux", Constants.MODID)
                .setDisplayStack(PISTON_DISPLAY_STACK)
                .setWidth(166)
                .setHeight(65)
                .setMaxRecipesPerPage(1)
                .build();
    }
}
