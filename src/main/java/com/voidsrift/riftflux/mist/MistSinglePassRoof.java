package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

/** Opt-in ordered layer integration, without repeated colour attachment blending. */
final class MistSinglePassRoof {
    private final MistShader textured = new MistShader("roof_volume");
    private final MistShader empty = new MistShader("roof_volume", true);
    private final FloatBuffer planes = BufferUtils.createFloatBuffer(130*4);
    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer inverse = BufferUtils.createFloatBuffer(16);
    private final double[] scratch = new double[32];
    private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
    private final int[] bindings = new int[3];
    private int scene, depth, width, height, read, draw, textureUnit, count;
    private boolean active;

    boolean begin() {
        if (!MistConfig.singlePassRoof || !GLContext.getCapabilities().OpenGL30
                || MistRoofGeometry.shaderPackInUse()) return false;
        // CopyTexSubImage cannot read MSAA. Shader packs own their own projection,
        // colour formats and attachments; those retain the configured layered route.
        if (GL11.glGetInteger(GL13.GL_SAMPLES)!=0 || !MistRoofGeometry.matrices(matrix,inverse,scratch)) return false;
        viewport.clear(); GL11.glGetInteger(GL11.GL_VIEWPORT,viewport);
        int w=viewport.get(2), h=viewport.get(3);
        if (w<1 || h<1) return false;
        draw=GlTextureStateCompat.drawFramebuffer(); read=GlTextureStateCompat.readFramebuffer();
        textureUnit=GlTextureStateCompat.activeTexture();
        for (int i=0;i<3;i++) bindings[i]=GlTextureStateCompat.bindingForUnit(GL13.GL_TEXTURE0+i);
        active=true;
        try {
            GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
            if (scene==0 || width!=w || height!=h) {
                deleteTargets(); width=w; height=h;
                scene=texture(GL11.GL_RGBA8,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE);
                depth=texture(GL14.GL_DEPTH_COMPONENT24,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT);
            }
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,draw);
            GlTextureStateCompat.bind(scene);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,viewport.get(0),viewport.get(1),w,h);
            GlTextureStateCompat.bind(depth);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,viewport.get(0),viewport.get(1),w,h);
            GlTextureStateCompat.restoreFramebuffers(draw,read);
            count=0; planes.clear();
            return true;
        } catch (RuntimeException error) {
            end(); throw error;
        }
    }

    MistShader shader(boolean emptyLight) { return emptyLight ? empty : textured; }

    void plane(double y,float deep,float offset,float alpha) {
        planes.put((float)y).put(deep).put(offset).put(alpha); count++;
    }

    void draw(MistShader shader,int radius,double x,double z,boolean writeDepth) {
        if (count==0) return;
        planes.flip(); shader.planes(planes,count);
        shader.matrix(matrix); shader.inverseMatrix(inverse);
        shader.pair("roof_origin",(float)(-radius-x),(float)(-radius-z));
        shader.pair("roof_span",radius*2,radius*2);
        shader.pair("scene_size",width,height);
        shader.pair("viewport_origin",viewport.get(0),viewport.get(1));
        shader.integer("SceneSampler",1); shader.integer("SceneDepthSampler",2);
        bind(1,scene); bind(2,depth); GlTextureStateCompat.activate(GL13.GL_TEXTURE0);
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
        for (int i=0;i<3;i++) bind(i,bindings[i]);
        GlTextureStateCompat.activate(textureUnit); active=false;
    }

    private static void bind(int unit,int texture) {
        GlTextureStateCompat.activate(GL13.GL_TEXTURE0+unit); GlTextureStateCompat.bind(texture);
    }

    private int texture(int internal,int format,int type) {
        int id=GL11.glGenTextures(); GlTextureStateCompat.bind(id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,internal,width,height,0,format,type,(ByteBuffer)null);
        return id;
    }

    private void deleteTargets() {
        if (scene!=0) GL11.glDeleteTextures(scene);
        if (depth!=0) GL11.glDeleteTextures(depth);
        scene=depth=0;
    }

    void release() { end(); deleteTargets(); textured.release(); empty.release(); }
}
