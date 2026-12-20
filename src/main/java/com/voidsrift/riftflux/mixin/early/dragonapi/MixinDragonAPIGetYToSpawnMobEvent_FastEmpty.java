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
 * Short-circuits DragonAPI's GetYToSpawnMobEvent.fire(World, int, int, int) when no Forge EventBus
 * listeners are registered, returning the original y coordinate without allocating an event per
 * mob spawn attempt.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.GetYToSpawnMobEvent", remap = false)
public abstract class MixinDragonAPIGetYToSpawnMobEvent_FastEmpty {

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Unique
    private static volatile int riftflux$checkedGen = -1;

    @Unique
    private static volatile boolean riftflux$noListeners;

    @WrapMethod(
            method = "fire(Lnet/minecraft/world/World;III)I",
            remap = false
    )
    private static int riftflux$fastGetYToSpawnMob(
            World world, int x, int y, int z, Operation<Integer> original) {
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
            return y;
        }
        return original.call(world, x, y, z);
    }
}
