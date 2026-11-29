package com.voidsrift.riftflux.deepresonance.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Item block with an optional lang description ({@code <name>.desc}, lines split on \n) and stored RF/fluid info. */
public class ItemBlockDR extends ItemBlock {
    public ItemBlockDR(Block block) {
        super(block);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        String key = getUnlocalizedName() + ".desc";
        if (StatCollector.canTranslate(key)) {
            for (String line : StatCollector.translateToLocal(key).split("\\\\n")) {
                list.add(EnumChatFormatting.GRAY + line);
            }
        }
        if (stack.getTagCompound() != null) {
            if (stack.getTagCompound().hasKey("energy")) {
                list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocalFormatted(
                        "riftflux.deepresonance.tooltip.energy", stack.getTagCompound().getInteger("energy")));
            }
            if (stack.getTagCompound().hasKey("Fluid")) {
                net.minecraftforge.fluids.FluidStack fluid = net.minecraftforge.fluids.FluidStack.loadFluidStackFromNBT(
                        stack.getTagCompound().getCompoundTag("Fluid"));
                if (fluid != null) {
                    list.add(EnumChatFormatting.GREEN + StatCollector.translateToLocalFormatted(
                            "riftflux.deepresonance.tooltip.fluid", fluid.getLocalizedName(), fluid.amount));
                }
            }
        }
    }
}
