package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/** Item for one colour's buds or clusters: damage 0 is the smaller stage and 6 the larger; drawn flat and tinted. */
public class ItemBlockAmethystCluster extends ItemBlock {
    private static final String[] NAMES = {"small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud", "amethyst_cluster"};

    private final BlockRFAmethystCluster cluster;

    public ItemBlockAmethystCluster(Block block) {
        super(block);
        this.cluster = (BlockRFAmethystCluster) block;
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return damage < 6 ? 0 : 6;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "tile.riftflux." + NAMES[BlockRFAmethystCluster.stage(cluster.pair, stack.getItemDamage())];
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return AmethystColor.displayName(getUnlocalizedName(stack), cluster.color);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return field_150939_a.getIcon(0, damage);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return AmethystColor.tint(cluster.color);
    }
}
