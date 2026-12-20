package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optimizes EntityRenderer.renderRainSnow(float) non-invasively by:
 * <ul>
 *   <li>Caching per-column biome, precipitation height, float temperature, and packed lightmap
 *       values within each camera block cell and client tick.</li>
 *   <li>Caching the deterministic per-column (x, z) RNG outputs (nextFloat and Box-Muller
 *       nextGaussian) across frames within each horizontal camera cell, eliminating per-frame
 *       StrictMath.log/sqrt calls in snow biomes.</li>
 *   <li>Frustum-culling out-of-view precipitation columns in first-person non-photo-mode renders
 *       with unrolled scalar plane tests and a 1024-bit visibility cache when the camera pose is
 *       unchanged, keeping all mod hooks intact.</li>
 * </ul>
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_FastRainSnow {
    @Unique private static final long LCG_MULTIPLIER = 0x5DEECE66DL;
    @Unique private static final long LCG_ADDEND = 0xBL;
    @Unique private static final long LCG_MASK = (1L << 48) - 1L;

    @Shadow private Minecraft mc;
    @Shadow private int rendererUpdateCount;

    @Unique private boolean riftflux$rainCacheActive;
    @Unique private int riftflux$cacheWorldId;
    @Unique private int riftflux$cacheCamX = Integer.MIN_VALUE;
    @Unique private int riftflux$cacheCamY = Integer.MIN_VALUE;
    @Unique private int riftflux$cacheCamZ = Integer.MIN_VALUE;
    @Unique private int riftflux$cacheTick = Integer.MIN_VALUE;
    @Unique private short riftflux$cacheGen = 1;

    @Unique private int riftflux$rngCamX = Integer.MIN_VALUE;
    @Unique private int riftflux$rngCamZ = Integer.MIN_VALUE;
    @Unique private short riftflux$rngGen = 1;
    @Unique private int riftflux$activeColIdx = -1;
    @Unique private int riftflux$floatSeq;
    @Unique private int riftflux$gaussSeq;
    @Unique private boolean riftflux$rngColValid;

    @Unique private final BiomeGenBase[] riftflux$biomeCache = new BiomeGenBase[1024];
    @Unique private final int[] riftflux$precipCache = new int[1024];
    @Unique private final float[] riftflux$tempCache = new float[1024];
    @Unique private final int[] riftflux$lightCache = new int[1024];
    @Unique private final int[] riftflux$lightYCache = new int[1024];

    @Unique private final short[] riftflux$biomeStamp = new short[1024];
    @Unique private final short[] riftflux$precipStamp = new short[1024];
    @Unique private final short[] riftflux$tempStamp = new short[1024];
    @Unique private final short[] riftflux$lightStamp = new short[1024];

    @Unique private final short[] riftflux$rngStamp = new short[1024];
    @Unique private final long[] riftflux$rngSeed = new long[1024];
    @Unique private final byte[] riftflux$rngMask = new byte[1024];
    @Unique private final float[] riftflux$rngF0 = new float[1024];
    @Unique private final float[] riftflux$rngF1 = new float[1024];
    @Unique private final double[] riftflux$rngG0 = new double[1024];
    @Unique private final double[] riftflux$rngG1 = new double[1024];

    @Unique private long riftflux$lcgSeed;
    @Unique private boolean riftflux$haveNextGaussian;
    @Unique private double riftflux$nextGaussian;

    @Unique private boolean riftflux$frustumActive;
    @Unique private boolean riftflux$frustumMaskValid;
    @Unique private final long[] riftflux$frustumKnown = new long[16];
    @Unique private final long[] riftflux$frustumVisible = new long[16];
    @Unique private float riftflux$eyeX;
    @Unique private float riftflux$eyeY;
    @Unique private float riftflux$eyeZ;
    @Unique private float riftflux$p0a, riftflux$p0c, riftflux$p0y;
    @Unique private float riftflux$p1a, riftflux$p1c, riftflux$p1y;
    @Unique private float riftflux$p2a, riftflux$p2c, riftflux$p2y;
    @Unique private float riftflux$p3a, riftflux$p3c, riftflux$p3y;
    @Unique private float riftflux$p4a, riftflux$p4c, riftflux$p4y;
    @Unique private float riftflux$p5a, riftflux$p5c, riftflux$p5y;

    @Inject(method = "renderRainSnow(F)V", at = @At("HEAD"))
    private void riftflux$prepareRainColumnCache(float partialTicks, CallbackInfo ci) {
        if (!ModConfig.optimizeRainSnowRendering) {
            this.riftflux$rainCacheActive = false;
            this.riftflux$frustumActive = false;
            return;
        }
        WorldClient world = this.mc.theWorld;
        EntityLivingBase view = this.mc.renderViewEntity;
        if (world == null || view == null || world.getRainStrength(partialTicks) <= 0.0F) {
            this.riftflux$rainCacheActive = false;
            this.riftflux$frustumActive = false;
            return;
        }
        this.riftflux$rainCacheActive = true;
        this.riftflux$activeColIdx = -1;
        int worldId = System.identityHashCode(world);
        int camX = MathHelper.floor_double(view.posX);
        int camY = MathHelper.floor_double(view.posY);
        int camZ = MathHelper.floor_double(view.posZ);
        int tick = this.rendererUpdateCount;
        boolean camCellChanged = camX != this.riftflux$cacheCamX
                || camY != this.riftflux$cacheCamY
                || camZ != this.riftflux$cacheCamZ;
        if (worldId != this.riftflux$cacheWorldId || camCellChanged || tick != this.riftflux$cacheTick) {
            this.riftflux$cacheWorldId = worldId;
            this.riftflux$cacheCamX = camX;
            this.riftflux$cacheCamY = camY;
            this.riftflux$cacheCamZ = camZ;
            this.riftflux$cacheTick = tick;
            short next = (short) (this.riftflux$cacheGen + 1);
            if (next <= 0) {
                Arrays.fill(this.riftflux$biomeStamp, (short) 0);
                Arrays.fill(this.riftflux$precipStamp, (short) 0);
                Arrays.fill(this.riftflux$tempStamp, (short) 0);
                Arrays.fill(this.riftflux$lightStamp, (short) 0);
                next = 1;
            }
            this.riftflux$cacheGen = next;
        }
        if (camX != this.riftflux$rngCamX || camZ != this.riftflux$rngCamZ) {
            this.riftflux$rngCamX = camX;
            this.riftflux$rngCamZ = camZ;
            short nextRng = (short) (this.riftflux$rngGen + 1);
            if (nextRng <= 0) {
                Arrays.fill(this.riftflux$rngStamp, (short) 0);
                nextRng = 1;
            }
            this.riftflux$rngGen = nextRng;
        }
        this.riftflux$prepareFrustum(view, camY, partialTicks, camCellChanged);
    }

    @Unique
    private void riftflux$prepareFrustum(EntityLivingBase view, int camY, float partialTicks, boolean camCellChanged) {
        if (this.mc.gameSettings == null
                || this.mc.gameSettings.thirdPersonView != 0
                || IsometricPhotoModeController.instance().isActive()) {
            this.riftflux$frustumActive = false;
            this.riftflux$frustumMaskValid = false;
            return;
        }
        ClippingHelper helper = ClippingHelperImpl.getInstance();
        if (helper == null || helper.frustum == null || helper.frustum.length < 6) {
            this.riftflux$frustumActive = false;
            this.riftflux$frustumMaskValid = false;
            return;
        }
        float eyeX = (float) (view.lastTickPosX + (view.posX - view.lastTickPosX) * partialTicks);
        float eyeY = (float) (view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks);
        float eyeZ = (float) (view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partialTicks);
        float verticalHalf = this.mc.gameSettings.fancyGraphics ? 11.5F : 6.5F;
        float minY = (float) camY - verticalHalf - eyeY;
        float maxY = (float) camY + verticalHalf - eyeY;
        float[][] fr = helper.frustum;

        float[] f0 = fr[0], f1 = fr[1], f2 = fr[2], f3 = fr[3], f4 = fr[4], f5 = fr[5];
        float a0 = f0[0], c0 = f0[2], y0 = (f0[1] >= 0.0F ? f0[1] * maxY : f0[1] * minY) + f0[3];
        float a1 = f1[0], c1 = f1[2], y1 = (f1[1] >= 0.0F ? f1[1] * maxY : f1[1] * minY) + f1[3];
        float a2 = f2[0], c2 = f2[2], y2 = (f2[1] >= 0.0F ? f2[1] * maxY : f2[1] * minY) + f2[3];
        float a3 = f3[0], c3 = f3[2], y3 = (f3[1] >= 0.0F ? f3[1] * maxY : f3[1] * minY) + f3[3];
        float a4 = f4[0], c4 = f4[2], y4 = (f4[1] >= 0.0F ? f4[1] * maxY : f4[1] * minY) + f4[3];
        float a5 = f5[0], c5 = f5[2], y5 = (f5[1] >= 0.0F ? f5[1] * maxY : f5[1] * minY) + f5[3];

        boolean unchanged = this.riftflux$frustumMaskValid
                && !camCellChanged
                && eyeX == this.riftflux$eyeX
                && eyeY == this.riftflux$eyeY
                && eyeZ == this.riftflux$eyeZ
                && a0 == this.riftflux$p0a && c0 == this.riftflux$p0c && y0 == this.riftflux$p0y
                && a1 == this.riftflux$p1a && c1 == this.riftflux$p1c && y1 == this.riftflux$p1y
                && a2 == this.riftflux$p2a && c2 == this.riftflux$p2c && y2 == this.riftflux$p2y
                && a3 == this.riftflux$p3a && c3 == this.riftflux$p3c && y3 == this.riftflux$p3y
                && a4 == this.riftflux$p4a && c4 == this.riftflux$p4c && y4 == this.riftflux$p4y
                && a5 == this.riftflux$p5a && c5 == this.riftflux$p5c && y5 == this.riftflux$p5y;

        if (!unchanged) {
            this.riftflux$eyeX = eyeX;
            this.riftflux$eyeY = eyeY;
            this.riftflux$eyeZ = eyeZ;
            this.riftflux$p0a = a0; this.riftflux$p0c = c0; this.riftflux$p0y = y0;
            this.riftflux$p1a = a1; this.riftflux$p1c = c1; this.riftflux$p1y = y1;
            this.riftflux$p2a = a2; this.riftflux$p2c = c2; this.riftflux$p2y = y2;
            this.riftflux$p3a = a3; this.riftflux$p3c = c3; this.riftflux$p3y = y3;
            this.riftflux$p4a = a4; this.riftflux$p4c = c4; this.riftflux$p4y = y4;
            this.riftflux$p5a = a5; this.riftflux$p5c = c5; this.riftflux$p5y = y5;
            Arrays.fill(this.riftflux$frustumKnown, 0L);
            this.riftflux$frustumMaskValid = true;
        }
        this.riftflux$frustumActive = true;
    }

    @Unique
    private boolean riftflux$isColumnInFrustum(int x, int z, int idx) {
        if (idx >= 0) {
            int word = idx >>> 6;
            long bit = 1L << idx;
            if ((this.riftflux$frustumKnown[word] & bit) != 0L) {
                return (this.riftflux$frustumVisible[word] & bit) != 0L;
            }
            boolean visible = this.riftflux$testColumnPlanes(x, z);
            this.riftflux$frustumKnown[word] |= bit;
            if (visible) {
                this.riftflux$frustumVisible[word] |= bit;
            } else {
                this.riftflux$frustumVisible[word] &= ~bit;
            }
            return visible;
        }
        return this.riftflux$testColumnPlanes(x, z);
    }

    @Unique
    private boolean riftflux$testColumnPlanes(int x, int z) {
        // Horizontal +/- 1.25 padding covers diagonal rain quads, snow drift, and view bobbing.
        float minX = (float) x - 1.25F - this.riftflux$eyeX;
        float maxX = (float) x + 2.25F - this.riftflux$eyeX;
        float minZ = (float) z - 1.25F - this.riftflux$eyeZ;
        float maxZ = (float) z + 2.25F - this.riftflux$eyeZ;
        // Check left/right (0,1) and near/far (5,4) planes first to reject ~70% of columns early.
        if (this.riftflux$p0a * (this.riftflux$p0a >= 0.0F ? maxX : minX)
                + this.riftflux$p0c * (this.riftflux$p0c >= 0.0F ? maxZ : minZ) + this.riftflux$p0y <= 0.0F) {
            return false;
        }
        if (this.riftflux$p1a * (this.riftflux$p1a >= 0.0F ? maxX : minX)
                + this.riftflux$p1c * (this.riftflux$p1c >= 0.0F ? maxZ : minZ) + this.riftflux$p1y <= 0.0F) {
            return false;
        }
        if (this.riftflux$p5a * (this.riftflux$p5a >= 0.0F ? maxX : minX)
                + this.riftflux$p5c * (this.riftflux$p5c >= 0.0F ? maxZ : minZ) + this.riftflux$p5y <= 0.0F) {
            return false;
        }
        if (this.riftflux$p2a * (this.riftflux$p2a >= 0.0F ? maxX : minX)
                + this.riftflux$p2c * (this.riftflux$p2c >= 0.0F ? maxZ : minZ) + this.riftflux$p2y <= 0.0F) {
            return false;
        }
        if (this.riftflux$p3a * (this.riftflux$p3a >= 0.0F ? maxX : minX)
                + this.riftflux$p3c * (this.riftflux$p3c >= 0.0F ? maxZ : minZ) + this.riftflux$p3y <= 0.0F) {
            return false;
        }
        return this.riftflux$p4a * (this.riftflux$p4a >= 0.0F ? maxX : minX)
                + this.riftflux$p4c * (this.riftflux$p4c >= 0.0F ? maxZ : minZ) + this.riftflux$p4y > 0.0F;
    }

    @Unique
    private int riftflux$columnIndex(int x, int z) {
        int dx = x - this.riftflux$cacheCamX + 16;
        int dz = z - this.riftflux$cacheCamZ + 16;
        if ((dx | dz) < 0 || dx >= 32 || dz >= 32) {
            return -1;
        }
        return (dz << 5) | dx;
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/WorldClient;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"
            ),
            require = 0
    )
    private BiomeGenBase riftflux$cachedRainBiome(WorldClient world, int x, int z) {
        if (!this.riftflux$rainCacheActive) {
            return world.getBiomeGenForCoords(x, z);
        }
        int idx = this.riftflux$columnIndex(x, z);
        if (idx < 0) {
            return world.getBiomeGenForCoords(x, z);
        }
        short gen = this.riftflux$cacheGen;
        if (this.riftflux$biomeStamp[idx] == gen) {
            return this.riftflux$biomeCache[idx];
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        this.riftflux$biomeCache[idx] = biome;
        this.riftflux$biomeStamp[idx] = gen;
        return biome;
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/WorldClient;getPrecipitationHeight(II)I"
            ),
            require = 0
    )
    private int riftflux$cachedRainPrecipHeight(WorldClient world, int x, int z) {
        if (!this.riftflux$rainCacheActive) {
            return world.getPrecipitationHeight(x, z);
        }
        int idx = this.riftflux$columnIndex(x, z);
        if (this.riftflux$frustumActive && !this.riftflux$isColumnInFrustum(x, z, idx)) {
            this.riftflux$activeColIdx = -1;
            return this.riftflux$cacheCamY + 64;
        }
        this.riftflux$activeColIdx = idx;
        if (idx < 0) {
            return world.getPrecipitationHeight(x, z);
        }
        short gen = this.riftflux$cacheGen;
        if (this.riftflux$precipStamp[idx] == gen) {
            return this.riftflux$precipCache[idx];
        }
        int h = world.getPrecipitationHeight(x, z);
        this.riftflux$precipCache[idx] = h;
        this.riftflux$precipStamp[idx] = gen;
        return h;
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F"
            ),
            require = 0
    )
    private float riftflux$cachedRainTemp(BiomeGenBase biome, int x, int y, int z) {
        if (!this.riftflux$rainCacheActive) {
            return biome.getFloatTemperature(x, y, z);
        }
        int idx = this.riftflux$columnIndex(x, z);
        if (idx < 0) {
            return biome.getFloatTemperature(x, y, z);
        }
        short gen = this.riftflux$cacheGen;
        if (this.riftflux$tempStamp[idx] == gen) {
            return this.riftflux$tempCache[idx];
        }
        float temp = biome.getFloatTemperature(x, y, z);
        this.riftflux$tempCache[idx] = temp;
        this.riftflux$tempStamp[idx] = gen;
        return temp;
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/WorldClient;getLightBrightnessForSkyBlocks(IIII)I"
            ),
            require = 0
    )
    private int riftflux$cachedRainLight(WorldClient world, int x, int y, int z, int minBlockLight) {
        if (!this.riftflux$rainCacheActive || minBlockLight != 0) {
            return world.getLightBrightnessForSkyBlocks(x, y, z, minBlockLight);
        }
        int idx = this.riftflux$columnIndex(x, z);
        if (idx < 0) {
            return world.getLightBrightnessForSkyBlocks(x, y, z, minBlockLight);
        }
        short gen = this.riftflux$cacheGen;
        if (this.riftflux$lightStamp[idx] == gen && this.riftflux$lightYCache[idx] == y) {
            return this.riftflux$lightCache[idx];
        }
        int light = world.getLightBrightnessForSkyBlocks(x, y, z, minBlockLight);
        this.riftflux$lightCache[idx] = light;
        this.riftflux$lightYCache[idx] = y;
        this.riftflux$lightStamp[idx] = gen;
        return light;
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;setSeed(J)V"
            ),
            require = 0
    )
    private void riftflux$fastRainSetSeed(Random random, long seed) {
        if (!this.riftflux$rainCacheActive) {
            random.setSeed(seed);
            return;
        }
        this.riftflux$floatSeq = 0;
        this.riftflux$gaussSeq = 0;
        int idx = this.riftflux$activeColIdx;
        if (idx >= 0) {
            short gen = this.riftflux$rngGen;
            if (this.riftflux$rngStamp[idx] == gen && this.riftflux$rngSeed[idx] == seed) {
                this.riftflux$rngColValid = true;
                this.riftflux$lcgSeed = (seed ^ LCG_MULTIPLIER) & LCG_MASK;
                this.riftflux$haveNextGaussian = false;
                return;
            }
            this.riftflux$rngStamp[idx] = gen;
            this.riftflux$rngSeed[idx] = seed;
            this.riftflux$rngMask[idx] = 0;
            this.riftflux$rngColValid = true;
        } else {
            this.riftflux$rngColValid = false;
        }
        this.riftflux$lcgSeed = (seed ^ LCG_MULTIPLIER) & LCG_MASK;
        this.riftflux$haveNextGaussian = false;
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextFloat()F"
            ),
            require = 0
    )
    private float riftflux$fastRainNextFloat(Random random) {
        if (!this.riftflux$rainCacheActive) {
            return random.nextFloat();
        }
        int seq = this.riftflux$floatSeq++;
        if (this.riftflux$rngColValid && seq <= 1) {
            int idx = this.riftflux$activeColIdx;
            int bit = 1 << seq;
            if ((this.riftflux$rngMask[idx] & bit) != 0) {
                return seq == 0 ? this.riftflux$rngF0[idx] : this.riftflux$rngF1[idx];
            }
            long next = (this.riftflux$lcgSeed * LCG_MULTIPLIER + LCG_ADDEND) & LCG_MASK;
            this.riftflux$lcgSeed = next;
            float val = (int) (next >>> 24) / (float) (1 << 24);
            if (seq == 0) {
                this.riftflux$rngF0[idx] = val;
            } else {
                this.riftflux$rngF1[idx] = val;
            }
            this.riftflux$rngMask[idx] |= (byte) bit;
            return val;
        }
        long next = (this.riftflux$lcgSeed * LCG_MULTIPLIER + LCG_ADDEND) & LCG_MASK;
        this.riftflux$lcgSeed = next;
        return (int) (next >>> 24) / (float) (1 << 24);
    }

    @Redirect(
            method = "renderRainSnow(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Random;nextGaussian()D"
            ),
            require = 0
    )
    private double riftflux$fastRainNextGaussian(Random random) {
        if (!this.riftflux$rainCacheActive) {
            return random.nextGaussian();
        }
        int seq = this.riftflux$gaussSeq++;
        if (this.riftflux$rngColValid && seq <= 1) {
            int idx = this.riftflux$activeColIdx;
            int bit = 4 << seq;
            if ((this.riftflux$rngMask[idx] & bit) != 0) {
                return seq == 0 ? this.riftflux$rngG0[idx] : this.riftflux$rngG1[idx];
            }
            double val = this.riftflux$computeNextGaussian();
            if (seq == 0) {
                this.riftflux$rngG0[idx] = val;
            } else {
                this.riftflux$rngG1[idx] = val;
            }
            this.riftflux$rngMask[idx] |= (byte) bit;
            return val;
        }
        return this.riftflux$computeNextGaussian();
    }

    @Unique
    private double riftflux$computeNextGaussian() {
        if (this.riftflux$haveNextGaussian) {
            this.riftflux$haveNextGaussian = false;
            return this.riftflux$nextGaussian;
        }
        double v1;
        double v2;
        double s;
        do {
            v1 = 2.0D * this.riftflux$nextDouble() - 1.0D;
            v2 = 2.0D * this.riftflux$nextDouble() - 1.0D;
            s = v1 * v1 + v2 * v2;
        } while (s >= 1.0D || s == 0.0D);
        double multiplier = StrictMath.sqrt(-2.0D * StrictMath.log(s) / s);
        this.riftflux$nextGaussian = v2 * multiplier;
        this.riftflux$haveNextGaussian = true;
        return v1 * multiplier;
    }

    @Unique
    private double riftflux$nextDouble() {
        long s1 = (this.riftflux$lcgSeed * LCG_MULTIPLIER + LCG_ADDEND) & LCG_MASK;
        long s2 = (s1 * LCG_MULTIPLIER + LCG_ADDEND) & LCG_MASK;
        this.riftflux$lcgSeed = s2;
        return (((long) (int) (s1 >>> 22) << 27) + (int) (s2 >>> 21)) / (double) (1L << 53);
    }
}
