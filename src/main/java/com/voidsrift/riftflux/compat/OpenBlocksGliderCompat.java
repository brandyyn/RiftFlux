package com.voidsrift.riftflux.compat;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/** Optional OpenBlocks signatures are resolved once; no generic reflective invocation in tick paths. */
public final class OpenBlocksGliderCompat {
    private OpenBlocksGliderCompat() {}
    private static final class Api {
        static final MethodHandle GET;
        static final MethodHandle DEPLOYED;
        static {
            MethodHandle get = null, deployed = null;
            try {
                Class<?> type = Class.forName("openblocks.common.entity.EntityHangGlider", false, OpenBlocksGliderCompat.class.getClassLoader());
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                get = lookup.unreflect(type.getMethod("getEntityHangGlider", Entity.class))
                        .asType(MethodType.methodType(Entity.class, Entity.class));
                deployed = lookup.unreflect(type.getMethod("isGliderDeployed", Entity.class))
                        .asType(MethodType.methodType(boolean.class, Entity.class));
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException absent) {
                get = deployed = null;
            }
            GET = get; DEPLOYED = deployed;
        }
    }
    public static boolean isAvailable() { return Api.GET != null && Api.DEPLOYED != null; }
    public static boolean isGliderActive(EntityPlayer player) {
        if (player == null || !isAvailable()) return false;
        Entity glider = getGliderEntity(player);
        if (glider != null && !glider.isDead) return true;
        try { return (boolean) Api.DEPLOYED.invokeExact((Entity) player); }
        catch (Throwable failure) { throw new IllegalStateException("OpenBlocks glider API invocation failed", failure); }
    }
    public static Entity getGliderEntity(EntityPlayer player) {
        if (player == null || !isAvailable()) return null;
        try { return (Entity) Api.GET.invokeExact((Entity) player); }
        catch (Throwable failure) { throw new IllegalStateException("OpenBlocks glider API invocation failed", failure); }
    }
}