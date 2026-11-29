package com.voidsrift.riftflux.compat;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.entity.player.EntityPlayer;

/** Cached optional interface handles retain primitive boolean arguments/results. */
public final class EtFuturumElytraCompat {
    private EtFuturumElytraCompat() {}
    private static final class Api {
        static final Class<?> QUERY_TYPE, SET_TYPE;
        static final MethodHandle QUERY, SET;
        static {
            Class<?> queryType = null, setType = null;
            MethodHandle query = null, set = null;
            try {
                ClassLoader loader = EtFuturumElytraCompat.class.getClassLoader();
                queryType = Class.forName("ganymedes01.etfuturum.api.elytra.IElytraPlayer", false, loader);
                setType = Class.forName("ganymedes01.etfuturum.elytra.IElytraPlayer", false, loader);
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                query = lookup.unreflect(queryType.getMethod("etfu$isElytraFlying"))
                        .asType(MethodType.methodType(boolean.class, EntityPlayer.class));
                set = lookup.unreflect(setType.getMethod("etfu$setElytraFlying", boolean.class))
                        .asType(MethodType.methodType(void.class, EntityPlayer.class, boolean.class));
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException absent) {
                queryType = setType = null; query = set = null;
            }
            QUERY_TYPE = queryType; SET_TYPE = setType; QUERY = query; SET = set;
        }
    }
    public static boolean isAvailable() { return Api.QUERY != null && Api.SET != null; }
    public static boolean isElytraFlying(EntityPlayer player) {
        if (player == null || !isAvailable() || !Api.QUERY_TYPE.isInstance(player)) return false;
        try { return (boolean) Api.QUERY.invokeExact(player); }
        catch (Throwable failure) { throw new IllegalStateException("Et Futurum elytra API invocation failed", failure); }
    }
    public static boolean setElytraFlying(EntityPlayer player, boolean flying) {
        if (player == null || !isAvailable() || !Api.SET_TYPE.isInstance(player)) return false;
        try { Api.SET.invokeExact(player, flying); return true; }
        catch (Throwable failure) { throw new IllegalStateException("Et Futurum elytra API invocation failed", failure); }
    }
    public static boolean clearElytraFlight(EntityPlayer player) {
        return isElytraFlying(player) && setElytraFlying(player, false);
    }
}