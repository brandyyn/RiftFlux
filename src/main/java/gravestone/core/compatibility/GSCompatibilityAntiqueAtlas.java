package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class GSCompatibilityAntiqueAtlas {
    protected static boolean isInstalled = false;
    private GSCompatibilityAntiqueAtlas() {}

    public static void placeDeathMarkerAtDeath(EntityPlayer player) {
        if (!isInstalled() || !GraveStoneConfig.enableAntiqueAtlasDeathMarkers) return;
        Api api = LazyApi.INSTANCE;
        if (api.atlases == null) return;
        try {
            // AtlasAPI exposes a boxed List; retain its external signature and unbox at this boundary.
            List<Integer> ids = (List<Integer>) api.atlases.invokeExact(player);
            Object markers = (Object) api.markers.invokeExact();
            if (markers == null || ids == null || ids.isEmpty()) return;
            MarkerAccess access = PUT_MARKERS.get(markers.getClass());
            if (access.failure != null) throw access.failure;
            MethodHandle put = access.handle;
            String name = player.func_110142_aN().func_151521_b().getUnformattedText();
            for (Integer id : ids) put.invokeExact(markers, player.worldObj, true, id.intValue(), "tomb", name, (int) player.posX, (int) player.posZ);
        } catch (Throwable failure) {
            if (failure instanceof Error) throw (Error) failure;
            throw new IllegalStateException("Failed to add Gravestone Antique Atlas death marker", failure);
        }
    }

    private static final ClassValue<MarkerAccess> PUT_MARKERS = new ClassValue<MarkerAccess>() {
        @Override protected MarkerAccess computeValue(Class<?> type) {
            try {
                java.lang.reflect.Method method = type.getMethod("putMarker", World.class, boolean.class, int.class, String.class, String.class, int.class, int.class);
                method.setAccessible(true);
                return new MarkerAccess(MethodHandles.lookup().unreflect(method).asType(MethodType.methodType(void.class, Object.class, World.class, boolean.class, int.class, String.class, String.class, int.class, int.class)), null);
            } catch (ReflectiveOperationException failure) { return new MarkerAccess(null, failure); }
        }
    };
    private static final class MarkerAccess {
        final MethodHandle handle;
        final ReflectiveOperationException failure;
        MarkerAccess(MethodHandle handle, ReflectiveOperationException failure) { this.handle = handle; this.failure = failure; }
    }
    private static final class LazyApi { static final Api INSTANCE = new Api(); }
    private static final class Api {
        final MethodHandle atlases, markers;
        Api() {
            MethodHandle a, m;
            try {
                Class<?> type = Class.forName("hunternif.mc.atlas.api.AtlasAPI");
                a = MethodHandles.publicLookup().unreflect(type.getMethod("getPlayerAtlases", EntityPlayer.class)).asType(MethodType.methodType(List.class, EntityPlayer.class));
                m = MethodHandles.publicLookup().unreflect(type.getMethod("getMarkerAPI")).asType(MethodType.methodType(Object.class));
            } catch (ReflectiveOperationException missing) {
                cpw.mods.fml.common.FMLLog.warning("Antique Atlas death markers unavailable: %s", missing);
                a = m = null;
            }
            atlases = a; markers = m;
        }
    }
    public static boolean isInstalled() { return isInstalled; }
}