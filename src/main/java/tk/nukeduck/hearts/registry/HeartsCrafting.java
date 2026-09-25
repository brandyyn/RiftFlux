/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.GameRegistry
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.ItemStack
 */
package tk.nukeduck.hearts.registry;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.nmccoy.legendgear.LegendGear2;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.registry.HeartsBlocks;
import tk.nukeduck.hearts.registry.HeartsItems;

public class HeartsCrafting {
    public static void init() {
        GameRegistry.addShapelessRecipe((ItemStack)new ItemStack(HeartsItems.shard, 3), (Object[])new Object[]{HeartsBlocks.crystal});
        GameRegistry.addRecipe(new RecipeHeartLantern());
        for (int metadata = 0; metadata < GlintRuneColors.BLANK_RUNE_METADATA; ++metadata) {
            int color = HeartColorData.getHeartColorForRuneMetadata(metadata);
            if (color != HeartColorData.NO_TINT) {
                GameRegistry.addRecipe(new RecipeHeartLantern(color));
            }
        }
        if (LegendGear2.starDust != null) {
            GameRegistry.addRecipe((ItemStack)new ItemStack((Block)HeartsBlocks.starLantern), (Object[])new Object[]{"GGG", "GSG", "GGG", Character.valueOf('G'), Blocks.glass, Character.valueOf('S'), new ItemStack((Item)LegendGear2.starDust, 1, 1)});
        }
    }
}
