package rpgInventory.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * Renders an original front/back glove panel without sampling transparent
 * atlas padding on its edge faces.
 */
public final class GlovePanelRenderer extends ModelRenderer {
    private final float minX;
    private final float minY;
    private final float minZ;
    private final float maxX;
    private final float maxY;
    private final float maxZ;
    private final int textureOffsetX;
    private final int textureOffsetY;
    private final int sourceWidth;
    private final int sourceHeight;
    private final int sourceDepth;
    private final float textureWidth;
    private final float textureHeight;

    public GlovePanelRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, int width, int height, float depth, int sourceDepth) {
        this(model, textureOffsetX, textureOffsetY, x, y, z, (float)width, height, depth,
                sourceDepth, width);
    }

    public GlovePanelRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, int width, int height, float depth,
            int sourceDepth, int sourceWidth) {
        this(model, textureOffsetX, textureOffsetY, x, y, z, (float)width, height, depth,
                sourceDepth, sourceWidth);
    }

    public GlovePanelRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, float width, int height, float depth,
            int sourceDepth, int sourceWidth) {
        this(model, textureOffsetX, textureOffsetY, x, y, z, width, height, depth,
                sourceDepth, sourceWidth, height);
    }

    /**
     * Creates a panel with a texture rectangle whose height is independent
     * from the model-space height.  The tall inner gold cube uses one solid
     * gold atlas row across all of its faces instead of sampling transparent
     * rows below the authored one-pixel cube texture.
     */
    public GlovePanelRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, float width, float height, float depth,
            int sourceDepth, int sourceWidth, int sourceHeight) {
        super(model, textureOffsetX, textureOffsetY);
        this.minX = x;
        this.minY = y;
        this.minZ = z;
        this.maxX = x + width;
        this.maxY = y + height;
        this.maxZ = z + depth;
        this.textureOffsetX = textureOffsetX;
        this.textureOffsetY = textureOffsetY;
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
        this.sourceDepth = sourceDepth;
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

        float faceU0 = this.u(this.textureOffsetX + this.sourceDepth);
        float faceU1 = this.u(this.textureOffsetX + this.sourceDepth + this.sourceWidth);
        float faceV0 = this.v(this.textureOffsetY + this.sourceDepth);
        float faceV1 = this.v(this.textureOffsetY + this.sourceDepth + this.sourceHeight);
        int edgeColumn = this.sourceDepth + this.sourceWidth / 2;
        float edgeU0 = this.u(this.textureOffsetX + edgeColumn);
        float edgeU1 = this.u(this.textureOffsetX + edgeColumn + 1);
        int edgeRow = this.sourceDepth + this.sourceHeight / 2;
        float edgeV0 = this.v(this.textureOffsetY + edgeRow);
        float edgeV1 = this.v(this.textureOffsetY + edgeRow + 1);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();

        // Front and back use the same authored panel artwork.
        this.addFace(tessellator, scale, 0.0F, 0.0F, -1.0F,
                this.maxX, this.minY, this.minZ,
                this.minX, this.minY, this.minZ,
                this.minX, this.maxY, this.minZ,
                this.maxX, this.maxY, this.minZ,
                faceU0, faceV0, faceU1, faceV1);
        this.addFace(tessellator, scale, 0.0F, 0.0F, 1.0F,
                this.minX, this.minY, this.maxZ,
                this.maxX, this.minY, this.maxZ,
                this.maxX, this.maxY, this.maxZ,
                this.minX, this.maxY, this.maxZ,
                faceU0, faceV0, faceU1, faceV1);

        // Edge faces use a solid column from that same artwork.
        this.addFace(tessellator, scale, -1.0F, 0.0F, 0.0F,
                this.minX, this.minY, this.minZ,
                this.minX, this.minY, this.maxZ,
                this.minX, this.maxY, this.maxZ,
                this.minX, this.maxY, this.minZ,
                edgeU0, faceV0, edgeU1, faceV1);
        this.addFace(tessellator, scale, 1.0F, 0.0F, 0.0F,
                this.maxX, this.minY, this.maxZ,
                this.maxX, this.minY, this.minZ,
                this.maxX, this.maxY, this.minZ,
                this.maxX, this.maxY, this.maxZ,
                edgeU0, faceV0, edgeU1, faceV1);

        // Horizontal edge faces use a solid row from that artwork.
        this.addHorizontalFace(tessellator, scale, -1.0F,
                this.maxX, this.minY, this.maxZ,
                this.minX, this.minY, this.maxZ,
                this.minX, this.minY, this.minZ,
                this.maxX, this.minY, this.minZ,
                faceU0, edgeV0, faceU1, edgeV1);
        this.addHorizontalFace(tessellator, scale, 1.0F,
                this.maxX, this.maxY, this.minZ,
                this.minX, this.maxY, this.minZ,
                this.minX, this.maxY, this.maxZ,
                this.maxX, this.maxY, this.maxZ,
                faceU0, edgeV0, faceU1, edgeV1);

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

    private void addHorizontalFace(Tessellator tessellator, float scale,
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
