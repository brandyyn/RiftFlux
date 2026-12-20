package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.gtnewhorizons.angelica.rendering.particles.ParticleDescriptorRegistry;
import com.gtnewhorizons.angelica.rendering.particles.ParticleInstancer;
import com.voidsrift.riftflux.ModConfig;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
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
 * One RenderKey is one complete state/ordering boundary; never mix a captured run with unsupported geometry.
 * Uses direct @Inject/@Redirect hooks (no @WrapMethod/@WrapOperation primitive boxing) on the hot render loop.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Rendering.ParticleEngine$ParticleList", remap = false)
public abstract class MixinParticleList_Instancing {
    // Exact attrib bits touched by DragonAPI RenderKey.apply() + Angelica ParticleInstancer when no custom renderParticle runs.
    @Unique
    private static final int RIFTFLUX_DIRECT_PARTICLE_ATTRIB_BITS =
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                    | GL11.GL_LIGHTING_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_FOG_BIT;

    @Unique
    private static final MethodHandle RIFTFLUX$IS_PARTICLE_VISIBLE = riftflux$resolveIsParticleVisible();

    @Unique
    private static MethodHandle riftflux$resolveIsParticleVisible() {
        try {
            Class<?> cls = Class.forName("Reika.DragonAPI.Extras.ThrottleableEffectRenderer");
            return MethodHandles.publicLookup().findStatic(
                    cls, "isParticleVisible", MethodType.methodType(boolean.class, EntityFX.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Shadow @Final private ArrayList<?> particles;
    @Unique private boolean riftflux$directGroup;
    @Unique private boolean riftflux$allDirect;
    @Unique private boolean riftflux$directStateValid;
    @Unique private boolean riftflux$cachedAllDirect;
    @Unique private int riftflux$lastKnownSize;
    @Unique private boolean riftflux$instancerTouched;
    @Unique private boolean riftflux$checkPrefix;
    @Unique private float riftflux$renderPartialTicks;
    @Unique private double riftflux$renderDistanceSq;
    @Unique private boolean riftflux$limitRenderDistance;

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/EntityFX;)V", at = @At("RETURN"), require = 0)
    private void riftflux$trackAddedParticle(EntityFX fx, CallbackInfo ci) {
        int size = particles.size();
        if (riftflux$directStateValid) {
            if (riftflux$cachedAllDirect) {
                if (fx == null || ParticleDescriptorRegistry.forClass(fx.getClass()) == ParticleDescriptorRegistry.CAPTURE) {
                    riftflux$cachedAllDirect = false;
                }
            }
            riftflux$lastKnownSize = size;
        }
    }

    @Inject(method = "tick()V", at = @At("RETURN"), require = 0)
    private void riftflux$trackTickedParticles(CallbackInfo ci) {
        int size = particles.size();
        if (size == 0) {
            riftflux$cachedAllDirect = true;
            riftflux$directStateValid = true;
            riftflux$lastKnownSize = 0;
        } else if (riftflux$directStateValid && size != riftflux$lastKnownSize) {
            if (riftflux$cachedAllDirect && size < riftflux$lastKnownSize) {
                riftflux$lastKnownSize = size;
            } else {
                riftflux$directStateValid = false;
            }
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void riftflux$beginOrderedGroup(Entity camera, float partialTicks, CallbackInfo ci) {
        int count = particles.size();
        if (count == 0) {
            riftflux$cachedAllDirect = true;
            riftflux$directStateValid = true;
            riftflux$lastKnownSize = 0;
            ci.cancel();
            return;
        }
        riftflux$directGroup = ModConfig.optimizeDragonAPICustomParticleInstancing;
        riftflux$instancerTouched = false;
        riftflux$checkPrefix = ModConfig.instanceDragonParticlePrefix;
        riftflux$renderPartialTicks = partialTicks;
        Minecraft client = Minecraft.getMinecraft();
        riftflux$limitRenderDistance = ModConfig.limitDragonAPIParticleRenderDistance
                && client != null && client.gameSettings != null;
        double camX = 0.0D, camY = 0.0D, camZ = 0.0D;
        if (riftflux$limitRenderDistance) {
            double renderDistance = Math.max(1, client.gameSettings.renderDistanceChunks) * 16.0D;
            riftflux$renderDistanceSq = renderDistance * renderDistance;
            if (camera != null) {
                camX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partialTicks;
                camY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partialTicks;
                camZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partialTicks;
            }
        } else {
            riftflux$renderDistanceSq = Double.POSITIVE_INFINITY;
        }
        if (riftflux$directStateValid && count != riftflux$lastKnownSize) {
            riftflux$directStateValid = false;
        }
        boolean needDirectScan = riftflux$directGroup && !riftflux$directStateValid;
        boolean checkDist = riftflux$limitRenderDistance && camera != null;
        if (riftflux$directGroup && riftflux$directStateValid) {
            riftflux$allDirect = riftflux$cachedAllDirect;
            if (!riftflux$allDirect && !riftflux$checkPrefix) {
                riftflux$directGroup = false;
            }
        } else {
            riftflux$allDirect = needDirectScan;
        }
        if (needDirectScan || checkDist) {
            Class<?> lastClass = null;
            boolean anyInRange = !checkDist;
            boolean scanningDirect = needDirectScan;
            boolean allDirectFound = true;
            double maxDistSq = riftflux$renderDistanceSq;
            double pt = partialTicks;
            for (int i = 0; i < count; i++) {
                EntityFX fx = ((ParticleEntryAccessor) particles.get(i)).riftflux$getEffect();
                if (fx == null) {
                    if (scanningDirect) {
                        allDirectFound = false;
                        scanningDirect = false;
                        if (anyInRange) {
                            break;
                        }
                    }
                    continue;
                }
                if (checkDist && !anyInRange) {
                    double dx = (fx.prevPosX + (fx.posX - fx.prevPosX) * pt) - camX;
                    double dy = (fx.prevPosY + (fx.posY - fx.prevPosY) * pt) - camY;
                    double dz = (fx.prevPosZ + (fx.posZ - fx.prevPosZ) * pt) - camZ;
                    if (dx * dx + dy * dy + dz * dz < maxDistSq) {
                        anyInRange = true;
                        if (!scanningDirect) {
                            break;
                        }
                    }
                }
                if (scanningDirect) {
                    Class<?> cls = fx.getClass();
                    if (cls != lastClass) {
                        if (ParticleDescriptorRegistry.forClass(cls) == ParticleDescriptorRegistry.CAPTURE) {
                            allDirectFound = false;
                            scanningDirect = false;
                            if (anyInRange) {
                                break;
                            }
                        } else {
                            lastClass = cls;
                        }
                    }
                }
            }
            if (needDirectScan) {
                riftflux$cachedAllDirect = allDirectFound;
                riftflux$directStateValid = true;
                riftflux$lastKnownSize = count;
                riftflux$allDirect = allDirectFound;
                if (!allDirectFound && !riftflux$checkPrefix) {
                    riftflux$directGroup = false;
                }
            }
            if (!anyInRange) {
                riftflux$directGroup = false;
                riftflux$allDirect = false;
                ci.cancel();
            }
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void riftflux$endOrderedGroup(Entity camera, float partialTicks, CallbackInfo ci) {
        if (riftflux$instancerTouched) {
            riftflux$instancerTouched = false;
            ParticleInstancer.endLayer();
        }
        riftflux$directGroup = false;
        riftflux$allDirect = false;
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "LReika/DragonAPI/Extras/ThrottleableEffectRenderer;isParticleVisible(Lnet/minecraft/client/particle/EntityFX;)Z",
                    remap = false
            ),
            require = 0
    )
    private boolean riftflux$fastParticleVisibility(EntityFX particle) {
        if (particle != null && riftflux$limitRenderDistance) {
            double pt = riftflux$renderPartialTicks;
            double dx = (particle.prevPosX + (particle.posX - particle.prevPosX) * pt) - EntityFX.interpPosX;
            double dy = (particle.prevPosY + (particle.posY - particle.prevPosY) * pt) - EntityFX.interpPosY;
            double dz = (particle.prevPosZ + (particle.posZ - particle.prevPosZ) * pt) - EntityFX.interpPosZ;
            if (dx * dx + dy * dy + dz * dz >= riftflux$renderDistanceSq) {
                return false;
            }
        }
        if (ModConfig.optimizeDragonAPIParticleRenderFastPaths && !ModConfig.cullDragonParticles) {
            return true;
        }
        MethodHandle mh = RIFTFLUX$IS_PARTICLE_VISIBLE;
        if (mh != null) {
            try {
                return (boolean) mh.invokeExact(particle);
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPushAttrib(I)V",
                    remap = false
            ),
            require = 0
    )
    private void riftflux$narrowDirectPushAttrib(int mask) {
        if (riftflux$allDirect && mask == GL11.GL_ALL_ATTRIB_BITS) {
            GL11.glPushAttrib(RIFTFLUX_DIRECT_PARTICLE_ATTRIB_BITS);
            return;
        }
        GL11.glPushAttrib(mask);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/EntityFX;renderParticle(Lnet/minecraft/client/renderer/Tessellator;FFFFFF)V",
                    remap = true
            ),
            require = 1
    )
    private void riftflux$instanceBillboard(EntityFX fx, Tessellator tess, float partialTicks,
            float rx, float rxz, float rz, float ryz, float rxy) {
        if (riftflux$directGroup && riftflux$checkPrefix
                && ParticleDescriptorRegistry.forClass(fx.getClass()) == ParticleDescriptorRegistry.CAPTURE) {
            riftflux$directGroup = false;
            if (riftflux$instancerTouched) {
                riftflux$instancerTouched = false;
                ParticleInstancer.endLayer();
            }
        }
        if (riftflux$directGroup) {
            riftflux$instancerTouched = true;
            if (ParticleInstancer.renderParticle(fx, tess, partialTicks, rx, rxz, rz, ryz, rxy)) return;
        }
        fx.renderParticle(tess, partialTicks, rx, rxz, rz, ryz, rxy);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/Tessellator;draw()I",
                    remap = true
            ),
            require = 1
    )
    private int riftflux$finishBeforeStateRestore(Tessellator tess) {
        if (riftflux$instancerTouched) {
            riftflux$instancerTouched = false;
            ParticleInstancer.endLayer();
        }
        return tess.draw();
    }
}
