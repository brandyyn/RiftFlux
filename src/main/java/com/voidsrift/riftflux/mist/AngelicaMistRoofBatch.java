package com.voidsrift.riftflux.mist;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import com.gtnewhorizons.angelica.glsm.DisplayListManager;
import java.nio.FloatBuffer;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GLContext;

/** Optional typed boundary. Never loaded by vanilla/Beddium. Owns its vertex layout. */
final class AngelicaMistRoofBatch {
    private static final FloatBuffer vertices = BufferUtils.createFloatBuffer(130 * 6 * 8);
    private static final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private static final Matrix4f transform = new Matrix4f();
    private static int vao, vbo;
    private static boolean layoutConfigured;
    private static final int[] uploadedBits = new int[130 * 6 * 8];
    private static int uploadedCount = -1;

    static boolean supported() {
        return GLContext.getCapabilities().OpenGL33 && !DisplayListManager.isRecording();
    }

    static void begin() { vertices.clear(); }

    static void plane(int radius, double x, double y, double z, boolean reverse,
            float deep, float offset, float alpha) {
        // Same float positions and UVs as Tessellator, with the same quad diagonal.
        double l=MistRoofGeometry.left, r=MistRoofGeometry.right, b=MistRoofGeometry.back, f=MistRoofGeometry.front;
        float u=MistRoofGeometry.minU, v=MistRoofGeometry.minV, U=MistRoofGeometry.maxU, V=MistRoofGeometry.maxV;
        vertex(l,y,b,u,v,deep,offset,alpha);
        if (reverse) {
            vertex(r,y,b,U,v,deep,offset,alpha);
            vertex(r,y,f,U,V,deep,offset,alpha);
            vertex(l,y,b,u,v,deep,offset,alpha);
            vertex(r,y,f,U,V,deep,offset,alpha);
            vertex(l,y,f,u,V,deep,offset,alpha);
        } else {
            vertex(l,y,f,u,V,deep,offset,alpha);
            vertex(r,y,f,U,V,deep,offset,alpha);
            vertex(l,y,b,u,v,deep,offset,alpha);
            vertex(r,y,f,U,V,deep,offset,alpha);
            vertex(r,y,b,U,v,deep,offset,alpha);
        }
    }

    private static void vertex(double x,double y,double z,float u,float v,float deep,float offset,float alpha) {
        vertices.put((float)x).put((float)y).put((float)z).put(u).put(v).put(deep).put(offset).put(alpha);
    }

    static void draw(MistShader shader) {
        if (vertices.position() == 0) return;
        int previousVao = GLStateManager.getBoundVAO(), previousVbo = GLStateManager.getBoundVBO();
        transform.set(GLStateManager.getProjectionMatrix()).mul(GLStateManager.getModelViewMatrix());
        matrix.clear(); transform.get(matrix); shader.matrix(matrix);
        vertices.flip();
        try {
            if (vao == 0) vao = GLStateManager.glGenVertexArrays();
            if (vbo == 0) vbo = GLStateManager.glGenBuffers();
            GLStateManager.glBindVertexArray(vao);
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
            boolean changed = !MistConfig.cacheRoofVertexLayout || uploadedCount != vertices.remaining();
            if (!changed) for (int i=0;i<uploadedCount;i++) {
                if (uploadedBits[i] != Float.floatToRawIntBits(vertices.get(i))) { changed=true; break; }
            }
            if (changed) {
                GLStateManager.glBufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STREAM_DRAW);
                if (MistConfig.cacheRoofVertexLayout) {
                    uploadedCount = vertices.remaining();
                    for (int i=0;i<uploadedCount;i++) uploadedBits[i] = Float.floatToRawIntBits(vertices.get(i));
                } else uploadedCount = -1;
            }
            // Exact bytes are checked every draw (no stale-frame allowance). Camera
            // matrices are always uploaded above, even when geometry is identical.
            if (!MistConfig.cacheRoofVertexLayout || !layoutConfigured) {
                GLStateManager.glVertexAttribPointer(0,3,GL11.GL_FLOAT,false,32,0L);
                GLStateManager.glVertexAttribPointer(1,2,GL11.GL_FLOAT,false,32,12L);
                GLStateManager.glVertexAttribPointer(2,3,GL11.GL_FLOAT,false,32,20L);
                GLStateManager.glEnableVertexAttribArray(0);
                GLStateManager.glEnableVertexAttribArray(1);
                GLStateManager.glEnableVertexAttribArray(2);
                layoutConfigured = true;
            }
            GLStateManager.glDrawArrays(GL11.GL_TRIANGLES,0,vertices.remaining()/8);
        } finally {
            GLStateManager.glBindVertexArray(previousVao);
            GLStateManager.glBindBuffer(GL15.GL_ARRAY_BUFFER,previousVbo);
        }
    }

    static void release() {
        if (vao != 0) GLStateManager.glDeleteVertexArrays(vao);
        if (vbo != 0) GLStateManager.glDeleteBuffers(vbo);
        vao = vbo = 0;
        layoutConfigured = false;
        uploadedCount = -1;
    }
}
