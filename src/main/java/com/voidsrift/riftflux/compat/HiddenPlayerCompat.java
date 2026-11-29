package com.voidsrift.riftflux.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import cpw.mods.fml.common.Loader;
import net.minecraft.entity.player.EntityPlayer;
import serverutils.lib.util.ServerUtils;

/**
 * Players other mods hide from entity searches. {@code MixinWorld_PlayerQueries} answers player searches before
 * World#selectEntitiesWithinAABB's body runs, which also skips those mods' injections into that body, so it applies
 * their rules here instead:
 * <ul>
 * <li>ServerUtilities vanish (redirects the chunk scan inside the method).</li>
 * <li>Ars Magica 2 ethereal players (Void Rift's AM2 build filters the method's return value).</li>
 * </ul>
 */
public final class HiddenPlayerCompat {
    private static final boolean SERVER_UTILITIES = Loader.isModLoaded("serverutilities");
    /** {@code am2.utility.AMHooks.isPlayerEthereal(EntityPlayer)boolean}; null when that AM2 build is absent. */
    private static final MethodHandle AM2_IS_ETHEREAL = findAm2Ethereal();

    private HiddenPlayerCompat() {
    }

    public static boolean isHidden(EntityPlayer player) {
        if (SERVER_UTILITIES && ServerUtils.isVanished(player)) {
            return true;
        }
        if (AM2_IS_ETHEREAL != null) {
            try {
                return (boolean) AM2_IS_ETHEREAL.invokeExact(player);
            } catch (Throwable t) {
                // invokeExact declares Throwable; the target is a plain static check. Rethrow unchecked, never hide it.
                throw new RuntimeException("Ars Magica 2 ethereal check failed", t);
            }
        }
        return false;
    }

    private static MethodHandle findAm2Ethereal() {
        if (!Loader.isModLoaded("arsmagica2")) {
            return null;
        }
        try {
            Class<?> hooks = Class.forName("am2.utility.AMHooks");
            return MethodHandles.publicLookup().findStatic(
                    hooks, "isPlayerEthereal", MethodType.methodType(boolean.class, EntityPlayer.class));
        } catch (ClassNotFoundException e) {
            return null; // AM2 build without ethereal hiding.
        } catch (NoSuchMethodException e) {
            return null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }
}
