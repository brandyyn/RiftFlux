package com.voidsrift.riftflux.bubblewand;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.bubblewand.client.BubbleParticleIcons;
import com.voidsrift.riftflux.bubblewand.client.RenderBubbleBlock;
import com.voidsrift.riftflux.bubblewand.client.RenderBubbleBlockItem;
import com.voidsrift.riftflux.util.EnchantmentIdGuard;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

public final class BubbleWandContent {
    public static ItemBubbleBlower bubbleBlower;
    public static Item soap;
    public static BlockBubble bubbleBlock;
    public static Block soapBlock;
    public static EnchantmentStasis stasis;

    private static boolean preInitialized;
    private static boolean initialized;
    private static boolean clientInitialized;

    private BubbleWandContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableBubbleWand;
    }

    public static void preInit() {
        if (preInitialized) {
            return;
        }
        preInitialized = true;
        if (!isEnabled()) {
            return;
        }

        bubbleBlower = new ItemBubbleBlower();
        soap = new ItemSoap();
        bubbleBlock = new BlockBubble();
        soapBlock = new BlockSoap();

        GameRegistry.registerItem(bubbleBlower, "bubble_blower");
        GameRegistry.registerItem(soap, "soap");
        GameRegistry.registerBlock(bubbleBlock, "bubble_block");
        GameRegistry.registerBlock(soapBlock, "soap_block");
        GameRegistry.registerTileEntity(TileEntityBubble.class, "riftflux:bubble_block");

        EnchantmentIdGuard.requireFree(
                ModConfig.bubbleWandStasisEnchantmentId,
                "Stasis",
                "supplementaries.StasisEnchantmentId"
        );
        stasis = new EnchantmentStasis(ModConfig.bubbleWandStasisEnchantmentId);
        Enchantment.addToBookList(stasis);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!isEnabled()) {
            return;
        }

        GameRegistry.addRecipe(new RecipeBubbleBlowerRefill());

        Object ash = OreDictionary.getOres("dustAsh").isEmpty()
                ? new ItemStack(Items.coal, 1, 1)
                : "dustAsh";
        GameRegistry.addRecipe(new ShapelessOreRecipe(
                new ItemStack(soap, 6),
                Items.water_bucket,
                ash,
                ash,
                ash,
                ash,
                Items.porkchop
        ));

        GameRegistry.addRecipe(new ItemStack(soapBlock),
                "SSS",
                "SSS",
                "SSS",
                'S', soap);
        GameRegistry.addShapelessRecipe(new ItemStack(soap, 9), soapBlock);
    }

    public static void initClient() {
        if (clientInitialized) {
            return;
        }
        clientInitialized = true;
        if (!isEnabled()) {
            return;
        }

        BubbleParticleIcons.bootstrap();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBubble.class, new RenderBubbleBlock());
        MinecraftForgeClient.registerItemRenderer(
                Item.getItemFromBlock(bubbleBlock),
                new RenderBubbleBlockItem()
        );
    }
}
