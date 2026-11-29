package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.minecart.item.ItemSummonableCart;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMinecart;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.apache.logging.log4j.LogManager;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Shows the top speed of the cart an item places, for vanilla, Railcraft and other modded cart items. */
public final class MinecartTooltips {
    /** Railcraft's ItemCart.getCartType().getCartClass(), as (Item) -> Class; null without Railcraft. */
    private static final MethodHandle RAILCRAFT_CART_CLASS = findRailcraftCartClass();
    private static final Class<?> RAILCRAFT_ITEM_CART = findClass("mods.railcraft.common.carts.ItemCart");
    /** Item to its finished tooltip line; speeds only change on restart, so each line is built once. */
    private final Reference2ObjectOpenHashMap<Item, String> lines = new Reference2ObjectOpenHashMap<Item, String>();

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        Item item = event.itemStack.getItem();
        if (!(item instanceof ItemMinecart)) {
            return;
        }
        String line = lines.get(item);
        if (line == null) {
            float speed = MinecartSpeeds.blocksPerSecond(resolve(item));
            line = EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("riftflux.minecart.tooltip.speed_boost",
                    format(speed), format(speed * MinecartConfig.boosterSpeedMultiplier));
            lines.put(item, line);
        }
        event.toolTip.add(line);
        CartLooks.addTooltip(event.itemStack, event.toolTip);
    }

    private static String format(float speed) {
        return speed == Math.rint(speed) ? Integer.toString((int) speed) : String.format("%.1f", speed);
    }

    private static Class<?> resolve(Item item) {
        if (item instanceof ItemSummonableCart) {
            return ((ItemSummonableCart) item).cartClass();
        }
        if (RAILCRAFT_CART_CLASS != null && RAILCRAFT_ITEM_CART.isInstance(item)) {
            try {
                Class<?> cartClass = (Class<?>) RAILCRAFT_CART_CLASS.invokeExact(item);
                if (cartClass != null) {
                    return cartClass;
                }
            } catch (Throwable t) {
                throw new RuntimeException("Railcraft cart type lookup failed", t);
            }
        }
        switch (((ItemMinecart) item).minecartType) {
            case 1:
                return EntityMinecartChest.class;
            case 2:
                return EntityMinecartFurnace.class;
            case 3:
                return EntityMinecartTNT.class;
            case 4:
                return EntityMinecartMobSpawner.class;
            case 5:
                return EntityMinecartHopper.class;
            default:
                return EntityMinecartEmpty.class;
        }
    }

    private static Class<?> findClass(String name) {
        try {
            return Class.forName(name, false, MinecartTooltips.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private static MethodHandle findRailcraftCartClass() {
        Class<?> itemCart = findClass("mods.railcraft.common.carts.ItemCart");
        Class<?> cartType = findClass("mods.railcraft.common.carts.ICartType");
        if (itemCart == null || cartType == null) {
            return null;
        }
        try {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            MethodHandle getType = lookup.findVirtual(itemCart, "getCartType", MethodType.methodType(cartType));
            MethodHandle getClass = lookup.findVirtual(cartType, "getCartClass", MethodType.methodType(Class.class));
            return MethodHandles.filterReturnValue(getType, getClass)
                    .asType(MethodType.methodType(Class.class, Item.class));
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("RiftFlux Minecart").warn("Railcraft cart types not recognised; Railcraft cart tooltips use vanilla speeds", e);
            return null;
        }
    }

}
