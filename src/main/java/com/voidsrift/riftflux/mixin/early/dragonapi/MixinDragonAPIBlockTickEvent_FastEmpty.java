package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.ListenerList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Short-circuits DragonAPI's BlockTickEvent.fire(Block, World, int, int, int, Random, int) when
 * no Forge EventBus listeners are registered for BlockTickEvent, preserving disallowAllUpdates
 * and canTickAt checks while eliminating per-block-tick event allocation and bus dispatch.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.BlockTickEvent", remap = false)
public abstract class MixinDragonAPIBlockTickEvent_FastEmpty {

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Shadow(remap = false)
    public static boolean disallowAllUpdates;

    @Shadow(remap = false)
    private static boolean canTickAt(Block b, World world, int x, int y, int z, int flags) {
        throw new AssertionError();
    }

    @Unique
    private static volatile int riftflux$checkedGen = -1;

    @Unique
    private static volatile boolean riftflux$noListeners;

    @WrapMethod(
            method = "fire(Lnet/minecraft/block/Block;Lnet/minecraft/world/World;IIILjava/util/Random;I)V",
            remap = false
    )
    private static void riftflux$fastBlockTick(
            Block b, World world, int x, int y, int z, Random rand, int flags, Operation<Void> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGen) {
            ListenerList list = LISTENER_LIST;
            if (list != null) {
                riftflux$noListeners = FastEventBusState.hasNoRealForgeListeners(list);
                riftflux$checkedGen = gen;
            } else {
                original.call(b, world, x, y, z, rand, flags);
                return;
            }
        }
        if (riftflux$noListeners) {
            if (!disallowAllUpdates && canTickAt(b, world, x, y, z, flags)) {
                b.updateTick(world, x, y, z, rand);
            }
            return;
        }
        original.call(b, world, x, y, z, rand, flags);
    }
}
