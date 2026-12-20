package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventListener;
import cpw.mods.fml.common.eventhandler.ListenerList;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Fast-paths DragonAPI's WeatherSkyStrengthEvent.fire_Rain and fire_Thunder (called multiple times
 * per frame from World.getSkyColorBody / renderSky / updateFogColor) when either no Forge EventBus
 * listeners are registered or only ChromatiCraft's ChromaClientEventController.preventCliffWeatherSky
 * listener is registered.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.Client.WeatherSkyStrengthEvent", remap = false)
public abstract class MixinDragonAPIWeatherSkyStrengthEvent_FastPath {
    @Unique
    private static final MethodHandle RIFTFLUX$CLIFF_RENDER_FACTOR = riftflux$resolveCliffRenderFactor();

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Unique
    private static volatile int riftflux$checkedGen = -1;

    // 0 = fall through to original, 1 = no listeners, 2 = only ChromatiCraft preventCliffWeatherSky
    @Unique
    private static volatile int riftflux$fastMode;

    @Unique
    private static MethodHandle riftflux$resolveCliffRenderFactor() {
        try {
            Class<?> cls = Class.forName("Reika.ChromatiCraft.World.BiomeGlowingCliffs");
            Field f = cls.getDeclaredField("renderFactor");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Unique
    private static int riftflux$resolveFastMode(int gen) {
        int busId = FastEventBusState.FORGE_BUS_ID;
        ListenerList list = LISTENER_LIST;
        if (busId < 0 || list == null) {
            return 0;
        }
        IEventListener[] listeners = list.getListeners(busId);
        int realCount = 0;
        boolean onlyChromaCliff = true;
        if (listeners != null) {
            for (int i = 0; i < listeners.length; i++) {
                IEventListener listener = listeners[i];
                if (listener == null || listener instanceof EventPriority) {
                    continue;
                }
                realCount++;
                String desc = listener.toString();
                if (desc == null || !desc.contains("ChromaClientEventController")
                        || !desc.contains("preventCliffWeatherSky")) {
                    onlyChromaCliff = false;
                    break;
                }
            }
        }
        int mode;
        if (realCount == 0) {
            mode = 1;
        } else if (onlyChromaCliff && RIFTFLUX$CLIFF_RENDER_FACTOR != null) {
            mode = 2;
        } else {
            mode = 0;
        }
        riftflux$fastMode = mode;
        riftflux$checkedGen = gen;
        return mode;
    }

    @WrapMethod(method = "fire_Rain(Lnet/minecraft/world/World;F)F", remap = false)
    private static float riftflux$fastFireRain(World world, float partialTicks, Operation<Float> original) {
        int gen = FastEventBusState.GENERATION.get();
        int mode = (gen == riftflux$checkedGen) ? riftflux$fastMode : riftflux$resolveFastMode(gen);
        if (mode == 1) {
            return world.getRainStrength(partialTicks);
        }
        if (mode == 2) {
            try {
                float factor = (float) RIFTFLUX$CLIFF_RENDER_FACTOR.invokeExact();
                return world.getRainStrength(partialTicks) * (1.0F - factor);
            } catch (Throwable ignored) {
            }
        }
        return original.call(world, partialTicks);
    }

    @WrapMethod(method = "fire_Thunder(Lnet/minecraft/world/World;F)F", remap = false)
    private static float riftflux$fastFireThunder(World world, float partialTicks, Operation<Float> original) {
        int gen = FastEventBusState.GENERATION.get();
        int mode = (gen == riftflux$checkedGen) ? riftflux$fastMode : riftflux$resolveFastMode(gen);
        if (mode == 1) {
            return world.getWeightedThunderStrength(partialTicks);
        }
        if (mode == 2) {
            try {
                float factor = (float) RIFTFLUX$CLIFF_RENDER_FACTOR.invokeExact();
                return world.getWeightedThunderStrength(partialTicks) * (1.0F - factor);
            } catch (Throwable ignored) {
            }
        }
        return original.call(world, partialTicks);
    }
}
