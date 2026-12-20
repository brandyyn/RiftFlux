package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.common.eventhandler.ListenerList;
import java.lang.reflect.Field;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Short-circuits DragonAPI's BlockStopsPrecipitationEvent.fire(Chunk, Block, int, int, int) when
 * either no Forge EventBus listeners are registered, or the sole registered listener is
 * Satisforestry's SFEvents.snowThroughPinkLeaves and the queried block is neither Satisforestry
 * pink leaves nor pink log. Avoids allocating BlockStopsPrecipitationEvent and calling
 * ReikaWorldHelper.isFakeWorld on 99.9%+ of blocks.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.BlockStopsPrecipitationEvent", remap = false)
public abstract class MixinDragonAPIBlockStopsPrecipitationEvent_FastEmpty {
    @Unique private static final int MODE_FALLBACK = 0;
    @Unique private static final int MODE_NO_LISTENERS = 1;
    @Unique private static final int MODE_ONLY_SATISFORESTRY = 2;

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Unique private static volatile int riftflux$checkedGen = -1;
    @Unique private static volatile int riftflux$fastMode = MODE_FALLBACK;
    @Unique private static volatile Block riftflux$sfLeaves;
    @Unique private static volatile Block riftflux$sfLog;

    @WrapMethod(
            method = "fire(Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/block/Block;III)Z",
            remap = false
    )
    private static boolean riftflux$fastStopsPrecipitation(
            Chunk chunk, Block block, int x, int y, int z, Operation<Boolean> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGen) {
            ListenerList list = LISTENER_LIST;
            if (list == null) {
                return original.call(chunk, block, x, y, z);
            }
            riftflux$fastMode = riftflux$classifyListeners(list);
            riftflux$checkedGen = gen;
        }
        int mode = riftflux$fastMode;
        if (mode == MODE_NO_LISTENERS && block != null) {
            Material mat = block.getMaterial();
            return mat.isLiquid() || mat.blocksMovement();
        }
        if (mode == MODE_ONLY_SATISFORESTRY && block != null) {
            if (block != riftflux$sfLeaves && block != riftflux$sfLog) {
                Material mat = block.getMaterial();
                return mat.isLiquid() || mat.blocksMovement();
            }
        }
        return original.call(chunk, block, x, y, z);
    }

    @Unique
    private static int riftflux$classifyListeners(ListenerList list) {
        int busId = FastEventBusState.FORGE_BUS_ID;
        if (busId < 0) {
            return MODE_FALLBACK;
        }
        IEventListener[] listeners = list.getListeners(busId);
        if (listeners == null) {
            return MODE_NO_LISTENERS;
        }
        int realCount = 0;
        IEventListener sole = null;
        for (int i = 0; i < listeners.length; i++) {
            IEventListener listener = listeners[i];
            if (listener != null && !(listener instanceof EventPriority)) {
                realCount++;
                sole = listener;
                if (realCount > 1) {
                    return MODE_FALLBACK;
                }
            }
        }
        if (realCount == 0) {
            return MODE_NO_LISTENERS;
        }
        String desc = sole.toString();
        if (desc != null && desc.contains("Reika.Satisforestry.SFEvents")
                && desc.contains("snowThroughPinkLeaves")
                && riftflux$ensureSatisforestryBlocks()) {
            return MODE_ONLY_SATISFORESTRY;
        }
        return MODE_FALLBACK;
    }

    @Unique
    private static boolean riftflux$ensureSatisforestryBlocks() {
        if (riftflux$sfLeaves != null && riftflux$sfLog != null) {
            return true;
        }
        try {
            Class<?> sf = Class.forName("Reika.Satisforestry.Satisforestry");
            Field leavesF = sf.getField("leaves");
            Field logF = sf.getField("log");
            Object leaves = leavesF.get(null);
            Object log = logF.get(null);
            if (leaves instanceof Block && log instanceof Block) {
                riftflux$sfLeaves = (Block) leaves;
                riftflux$sfLog = (Block) log;
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
