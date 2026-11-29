package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.minecart.client.RenderRailRoller;
import com.voidsrift.riftflux.minecart.client.RenderSummonedCart;
import com.voidsrift.riftflux.minecart.entity.EntityMechanicalMinecart;
import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import com.voidsrift.riftflux.minecart.entity.EntityRollerCart;
import com.voidsrift.riftflux.minecart.entity.EntityWoodenMinecart;
import com.voidsrift.riftflux.minecart.item.ItemMechanicalMinecart;
import com.voidsrift.riftflux.minecart.item.ItemRailRoller;
import com.voidsrift.riftflux.minecart.item.ItemWoodenMinecart;
import com.voidsrift.riftflux.minecart.pattern.PatternContent;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** Registers the Minecart module. See {@link MinecartConfig} for what each part does. */
public final class MinecartContent {
    public static Item mechanicalMinecart;
    public static Item woodenMinecart;
    public static Item railRoller;

    private MinecartContent() {
    }

    public static boolean isEnabled() {
        return MinecartConfig.enableModule;
    }

    public static void preInit() {
        if (!isEnabled()) {
            return;
        }
        if (MinecartConfig.summonedCarts()) {
            RiftFluxEntityRegistry.registerModEntity(EntityWoodenMinecart.class, "wooden_minecart", riftflux.instance, 80, 1, true);
            RiftFluxEntityRegistry.registerModEntity(EntityMechanicalMinecart.class, "mechanical_minecart", riftflux.instance, 80, 1, true);
        }
        if (MinecartConfig.woodenMinecart()) {
            woodenMinecart = new ItemWoodenMinecart();
            GameRegistry.registerItem(woodenMinecart, "wooden_minecart");
        }
        if (MinecartConfig.mechanicalMinecart()) {
            mechanicalMinecart = new ItemMechanicalMinecart();
            GameRegistry.registerItem(mechanicalMinecart, "mechanical_minecart");
        }
        if (MinecartConfig.railRoller()) {
            RiftFluxEntityRegistry.registerModEntity(EntityRailRoller.class, "rail_roller", riftflux.instance, 80, 1, true);
            RiftFluxEntityRegistry.registerModEntity(EntityRollerCart.class, "rail_roller_cart", riftflux.instance, 80, 3, true);
            railRoller = new ItemRailRoller();
            GameRegistry.registerItem(railRoller, "rail_roller");
        }
        if (MinecartConfig.patterns()) {
            PatternContent.preInit();
        }
    }

    public static void init() {
        if (!isEnabled()) {
            return;
        }
        if (MinecartConfig.summonedCarts()) {
            MinecraftForge.EVENT_BUS.register(new CartSummoning());
        }
        if (woodenMinecart != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(woodenMinecart), "S S", "PSP",
                    'S', "stickWood", 'P', "plankWood"));
            if (MinecartConfig.cartBaubleSlot() && MinecartConfig.starterWoodenMinecart) {
                // Login events are on the FML bus.
                cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new StarterCart());
            }
        }
        if (mechanicalMinecart != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(mechanicalMinecart), "IPI", "BCB",
                    'I', "ingotIron", 'P', Items.ender_pearl, 'B', Items.blaze_rod, 'C', Items.minecart));
        }
        if (railRoller != null && MinecartConfig.enableRailRoller && MinecartConfig.railRollerRecipe) {
            GameRegistry.addRecipe(new ItemStack(railRoller, 1, 0), "RRR", "RCR", "RRR", 'R', Blocks.rail, 'C', Items.minecart);
        }
        if (railRoller != null && MinecartConfig.enablePoweredRailRoller && MinecartConfig.poweredRailRollerRecipe) {
            GameRegistry.addRecipe(new ItemStack(railRoller, 1, 1), "RRR", "RCR", "RRR", 'R', Blocks.golden_rail, 'C', Items.minecart);
        }
        if (MinecartConfig.chunkLoading()) {
            CartChunkLoading.register();
        }
        if (MinecartConfig.patterns()) {
            PatternContent.init();
        }
    }

    public static void postInit() {
        if (!isEnabled()) {
            return;
        }
        MinecartSpeeds.loadConfig(ModConfig.config);
        MinecraftForge.EVENT_BUS.register(new MinecartTooltips());
        MinecraftForge.EVENT_BUS.register(new CartLooks());
        MinecraftForge.EVENT_BUS.register(new GhostVehicleEvents());
        if (MinecartConfig.cartBaubleSlot()) {
            CartBaubles.loadConfig();
        }
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        if (!isEnabled()) {
            return;
        }
        if (MinecartConfig.summonedCarts()) {
            RenderingRegistry.registerEntityRenderingHandler(EntityWoodenMinecart.class, new RenderSummonedCart.Wooden());
            RenderingRegistry.registerEntityRenderingHandler(EntityMechanicalMinecart.class, new RenderSummonedCart.Mechanical());
        }
        if (MinecartConfig.railRoller()) {
            RenderingRegistry.registerEntityRenderingHandler(EntityRailRoller.class, new RenderRailRoller());
            // The wheel draws its cart; the cart's own pass draws nothing, or it would show twice.
            RenderingRegistry.registerEntityRenderingHandler(EntityRollerCart.class, new RenderRailRoller.CartPass());
            MinecraftForgeClient.registerItemRenderer(railRoller, new RenderRailRoller.ItemModel());
        }
        if (MinecartConfig.patterns()) {
            PatternContent.initClient();
        }
    }
}
