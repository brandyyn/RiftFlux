/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.ClientRegistry
 *  cpw.mods.fml.client.registry.RenderingRegistry
 *  net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
 */
package tk.nukeduck.hearts.network;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.item.Item;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.block.TileEntityHeartLantern;
import tk.nukeduck.hearts.block.TileEntityStarLantern;
import tk.nukeduck.hearts.network.IProxy;
import tk.nukeduck.hearts.registry.HeartsBlocks;
import tk.nukeduck.hearts.renderer.HeartItemRenderer;
import tk.nukeduck.hearts.renderer.BakedHeartCrystalTextures;
import tk.nukeduck.hearts.renderer.LanternRenderer;
import tk.nukeduck.hearts.renderer.HeartCrystalRenderer;
import tk.nukeduck.hearts.renderer.StarLanternRenderer;

public class ClientProxy
implements IProxy {
    public static int renderId;

    public ClientProxy() {
        BakedHeartCrystalTextures.bootstrap();
    }

    @Override
    public void renderInit() {
        renderId = RenderingRegistry.getNextAvailableRenderId();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeartLantern.class, (TileEntitySpecialRenderer)new LanternRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityStarLantern.class, (TileEntitySpecialRenderer)new StarLanternRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHeartCrystal.class, (TileEntitySpecialRenderer)new HeartCrystalRenderer());
        HeartItemRenderer itemRenderer = new HeartItemRenderer();
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(HeartsBlocks.crystal), itemRenderer);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(HeartsBlocks.lantern), itemRenderer);
    }
}
