package com.voidsrift.riftflux.mist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.EnumSkyBlock;
import terraWorld.terraArts.Utils.TAUtils;

/** Misty World 1.2.5.3 fog palette, weather modulation and roof shading. */
final class MistAppearance {
    private final Minecraft mc = Minecraft.getMinecraft();
    private WorldClient lastWorld;
    private long roofTick = Long.MIN_VALUE;
    private float roof = 1.0F;
    float height, depth, density, upperDensity;
    boolean exponentialSquared;
    Vec3 fog, layer, border;
    Vec3 analyticTop, analyticMid, analyticBot;
    private final Vec3 scratchUp = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchBorder = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchDown = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchLayer = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchMix = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchSun = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchAnalyticTop = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchAnalyticMid = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private final Vec3 scratchAnalyticBot = Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
    private boolean frameActive;
    private WorldClient frameWorld;
    private EntityLivingBase frameView;
    private float framePartial;

    void beginFrame() {
        frameActive = true;
        frameWorld = null;
        frameView = null;
    }

    void endFrame() {
        frameActive = false;
        frameWorld = null;
        frameView = null;
    }

    void unload() {
        endFrame();
        lastWorld = null;
        roofTick = Long.MIN_VALUE;
    }

    void update(WorldClient world, EntityLivingBase view, float partial) {
        // Render callbacks share one palette for the same frame and camera.
        // Different camera/partial inputs still recompute, and no entity/world
        // reference is retained by this cache past the world-render boundary.
        if (frameActive && frameWorld == world && frameView == view && framePartial == partial) return;
        float angle = world.getCelestialAngle(partial) * (float)(Math.PI * 2);
        float cel = MathHelper.clamp_float(MathHelper.cos(angle) * 2 + 0.5F, 0, 1);
        // Keep FogRenderer.fogHeight's original coordinate convention: it is four blocks
        // above the actual mist ceiling, while the layered planes use fogHeight - 4.
        // The configured value is the upper bound of the eight-block daily tide.
        height = MistRenderer.getMistHeightForRender(world) + 4
                + MathHelper.clamp_float(MathHelper.cos(angle - 0.35F) * 16 + 4, 0, 8)
                - world.getRainStrength(partial);
        // Align depth with Minecraft 1.7.10's camera eye coordinate (EntityPlayer.posY is already
        // at standing eye height, shifting -0.08 when sneaking) so depth == 0 and depth == 8
        // coincide exactly with the world-pinned [y_bot, y_top] slab planes.
        double eyeOffset = (view instanceof EntityPlayer)
                ? (view.isSneaking() ? -0.08D : 0.0D)
                : view.getEyeHeight();
        depth = (float)(height - (view.lastTickPosY + (view.posY-view.lastTickPosY)*partial + eyeOffset));
        if (lastWorld != world) { lastWorld=world; roofTick=Long.MIN_VALUE; roof=1.0F; }
        if (roofTick != world.getTotalWorldTime()) {
            roofTick=world.getTotalWorldTime();
            int x=MathHelper.floor_double(view.posX - Math.sin(Math.toRadians(view.rotationYaw))*4);
            int y=MathHelper.floor_double(view.posY)+1;
            int z=MathHelper.floor_double(view.posZ + Math.cos(Math.toRadians(view.rotationYaw))*4);
            float light=0; int count=1;
            for(int dx=-6;dx<=6;dx++) for(int dz=-6;dz<=6;dz++) {
                if(world.getBlock(x+dx,y,z+dz).isNormalCube()) continue;
                light+=world.getSavedLightValue(EnumSkyBlock.Sky,x+dx,y,z+dz); count++;
            }
            roof+=(light/count/15-roof)*0.1F;
        }
        float morning=(float)Math.floorMod(world.getWorldTime()+23000,24000L)+partial;
        morning=(3000-MathHelper.clamp_float(Math.abs(21000-morning),0,3000))/600000;
        float upper=Math.max(0.004F,0.064F/Math.max(1,mc.gameSettings.renderDistanceChunks))
                +world.getRainStrength(partial)*0.005F+morning;
        upperDensity = upper;
        exponentialSquared=depth<0;
        density=depth<0 ? upper : depth<4 ? upper+(0.15F-upper)*depth/4
                : depth<8 ? 0.15F+(0.08F-0.15F)*(depth-4)/4 : 0.08F;
        Vec3 down = getFogDownColor(world, partial, cel);
        Vec3 rawLayer = getFogLayerColor(world, partial, cel);
        Vec3 rawBorder = getFogBorderColor(world, partial, cel);
        scratchAnalyticBot.xCoord = down.xCoord;
        scratchAnalyticBot.yCoord = down.yCoord;
        scratchAnalyticBot.zCoord = down.zCoord;
        analyticBot = scratchAnalyticBot;
        analyticTop = mix(scratchAnalyticTop, down, rawLayer, 0.48F);
        analyticMid = mix(scratchAnalyticMid, down, rawBorder, 0.08F);
        if (mc.gameSettings.anaglyph) {
            analyticBot = applyAnaglyphAdjustment(analyticBot);
            analyticTop = applyAnaglyphAdjustment(analyticTop);
            analyticMid = applyAnaglyphAdjustment(analyticMid);
        }
        if (depth >= 0 && depth < 8) {
            // Keep the ceiling core just gently brighter than the interior mist so daytime
            // post-processing (positive exposure + world bloom) peaks as a soft luminous veil
            // instead of clipping solid #FFFFFF across multiple blocks.
            border = mix(scratchBorder, down, rawBorder, 0.14F);
        } else {
            border = null;
        }
        float lowerMix = 0.0F;
        if (depth >= 4 && depth < 8) {
            float u = (depth - 4.0F) * 0.25F;
            float inv = 1.0F - u;
            lowerMix = 1.0F - inv * inv;
        }
        fog=depth<=0 ? getFogUpColor(world,partial,cel)
                : depth<4 ? mix(scratchMix, getFogUpColor(world,partial,cel), border, depth/4)
                : depth<8 ? mix(scratchMix, border, down, lowerMix) : down;
        fog=applyAnaglyphAdjustment(fog);
        if (border != null && mc.gameSettings.anaglyph) {
            border = applyAnaglyphAdjustment(border);
        }
        // Keep layer continuous with fog across the [4, 8] lower roof transition so the
        // underside planes meet the horizon fog seamlessly without a sudden jump at depth 4.
        layer=depth<4 ? rawLayer : depth<8 ? fog : down;
        if (frameActive) {
            frameWorld = world;
            frameView = view;
            framePartial = partial;
        }
    }

    /** Keep the configured Mist palette independent of overworld void-fog height. The source
     * dimension owns a different void-fog factor; applying overworld's 0.03125 factor here
     * turns the white event mist black near sea level. */
    private Vec3 applyAnaglyphAdjustment(Vec3 color) {
        if (mc.gameSettings.anaglyph) {
            float red = (float) color.xCoord;
            float green = (float) color.yCoord;
            float blue = (float) color.zCoord;
            color.xCoord = (red * 30.0F + green * 59.0F + blue * 11.0F) / 100.0F;
            color.yCoord = (red * 30.0F + green * 70.0F) / 100.0F;
            color.zCoord = (red * 30.0F + blue * 70.0F) / 100.0F;
        }
        return color;
    }

    private static Vec3 mix(Vec3 out, Vec3 a, Vec3 b, float t) {
        out.xCoord = a.xCoord + (b.xCoord - a.xCoord) * t;
        out.yCoord = a.yCoord + (b.yCoord - a.yCoord) * t;
        out.zCoord = a.zCoord + (b.zCoord - a.zCoord) * t;
        return out;
    }

    private float getNightVisionBrightness(EntityLivingBase entity, float partial) {
        PotionEffect effect = entity.getActivePotionEffect(Potion.nightVision);
        if (effect == null) return 1.0F;
        int duration=effect.getDuration();
        return duration>200 ? 1 : 0.7F+MathHelper.sin((duration-partial)*(float)Math.PI*0.2F)*0.3F;
    }

    private boolean hasNightVision(EntityLivingBase entity) {
        return entity.isPotionActive(Potion.nightVision)
                || entity instanceof EntityPlayer
                && TAUtils.hasInnateNightVision((EntityPlayer) entity);
    }

    private Vec3 getFogUpColor(World world, float partialTicks, float cel) {
        float thunder;
        EntityLivingBase entity = mc.renderViewEntity;
        float d = 0.25f + 0.75f * (float)mc.gameSettings.renderDistanceChunks / 32.0f;
        d = 1.0f - (float)Math.pow(d, 0.25);
        Vec3 vec3d = world.getSkyColor(entity, partialTicks);
        float f1 = (float)vec3d.xCoord;
        float f2 = (float)vec3d.yCoord;
        float f3 = (float)vec3d.zCoord;
        float r = 0.627451f;
        float g = 0.8235294f;
        float b = 0.8235294f;
        r *= cel * 0.82f + 0.18f;
        g *= cel * 0.79f + 0.21f;
        b *= cel * 0.81f + 0.19f;
        if (mc.gameSettings.renderDistanceChunks >= 4) {
            float[] afloat;
            double d0 = MathHelper.sin((float)world.getCelestialAngleRadians(partialTicks)) > 0.0f ? -1.0 : 1.0;
            scratchSun.xCoord = d0;
            scratchSun.yCoord = 0.0;
            scratchSun.zCoord = 0.0;
            float f = (float)entity.getLook(partialTicks).dotProduct(scratchSun);
            if (f < 0.0f) {
                f = 0.0f;
            }
            if (f > 0.0f && (afloat = world.provider.calcSunriseSunsetColors(world.getCelestialAngle(partialTicks), partialTicks)) != null) {
                r = r * (1.0f - (f *= afloat[3])) + afloat[0] * f;
                g = g * (1.0f - f) + afloat[1] * f;
                b = b * (1.0f - f) + afloat[2] * f;
            }
        }
        r += (f1 - r) * d;
        g += (f2 - g) * d;
        b += (f3 - b) * d;
        float rain = world.getRainStrength(partialTicks);
        if (rain > 0.0f) {
            float f4 = 1.0f - rain * 0.4f;
            float f5 = 1.0f - rain * 0.38f;
            r *= f4;
            g *= f4;
            b *= f5;
        }
        if ((thunder = world.getWeightedThunderStrength(partialTicks)) > 0.0f) {
            float f6 = 1.0f - thunder * 0.58f;
            float f7 = 1.0f - thunder * 0.56f;
            r *= f6;
            g *= f6;
            b *= f7;
        }
        r *= 0.75f + 0.25f * this.roof;
        g *= 0.8f + 0.2f * this.roof;
        b *= 0.85f + 0.15f * this.roof;
        if (entity instanceof EntityLivingBase && this.hasNightVision((EntityLivingBase) entity)) {
            float f8 = this.getNightVisionBrightness((EntityLivingBase)entity, partialTicks);
            float f9 = 1.0f / r;
            if (f9 > 1.0f / g) {
                f9 = 1.0f / g;
            }
            if (f9 > 1.0f / b) {
                f9 = 1.0f / b;
            }
            r = r * (1.0f - f8 * 0.5f) + r * f9 * f8 * 0.5f;
            g = g * (1.0f - f8 * 0.4f) + g * f9 * f8 * 0.4f;
            b = b * (1.0f - f8 * 0.65f) + b * f9 * f8 * 0.65f;
        }
        scratchUp.xCoord = r;
        scratchUp.yCoord = g;
        scratchUp.zCoord = b;
        return scratchUp;
    }

    private Vec3 getFogBorderColor(World world, float partialTicks, float cel) {
        float thunder;
        float r = 1.0f;
        float g = 1.0f;
        float b = 1.0f;
        r *= cel * 0.62f + 0.38f;
        g *= cel * 0.59f + 0.41f;
        b *= cel * 0.56f + 0.44f;
        float rain = world.getRainStrength(partialTicks);
        if (rain > 0.0f) {
            float f4 = 1.0f - rain * 0.45f * cel;
            float f5 = 1.0f - rain * 0.38f * cel;
            r *= f4;
            g *= f5;
            b *= f5;
        }
        if ((thunder = world.getWeightedThunderStrength(partialTicks)) > 0.0f) {
            float f6 = 1.0f - thunder * 0.48f * cel;
            float f7 = 1.0f - thunder * 0.42f * cel;
            float f8 = 1.0f - thunder * 0.39f * cel;
            r *= f6;
            g *= f7;
            b *= f8;
        }
        r = r * this.roof + 0.5f * (1.0f - this.roof);
        g = g * this.roof + 0.6f * (1.0f - this.roof);
        b = b * this.roof + 0.7f * (1.0f - this.roof);
        EntityLivingBase entity = mc.renderViewEntity;
        if (entity instanceof EntityLivingBase && this.hasNightVision((EntityLivingBase) entity)) {
            float f8 = this.getNightVisionBrightness((EntityLivingBase)entity, partialTicks);
            float f9 = 1.0f / r;
            if (f9 > 1.0f / g) {
                f9 = 1.0f / g;
            }
            if (f9 > 1.0f / b) {
                f9 = 1.0f / b;
            }
            r = r * (1.0f - f8) + r * f9 * f8;
            g = g * (1.0f - f8 * 0.95f) + g * f9 * f8 * 0.95f;
            b = b * (1.0f - f8) + b * f9 * f8;
        }
        scratchBorder.xCoord = r;
        scratchBorder.yCoord = g;
        scratchBorder.zCoord = b;
        return scratchBorder;
    }

    private Vec3 getFogDownColor(World world, float partialTicks, float cel) {
        float thunder;
        float r = 0.63f;
        float g = 0.7f;
        float b = 0.67f;
        r *= cel * 0.75f + 0.25f;
        g *= cel * 0.7f + 0.3f;
        b *= cel * 0.65f + 0.35f;
        float rain = world.getRainStrength(partialTicks);
        if (rain > 0.0f) {
            float f4 = 1.0f - rain * 0.4f * cel;
            float f5 = 1.0f - rain * 0.35f * cel;
            r *= f4;
            g *= f5;
            b *= f5;
        }
        if ((thunder = world.getWeightedThunderStrength(partialTicks)) > 0.0f) {
            float f6 = 1.0f - thunder * 0.5f * cel;
            float f7 = 1.0f - thunder * 0.45f * cel;
            float f8 = 1.0f - thunder * 0.4f * cel;
            r *= f6;
            g *= f7;
            b *= f8;
        }
        if (world.lastLightningBolt > 0) {
            float f10 = (float)world.lastLightningBolt - partialTicks;
            if (f10 > 1.0f) {
                f10 = 1.0f;
            }
            r = r * (1.0f - (f10 *= 0.25f)) + 0.8f * f10;
            g = g * (1.0f - f10) + 0.8f * f10;
            b = b * (1.0f - f10) + 1.0f * f10;
        }
        r = r * this.roof + 0.1f * (1.0f - this.roof);
        g = g * this.roof + 0.12f * (1.0f - this.roof);
        b = b * this.roof + 0.15f * (1.0f - this.roof);
        EntityLivingBase entity = mc.renderViewEntity;
        if (entity instanceof EntityLivingBase && this.hasNightVision((EntityLivingBase) entity)) {
            float f8 = this.getNightVisionBrightness((EntityLivingBase)entity, partialTicks);
            float f9 = 1.0f / r;
            if (f9 > 1.0f / g) {
                f9 = 1.0f / g;
            }
            if (f9 > 1.0f / b) {
                f9 = 1.0f / b;
            }
            r = r * (1.0f - f8 * (0.85f + 0.1f * this.roof)) + r * f9 * f8 * (0.85f + 0.1f * this.roof);
            g = g * (1.0f - f8 * 0.85f) + g * f9 * f8 * 0.85f;
            b = b * (1.0f - f8 * (1.0f - 0.1f * this.roof)) + b * f9 * f8 * (1.0f - 0.1f * this.roof);
        }
        scratchDown.xCoord = r;
        scratchDown.yCoord = g;
        scratchDown.zCoord = b;
        return scratchDown;
    }

    private Vec3 getFogLayerColor(World world, float partialTicks, float cel) {
        float f9;
        float f8;
        float thunder;
        float r = 1.0f;
        float g = 1.0f;
        float b = 1.0f;
        r *= cel * 0.85f + 0.15f;
        g *= cel * 0.82f + 0.18f;
        b *= cel * 0.8f + 0.2f;
        float rain = world.getRainStrength(partialTicks);
        if (rain > 0.0f) {
            float f4 = 1.0f - rain * 0.4f * cel;
            float f5 = 1.0f - rain * 0.38f * cel;
            float f6 = 1.0f - rain * 0.35f * cel;
            r *= f4;
            g *= f5;
            b *= f6;
        }
        if ((thunder = world.getWeightedThunderStrength(partialTicks)) > 0.0f) {
            float f7 = 1.0f - thunder * 0.55f * cel;
            f8 = 1.0f - thunder * 0.5f * cel;
            f9 = 1.0f - thunder * 0.45f * cel;
            r *= f7;
            g *= f8;
            b *= f9;
        }
        r *= 0.75f + 0.25f * this.roof;
        g *= 0.8f + 0.2f * this.roof;
        b *= 0.85f + 0.15f * this.roof;
        EntityLivingBase entity = mc.renderViewEntity;
        if (entity instanceof EntityLivingBase && this.hasNightVision((EntityLivingBase) entity)) {
            f8 = this.getNightVisionBrightness((EntityLivingBase)entity, partialTicks);
            f9 = 1.0f / r;
            if (f9 > 1.0f / g) {
                f9 = 1.0f / g;
            }
            if (f9 > 1.0f / b) {
                f9 = 1.0f / b;
            }
            r = r * (1.0f - f8) + r * f9 * f8;
            g = g * (1.0f - f8) + g * f9 * f8;
            b = b * (1.0f - f8) + b * f9 * f8;
        }
        scratchLayer.xCoord = r;
        scratchLayer.yCoord = g;
        scratchLayer.zCoord = b;
        return scratchLayer;
    }

}
