package com.voidsrift.riftflux.client;

import java.nio.ByteBuffer;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Owned, depthless linear-light blur target. Attachments change only with dimensions or format. */
final class WorldBloomFilterTarget {
    /** Only an unsupported framebuffer format may trigger the renderer's format negotiation. */
    static final class IncompleteFramebufferException extends IllegalStateException {
        IncompleteFramebufferException(int status) {
            super("World bloom filter framebuffer is incomplete: " + status);
        }
    }
    int framebuffer = -1, texture = -1;
    private int width, height, format;

    void ensure(int width, int height, int format, int pixelType) {
        if (texture > 0 && this.width == width && this.height == height && this.format == format) return;
        release();
        int previousFramebuffer = GlTextureStateCompat.drawFramebuffer();
        int previousReadFramebuffer = GlTextureStateCompat.readFramebuffer();
        int previousActiveTexture = GlTextureStateCompat.activeTexture();
        int previousTexture = GlTextureStateCompat.bindingForUnit(previousActiveTexture);
        try {
            texture = GL11.glGenTextures();
            GlTextureStateCompat.bind(texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            // Packed floating-point caches have RGB only; no bloom consumer reads their alpha.
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, format, width, height, 0,
                    format == 35898 /* R11F_G11F_B10F */ ? GL11.GL_RGB : GL11.GL_RGBA,
                    pixelType, (ByteBuffer) null);
            framebuffer = OpenGlHelper.func_153165_e();
            OpenGlHelper.func_153171_g(OpenGlHelper.field_153198_e, framebuffer);
            GL11.glReadBuffer(36064);
            GL11.glDrawBuffer(36064);
            OpenGlHelper.func_153188_a(OpenGlHelper.field_153198_e, 36064, GL11.GL_TEXTURE_2D, texture, 0);
            int status = OpenGlHelper.func_153167_i(OpenGlHelper.field_153198_e);
            if (status != 36053) {
                release();
                throw new IncompleteFramebufferException(status);
            }
            this.width = width;
            this.height = height;
            this.format = format;
        } finally {
            GlTextureStateCompat.restoreFramebuffers(previousFramebuffer, previousReadFramebuffer);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.bind(previousTexture);
        }
    }

    void release() {
        if (framebuffer > 0) OpenGlHelper.func_153174_h(framebuffer);
        if (texture > 0) GL11.glDeleteTextures(texture);
        framebuffer = texture = -1;
        width = height = format = 0;
    }
}
