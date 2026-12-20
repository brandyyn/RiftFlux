package com.voidsrift.riftflux.vortex.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

public class ItemBlockGlowCarpet extends ItemBlock {

    public ItemBlockGlowCarpet(Block block) {
        super(block);
        // In the metadata layout the damage value is the texture metadata (variant << 2) to place.
        setHasSubtypes(ModBlocks.glowCarpetUsesMetadata);
    }

    @Override
    public int getMetadata(int damage) {
        return ModBlocks.glowCarpetUsesMetadata ? damage : 0;
    }
}
