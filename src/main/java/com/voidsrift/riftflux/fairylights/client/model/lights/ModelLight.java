package com.voidsrift.riftflux.fairylights.client.model.lights;

import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.client.model.AdvancedModelRenderer;
import com.voidsrift.riftflux.fairylights.client.model.RotationOrder;
import com.voidsrift.riftflux.fairylights.client.renderer.ConnectionRenderer;
import com.voidsrift.riftflux.fairylights.connection.Light;
import com.voidsrift.riftflux.fairylights.util.MathUtils;
import com.voidsrift.riftflux.fairylights.util.vectormath.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public abstract class ModelLight extends ModelBase {
    protected AdvancedModelRenderer colorableParts;

    // amutachromic [A - without] + [MUT - change] + [CHROM - color]
    protected AdvancedModelRenderer amutachromicParts;

    public ModelLight() {
        textureWidth = ConnectionRenderer.TEXTURE_WIDTH;
        textureHeight = ConnectionRenderer.TEXTURE_HEIGHT;
        colorableParts = new AdvancedModelRenderer(this);
        colorableParts.setRotationOrder(RotationOrder.YXZ);
        amutachromicParts = new AdvancedModelRenderer(this);
        amutachromicParts.setRotationOrder(RotationOrder.YXZ);
    }

    public boolean shouldParallelCord() {
        return true;
    }

    public boolean hasRandomRotatation() {
        return false;
    }

    public void setRotationAngles(float x, float y, float z) {
        colorableParts.rotateAngleX = x;
        colorableParts.rotateAngleY = y;
        colorableParts.rotateAngleZ = z;
        amutachromicParts.rotateAngleX = x;
        amutachromicParts.rotateAngleY = y;
        amutachromicParts.rotateAngleZ = z;
    }

    public void setOffsets(float x, float y, float z) {
        colorableParts.offsetX = x;
        colorableParts.offsetY = y;
        colorableParts.offsetZ = z;
        amutachromicParts.offsetX = x;
        amutachromicParts.offsetY = y;
        amutachromicParts.offsetZ = z;
    }

    public void setAfts(float x, float y, float z) {
        colorableParts.aftMoveX = x;
        colorableParts.aftMoveY = y;
        colorableParts.aftMoveZ = z;
        amutachromicParts.aftMoveX = x;
        amutachromicParts.aftMoveY = y;
        amutachromicParts.aftMoveZ = z;
    }

    public void setScale(float scale) {
        setScales(scale, scale, scale);
    }

    public void setScales(float x, float y, float z) {
        colorableParts.scaleX = x;
        colorableParts.scaleY = y;
        colorableParts.scaleZ = z;
        amutachromicParts.scaleX = x;
        amutachromicParts.scaleY = y;
        amutachromicParts.scaleZ = z;
    }

    public void render(World world, Light light, float scale, Vector3f color, int moonlight, int sunlight, float brightness, int index, float delta) {
        if (hasRandomRotatation()) {
            float randomOffset = MathUtils.modf(MathUtils.hash(index) * MathUtils.DEG_TO_RAD, MathUtils.TAU) + MathUtils.PI / 4;
            colorableParts.secondaryRotateAngleY = randomOffset;
            amutachromicParts.secondaryRotateAngleY = randomOffset;
        }
        float hue = light.getHue();
        float sat = light.getSaturation();
        int colorRGB = Color.HSBtoRGB(hue, sat, brightness * 0.75F + 0.25F);
        float cr = ((colorRGB >> 16) & 0xFF) / 255F;
        float cg = ((colorRGB >> 8) & 0xFF) / 255F;
        float cb = (colorRGB & 0xFF) / 255F;
        GL11.glColor3f(cr, cg, cb);
        float b = Math.max(Math.max(brightness, world.getSunBrightness(1) * 0.95F + 0.05F) * 240, sunlight);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, b, moonlight);
        GL11.glEnable(GL11.GL_LIGHTING);
        colorableParts.render(scale);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, sunlight, moonlight);
        float c = b / 255F;
        if (c < 0.5F) {
            c = 0.5F;
        }
        GL11.glColor3f(c, c, c);
        amutachromicParts.render(scale);
        GL11.glDisable(GL11.GL_LIGHTING);
        // Assume that the shaderpack that is installed adds a glow to light sources
        // so this 'glow' should be disabled
        if (!FairyLights.isShadersModInstalled) {
            float glowSat = sat > 0F ? brightness : 0F;
            float glowVal = sat > 0F ? 1F : light.getColorBrightness();
            colorRGB = Color.HSBtoRGB(hue, glowSat, glowVal);
            cr = ((colorRGB >> 16) & 0xFF) / 255F;
            cg = ((colorRGB >> 8) & 0xFF) / 255F;
            cb = (colorRGB & 0xFF) / 255F;
            Minecraft.getMinecraft().entityRenderer.disableLightmap(delta);
            GL11.glAlphaFunc(GL11.GL_ALWAYS, 0);
            GL11.glColor4f(cr, cg, cb, brightness * 0.15F + 0.1F);
            colorableParts.isGlowing = true;
            colorableParts.render(scale);
            colorableParts.isGlowing = false;
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            Minecraft.getMinecraft().entityRenderer.enableLightmap(delta);
        }
    }
}
