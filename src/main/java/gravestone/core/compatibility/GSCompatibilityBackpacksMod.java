package gravestone.core.compatibility;

import gravestone.config.GraveStoneConfig;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class GSCompatibilityBackpacksMod {
    protected static boolean isInstalled = false;
    private GSCompatibilityBackpacksMod() {}

    public static void addItems(List<ItemStack> items, EntityPlayer player) {
        if (!isInstalled() || !GraveStoneConfig.storeBackpacksItems) return;
        Api api = LazyApi.INSTANCE;
        if (api.create == null) return;
        try {
            Object save = (Object) api.create.invokeExact(player);
            Object backpack = (Object) api.get.invokeExact(save);
            if (backpack instanceof ItemStack) {
                ItemStack transferred = ((ItemStack) backpack).copy();
                // Claim the original before handing the copy to another owner.
                api.set.invokeExact(save, (ItemStack) null);
                items.add(transferred);
            }
        } catch (Throwable failure) {
            if (failure instanceof Error) throw (Error) failure;
            throw new IllegalStateException("Cannot transfer Backpacks personal backpack into grave", failure);
        }
    }

    private static final class LazyApi { static final Api INSTANCE = new Api(); }
    private static final class Api {
        final MethodHandle create, get, set;
        Api() {
            MethodHandle constructor, getter, setter;
            try {
                Class<?> type = Class.forName("de.eydamos.backpack.saves.PlayerSave");
                constructor = MethodHandles.publicLookup().unreflectConstructor(type.getConstructor(EntityPlayer.class)).asType(MethodType.methodType(Object.class, EntityPlayer.class));
                getter = MethodHandles.publicLookup().unreflect(type.getDeclaredMethod("getPersonalBackpack")).asType(MethodType.methodType(Object.class, Object.class));
                setter = MethodHandles.publicLookup().unreflect(type.getDeclaredMethod("setPersonalBackpack", ItemStack.class)).asType(MethodType.methodType(void.class, Object.class, ItemStack.class));
            } catch (ReflectiveOperationException missing) {
                cpw.mods.fml.common.FMLLog.warning("Backpacks grave compatibility unavailable: %s", missing);
                constructor = getter = setter = null;
            }
            create = constructor; get = getter; set = setter;
        }
    }
    public static boolean isInstalled() { return isInstalled; }
}