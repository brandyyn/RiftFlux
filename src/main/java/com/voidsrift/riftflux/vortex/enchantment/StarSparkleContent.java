package com.voidsrift.riftflux.vortex.enchantment;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.EnchantmentIdGuard;
import com.voidsrift.riftflux.vortex.event.StarSparkleEvents;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.MinecraftForge;
import com.voidsrift.riftflux.vortex.item.ItemStarmetalAxe;
import com.voidsrift.riftflux.vortex.item.ItemStarmetalHoe;
import com.voidsrift.riftflux.vortex.item.ItemStarmetalPickaxe;
import com.voidsrift.riftflux.vortex.item.ItemStarmetalSpade;
import com.voidsrift.riftflux.vortex.item.ItemStarmetalSword;
import com.voidsrift.riftflux.vortex.item.ModItems;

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
        if (stack == null || starSparkle == null) {
            return 0;
        }
        if (isInnateStarmetalTool(stack.getItem())) {
            return 1;
        }
        return EnchantmentHelper.getEnchantmentLevel(starSparkle.effectId, stack);
    }

    public static boolean has(ItemStack stack) {
        return getLevel(stack) > 0;
    }

    public static boolean isInnateStarmetalTool(Item item) {
        // Check the registered instances first.  This is the authoritative item
        // identity and still works if another item implementation subclasses or
        // wraps one of the Starmetal tool classes.
        if (item == ModItems.starmetalSword
                || item == ModItems.starmetalShovel
                || item == ModItems.starmetalPickaxe
                || item == ModItems.starmetalAxe
                || item == ModItems.starmetalHoe) {
            return true;
        }
        return item instanceof ItemStarmetalSword
                || item instanceof ItemStarmetalSpade
                || item instanceof ItemStarmetalPickaxe
                || item instanceof ItemStarmetalAxe
                || item instanceof ItemStarmetalHoe;
    }

    /**
     * Returns true when Star Sparkle is the only enchantment/effect on this stack.
     * This covers the intrinsic Starmetal tools as well as ordinary enchanted
     * stacks, so the effect can keep its overlay without vanilla glint.
     */
    public static boolean hasOnlyStarSparkle(ItemStack stack) {
        if (stack == null || starSparkle == null) {
            return false;
        }

        boolean innate = isInnateStarmetalTool(stack.getItem());
        if (!stack.hasTagCompound()) {
            return innate;
        }

        NBTTagCompound tag = stack.getTagCompound();
        if (!tag.hasKey("ench", 9)) {
            return innate;
        }

        NBTTagList enchantments = tag.getTagList("ench", 10);
        boolean foundStarSparkle = innate;
        for (int i = 0; i < enchantments.tagCount(); ++i) {
            NBTTagCompound enchantment = enchantments.getCompoundTagAt(i);
            if (!enchantment.hasKey("id", 99)
                    || (enchantment.getShort("id") & 0xFFFF) != starSparkle.effectId) {
                return false;
            }
            foundStarSparkle = true;
        }
        return foundStarSparkle;
    }
}
