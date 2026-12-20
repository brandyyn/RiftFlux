package com.voidsrift.riftflux.mixin.early.dragonapi;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips DragonAPI ParticleEngine.renderParticles entirely when all particle lists are empty
 * without allocating a HashMap$ValueIterator every frame, and narrows its outer GL_ALL_ATTRIB_BITS
 * push via a direct @Redirect (no primitive boxing).
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Rendering.ParticleEngine", remap = false)
public abstract class MixinDragonAPIParticleEngine_FastEmpty {
    @Unique
    private static final int RIFTFLUX$ENGINE_ATTRIB_BITS =
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT;

    @Unique
    private static final MethodHandle RIFTFLUX$LIST_PARTICLES_GETTER = riftflux$resolveListParticlesGetter();

    @Shadow @Final
    private HashMap<?, ?> particles;

    @Unique
    private Object[] riftflux$cachedLists;

    @Unique
    private int riftflux$cachedMapSize = -1;

    @Unique
    private static MethodHandle riftflux$resolveListParticlesGetter() {
        try {
            Class<?> cls = Class.forName(
                    "Reika.DragonAPI.Instantiable.Rendering.ParticleEngine$ParticleList",
                    false,
                    MixinDragonAPIParticleEngine_FastEmpty.class.getClassLoader()
            );
            Field f = cls.getDeclaredField("particles");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f)
                    .asType(MethodType.methodType(ArrayList.class, Object.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(
            method = "func_78874_a(Lnet/minecraft/entity/Entity;F)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipEmptyParticleEngine(Entity camera, float partialTicks, CallbackInfo ci) {
        HashMap<?, ?> map = this.particles;
        if (map == null || map.isEmpty()) {
            this.riftflux$cachedLists = null;
            this.riftflux$cachedMapSize = 0;
            ci.cancel();
            return;
        }
        MethodHandle getter = RIFTFLUX$LIST_PARTICLES_GETTER;
        if (getter == null) {
            return;
        }
        int size = map.size();
        Object[] lists = this.riftflux$cachedLists;
        if (lists == null || size != this.riftflux$cachedMapSize) {
            lists = map.values().toArray();
            this.riftflux$cachedLists = lists;
            this.riftflux$cachedMapSize = size;
        }
        try {
            for (int i = 0, len = lists.length; i < len; i++) {
                Object listObj = lists[i];
                if (listObj == null) {
                    continue;
                }
                ArrayList<?> list = (ArrayList<?>) getter.invokeExact(listObj);
                if (list != null && !list.isEmpty()) {
                    return;
                }
            }
            ci.cancel();
        } catch (Throwable ignored) {
            // Fall through to original renderParticles if unexpected structure
        }
    }

    @Redirect(
            method = "func_78874_a(Lnet/minecraft/entity/Entity;F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPushAttrib(I)V"
            ),
            require = 0
    )
    private void riftflux$narrowEnginePushAttrib(int mask) {
        if (mask == GL11.GL_ALL_ATTRIB_BITS) {
            GL11.glPushAttrib(RIFTFLUX$ENGINE_ATTRIB_BITS);
            return;
        }
        GL11.glPushAttrib(mask);
    }
}
