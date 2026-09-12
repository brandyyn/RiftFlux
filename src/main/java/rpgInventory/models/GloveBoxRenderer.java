package rpgInventory.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * Solid glove cuboid whose six faces all use the authored front-face UVs.
 *
 * ModelBox derives UVs for its thin side faces from atlas strips beside the
 * authored rectangle.  RPGInventory's glove textures use those strips for
 * transparent/white padding, which becomes a bright slab when a box is
 * turned onto a glove side.  This renderer keeps the same cuboid geometry,
 * but maps every face to the intended glove artwork instead.
 */
public final class GloveBoxRenderer extends ModelRenderer {
    private final float minX;
    private final float minY;
    private final float minZ;
    private final float maxX;
    private final float maxY;
    private final float maxZ;
    private final double u0;
    private final double v0;
    private final double u1;
    private final double v1;

    public GloveBoxRenderer(ModelBase model, int textureOffsetX, int textureOffsetY,
            float x, float y, float z, int width, int height, int depth) {
        super(model, textureOffsetX, textureOffsetY);
        this.minX = x;
        this.minY = y;
        this.minZ = z;
        this.maxX = x + width;
        this.maxY = y + height;
        this.maxZ = z + depth;

        // ModelBox's front quad starts after its depth-wide atlas strip.
        // Keep that exact rectangle, then reuse it on every cuboid face.
        float textureWidth = model.textureWidth;
        float textureHeight = model.textureHeight;
        this.u0 = (textureOffsetX + depth) / textureWidth;
        this.v0 = (textureOffsetY + depth) / textureHeight;
        this.u1 = (textureOffsetX + depth + width) / textureWidth;
        this.v1 = (textureOffsetY + depth + height) / textureHeight;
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

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();

        // Front (+ authored glove artwork direction).
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        addFace(tessellator, scale,
                this.maxX, this.minY, this.minZ,
                this.minX, this.minY, this.minZ,
                this.minX, this.maxY, this.minZ,
                this.maxX, this.maxY, this.minZ);

        // Back.
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        addFace(tessellator, scale,
                this.minX, this.minY, this.maxZ,
                this.maxX, this.minY, this.maxZ,
                this.maxX, this.maxY, this.maxZ,
                this.minX, this.maxY, this.maxZ);

        // Left.
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        addFace(tessellator, scale,
                this.minX, this.minY, this.minZ,
                this.minX, this.minY, this.maxZ,
                this.minX, this.maxY, this.maxZ,
                this.minX, this.maxY, this.minZ);

        // Right.
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        addFace(tessellator, scale,
                this.maxX, this.minY, this.maxZ,
                this.maxX, this.minY, this.minZ,
                this.maxX, this.maxY, this.minZ,
                this.maxX, this.maxY, this.maxZ);

        // Top.
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        addFace(tessellator, scale,
                this.minX, this.minY, this.minZ,
                this.maxX, this.minY, this.minZ,
                this.maxX, this.minY, this.maxZ,
                this.minX, this.minY, this.maxZ);

        // Bottom.
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        addFace(tessellator, scale,
                this.minX, this.maxY, this.maxZ,
                this.maxX, this.maxY, this.maxZ,
                this.maxX, this.maxY, this.minZ,
                this.minX, this.maxY, this.minZ);

        tessellator.draw();
        GL11.glPopMatrix();
    }

    private void addFace(Tessellator tessellator, float scale,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3) {
        // ModelBox flips its texture horizontally when mirror=true. Preserve
        // that behavior so side copies match untouched front/back boxes.
        double uAtFirst = this.mirror ? this.u0 : this.u1;
        double uAtSecond = this.mirror ? this.u1 : this.u0;
        tessellator.addVertexWithUV(x0 * scale, y0 * scale, z0 * scale, uAtFirst, this.v0);
        tessellator.addVertexWithUV(x1 * scale, y1 * scale, z1 * scale, uAtSecond, this.v0);
        tessellator.addVertexWithUV(x2 * scale, y2 * scale, z2 * scale, uAtSecond, this.v1);
        tessellator.addVertexWithUV(x3 * scale, y3 * scale, z3 * scale, uAtFirst, this.v1);
    }
}
