package gravestone.core.compatibility;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

public class GSCompatibilityWitchery {
    protected static boolean isInstalled = false;
    private GSCompatibilityWitchery() {}

    public static boolean isVampire(EntityPlayer player, DamageSource source) {
        if (!isInstalled()) return false;
        Api api = LazyApi.INSTANCE;
        if (api.get == null) return false;
        try {
            Object extendedPlayer = (Object) api.get.invokeExact(player);
            return (boolean) api.isVampire.invokeExact(extendedPlayer)
                    && !(boolean) api.checkDeath.invokeExact((EntityLivingBase) player, source);
        } catch (Throwable failure) {
            if (failure instanceof Error) throw (Error) failure;
            throw new IllegalStateException("Witchery vampire death check failed", failure);
        }
    }

    private static final class LazyApi { static final Api INSTANCE = new Api(); }
    private static final class Api {
        final MethodHandle get, isVampire, checkDeath;
        Api() {
            MethodHandle getter, vampire, death;
            try {
                Class<?> player = Class.forName("com.emoniph.witchery.common.ExtendedPlayer");
                Class<?> creature = Class.forName("com.emoniph.witchery.util.CreatureUtil");
                getter = MethodHandles.publicLookup().unreflect(player.getDeclaredMethod("get", EntityPlayer.class))
                        .asType(MethodType.methodType(Object.class, EntityPlayer.class));
                vampire = MethodHandles.publicLookup().unreflect(player.getDeclaredMethod("isVampire"))
                        .asType(MethodType.methodType(boolean.class, Object.class));
                death = MethodHandles.publicLookup().unreflect(creature.getDeclaredMethod("checkForVampireDeath", EntityLivingBase.class, DamageSource.class))
                        .asType(MethodType.methodType(boolean.class, EntityLivingBase.class, DamageSource.class));
            } catch (ReflectiveOperationException missing) {
                cpw.mods.fml.common.FMLLog.warning("Witchery vampire compatibility unavailable: %s", missing);
                getter = vampire = death = null;
            }
            get = getter; isVampire = vampire; checkDeath = death;
        }
    }

    public static boolean isInstalled() { return isInstalled; }
}