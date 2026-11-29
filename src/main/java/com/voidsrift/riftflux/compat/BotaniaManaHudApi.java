package com.voidsrift.riftflux.compat;

import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.mixin.early.botania.BotaniaHudInvoker;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import vazkii.botania.api.mana.ICreativeManaProvider;
import vazkii.botania.api.mana.IManaItem;
import vazkii.botania.api.mana.IManaUsingItem;
import vazkii.botania.client.core.handler.HUDHandler;
import vazkii.botania.common.item.ItemTwigWand;

/** Loaded only behind the Botania presence boundary in RenderHandler. */
public final class BotaniaManaHudApi {
    private static final HUDHandler HUD = new HUDHandler();
    private BotaniaManaHudApi() {}
    public static boolean carrier(Item item) {
        return item instanceof IManaUsingItem || item instanceof IManaItem || item instanceof ICreativeManaProvider;
    }
    public static boolean using(Item item, ItemStack stack) {
        return item instanceof IManaUsingItem && ((IManaUsingItem) item).usesMana(stack);
    }
    public static boolean exporting(Item item, ItemStack stack) {
        return item instanceof IManaItem && !((IManaItem) item).isNoExport(stack);
    }
    public static int mana(Item item, ItemStack stack) { return ((IManaItem) item).getMana(stack); }
    public static int maxMana(Item item, ItemStack stack) { return ((IManaItem) item).getMaxMana(stack); }
    public static boolean creative(Item item, ItemStack stack) {
        return item instanceof ICreativeManaProvider && ((ICreativeManaProvider) item).isCreative(stack);
    }
    public static boolean wand(Item item) { return item instanceof ItemTwigWand; }
    public static IInventory baubles(EntityPlayer player) { return PlayerHandler.getPlayerBaubles(player); }
    public static void render(ScaledResolution resolution, boolean creative, int mana, int maxMana) {
        ((BotaniaHudInvoker) (Object) HUD).riftflux$renderManaInvBar(resolution, creative, mana, maxMana);
    }
}
