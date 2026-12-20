package com.voidsrift.riftflux.fairylights.client.model.lights;

import com.voidsrift.riftflux.fairylights.client.model.AdvancedModelRenderer;
import com.voidsrift.riftflux.fairylights.connection.Light;
import com.voidsrift.riftflux.fairylights.util.MathUtils;
import com.voidsrift.riftflux.fairylights.util.vectormath.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public class ModelLightMeteor extends ModelLight {
    private final AdvancedModelRenderer[] lights;

    private final AdvancedModelRenderer connector;

    private final AdvancedModelRenderer cap;

    private final AdvancedModelRenderer rodDepthMask;

    public ModelLightMeteor() {
        connector = new AdvancedModelRenderer(this, 77, 0);
        connector.addBox(-1, -0.5F, -1, 2, 2, 2, 0);
        amutachromicParts.addChild(connector);
        cap = new AdvancedModelRenderer(this, 77, 0);
        cap.addBox(-1, -25.45F + 0.05F, -1, 2, 1, 2, 0);
        amutachromicParts.addChild(cap);
        int lightCount = 12;
        lights = new AdvancedModelRenderer[lightCount];
        float rodScale = 0.8F;
        for (int i = 0; i < lightCount; i++) {
            AdvancedModelRenderer light = new AdvancedModelRenderer(this, 37, 72);
            light.addMeteorLightBox(-1, -i * 2 - 2.5F + 0.05F, -1, 2, 2, 2, i == 0 ? 0 : i == lightCount - 1 ? 1 : 2);
            light.isMeteorLightGlow = true;
            lights[i] = light;
            light.scaleX = light.scaleZ = rodScale;
            colorableParts.addChild(light);
        }
        rodDepthMask = new AdvancedModelRenderer(this);
        rodDepthMask.addBox(-1, 0, -1, 2, 24, 2, 0.45F);
        rodDepthMask.rotateAngleX = MathUtils.PI;
        rodDepthMask.scaleX = rodDepthMask.scaleZ = rodScale;
        amutachromicParts.addChild(rodDepthMask);
    }

    @Override
    public boolean hasRandomRotatation() {
        return true;
    }

    @Override
    public boolean shouldParallelCord() {
        return false;
    }

    @Override
    public void render(World world, Light light, float scale, Vector3f color, int moonlight, int sunlight, float normalBrightness, int index, float delta) {
        if (hasRandomRotatation()) {
            float randomOffset = MathUtils.modf(MathUtils.hash(index) * MathUtils.DEG_TO_RAD, MathUtils.TAU) + MathUtils.PI / 4;
            colorableParts.secondaryRotateAngleY = randomOffset;
            amutachromicParts.secondaryRotateAngleY = randomOffset;
        }
        float hue = light.getHue();
        float sat = light.getSaturation();
        float sunFloor = world.getSunBrightness(1) * 0.95F + 0.05F;
        float stage = light.getTwinkleTimePercent(delta) * 3 - 1;
        rodDepthMask.isHidden = true;
        float invLen = 1F / lights.length;

        for (int i = 0; i < lights.length; i++) {
            float t = i * invLen;
            float brightness = t - stage > 0 ? 1 - Math.abs(t - stage) * 4 : 1 - Math.abs(t - stage);
            if (brightness < 0) {
                brightness = 0;
            } else if (brightness > 1) {
                brightness = 1;
            }
            int colorRGB = Color.HSBtoRGB(hue, sat, brightness * 0.75F + 0.25F);
            float cr = ((colorRGB >> 16) & 0xFF) / 255F;
            float cg = ((colorRGB >> 8) & 0xFF) / 255F;
            float cb = (colorRGB & 0xFF) / 255F;
            GL11.glColor3f(cr, cg, cb);
            float b = Math.max(Math.max(brightness, sunFloor) * 240, sunlight);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, b, moonlight);
            GL11.glEnable(GL11.GL_LIGHTING);
            for (int n = 0; n < lights.length; n++) {
                lights[n].isHidden = i != n;
            }
            colorableParts.render(scale);
            if (i == 0 || i == lights.length - 1) {
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, sunlight, moonlight);
                float c = b / 255F;
                if (c < 0.5F) {
                    c = 0.5F;
                }
                GL11.glColor3f(c, c, c);
                connector.isHidden = i != 0;
                cap.isHidden = i == 0;
                amutachromicParts.render(scale);
                GL11.glDisable(GL11.GL_LIGHTING);
            }
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, sunlight, moonlight);
        GL11.glDisable(GL11.GL_LIGHTING);
        Minecraft.getMinecraft().entityRenderer.disableLightmap(delta);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0);
        colorableParts.isGlowing = true;
        GL11.glDepthMask(false);
        for (int i = 0; i < lights.length; i++) {
            float t = i * invLen;
            float brightness = t - stage > 0 ? 1 - Math.abs(t - stage) * 4 : 1 - Math.abs(t - stage) * 2;
            if (brightness < 0) {
                brightness = 0;
            } else if (brightness > 1) {
                brightness = 1;
            }
            int colorRGB = Color.HSBtoRGB(hue, sat, brightness * 0.75F + 0.25F);
            float cr = ((colorRGB >> 16) & 0xFF) / 255F;
            float cg = ((colorRGB >> 8) & 0xFF) / 255F;
            float cb = (colorRGB & 0xFF) / 255F;
            GL11.glColor4f(cr, cg, cb, brightness * 0.25F);
            for (int n = 0; n < lights.length; n++) {
                lights[n].isHidden = i != n;
            }
            colorableParts.render(scale);
        }
        GL11.glDepthMask(true);
        for (int i = 0; i < lights.length; i++) {
            lights[i].isHidden = false;
        }
        colorableParts.isGlowing = false;
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        Minecraft.getMinecraft().entityRenderer.enableLightmap(delta);
        GL11.glColor4f(1, 1, 1, 1);
    }
}
