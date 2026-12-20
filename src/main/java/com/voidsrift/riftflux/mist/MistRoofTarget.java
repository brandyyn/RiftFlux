package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

/** Owned half-resolution roof, composed before clouds/water with roof depth intact. */
final class MistRoofTarget {
    private final MistShader composite = new MistShader("roof_composite");
    private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
    private final IntBuffer outputs = BufferUtils.createIntBuffer(2);
    private final int[] bindings = new int[5];
    private int framebuffer, color, alpha, depth, scene, sceneDepth;
    private int width, height, halfWidth, halfHeight, draw, read, activeTexture;
    private int originX, originY;
    private boolean active;

    boolean begin() {
        // GL 3 supplies floating render targets, MRT and depth textures. Older
        // vanilla/EXT-only contexts retain the existing full-resolution route.
        if (!MistConfig.halfResolutionRoof || !GLContext.getCapabilities().OpenGL30
                || MistRoofGeometry.shaderPackInUse()) return false;
        // CopyTexSubImage cannot read a multisampled source. Keep that independent
        // framebuffer capability boundary on the original route rather than resolving
        // somebody else's MSAA or HDR shader-pack attachments here.
        if (GL11.glGetInteger(GL13.GL_SAMPLES) != 0) return false;
        viewport.clear(); GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
        int w=viewport.get(2), h=viewport.get(3);
        if (w < 2 || h < 2) return false;
        originX=viewport.get(0); originY=viewport.get(1);
        draw=GlTextureStateCompat.drawFramebuffer(); read=GlTextureStateCompat.readFramebuffer();
        activeTexture=GlTextureStateCompat.activeTexture();
        for (int i=0;i<5;i++) bindings[i]=GlTextureStateCompat.bindingForUnit(GL13.GL_TEXTURE0+i);
        active=true;
        try {
            GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
            if (width!=w || height!=h || framebuffer==0) allocate(w,h);
            // Capture the actual draw domain, which need not be Minecraft's main
            // framebuffer (post-processing owns a different world target).
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,draw);
            GlTextureStateCompat.bind(scene);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,originX,originY,w,h);
            GlTextureStateCompat.bind(sceneDepth);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,originX,originY,w,h);
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,framebuffer);
            GL11.glViewport(0,0,halfWidth,halfHeight);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL11.glColorMask(true,true,true,true);
            GL11.glDepthMask(true);
            GL11.glClearColor(0,0,0,0); GL11.glClearDepth(1);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT);
            bind(4,sceneDepth);
            GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
            return true;
        } catch (RuntimeException error) {
            end(); throw error;
        }
    }

    void uniforms(MistShader shader) {
        shader.integer("SceneDepthSampler",4);
        shader.pair("roof_size",halfWidth,halfHeight);
    }

    void compose(boolean writeDepth) {
        if (!active) return;
        GlTextureStateCompat.restoreFramebuffers(draw,read);
        GL11.glViewport(originX,originY,width,height);
        composite.bind();
        composite.integer("RoofSampler",0); composite.integer("RoofDepthSampler",1);
        composite.integer("RoofAlphaSampler",2); composite.integer("SceneSampler",3);
        composite.integer("SceneDepthSampler",4);
        composite.pair("roof_size",halfWidth,halfHeight);
        composite.pair("scene_size",width,height);
        composite.pair("viewport_origin",originX,originY);
        bind(0,color); bind(1,depth); bind(2,alpha); bind(3,scene); bind(4,sceneDepth);
        GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
        // The shader composes premultiplied RGB against the captured world and
        // writes the last layer's alpha separately, matching the caller's alpha contract.
        GL11.glDisable(GL11.GL_BLEND); GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE); GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(GL11.GL_LEQUAL); GL11.glDepthMask(writeDepth);
        Tessellator t=Tessellator.instance;
        t.startDrawingQuads();
        t.addVertex(-1,-1,0); t.addVertex(1,-1,0); t.addVertex(1,1,0); t.addVertex(-1,1,0);
        t.draw();
    }

    void end() {
        if (!active) return;
        GlTextureStateCompat.restoreFramebuffers(draw,read);
        GL11.glViewport(originX,originY,width,height);
        for (int i=0;i<5;i++) bind(i,bindings[i]);
        GlTextureStateCompat.activate(activeTexture);
        active=false;
    }

    private static void bind(int unit,int texture) {
        GlTextureStateCompat.activate(GL13.GL_TEXTURE0+unit); GlTextureStateCompat.bind(texture);
    }

    private void allocate(int w,int h) {
        deleteTargets(); width=w; height=h; halfWidth=(w+1)/2; halfHeight=(h+1)/2;
        color=texture(GL30.GL_RGBA16F,GL11.GL_RGBA,GL11.GL_FLOAT,halfWidth,halfHeight);
        alpha=texture(GL11.GL_RGBA8,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,halfWidth,halfHeight);
        depth=texture(GL14.GL_DEPTH_COMPONENT24,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,halfWidth,halfHeight);
        scene=texture(GL11.GL_RGBA8,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,w,h);
        sceneDepth=texture(GL14.GL_DEPTH_COMPONENT24,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,w,h);
        framebuffer=GL30.glGenFramebuffers(); GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,framebuffer);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,color,0);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT1,GL11.GL_TEXTURE_2D,alpha,0);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,GL11.GL_TEXTURE_2D,depth,0);
        outputs.clear(); outputs.put(GL30.GL_COLOR_ATTACHMENT0).put(GL30.GL_COLOR_ATTACHMENT1).flip();
        GL20.glDrawBuffers(outputs);
        if (GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE)
            throw new IllegalStateException("Incomplete half-resolution mist roof framebuffer");
        GlTextureStateCompat.restoreFramebuffers(draw,read);
    }

    private static int texture(int internal,int format,int type,int w,int h) {
        int texture=GL11.glGenTextures(); GlTextureStateCompat.bind(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,internal,w,h,0,format,type,(ByteBuffer)null);
        return texture;
    }

    private void deleteTargets() {
        if (framebuffer!=0) GL30.glDeleteFramebuffers(framebuffer);
        if (color!=0) GL11.glDeleteTextures(color);
        if (alpha!=0) GL11.glDeleteTextures(alpha);
        if (depth!=0) GL11.glDeleteTextures(depth);
        if (scene!=0) GL11.glDeleteTextures(scene);
        if (sceneDepth!=0) GL11.glDeleteTextures(sceneDepth);
        framebuffer=color=alpha=depth=scene=sceneDepth=0;
    }

    void release() { end(); deleteTargets(); width=height=0; composite.release(); }
}
