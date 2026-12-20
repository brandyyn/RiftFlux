package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FakeSkyCacheState;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.common.eventhandler.ListenerList;
import java.lang.reflect.Field;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Short-circuits DragonAPI's CanSeeSkyEvent.fire(Chunk, int, int, int) (called from every
 * Chunk.canBlockSeeTheSky lookup) when no listeners are registered or only ChromatiCraft's
 * BlockFakeSky handler is registered and its fake-sky cache is empty.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.CanSeeSkyEvent", remap = false)
public abstract class MixinDragonAPICanSeeSkyEvent_FastEmpty {
    @Unique
    private static final int RIFTFLUX$FORGE_BUS_ID = riftflux$resolveForgeBusId();

    @Unique
    private static volatile int riftflux$checkedGeneration = -1;

    @Unique
    private static volatile boolean riftflux$hasNoListeners;

    @Unique
    private static volatile boolean riftflux$onlyFakeSkyListener;

    @Shadow
    private static ListenerList LISTENER_LIST;

    @Shadow
    private static boolean defaultResult(Chunk c, int x, int y, int z) {
        throw new AssertionError();
    }

    @Unique
    private static int riftflux$resolveForgeBusId() {
        try {
            Field f = EventBus.class.getDeclaredField("busID");
            f.setAccessible(true);
            return f.getInt(MinecraftForge.EVENT_BUS);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    @Unique
    private static void riftflux$refreshListenerState(int gen) {
        if (RIFTFLUX$FORGE_BUS_ID < 0 || LISTENER_LIST == null) {
            riftflux$hasNoListeners = false;
            riftflux$onlyFakeSkyListener = false;
            return;
        }
        IEventListener[] listeners = LISTENER_LIST.getListeners(RIFTFLUX$FORGE_BUS_ID);
        int realCount = 0;
        boolean allFakeSky = true;
        if (listeners != null) {
            for (int i = 0; i < listeners.length; i++) {
                IEventListener listener = listeners[i];
                if (listener == null || listener instanceof EventPriority) {
                    continue;
                }
                realCount++;
                String desc = listener.toString();
                if (desc == null || !desc.contains("ChromaticEventManager") || !desc.contains("applyFakeSkyBlocks")) {
                    allFakeSky = false;
                    break;
                }
            }
        }
        riftflux$hasNoListeners = (realCount == 0);
        riftflux$onlyFakeSkyListener = (realCount > 0 && allFakeSky);
        riftflux$checkedGeneration = gen;
    }

    @WrapMethod(method = "fire(Lnet/minecraft/world/chunk/Chunk;III)Z", remap = false)
    private static boolean riftflux$fastCanSeeSky(
            Chunk chunk, int x, int y, int z, Operation<Boolean> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGeneration) {
            riftflux$refreshListenerState(gen);
        }
        if (riftflux$hasNoListeners
                || (riftflux$onlyFakeSkyListener && FakeSkyCacheState.isSkyCacheEmpty())) {
            return defaultResult(chunk, x, y, z);
        }
        return original.call(chunk, x, y, z);
    }
}
