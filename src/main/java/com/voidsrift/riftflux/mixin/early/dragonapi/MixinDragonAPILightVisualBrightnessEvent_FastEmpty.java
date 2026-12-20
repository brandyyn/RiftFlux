package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.ListenerList;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Short-circuits DragonAPI's LightVisualBrightnessEvent.fire and fireMixed when no Forge EventBus
 * listeners are registered for the corresponding event class, avoiding per-call event allocations,
 * CallbackInfoReturnable allocations, and primitive boxing during chunk meshing and world lighting queries.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.Client.LightVisualBrightnessEvent", remap = false)
public abstract class MixinDragonAPILightVisualBrightnessEvent_FastEmpty {

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Unique
    private static volatile int riftflux$checkedGen = -1;

    @Unique
    private static volatile boolean riftflux$noListeners;

    @Unique
    private static volatile ListenerList riftflux$mixedListenerList;

    @Unique
    private static volatile int riftflux$mixedCheckedGen = -1;

    @Unique
    private static volatile boolean riftflux$mixedNoListeners;

    @WrapMethod(
            method = "fire(Lnet/minecraft/world/World;III)F",
            remap = false
    )
    private static float riftflux$fastFire(
            World world, int x, int y, int z, Operation<Float> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGen) {
            ListenerList list = LISTENER_LIST;
            if (list != null) {
                riftflux$noListeners = FastEventBusState.hasNoRealForgeListeners(list);
                riftflux$checkedGen = gen;
            } else {
                riftflux$noListeners = false;
            }
        }
        if (riftflux$noListeners && world != null && world.provider != null) {
            int light = world.getBlockLightValue(x, y, z);
            return world.provider.lightBrightnessTable[light];
        }
        return original.call(world, x, y, z);
    }

    @WrapMethod(
            method = "fireMixed(ILnet/minecraft/world/IBlockAccess;IIIII)I",
            remap = false
    )
    private static int riftflux$fastFireMixed(
            int orig,
            IBlockAccess world,
            int x,
            int y,
            int z,
            int sky,
            int block,
            Operation<Integer> original) {
        ListenerList list = riftflux$mixedListenerList;
        if (list == null) {
            list = FastEventBusState.resolveListenerList(
                    "Reika.DragonAPI.Instantiable.Event.Client.LightVisualBrightnessEvent$LightMixedBrightnessEvent");
            if (list != null) {
                riftflux$mixedListenerList = list;
            } else {
                // LISTENER_LIST stays null until the first event instance runs setup().
                // Let one call execute normally so setup() populates LISTENER_LIST, then re-resolve next call.
                return original.call(orig, world, x, y, z, sky, block);
            }
        }
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$mixedCheckedGen) {
            riftflux$mixedNoListeners = FastEventBusState.hasNoRealForgeListeners(list);
            riftflux$mixedCheckedGen = gen;
        }
        if (riftflux$mixedNoListeners) {
            return orig;
        }
        return original.call(orig, world, x, y, z, sky, block);
    }
}
