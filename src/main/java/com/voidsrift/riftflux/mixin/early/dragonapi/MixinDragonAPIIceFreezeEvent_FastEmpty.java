package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.ListenerList;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Short-circuits DragonAPI's IceFreezeEvent.fire and fire_IgnoreVanilla when no Forge EventBus
 * listeners are registered, returning the exact default WorldProvider.canBlockFreeze / true
 * result without allocating an IceFreezeEvent on every ice-freeze check.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.IceFreezeEvent", remap = false)
public abstract class MixinDragonAPIIceFreezeEvent_FastEmpty {

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Unique
    private static volatile int riftflux$checkedGen = -1;

    @Unique
    private static volatile boolean riftflux$noListeners;

    @WrapMethod(
            method = "fire(Lnet/minecraft/world/World;IIIZ)Z",
            remap = false
    )
    private static boolean riftflux$fastIceFreeze(
            World world, int x, int y, int z, boolean needsEdge, Operation<Boolean> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGen) {
            ListenerList list = LISTENER_LIST;
            if (list != null) {
                riftflux$noListeners = FastEventBusState.hasNoRealForgeListeners(list);
                riftflux$checkedGen = gen;
            } else {
                return original.call(world, x, y, z, needsEdge);
            }
        }
        if (riftflux$noListeners && world != null && world.provider != null) {
            return world.provider.canBlockFreeze(x, y, z, needsEdge);
        }
        return original.call(world, x, y, z, needsEdge);
    }

    @WrapMethod(
            method = "fire_IgnoreVanilla(Lnet/minecraft/world/World;III)Z",
            remap = false
    )
    private static boolean riftflux$fastIceFreezeIgnoreVanilla(
            World world, int x, int y, int z, Operation<Boolean> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGen) {
            ListenerList list = LISTENER_LIST;
            if (list != null) {
                riftflux$noListeners = FastEventBusState.hasNoRealForgeListeners(list);
                riftflux$checkedGen = gen;
            } else {
                return original.call(world, x, y, z);
            }
        }
        if (riftflux$noListeners) {
            return true;
        }
        return original.call(world, x, y, z);
    }
}
