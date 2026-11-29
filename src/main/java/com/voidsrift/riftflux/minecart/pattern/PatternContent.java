package com.voidsrift.riftflux.minecart.pattern;

import com.voidsrift.riftflux.minecart.pattern.client.PatternTextures;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** Cart pattern content: the Pattern Scissors, Pattern Stickers, the Pattern Press, and painting carts. */
public final class PatternContent {
    public static final int PRESS_GUI_ID = 16001;

    public static Item cutter;
    public static Item sticker;
    public static Block press;

    private PatternContent() {
    }

    public static void preInit() {
        cutter = new ItemPatternScissors();
        sticker = new ItemPatternSticker();
        GameRegistry.registerItem(cutter, "pattern_scissors");
        GameRegistry.registerItem(sticker, "pattern_sticker");
        press = new BlockPatternPress();
        GameRegistry.registerBlock(press, "pattern_press");
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.register(new CartPatterns());
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(cutter), "i i", "rir", "r r",
                'i', "ingotIron", 'r', "dyeRed"));
        GameRegistry.addRecipe(new RecipeDyePatternSticker());
        RecipeSorter.register("riftflux:dye_pattern_sticker", RecipeDyePatternSticker.class,
                RecipeSorter.Category.SHAPED, "after:minecraft:shaped");
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(press), "iii", "ici", "iii",
                'i', "ingotIron", 'c', cutter));
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager())
                .registerReloadListener(new PatternTextures());
    }
}
