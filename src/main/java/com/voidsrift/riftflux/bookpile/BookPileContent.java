package com.voidsrift.riftflux.bookpile;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.bookpile.client.BookPileTooltipHandler;
import com.voidsrift.riftflux.bookpile.client.RenderBookPile;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraftforge.common.MinecraftForge;

public final class BookPileContent {
    public static BlockBookPile bookPile;

    private static boolean preInitialized;
    private static boolean initialized;
    private static boolean clientInitialized;

    private BookPileContent() {
    }

    public static void preInit() {
        if (preInitialized) {
            return;
        }
        preInitialized = true;
        if (!ModConfig.enableBookPiles) {
            return;
        }

        bookPile = new BlockBookPile();
        GameRegistry.registerBlock(bookPile, "book_pile");
        GameRegistry.registerTileEntity(TileEntityBookPile.class, "riftflux:book_pile");
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!ModConfig.enableBookPiles) {
            return;
        }
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        if (clientInitialized) {
            return;
        }
        clientInitialized = true;
        if (!ModConfig.enableBookPiles) {
            return;
        }
        MinecraftForge.EVENT_BUS.register(new BookPileTooltipHandler());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBookPile.class, new RenderBookPile());
    }
}
