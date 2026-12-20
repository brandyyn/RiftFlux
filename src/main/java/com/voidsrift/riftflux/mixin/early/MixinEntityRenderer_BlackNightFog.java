package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.sky.FogDistanceGradientState;
import com.voidsrift.riftflux.client.sky.SunriseSkyTintHelper;
import com.voidsrift.riftflux.client.thaumcraft.ThaumcraftBiomeAtmosphere;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityRenderer.class, priority = 2147483647)
public abstract class MixinEntityRenderer_BlackNightFog {

    @Shadow
    private Minecraft mc;

    @Shadow
    private float fogColorRed;

    @Shadow
    private float fogColorGreen;

    @Shadow
    private float fogColorBlue;

    @Shadow
    private boolean cloudFog;

    @Inject(
            method = "updateFogColor(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glClearColor(FFFF)V",
                    shift = At.Shift.BEFORE,
                    remap = false
            )
    )
    private void riftflux$applyFinalFogOverride(float partialTicks, CallbackInfo ci) {
        WorldClient world = this.mc == null ? null : this.mc.theWorld;
        boolean baseResolved = false;
        if (this.mc != null
                && this.mc.renderViewEntity instanceof EntityLivingBase
                && !this.cloudFog) {
            EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();
            if (material != Material.water && material != Material.lava) {
                float[] fogTint = ThaumcraftBiomeAtmosphere.resolveFogColor(
                        world,
                        view,
                        partialTicks,
                        this.fogColorRed,
                        this.fogColorGreen,
                        this.fogColorBlue
                );
                if (fogTint != null && fogTint.length >= 3) {
                    this.fogColorRed = fogTint[0];
                    this.fogColorGreen = fogTint[1];
                    this.fogColorBlue = fogTint[2];
                    baseResolved = true;
                }
            }
        }

        if (!baseResolved
                && SunriseSkyTintHelper.shouldUseBetaStyleBiomeFog(world)
                && this.mc != null
                && this.mc.renderViewEntity instanceof EntityLivingBase
                && !this.cloudFog) {
            EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();

            if (material != Material.water && material != Material.lava) {
                float[] fallback = new float[] { this.fogColorRed, this.fogColorGreen, this.fogColorBlue };
                float[] fogTint = SunriseSkyTintHelper.resolveEffectiveBetaStyleFogColor(world, this.mc, partialTicks, fallback);
                if (fogTint != null && fogTint.length >= 3) {
                    this.fogColorRed = fogTint[0];
                    this.fogColorGreen = fogTint[1];
                    this.fogColorBlue = fogTint[2];
                }
            }
            baseResolved = true;
        }

        if (!baseResolved
                && SunriseSkyTintHelper.shouldMatchFogToSky(world)
                && this.mc != null
                && this.mc.renderViewEntity instanceof EntityLivingBase
                && !this.cloudFog) {
            EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();

            if (material != Material.water && material != Material.lava) {
                float[] fallback = new float[] { this.fogColorRed, this.fogColorGreen, this.fogColorBlue };
                float[] skyTint = SunriseSkyTintHelper.resolveEffectiveSkyMatchingFogColor(world, this.mc, partialTicks, fallback);
                if (skyTint != null && skyTint.length >= 3) {
                    this.fogColorRed = skyTint[0];
                    this.fogColorGreen = skyTint[1];
                    this.fogColorBlue = skyTint[2];
                }
            }
            baseResolved = true;
        }

        if (!baseResolved && SunriseSkyTintHelper.shouldUseBlackNightFog(world, partialTicks)) {
            float[] blackNightFog = SunriseSkyTintHelper.resolveBlackNightFogColor(world, this.mc, partialTicks);
            if (blackNightFog != null && blackNightFog.length >= 3) {
                blackNightFog = SunriseSkyTintHelper.applyNightFogFloor(world, partialTicks, blackNightFog);
                this.fogColorRed = blackNightFog[0];
                this.fogColorGreen = blackNightFog[1];
                this.fogColorBlue = blackNightFog[2];
            } else {
                this.fogColorRed = 0.0F;
                this.fogColorGreen = 0.0F;
                this.fogColorBlue = 0.0F;
            }
        }

        // Apply Mist after the active Overworld sky/biome fog colour is resolved so the
        // upper ceiling blend starts from the true displayed fog colour without a depth=0 snap.
        if (this.mc != null && !this.cloudFog) {
            float[] mistColor = com.voidsrift.riftflux.mist.MistRenderer.fogColor(world, this.mc.renderViewEntity,
                    partialTicks, this.fogColorRed, this.fogColorGreen, this.fogColorBlue);
            if (mistColor != null) {
                this.fogColorRed = mistColor[0];
                this.fogColorGreen = mistColor[1];
                this.fogColorBlue = mistColor[2];
            }
        }

        riftflux$storeDistanceGradientFogColor(world, partialTicks);
    }

    @Redirect(
            method = "updateFogColor(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glClearColor(FFFF)V",
                    remap = false
            )
    )
    private void riftflux$applyFogClearColor(float red, float green, float blue, float alpha, float partialTicks) {
        if (this.mc != null && !this.cloudFog) {
            if (com.voidsrift.riftflux.mist.MistRenderer.density(
                    this.mc.theWorld, this.mc.renderViewEntity, partialTicks) > 0.0F) {
                // The clear buffer is the farthest part of the same atmosphere. Keeping
                // vanilla's dark night clear color here made the entire Mist event black
                // before the wall and terrain fog could contribute.
                // The preceding injection already faded these fields once. Invocation
                // operands may have been loaded before it; use the fields, without
                // feeding the faded colour back through MistRenderer.color().
                GL11.glClearColor(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, alpha);
                return;
            }
        }
        float finalRed = red;
        float finalGreen = green;
        float finalBlue = blue;
        WorldClient world = this.mc == null ? null : this.mc.theWorld;
        if (this.mc != null
                && this.mc.renderViewEntity instanceof EntityLivingBase
                && !this.cloudFog) {
            EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();
            if (material != Material.water
                    && material != Material.lava
                    && ThaumcraftBiomeAtmosphere.isActive(world, view)) {
                GL11.glClearColor(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, alpha);
                return;
            }
        }

        if (SunriseSkyTintHelper.shouldUseBetaStyleBiomeFog(world)
                && this.mc != null
                && this.mc.renderViewEntity instanceof EntityLivingBase
                && !this.cloudFog) {
            EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();
            if (material != Material.water && material != Material.lava) {
                float[] clearTint = SunriseSkyTintHelper.resolveSkyTintedColor(world, this.mc, partialTicks);
                if (clearTint != null && clearTint.length >= 3) {
                    finalRed = clearTint[0];
                    finalGreen = clearTint[1];
                    finalBlue = clearTint[2];
                }
            }
        } else if (SunriseSkyTintHelper.shouldMatchFogToSky(world)
                && this.mc != null
                && this.mc.renderViewEntity instanceof EntityLivingBase
                && !this.cloudFog) {
            EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
            Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
            Material material = block == null ? Material.air : block.getMaterial();
            if (material != Material.water && material != Material.lava) {
                float[] skyTint = SunriseSkyTintHelper.resolveSkyTintedColor(world, this.mc, partialTicks);
                if (skyTint != null && skyTint.length >= 3) {
                    finalRed = skyTint[0];
                    finalGreen = skyTint[1];
                    finalBlue = skyTint[2];
                }
            }
        } else if (SunriseSkyTintHelper.shouldUseBlackNightFog(world, partialTicks)) {
            float[] skyTint = SunriseSkyTintHelper.resolveSkyTintedColor(world, this.mc, partialTicks);
            if (skyTint != null && skyTint.length >= 3) {
                finalRed = skyTint[0];
                finalGreen = skyTint[1];
                finalBlue = skyTint[2];
            }
        }

        if (this.mc != null && !this.cloudFog) {
            float[] mistClear = com.voidsrift.riftflux.mist.MistRenderer.blendEntryFogColor(
                    world, this.mc.renderViewEntity, partialTicks, finalRed, finalGreen, finalBlue);
            if (mistClear != null) {
                finalRed = mistClear[0];
                finalGreen = mistClear[1];
                finalBlue = mistClear[2];
            }
        }

        GL11.glClearColor(finalRed, finalGreen, finalBlue, alpha);
    }

    private void riftflux$storeDistanceGradientFogColor(WorldClient world, float partialTicks) {
        if (!SunriseSkyTintHelper.shouldUseFogDistanceGradient(world)
                || this.mc == null
                || !(this.mc.renderViewEntity instanceof EntityLivingBase)
                || this.cloudFog) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        EntityLivingBase view = (EntityLivingBase) this.mc.renderViewEntity;
        if (view.isPotionActive(Potion.blindness)) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        Block block = ActiveRenderInfo.getBlockAtEntityViewpoint(world, view, partialTicks);
        Material material = block == null ? Material.air : block.getMaterial();
        if (material == Material.water || material == Material.lava) {
            FogDistanceGradientState.invalidate(world);
            return;
        }

        FogDistanceGradientState.setFogColor(world, this.fogColorRed, this.fogColorGreen, this.fogColorBlue);
    }
}
