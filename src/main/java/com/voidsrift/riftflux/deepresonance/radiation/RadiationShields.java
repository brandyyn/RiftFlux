package com.voidsrift.riftflux.deepresonance.radiation;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** How much radiation a block lets through (1 = all). Lead blocks are resolved once from the ore dictionary. */
public final class RadiationShields {
    private static ReferenceOpenHashSet<Block> lead;

    private RadiationShields() {
    }

    public static float factor(Block block) {
        if (block == Blocks.obsidian) {
            return DeepResonanceConfig.shieldObsidian;
        }
        if (block == DeepResonanceContent.denseObsidian) {
            return DeepResonanceConfig.shieldDenseObsidian;
        }
        if (block == DeepResonanceContent.denseGlass) {
            return DeepResonanceConfig.shieldDenseGlass;
        }
        return leadBlocks().contains(block) ? DeepResonanceConfig.shieldLead : 1.0F;
    }

    private static ReferenceOpenHashSet<Block> leadBlocks() {
        if (lead == null) {
            // Resolved on first use (after init, when other mods have registered their lead blocks).
            lead = new ReferenceOpenHashSet<Block>();
            for (ItemStack stack : OreDictionary.getOres("blockLead")) {
                if (stack.getItem() instanceof ItemBlock) {
                    lead.add(((ItemBlock) stack.getItem()).field_150939_a);
                }
            }
        }
        return lead;
    }
}
