package terraWorld.terraArts.Client.Render;

import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

public final class TerraArtsRenderBootstrap {
    private TerraArtsRenderBootstrap() { }

    public static void init(Block[] chests) {
        RenderingRegistry.registerBlockHandler(new ChestRenderer());
        for (Block chest : chests) {
            if (chest != null) MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(chest), new ItemChestRenderer());
        }
    }
}
