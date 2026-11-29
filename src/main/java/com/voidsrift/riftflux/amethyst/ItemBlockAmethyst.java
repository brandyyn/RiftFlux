package com.voidsrift.riftflux.amethyst;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/** Item for the amethyst block and budding amethyst; damage is the colour. */
public class ItemBlockAmethyst extends ItemBlock {
    public ItemBlockAmethyst(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return AmethystColor.clamp(damage);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return AmethystColor.displayName(getUnlocalizedName(), stack.getItemDamage());
    }
}
