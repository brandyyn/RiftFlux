package terraWorld.terraArts.Common.Registry;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import terraWorld.terraArts.Common.Block.BlockTinkersBench;

public final class BlockRegistry {
    public static Block tt;
    /**
     * Legacy chest slots. TerraArts now generates the RiftFlux TerraMine
     * wooden/gold chest blocks, so these entries intentionally stay empty.
     * Keeping the array preserves the old API shape for addons compiled
     * against TerraArts while preventing the obsolete five chest blocks from
     * being registered or spawned again.
     */
    public static final Block[] chests = new Block[5];

    private BlockRegistry() {
    }

    public static void register() {
        if (tt != null) return;
        tt = new BlockTinkersBench().setHardness(1.0F).setStepSound(Block.soundTypeWood).setBlockName("TA.Block.TT");
        GameRegistry.registerBlock(tt, "tTable");
    }

    public static Block getByRegistryName(String name) {
        if (name == null) return null;
        if ("tTable".equalsIgnoreCase(name)) return tt;
        return null;
    }
}
