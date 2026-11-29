package com.voidsrift.riftflux.fishing;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Places the stored form (default or Magic Powder converted) and marks converted stacks in the tooltip. */
public final class ItemBlockJellybean extends ItemBlock {
    public ItemBlockJellybean(Block block) {
        super(block);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return damage != 0 ? 1 : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (stack.getItemDamage() != 0) {
            tooltip.add(EnumChatFormatting.AQUA
                    + StatCollector.translateToLocal("tooltip.riftflux.jellybean_block.infused"));
        }
    }
}
