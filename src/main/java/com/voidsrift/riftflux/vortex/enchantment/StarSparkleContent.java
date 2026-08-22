package com.voidsrift.riftflux.vortex.enchantment;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.EnchantmentIdGuard;
import com.voidsrift.riftflux.vortex.event.StarSparkleEvents;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraftforge.common.MinecraftForge;

/** Common registration and stack checks for Star Sparkle. */
public final class StarSparkleContent {
    public static EnchantmentStarSparkle starSparkle;

    private static boolean preInitialized;
    private static boolean initialized;

    private StarSparkleContent() {
    }

    public static void preInit() {
        if (preInitialized) {
            return;
        }
        preInitialized = true;
        EnchantmentIdGuard.requireFree(
                ModConfig.starSparkleEnchantmentId,
                "Star Sparkle",
                "vortex.starSparkleEnchantmentId"
        );
        starSparkle = new EnchantmentStarSparkle(ModConfig.starSparkleEnchantmentId);
        Enchantment.addToBookList(starSparkle);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        MinecraftForge.EVENT_BUS.register(new StarSparkleEvents());
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            com.voidsrift.riftflux.vortex.client.StarSparkleOverlayRenderer.bootstrap();
        }
    }

    public static int getLevel(ItemStack stack) {
        return stack == null || starSparkle == null
                ? 0
                : EnchantmentHelper.getEnchantmentLevel(starSparkle.effectId, stack);
    }

    public static boolean has(ItemStack stack) {
        return getLevel(stack) > 0;
    }
}
