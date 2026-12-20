package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.ParticleLayer;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.RandomAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reject distant particles before the optional DragonAPI frustum test and lighting lookup. */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Extras.ThrottleableEffectRenderer", remap = false)
public abstract class MixinThrottleableEffectRenderer_VanillaParticleLoop {

    @Shadow(remap = false)
    public static boolean isParticleVisible(EntityFX particle) {
        throw new AssertionError();
    }

    @Unique
    private static float riftflux$particleRenderPartialTicks;

    @Unique
    private static double riftflux$particleRenderDistanceSquared;

    @Unique
    private static boolean riftflux$limitParticleRenderDistance;

    @Unique
    private static boolean riftflux$particleRenderContextCached;

    @Unique
    private EffectRenderer[] riftflux$cachedDelegates;

    @Unique
    private int riftflux$cachedDelegateCount = -1;

    @Unique
    private final RiftFluxDelegateIterator riftflux$delegateIterator = new RiftFluxDelegateIterator();

    @Redirect(
            method = {"func_78874_a", "func_78872_b", "renderParticles", "renderLitParticles"},
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/HashSet;iterator()Ljava/util/Iterator;",
                    remap = false
            ),
            require = 0
    )
    private Iterator<EffectRenderer> riftflux$iterateDelegatesAllocationFree(HashSet<EffectRenderer> delegates) {
        int size = delegates == null ? 0 : delegates.size();
        if (size == 0) {
            return Collections.emptyIterator();
        }
        if (this.riftflux$delegateIterator.active) {
            return delegates.iterator();
        }
        EffectRenderer[] snap = this.riftflux$cachedDelegates;
        if (snap == null || this.riftflux$cachedDelegateCount != size) {
            snap = delegates.toArray(new EffectRenderer[size]);
            this.riftflux$cachedDelegates = snap;
            this.riftflux$cachedDelegateCount = size;
        }
        this.riftflux$delegateIterator.reset(snap, size);
        return this.riftflux$delegateIterator;
    }

    @Unique
    private static final class RiftFluxDelegateIterator implements Iterator<EffectRenderer> {
        private EffectRenderer[] items;
        private int length;
        private int index;
        boolean active;

        void reset(EffectRenderer[] items, int length) {
            this.items = items;
            this.length = length;
            this.index = 0;
            this.active = true;
        }

        @Override
        public boolean hasNext() {
            if (this.index < this.length) {
                return true;
            }
            this.active = false;
            return false;
        }

        @Override
        public EffectRenderer next() {
            if (this.index >= this.length) {
                this.active = false;
                throw new NoSuchElementException();
            }
            return this.items[this.index++];
        }
    }

    @Inject(method = "doRenderParticles", at = @At("HEAD"), require = 0)
    private void riftflux$cacheParticleRenderContext(
            net.minecraft.entity.Entity camera,
            float partialTicks,
            CallbackInfo ci
    ) {
        riftflux$particleRenderContextCached = false;
        if (!ModConfig.optimizeDragonAPIParticleRenderLoop) {
            return;
        }

        riftflux$particleRenderPartialTicks = partialTicks;
        Minecraft client = Minecraft.getMinecraft();
        riftflux$limitParticleRenderDistance = ModConfig.limitDragonAPIParticleRenderDistance
                && client.gameSettings != null;
        if (!riftflux$limitParticleRenderDistance) {
            riftflux$particleRenderDistanceSquared = Double.POSITIVE_INFINITY;
            riftflux$particleRenderContextCached = true;
            return;
        }

        double renderDistance = Math.max(1, client.gameSettings.renderDistanceChunks) * 16.0D;
        riftflux$particleRenderDistanceSquared = renderDistance * renderDistance;
        riftflux$particleRenderContextCached = true;
    }

    @Redirect(
            method = "doRenderParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Collection;iterator()Ljava/util/Iterator;"
            ),
            require = 0
    )
    private Iterator<EntityFX> riftflux$iterateParticleList(Collection<EntityFX> particles) {
        if (ModConfig.optimizeDragonAPIParticleRenderLoop && particles instanceof ParticleLayer) {
            return ((ParticleLayer<EntityFX>) particles).renderIterator();
        }
        if (ModConfig.optimizeDragonAPIParticleRenderLoop
                && particles instanceof List
                && particles instanceof RandomAccess) {
            return new RiftFluxParticleIterator((List<EntityFX>) particles);
        }
        if (ModConfig.optimizeDragonAPIParticleRenderLoop) {
            return new ArrayList<EntityFX>(particles).iterator();
        }
        return particles.iterator();
    }

    @Redirect(
            method = "doRenderParticles",
            at = @At(
                    value = "INVOKE",
                    target = "LReika/DragonAPI/Extras/ThrottleableEffectRenderer;isParticleVisible(Lnet/minecraft/client/particle/EntityFX;)Z"
            ),
            require = 0
    )
    private static boolean riftflux$filterDragonAPIParticleVisibility(EntityFX particle) {
        if (particle != null) {
            float partialTicks;
            double renderDistanceSq;
            boolean limitDistance;
            if (ModConfig.optimizeDragonAPIParticleRenderLoop && riftflux$particleRenderContextCached) {
                // The renderer writes the interpolated camera coordinates before this pass.
                // Reuse the pass values instead of fetching and recalculating them per particle.
                partialTicks = riftflux$particleRenderPartialTicks;
                renderDistanceSq = riftflux$particleRenderDistanceSquared;
                limitDistance = riftflux$limitParticleRenderDistance;
            } else {
                Minecraft client = Minecraft.getMinecraft();
                limitDistance = ModConfig.limitDragonAPIParticleRenderDistance
                        && client.gameSettings != null;
                if (limitDistance) {
                    partialTicks = ((MinecraftAccessor) (Object) client)
                            .riftflux$getTimer().renderPartialTicks;
                    double renderDistance = Math.max(1, client.gameSettings.renderDistanceChunks) * 16.0D;
                    renderDistanceSq = renderDistance * renderDistance;
                } else {
                    partialTicks = 0.0F;
                    renderDistanceSq = Double.POSITIVE_INFINITY;
                }
            }

            if (limitDistance) {
                double particleX = particle.prevPosX
                        + (particle.posX - particle.prevPosX) * (double) partialTicks;
                double particleY = particle.prevPosY
                        + (particle.posY - particle.prevPosY) * (double) partialTicks;
                double particleZ = particle.prevPosZ
                        + (particle.posZ - particle.prevPosZ) * (double) partialTicks;
                double dx = particleX - EntityFX.interpPosX;
                double dy = particleY - EntityFX.interpPosY;
                double dz = particleZ - EntityFX.interpPosZ;
                if (dx * dx + dy * dy + dz * dz >= renderDistanceSq) {
                    return false;
                }
            }
        }

        if (ModConfig.optimizeDragonAPIParticleRenderFastPaths && !ModConfig.cullDragonParticles) {
            return true;
        }
        return isParticleVisible(particle);
    }

    @Unique
    private static final class RiftFluxParticleIterator implements Iterator<EntityFX> {
        private final List<EntityFX> particles;
        private final int initialSize;
        private int index;

        private RiftFluxParticleIterator(List<EntityFX> particles) {
            this.particles = particles;
            this.initialSize = particles.size();
        }

        @Override
        public boolean hasNext() {
            return this.index < this.initialSize;
        }

        @Override
        public EntityFX next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }

            int currentIndex = this.index++;
            try {
                return this.particles.get(currentIndex);
            } catch (IndexOutOfBoundsException ignored) {
                // A concurrent removal can shrink the list after hasNext(). Treat this
                // frame's missing slot as empty; structural changes appear next frame.
                return null;
            }
        }
    }
}
