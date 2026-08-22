package terraWorld.terraArts.Common.Registry;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import terraWorld.terraArts.Common.Block.BlockTAChest;
import terraWorld.terraArts.Common.Block.BlockTinkersBench;
import terraWorld.terraArts.Common.Block.ItemBlockTAChest;

public final class BlockRegistry {
    public static Block tt;
    public static final Block[] chests = new Block[5];

    private BlockRegistry() {
    }

    public static void register() {
        if (tt != null) return;
        tt = new BlockTinkersBench().setHardness(1.0F).setStepSound(Block.soundTypeWood).setBlockName("TA.Block.TT");
        chests[0] = chest(0, "TA.Block.IronChest");
        chests[1] = chest(1, "TA.Block.GoldChest");
        chests[2] = chest(2, "TA.Block.DiamondChest");
        chests[3] = chest(3, "TA.Block.GemChest");
        chests[4] = chest(4, "TA.Block.DarknessChest");
        GameRegistry.registerBlock(tt, "tTable");
        GameRegistry.registerBlock(chests[0], ItemBlockTAChest.class, "ironChest");
        GameRegistry.registerBlock(chests[1], ItemBlockTAChest.class, "goldChest");
        GameRegistry.registerBlock(chests[2], ItemBlockTAChest.class, "diamondChest");
        GameRegistry.registerBlock(chests[3], ItemBlockTAChest.class, "gemChest");
        GameRegistry.registerBlock(chests[4], ItemBlockTAChest.class, "darknessChest");
    }

    private static Block chest(int rarity, String name) {
        return new BlockTAChest(rarity).setHardness(1.0F).setStepSound(Block.soundTypeMetal).setBlockName(name);
    }

    public static Block getByRegistryName(String name) {
        if (name == null) return null;
        if ("tTable".equalsIgnoreCase(name)) return tt;
        String[] names = {"ironChest", "goldChest", "diamondChest", "gemChest", "darknessChest"};
        for (int i = 0; i < names.length; i++) if (names[i].equalsIgnoreCase(name)) return chests[i];
        return null;
    }
}
