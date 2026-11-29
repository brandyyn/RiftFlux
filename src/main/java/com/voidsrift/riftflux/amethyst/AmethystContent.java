package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;

/** RiftFlux amethyst: blocks, shards, recipes and geodes. Nothing is registered when disabled. */
public final class AmethystContent {
    public static BlockRFAmethyst amethystBlock;
    public static BlockRFBuddingAmethyst buddingAmethyst;
    /** [0][colour] small/medium buds, [1][colour] large bud/cluster. */
    public static final BlockRFAmethystCluster[][] clusters = new BlockRFAmethystCluster[2][AmethystColor.COUNT];
    public static ItemAmethystShard shard;
    public static int clusterRenderId = -1;

    private AmethystContent() {
    }

    public static void preInit() {
        if (!AmethystConfig.enabled || shard != null) {
            return;
        }
        amethystBlock = new BlockRFAmethyst("amethyst_block");
        amethystBlock.setBlockName("riftflux.amethyst_block");
        GameRegistry.registerBlock(amethystBlock, ItemBlockAmethyst.class, "amethyst_block");
        buddingAmethyst = new BlockRFBuddingAmethyst();
        buddingAmethyst.setBlockName("riftflux.budding_amethyst");
        GameRegistry.registerBlock(buddingAmethyst, ItemBlockAmethyst.class, "budding_amethyst");
        for (int color = 0; color < AmethystColor.COUNT; color++) {
            String name = AmethystConfig.COLOR_NAMES[color];
            clusters[0][color] = new BlockRFAmethystCluster(0, color);
            clusters[0][color].setBlockName("riftflux.amethyst_bud");
            GameRegistry.registerBlock(clusters[0][color], ItemBlockAmethystCluster.class, "amethyst_bud_" + name);
            clusters[1][color] = new BlockRFAmethystCluster(1, color);
            clusters[1][color].setBlockName("riftflux.amethyst_cluster");
            GameRegistry.registerBlock(clusters[1][color], ItemBlockAmethystCluster.class, "amethyst_cluster_" + name);
        }
        shard = new ItemAmethystShard();
        GameRegistry.registerItem(shard, "amethyst_shard");
    }

    public static void init() {
        if (shard == null) {
            return;
        }
        for (int color = 0; color < AmethystColor.COUNT; color++) {
            GameRegistry.addRecipe(new ItemStack(amethystBlock, 1, color), "##", "##", '#', new ItemStack(shard, 1, color));
        }
        AmethystEtFuturumRecipes.registerOre();
        if (AmethystConfig.geodes) {
            AmethystGeodeGenerator generator = AmethystGeodeGenerator.create();
            if (generator != null) {
                GameRegistry.registerWorldGenerator(generator, 0);
            }
        }
    }

    public static void loadComplete() {
        if (shard != null) {
            AmethystEtFuturumRecipes.rewriteRecipes();
        }
    }

    public static void initClient() {
        if (shard == null || clusterRenderId >= 0) {
            return;
        }
        clusterRenderId = cpw.mods.fml.client.registry.RenderingRegistry.getNextAvailableRenderId();
        cpw.mods.fml.client.registry.RenderingRegistry.registerBlockHandler(
                new com.voidsrift.riftflux.amethyst.client.AmethystClusterRenderer(clusterRenderId));
    }
}
