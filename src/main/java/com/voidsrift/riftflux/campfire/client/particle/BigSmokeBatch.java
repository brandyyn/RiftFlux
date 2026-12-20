package com.voidsrift.riftflux.campfire.client.particle;

import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

import org.lwjgl.opengl.GL11;

import com.voidsrift.riftflux.campfire.client.ClientProxy;
import com.voidsrift.riftflux.campfire.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

/**
 * Draws runs of consecutive big smoke particles of the same colour with one texture bind and one draw call instead of one of
 * each per particle. The 12 smoke textures are copied into one vertical strip on every resource reload; if a resource
 * pack gives them different sizes, the strip is not built and every particle keeps the per-particle path.
 * <p>
 * Flush at colour changes, before other lit particles, and at the end of the lit layer.
 */
public class BigSmokeBatch implements IResourceManagerReloadListener
{

    public static final BigSmokeBatch INSTANCE = new BigSmokeBatch();

    private static final ResourceLocation STRIP = new ResourceLocation(Reference.MODID, "big_smoke_strip");
    private static final int BRIGHTNESS = 15 << 20 | 14 << 4;
    /** x, y, z, u, v for 4 vertices, then r, g, b, a. */
    private static final int STRIDE = 24;

    private static boolean available;
    private static boolean active;
    private static float[] data = new float[STRIDE * 64];
    private static int count;
    /** Secondary colour of the current run (coloured smoke), or none. A run never mixes colours. */
    private static boolean runColored;
    private static float runRed, runGreen, runBlue;

    private BigSmokeBatch()
    {
    }

    public static boolean active()
    {
        return active;
    }

    public static void begin()
    {
        count = 0;
        active = available;
    }

    public static void end()
    {
        try
        {
            flush();
        }
        finally
        {
            active = false;
            count = 0;
        }
    }

    public static void add(int texIndex, float[] vertices, float red, float green, float blue, float alpha, boolean colored)
    {
        if (count > 0 && (colored != runColored || colored && (red != runRed || green != runGreen || blue != runBlue)))
            flush();
        runColored = colored;
        runRed = red;
        runGreen = green;
        runBlue = blue;
        int base = count * STRIDE;
        if (base + STRIDE > data.length)
        {
            float[] grown = new float[data.length * 2];
            System.arraycopy(data, 0, grown, 0, base);
            data = grown;
        }
        float v0 = (float) texIndex / EntityBigSmokeFX.TEXTURE_COUNT;
        float vScale = 1.0F / EntityBigSmokeFX.TEXTURE_COUNT;
        for (int i = 0; i < 4; i++)
        {
            int src = i * 5;
            int dst = base + i * 5;
            data[dst] = vertices[src];
            data[dst + 1] = vertices[src + 1];
            data[dst + 2] = vertices[src + 2];
            data[dst + 3] = vertices[src + 3];
            data[dst + 4] = v0 + vertices[src + 4] * vScale;
        }
        data[base + 20] = red;
        data[base + 21] = green;
        data[base + 22] = blue;
        data[base + 23] = alpha;
        count++;
    }

    public static void flush()
    {
        if (count == 0)
            return;

        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
        Minecraft.getMinecraft().renderEngine.bindTexture(STRIP);

        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        tess.setBrightness(BRIGHTNESS);
        for (int p = 0; p < count; p++)
        {
            int base = p * STRIDE;
            tess.setColorRGBA_F(data[base + 20], data[base + 21], data[base + 22], data[base + 23]);
            for (int i = 0; i < 4; i++)
            {
                int v = base + i * 5;
                tess.addVertexWithUV(data[v], data[v + 1], data[v + 2], data[v + 3], data[v + 4]);
            }
        }
        if (runColored)
            // brightens coloured smoke by 37/255, as EntityBigSmokeFX does for colourfulSmoke
            ClientProxy.enableGLSecondaryColor(37F / 255F, runRed, runGreen, runBlue);
        tess.draw();
        count = 0;
        if (runColored)
            ClientProxy.disableGLSecondaryColor();

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(false);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
    }

    @Override
    public void onResourceManagerReload(IResourceManager manager)
    {
        available = false;
        active = false;
        count = 0;
        BufferedImage[] images = new BufferedImage[EntityBigSmokeFX.TEXTURE_COUNT];
        try
        {
            for (int i = 0; i < images.length; i++)
            {
                try (InputStream in = manager.getResource(EntityBigSmokeFX.TEXTURES[i]).getInputStream())
                {
                    images[i] = ImageIO.read(in);
                }
            }
        }
        catch (Exception e)
        {
            return;
        }
        if (images[0] == null)
            return;
        int width = images[0].getWidth();
        int height = images[0].getHeight();
        for (BufferedImage image : images)
        {
            if (image == null || image.getWidth() != width || image.getHeight() != height)
                return;
        }
        DynamicTexture strip = new DynamicTexture(width, height * images.length);
        int[] pixels = strip.getTextureData();
        for (int i = 0; i < images.length; i++)
            images[i].getRGB(0, 0, width, height, pixels, i * width * height, width);
        strip.updateDynamicTexture();
        Minecraft.getMinecraft().getTextureManager().deleteTexture(STRIP);
        Minecraft.getMinecraft().getTextureManager().loadTexture(STRIP, strip);
        available = true;
    }

}
