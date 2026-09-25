package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(value=Side.CLIENT)
public class LaserBoltRenderer {
    private static final float CORE_R = 0.1f;
    private static final float CORE_G = 0.95f;
    private static final float CORE_B = 0.3f;
    private static final float CORE_A = 0.9f;

    public void render(Vec3 start, Vec3 end, float size) {
        this.render(start.xCoord, start.yCoord, start.zCoord, end.xCoord, end.yCoord, end.zCoord, size);
    }

    /**
     * Primitive-coordinate overload for entity renderers. Avoids temporary Vec3 objects on every laser frame.
     */
    public void render(double startX, double startY, double startZ,
            double endX, double endY, double endZ, float size) {
        Tessellator tess = Tessellator.instance;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glDisable((int)3553);
            GL11.glDisable((int)2896);
            GL11.glEnable((int)3042);
            GL11.glBlendFunc((int)770, (int)1);
            GL11.glDepthMask((boolean)false);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0f, 0.0f);
            this.renderBeam(tess, startX, startY, startZ, endX, endY, endZ, size, CORE_R, CORE_G, CORE_B, CORE_A);
            this.renderBeam(tess, startX, startY, startZ, endX, endY, endZ, size * 0.4f, 0.8f, 1.0f, 0.9f, 0.95f);
        } finally {
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.synchronizeCurrentBinding();
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    private void renderBeam(Tessellator tess,
            double startX, double startY, double startZ,
            double endX, double endY, double endZ,
            float size, float r, float g, float b, float a) {
        double diffX = endX - startX;
        double diffY = endY - startY;
        double diffZ = endZ - startZ;
        double len = Math.sqrt(diffX * diffX + diffY * diffY + diffZ * diffZ);
        int segs = Math.max(4, (int) (len * 3.0));

        // The beam cross-section is constant along a straight bolt. Build it once,
        // then emit every segment into one tessellator batch. The old path opened
        // and drew four quads per segment and allocated several Vec3/list/array
        // objects for each segment.
        double rightX = (diffY - diffZ) * 0.5D;
        double rightY = (diffZ - diffX) * 0.5D;
        double rightZ = (diffX - diffY) * 0.5D;
        double rightLength = Math.sqrt(rightX * rightX + rightY * rightY + rightZ * rightZ);
        if (rightLength < 1.0E-10D) {
            rightX = 0.0D;
            rightY = size;
            rightZ = 0.0D;
        } else {
            double rightScale = size / rightLength;
            rightX *= rightScale;
            rightY *= rightScale;
            rightZ *= rightScale;
        }

        double backX = diffY * rightZ - diffZ * rightY;
        double backY = diffZ * rightX - diffX * rightZ;
        double backZ = diffX * rightY - diffY * rightX;
        double backLength = Math.sqrt(backX * backX + backY * backY + backZ * backZ);
        if (backLength < 1.0E-10D) {
            backX = 0.0D;
            backY = size;
            backZ = 0.0D;
        } else {
            double backScale = size / backLength;
            backX *= backScale;
            backY *= backScale;
            backZ *= backScale;
        }

        double rightSplitX = rightX * 0.5D;
        double rightSplitY = rightY * 0.5D;
        double rightSplitZ = rightZ * 0.5D;

        double startRightX = startX + rightX;
        double startRightY = startY + rightY;
        double startRightZ = startZ + rightZ;
        double startBackX = startX + rightSplitX + backX;
        double startBackY = startY + rightSplitY + backY;
        double startBackZ = startZ + rightSplitZ + backZ;
        double previousRightX = startRightX;
        double previousRightY = startRightY;
        double previousRightZ = startRightZ;
        double previousBackX = startBackX;
        double previousBackY = startBackY;
        double previousBackZ = startBackZ;

        tess.startDrawingQuads();
        tess.setColorRGBA_F(r, g, b, a);
        for (int i = 0; i < segs; ++i) {
            double t0 = (double) i / (double) segs;
            double t1 = (double) (i + 1) / (double) segs;
            double sx = startX + diffX * t0;
            double sy = startY + diffY * t0;
            double sz = startZ + diffZ * t0;
            double ex = startX + diffX * t1;
            double ey = startY + diffY * t1;
            double ez = startZ + diffZ * t1;
            double endRightX = ex + rightX;
            double endRightY = ey + rightY;
            double endRightZ = ez + rightZ;
            double endBackX = ex + rightSplitX + backX;
            double endBackY = ey + rightSplitY + backY;
            double endBackZ = ez + rightSplitZ + backZ;

            addQuad(tess, sx, sy, sz, ex, ey, ez,
                    endRightX, endRightY, endRightZ,
                    previousRightX, previousRightY, previousRightZ);
            addQuad(tess, previousRightX, previousRightY, previousRightZ,
                    endRightX, endRightY, endRightZ, ex, ey, ez, sx, sy, sz);
            addQuad(tess, previousRightX, previousRightY, previousRightZ,
                    endRightX, endRightY, endRightZ,
                    endBackX, endBackY, endBackZ,
                    previousBackX, previousBackY, previousBackZ);
            addQuad(tess, previousBackX, previousBackY, previousBackZ,
                    endBackX, endBackY, endBackZ,
                    endRightX, endRightY, endRightZ,
                    previousRightX, previousRightY, previousRightZ);

            previousRightX = endRightX;
            previousRightY = endRightY;
            previousRightZ = endRightZ;
            previousBackX = endBackX;
            previousBackY = endBackY;
            previousBackZ = endBackZ;
        }
        tess.draw();
    }

    private static void addQuad(Tessellator tess,
                                double x0, double y0, double z0,
                                double x1, double y1, double z1,
                                double x2, double y2, double z2,
                                double x3, double y3, double z3) {
        tess.addVertex(x0, y0, z0);
        tess.addVertex(x1, y1, z1);
        tess.addVertex(x2, y2, z2);
        tess.addVertex(x3, y3, z3);
    }

}
