package rpgInventory.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * Renders a side copy of one of the glove's front panels.
 *
 * A normal ModelBox derives its UV layout from the side box dimensions.  A
 * rotated glove panel has the opposite dimensions, so that derived layout
 * points several faces at transparent atlas padding.  This renderer keeps the
 * rotated panel's six original UV rectangles instead.
 */
public final class GloveSideRenderer extends ModelRenderer {
    private final float minX;
    private final float minY;
    private final float minZ;
    private final float maxX;
    private final float maxY;
    private final float maxZ;
    private final int textureOffsetX;
    private final int textureOffsetY;
    private final float textureWidth;
    private final float textureHeight;

    public GloveSideRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, int height) {
        this(model, textureOffsetX, textureOffsetY, x, y, z, 1.0f, height, 4.0f);
    }

    public GloveSideRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, int height, float depth) {
        this(model, textureOffsetX, textureOffsetY, x, y, z, 1.0f, height, depth);
    }

    public GloveSideRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, float width, float height, float depth) {
        super(model, textureOffsetX, textureOffsetY);
        this.minX = x;
        this.minY = y;
        this.minZ = z;
        this.maxX = x + width;
        this.maxY = y + height;
        this.maxZ = z + depth;
        this.textureOffsetX = textureOffsetX;
        this.textureOffsetY = textureOffsetY;
        this.textureWidth = model.textureWidth;
        this.textureHeight = model.textureHeight;
    }

    @Override
    public void render(float scale) {
        if (this.isHidden || !this.showModel) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale,
                this.rotationPointZ * scale);
        if (this.rotateAngleZ != 0.0F) {
            GL11.glRotatef(this.rotateAngleZ * 57.295776F, 0.0F, 0.0F, 1.0F);
        }
        if (this.rotateAngleY != 0.0F) {
            GL11.glRotatef(this.rotateAngleY * 57.295776F, 0.0F, 1.0F, 0.0F);
        }
        if (this.rotateAngleX != 0.0F) {
            GL11.glRotatef(this.rotateAngleX * 57.295776F, 1.0F, 0.0F, 0.0F);
        }

        float frontU0 = this.u(this.textureOffsetX + 1);
        float frontU1 = this.u(this.textureOffsetX + 5);
        float backU0 = this.u(this.textureOffsetX + 6);
        float backU1 = this.u(this.textureOffsetX + 10);
        // Keep the narrow edge faces on a real column of the front artwork.
        // The original one-pixel side strips are transparent for some bands.
        float edgeU0 = this.u(this.textureOffsetX + 3);
        float edgeU1 = this.u(this.textureOffsetX + 4);
        float faceV0 = this.v(this.textureOffsetY + 1);
        float faceV1 = this.v(this.textureOffsetY + (int)(this.maxY - this.minY) + 1);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();

        // The side's -X face is the source panel's front face.
        this.addFace(tessellator, scale, -1.0F, 0.0F, 0.0F,
                this.minX, this.minY, this.minZ,
                this.minX, this.minY, this.maxZ,
                this.minX, this.maxY, this.maxZ,
                this.minX, this.maxY, this.minZ,
                frontU0, faceV0, frontU1, faceV1);

        // The side's +X face is the source panel's back face.
        this.addFace(tessellator, scale, 1.0F, 0.0F, 0.0F,
                this.maxX, this.minY, this.maxZ,
                this.maxX, this.minY, this.minZ,
                this.maxX, this.maxY, this.minZ,
                this.maxX, this.maxY, this.maxZ,
                backU0, faceV0, backU1, faceV1);

        // The two Z caps use a solid column from the source front artwork.
        this.addFace(tessellator, scale, 0.0F, 0.0F, -1.0F,
                this.maxX, this.minY, this.minZ,
                this.minX, this.minY, this.minZ,
                this.minX, this.maxY, this.minZ,
                this.maxX, this.maxY, this.minZ,
                edgeU0, faceV0, edgeU1, faceV1);
        this.addFace(tessellator, scale, 0.0F, 0.0F, 1.0F,
                this.minX, this.minY, this.maxZ,
                this.maxX, this.minY, this.maxZ,
                this.maxX, this.maxY, this.maxZ,
                this.minX, this.maxY, this.maxZ,
                edgeU0, faceV0, edgeU1, faceV1);

        // Use one authored front-art row on each horizontal edge face.
        float edgeV0 = faceV0;
        float edgeV1 = this.v(this.textureOffsetY + 2);
        this.addRotatedHorizontalFace(tessellator, scale, -1.0F,
                this.maxX, this.minY, this.maxZ,
                this.minX, this.minY, this.maxZ,
                this.minX, this.minY, this.minZ,
                this.maxX, this.minY, this.minZ,
                frontU0, edgeV0, frontU1, edgeV1);
        this.addRotatedHorizontalFace(tessellator, scale, 1.0F,
                this.maxX, this.maxY, this.minZ,
                this.minX, this.maxY, this.minZ,
                this.minX, this.maxY, this.maxZ,
                this.maxX, this.maxY, this.maxZ,
                frontU0, edgeV0, frontU1, edgeV1);

        tessellator.draw();
        GL11.glPopMatrix();
    }

    private float u(int pixel) {
        return pixel / this.textureWidth;
    }

    private float v(int pixel) {
        return pixel / this.textureHeight;
    }

    private void addFace(Tessellator tessellator, float scale,
            float normalX, float normalY, float normalZ,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float v0, float u1, float v1) {
        tessellator.setNormal(normalX, normalY, normalZ);
        tessellator.addVertexWithUV(x0 * scale, y0 * scale, z0 * scale, u1, v0);
        tessellator.addVertexWithUV(x1 * scale, y1 * scale, z1 * scale, u0, v0);
        tessellator.addVertexWithUV(x2 * scale, y2 * scale, z2 * scale, u0, v1);
        tessellator.addVertexWithUV(x3 * scale, y3 * scale, z3 * scale, u1, v1);
    }

    private void addRotatedHorizontalFace(Tessellator tessellator, float scale,
            float normalY,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float v0, float u1, float v1) {
        tessellator.setNormal(0.0F, normalY, 0.0F);
        tessellator.addVertexWithUV(x0 * scale, y0 * scale, z0 * scale, u1, v1);
        tessellator.addVertexWithUV(x1 * scale, y1 * scale, z1 * scale, u1, v0);
        tessellator.addVertexWithUV(x2 * scale, y2 * scale, z2 * scale, u0, v0);
        tessellator.addVertexWithUV(x3 * scale, y3 * scale, z3 * scale, u0, v1);
    }
}
