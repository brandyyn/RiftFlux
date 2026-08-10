package com.voidsrift.riftflux.nei;

import codechicken.nei.event.NEIRegisterHandlerInfosEvent;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.HandlerInfo;
import codechicken.nei.recipe.IRecipeHandler;
import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

/** Shared Hellforge-only NEI theme and handler metadata. */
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

    @SubscribeEvent
    public void registerHandlerInfo(NEIRegisterHandlerInfosEvent event) {
        if (TerrariaContent.hellForgeBlock == null) {
            return;
        }
        HandlerInfo info = new HandlerInfo.Builder(
                RpgInventoryForgeRecipeHandler.class, "RiftFlux", Constants.MODID)
                .setDisplayStack(new ItemStack(TerrariaContent.hellForgeBlock))
                .setWidth(166)
                .setHeight(84)
                .setMaxRecipesPerPage(1)
                .build();
        event.registerHandlerInfo(info);
    }

    public static boolean isHellforgeHandler(IRecipeHandler handler) {
        return handler instanceof RpgInventoryForgeRecipeHandler;
    }

    public static boolean isHellforgeScreenActive() {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        return screen instanceof GuiRecipe && isHellforgeHandler(((GuiRecipe<?>) screen).getHandler());
    }

    public static void applyColor() {
        int color = ModConfig.rpgInventoryHellforgeGuiColor;
        GL11.glColor4f((float) (color >> 16 & 255) / 255.0F,
                (float) (color >> 8 & 255) / 255.0F,
                (float) (color & 255) / 255.0F, 1.0F);
    }

    public static void resetColor() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
