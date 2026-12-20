package com.voidsrift.riftflux.mist;

import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Render-thread scratch bounds; no camera, world or entity references are retained. */
final class MistRoofGeometry {
    private static final boolean ANGELICA = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    static double left, right, back, front;
    static float minU, maxU, minV, maxV;
    private static final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private static final float[] projection = new float[16], modelView = new float[16];
    private static final double[] clip = new double[16];

    private static boolean clipReady;

    static void prepare(int radius, double x, double z) {
        clipReady = false;
        minU = minV = 0; maxU = maxV = 1;
        if (MistConfig.trimTransparentRoofGeometry) {
            // Alpha is zero at squared UV distance >= 1/5. Round outward and leave
            // a border so float interpolation cannot cut a nonzero fragment.
            float u = (float)(x + radius) / (radius * 2);
            float v = (float)(z + radius) / (radius * 2);
            minU = Math.max(0, u - 0.448F); maxU = Math.min(1, u + 0.448F);
            minV = Math.max(0, v - 0.448F); maxV = Math.min(1, v + 0.448F);
        }
        left = -radius - x + radius * 2.0 * minU;
        right = -radius - x + radius * 2.0 * maxU;
        back = -radius - z + radius * 2.0 * minV;
        front = -radius - z + radius * 2.0 * maxV;
    }

    static boolean outside(double bottom, double top) {
        return outsideBounds(left, right, bottom, top, back, front);
    }

    static boolean outsideBounds(double minX, double maxX, double bottom, double top,
            double minZ, double maxZ) {
        if (!MistConfig.cullInvisibleRoof || shaderPackInUse()) return false;
        readMatrices();
        for (int plane = 0; plane < 6; plane++) {
            boolean allOutside = true;
            int axis = plane / 2;
            double sign = (plane & 1) == 0 ? 1 : -1;
            for (int corner = 0; corner < 8; corner++) {
                double x = (float)((corner & 1) == 0 ? minX : maxX);
                double y = (float)((corner & 2) == 0 ? bottom : top);
                double z = (float)((corner & 4) == 0 ? minZ : maxZ);
                double w = clip[3]*x + clip[7]*y + clip[11]*z + clip[15];
                double a = clip[axis]*x + clip[4+axis]*y + clip[8+axis]*z + clip[12+axis];
                if (!(w + sign*a < -0.001 * (1 + Math.abs(w) + Math.abs(a)))) {
                    allOutside = false; break;
                }
            }
            if (allOutside) return true;
        }
        return false;
    }

    static boolean cameraOrigin(float[] out) {
        if (!clipReady) readMatrices();
        double c00 = modelView[0], c01 = modelView[1], c02 = modelView[2];
        double c10 = modelView[4], c11 = modelView[5], c12 = modelView[6];
        double c20 = modelView[8], c21 = modelView[9], c22 = modelView[10];
        double tx = modelView[12], ty = modelView[13], tz = modelView[14];
        double r00 = c11 * c22 - c12 * c21;
        double r01 = c12 * c20 - c10 * c22;
        double r02 = c10 * c21 - c11 * c20;
        double r10 = c21 * c02 - c22 * c01;
        double r11 = c22 * c00 - c20 * c02;
        double r12 = c20 * c01 - c21 * c00;
        double r20 = c01 * c12 - c02 * c11;
        double r21 = c02 * c10 - c00 * c12;
        double r22 = c00 * c11 - c01 * c10;
        double det = c00 * r00 + c01 * r01 + c02 * r02;
        if (!(Math.abs(det) > 1e-12)) return false;
        double invDet = -1.0 / det;
        out[0] = (float)((r00 * tx + r01 * ty + r02 * tz) * invDet);
        out[1] = (float)((r10 * tx + r11 * ty + r12 * tz) * invDet);
        out[2] = (float)((r20 * tx + r21 * ty + r22 * tz) * invDet);
        return true;
    }

    /** Returns true for standard perspective projection and writes (p[10], p[14], p[14]/p[10]). */
    static boolean projectionDepthParams(float[] out) {
        if (!clipReady) readMatrices();
        float p10 = projection[10];
        float p11 = projection[11];
        float p14 = projection[14];
        float p15 = projection[15];
        if (Math.abs(p11 + 1.0F) > 1e-4F || Math.abs(p15) > 1e-4F
                || Math.abs(p10) < 1e-5F || Math.abs(p14) < 1e-6F) {
            return false;
        }
        out[0] = p10;
        out[1] = p14;
        out[2] = p14 / p10;
        return true;
    }

    static void invalidateMatrices() {
        clipReady = false;
    }

    private static void readMatrices() {
        if (ANGELICA) AngelicaMatrices.read(projection, modelView);
        else {
            matrix.clear(); GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, matrix); matrix.get(projection);
            matrix.clear(); GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, matrix); matrix.get(modelView);
        }
        for (int col = 0; col < 4; col++) for (int row = 0; row < 4; row++) {
            double value = 0;
            for (int k = 0; k < 4; k++) value += (double)projection[k * 4 + row] * modelView[col * 4 + k];
            clip[col * 4 + row] = value;
        }
        clipReady = true;
    }

    // Caller owns reusable output/scratch buffers. Only the experimental roof needs
    // an inverse; ordinary culling retains its original double-precision product.
    static boolean matrices(FloatBuffer forward, FloatBuffer inverse, double[] scratch) {
        if (!clipReady) readMatrices();
        forward.clear(); inverse.clear();
        for (int i=0;i<16;i++) forward.put((float)clip[i]);
        forward.flip();
        for (int row=0;row<4;row++) for (int col=0;col<8;col++)
            scratch[row*8+col]=col<4 ? forward.get(col*4+row) : (col-4==row ? 1 : 0);
        for (int col=0;col<4;col++) {
            int pivot=col;
            for (int row=col+1;row<4;row++)
                if (Math.abs(scratch[row*8+col])>Math.abs(scratch[pivot*8+col])) pivot=row;
            // Singular projection cannot define a view ray (e.g. a foreign capture).
            if (!(Math.abs(scratch[pivot*8+col])>1e-20)) return false;
            for (int k=0;k<8;k++) {
                double v=scratch[col*8+k]; scratch[col*8+k]=scratch[pivot*8+k]; scratch[pivot*8+k]=v;
            }
            double divisor=scratch[col*8+col];
            for (int k=0;k<8;k++) scratch[col*8+k]/=divisor;
            for (int row=0;row<4;row++) if (row!=col) {
                double factor=scratch[row*8+col];
                for (int k=0;k<8;k++) scratch[row*8+k]-=factor*scratch[col*8+k];
            }
        }
        for (int col=0;col<4;col++) for (int row=0;row<4;row++) inverse.put((float)scratch[row*8+col+4]);
        inverse.flip(); return true;
    }

    static boolean shaderPackInUse() { return ANGELICA && AngelicaMatrices.shaderPackInUse(); }

    private static final class AngelicaMatrices {
        static boolean shaderPackInUse() {
            return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse();
        }
        static void read(float[] p, float[] m) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.getProjectionMatrix().get(p);
            com.gtnewhorizons.angelica.glsm.GLStateManager.getModelViewMatrix().get(m);
        }
    }
}
