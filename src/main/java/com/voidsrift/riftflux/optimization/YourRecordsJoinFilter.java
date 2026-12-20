package com.voidsrift.riftflux.optimization;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

/**
 * Event-driven replacement for Your Records Mod's 40 Hz full world.loadedEntityList scan.
 */
public final class YourRecordsJoinFilter {
    private static volatile boolean registered;
    private static final Class<?> CUSTOM_RECORD_CLASS = resolveClass("com.webs.arkif.item.ItemCustomRecords");
    private static final MethodHandle RECORD_AMOUNT_GETTER = resolveRecordAmountGetter();

    private YourRecordsJoinFilter() {
    }

    private static Class<?> resolveClass(String name) {
        try {
            return Class.forName(name, false, YourRecordsJoinFilter.class.getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static MethodHandle resolveRecordAmountGetter() {
        try {
            Class<?> mainCls = Class.forName("com.webs.arkif.main.Main", false,
                    YourRecordsJoinFilter.class.getClassLoader());
            Field f = mainCls.getDeclaredField("recordAmount");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isAvailable() {
        return CUSTOM_RECORD_CLASS != null && RECORD_AMOUNT_GETTER != null;
    }

    public static void ensureRegistered() {
        if (registered) {
            return;
        }
        synchronized (YourRecordsJoinFilter.class) {
            if (!registered) {
                MinecraftForge.EVENT_BUS.register(new YourRecordsJoinFilter());
                registered = true;
            }
        }
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (!(event.entity instanceof EntityItem)) {
            return;
        }
        ItemStack stack = ((EntityItem) event.entity).getEntityItem();
        if (stack == null) {
            return;
        }
        Item item = stack.getItem();
        if (item == null || !CUSTOM_RECORD_CLASS.isInstance(item)) {
            return;
        }
        try {
            int recordAmount = (int) RECORD_AMOUNT_GETTER.invokeExact();
            if (stack.getItemDamage() > recordAmount - 1) {
                event.setCanceled(true);
            }
        } catch (Throwable ignored) {
        }
    }
}
