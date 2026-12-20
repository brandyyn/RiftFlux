package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lights submerged living entities from the water surface above them instead of from their own block, where
 * 1.7.10 water (light opacity 3) turns everything black a few blocks down. Mobs in the top water block keep the
 * full surface light; below that it drops one level per block of water, like modern water, so deep mobs still get dark. Water that is closed
 * off by a solid block (flooded caves) keeps the vanilla light.
 */
@Mixin(Entity.class)
public abstract class MixinEntity_RiftFluxUnderwaterBrightness {
    /** Deeper than this the attenuated surface light is 0, so the column walk can stop. */
    private static final int MAX_LIT_DEPTH = 15;

    @Shadow public World worldObj;
    @Shadow public double posX;
    @Shadow public double posY;
    @Shadow public double posZ;
    @Shadow public float yOffset;
    @Shadow public float height;
    @Shadow protected boolean inWater;

    @ModifyReturnValue(method = "getBrightnessForRender", at = @At("RETURN"))
    private int riftflux$removeUnderwaterPackedDarkening(int original, float partialTicks) {
        if (!this.inWater || !this.riftflux$shouldUseSurfaceLight()) {
            return original;
        }
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        int y = this.riftflux$getVanillaBrightnessSampleY();
        int depth = this.riftflux$getLitWaterDepth(x, y, z);
        if (depth < 0) {
            return original;
        }
        int surfaceY = y + depth;
        int atten = riftflux$attenuation(depth);
        int sky = Math.max(this.worldObj.getSkyBlockTypeBrightness(EnumSkyBlock.Sky, x, surfaceY, z) - atten,
                this.worldObj.getSkyBlockTypeBrightness(EnumSkyBlock.Sky, x, y, z));
        int block = Math.max(this.worldObj.getSkyBlockTypeBrightness(EnumSkyBlock.Block, x, surfaceY, z) - atten,
                this.worldObj.getSkyBlockTypeBrightness(EnumSkyBlock.Block, x, y, z));
        return sky << 20 | block << 4;
    }

    @ModifyReturnValue(method = "getBrightness", at = @At("RETURN"))
    private float riftflux$removeUnderwaterFloatDarkening(float original, float partialTicks) {
        if (!this.inWater || !this.riftflux$shouldUseSurfaceLight()) {
            return original;
        }
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        int y = this.riftflux$getVanillaBrightnessSampleY();
        int depth = this.riftflux$getLitWaterDepth(x, y, z);
        if (depth < 0) {
            return original;
        }
        int level = Math.max(this.worldObj.getBlockLightValue(x, y + depth, z) - riftflux$attenuation(depth),
                this.worldObj.getBlockLightValue(x, y, z));
        return this.worldObj.provider.lightBrightnessTable[level];
    }

    private boolean riftflux$shouldUseSurfaceLight() {
        Entity entity = (Entity) (Object) this;
        return ModConfig.fixUnderwaterMobDarkening
                && entity instanceof EntityLivingBase
                && this.worldObj != null
                && this.worldObj.blockExists(MathHelper.floor_double(this.posX), 0, MathHelper.floor_double(this.posZ));
    }

    /**
     * Blocks from {@code y} up to the first non-water block, when that block lets light through and lies within
     * {@link #MAX_LIT_DEPTH}; otherwise -1 (keep the vanilla light).
     */
    private int riftflux$getLitWaterDepth(int x, int y, int z) {
        int maxY = this.worldObj.getActualHeight() - 1;
        if (y < 0 || y >= maxY) {
            return -1;
        }
        for (int depth = 0; depth <= MAX_LIT_DEPTH && y + depth <= maxY; depth++) {
            int sampleY = y + depth;
            Block sample = this.worldObj.getBlock(x, sampleY, z);
            if (sample.getMaterial() != Material.water) {
                return sample.getLightOpacity(this.worldObj, x, sampleY, z) >= 15 ? -1 : depth;
            }
        }
        return -1;
    }

    /**
     * Light lost to the water above the sample. The top water block is free so mobs at the surface, or only just
     * under it, keep full surface light; each block deeper costs one level.
     */
    private static int riftflux$attenuation(int depth) {
        return Math.max(0, depth - 1);
    }

    private int riftflux$getVanillaBrightnessSampleY() {
        double sampleHeight = (double) this.height * 0.66D;
        return MathHelper.floor_double(this.posY - (double) this.yOffset + sampleHeight);
    }
}
