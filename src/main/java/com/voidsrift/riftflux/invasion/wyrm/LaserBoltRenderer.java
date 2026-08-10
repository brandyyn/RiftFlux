package com.voidsrift.riftflux.invasion.wyrm;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class LaserBoltRenderer {
    private static final float CORE_R = 0.1f;
    private static final float CORE_G = 0.95f;
    private static final float CORE_B = 0.3f;
    private static final float CORE_A = 0.9f;

    public void render(Vec3 start, Vec3 end, float size) {
        Tessellator tess = Tessellator.instance;
        GL11.glDisable((int)3553);
        GL11.glDisable((int)2896);
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)1);
        GL11.glDepthMask((boolean)false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0f, 0.0f);
        this.renderBeam(tess, start, end, size, 0.1f, 0.95f, 0.3f, 0.9f);
        this.renderBeam(tess, start, end, size * 0.4f, 0.8f, 1.0f, 0.9f, 0.95f);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)3553);
    }

    private void renderBeam(Tessellator tess, Vec3 start, Vec3 end, float size, float r, float g, float b, float a) {
        Vec3 diff = LaserBoltRenderer.subtract(end, start);
        double len = diff.lengthVector();
        int segs = Math.max(4, (int)(len * 3.0));
        Object[] cache = null;
        for (int i = 0; i < segs; ++i) {
            double t0 = (double)i / (double)segs;
            double t1 = (double)(i + 1) / (double)segs;
            Vec3 s = LaserBoltRenderer.add(start, LaserBoltRenderer.scale(diff, t0));
            Vec3 e = LaserBoltRenderer.add(start, LaserBoltRenderer.scale(diff, t1));
            Object[] built = this.buildQuads(cache, s, e, size);
            BoltQuads bq = (BoltQuads)built[0];
            cache = (Object[])built[1];
            tess.startDrawingQuads();
            tess.setColorRGBA_F(r, g, b, a);
            int v = 0;
            while (v + 3 < bq.vecs.size()) {
                Vec3 v0 = bq.vecs.get(v);
                Vec3 v1 = bq.vecs.get(v + 1);
                Vec3 v2 = bq.vecs.get(v + 2);
                Vec3 v3 = bq.vecs.get(v + 3);
                tess.addVertex(v0.xCoord, v0.yCoord, v0.zCoord);
                tess.addVertex(v1.xCoord, v1.yCoord, v1.zCoord);
                tess.addVertex(v2.xCoord, v2.yCoord, v2.zCoord);
                tess.addVertex(v3.xCoord, v3.yCoord, v3.zCoord);
                v += 4;
            }
            tess.draw();
        }
    }

    private Object[] buildQuads(Object[] cache, Vec3 startPos, Vec3 endPos, float size) {
        Vec3 diff = LaserBoltRenderer.subtract(endPos, startPos);
        Vec3 rightAdd = LaserBoltRenderer.scale(LaserBoltRenderer.normalize(LaserBoltRenderer.cross(diff, Vec3.createVectorHelper(0.5, 0.5, 0.5))), size);
        Vec3 backAdd = LaserBoltRenderer.scale(LaserBoltRenderer.normalize(LaserBoltRenderer.cross(diff, rightAdd)), size);
        Vec3 rightSplit = LaserBoltRenderer.scale(rightAdd, 0.5);
        Vec3 s = cache != null ? (Vec3)cache[0] : startPos;
        Vec3 sRight = cache != null ? (Vec3)cache[1] : LaserBoltRenderer.add(s, rightAdd);
        Vec3 sBack = cache != null ? (Vec3)cache[2] : LaserBoltRenderer.add(LaserBoltRenderer.add(s, rightSplit), backAdd);
        Vec3 eRight = LaserBoltRenderer.add(endPos, rightAdd);
        Vec3 eBack = LaserBoltRenderer.add(LaserBoltRenderer.add(endPos, rightSplit), backAdd);
        BoltQuads bq = new BoltQuads();
        bq.addQuad(s, endPos, eRight, sRight);
        bq.addQuad(sRight, eRight, endPos, s);
        bq.addQuad(sRight, eRight, eBack, sBack);
        bq.addQuad(sBack, eBack, eRight, sRight);
        return new Object[]{bq, new Object[]{endPos, eRight, eBack}};
    }

    private static Vec3 subtract(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(a.xCoord - b.xCoord, a.yCoord - b.yCoord, a.zCoord - b.zCoord);
    }

    private static Vec3 add(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(a.xCoord + b.xCoord, a.yCoord + b.yCoord, a.zCoord + b.zCoord);
    }

    private static Vec3 scale(Vec3 v, double s) {
        return Vec3.createVectorHelper(v.xCoord * s, v.yCoord * s, v.zCoord * s);
    }

    private static Vec3 cross(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(a.yCoord * b.zCoord - a.zCoord * b.yCoord, a.zCoord * b.xCoord - a.xCoord * b.zCoord, a.xCoord * b.yCoord - a.yCoord * b.xCoord);
    }

    private static Vec3 normalize(Vec3 v) {
        double len = v.lengthVector();
        return len < 1.0E-10 ? Vec3.createVectorHelper(0.0, 1.0, 0.0) : LaserBoltRenderer.scale(v, 1.0 / len);
    }

    private static class BoltQuads {
        final List<Vec3> vecs = new ArrayList<Vec3>();

        private BoltQuads() {
        }

        void addQuad(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
            this.vecs.add(a);
            this.vecs.add(b);
            this.vecs.add(c);
            this.vecs.add(d);
        }
    }
}
