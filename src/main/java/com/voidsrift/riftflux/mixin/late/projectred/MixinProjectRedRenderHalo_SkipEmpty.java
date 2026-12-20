package com.voidsrift.riftflux.mixin.late.projectred;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips ProjectRed RenderHalo's frustum update and GL state toggles when no dynamic light halos
 * are queued and the Illumination BlockLamp batch for the current world is already empty and
 * up to date.
 */
@Pseudo
@Mixin(targets = "mrtjp.projectred.core.RenderHalo$", remap = false)
public abstract class MixinProjectRedRenderHalo_SkipEmpty {
    @Unique
    private static final Object RIFTFLUX$BLOCK_LAMP_MODULE;
    @Unique
    private static final MethodHandle RIFTFLUX$CACHE_VERSION;
    @Unique
    private static final boolean RIFTFLUX$BLOCK_LAMP_AVAILABLE;

    static {
        Object module = null;
        MethodHandle cacheVersion = null;
        boolean available = false;
        try {
            Class<?> cls = Class.forName(
                    "mrtjp.projectred.illumination.BlockLamp$",
                    false,
                    MixinProjectRedRenderHalo_SkipEmpty.class.getClassLoader()
            );
            Field f = cls.getField("MODULE$");
            module = f.get(null);
            Method m = cls.getMethod("cacheVersion", World.class);
            cacheVersion = MethodHandles.lookup().unreflect(m)
                    .asType(MethodType.methodType(long.class, Object.class, World.class));
            available = module != null;
        } catch (Throwable ignored) {
            // ProjectRed Illumination absent or different signature; fall back conservatively.
        }
        RIFTFLUX$BLOCK_LAMP_MODULE = module;
        RIFTFLUX$CACHE_VERSION = cacheVersion;
        RIFTFLUX$BLOCK_LAMP_AVAILABLE = available;
    }

    @Shadow
    private int lightCount;

    @Shadow
    private World batchWorld;

    @Shadow
    private long batchVersion;

    @Shadow
    private int batchVerts;

    @Inject(
            method = "onRenderWorldLast(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipEmptyProjectRedHalos(RenderWorldLastEvent event, CallbackInfo ci) {
        if (this.lightCount > 0 || this.batchVerts > 0) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc != null ? mc.theWorld : null;
        if (world == null) {
            ci.cancel();
            return;
        }
        if (!RIFTFLUX$BLOCK_LAMP_AVAILABLE || world != this.batchWorld) {
            return;
        }
        try {
            long version = (long) RIFTFLUX$CACHE_VERSION.invokeExact(RIFTFLUX$BLOCK_LAMP_MODULE, world);
            if (version == this.batchVersion) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
            // Fall through to original onRenderWorldLast
        }
    }
}
