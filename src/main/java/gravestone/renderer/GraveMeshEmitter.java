package gravestone.renderer;

import com.voidsrift.riftflux.mixin.accessor.ModelBoxAccessor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;

/**
 * Writes grave model geometry into a mesh Tessellator with a software matrix stack, so a grave can be captured once
 * into Angelica's TESR mesh cache instead of re-sending every model part each frame.
 * <p>
 * The part and quad methods mirror ModelRenderer.render, ModelRenderer.renderWithRotation and TexturedQuad.draw from
 * 1.7.10 exactly, including transform order and normal construction, so cached graves match the immediate path.
 * TexturedQuad.invertNormal is not read: vanilla never sets it (mirrored boxes reverse vertex order instead).
 * <p>
 * Client thread only; the renderer keeps one instance and reuses its matrix stack.
 */
@SideOnly(Side.CLIENT)
public final class GraveMeshEmitter {
   private static final int MAX_DEPTH = 8;
   private static final float DEGREES = 180.0F / (float)Math.PI;

   // Column-major 4x4 matrices, as OpenGL stores them; the current one starts at top * 16.
   private final float[] stack = new float[MAX_DEPTH * 16];
   private final float[] scratch = new float[16];
   private int top;
   private Tessellator tessellator;

   public void begin(Tessellator target) {
      this.tessellator = target;
      this.top = 0;
      int m = 0;
      for (int i = 0; i < 16; i++) {
         this.stack[m + i] = (i % 5 == 0) ? 1.0F : 0.0F;
      }
   }

   public void end() {
      this.tessellator = null;
   }

   public void push() {
      int from = this.top * 16;
      System.arraycopy(this.stack, from, this.stack, from + 16, 16);
      this.top++;
   }

   public void pop() {
      this.top--;
   }

   public void translate(float x, float y, float z) {
      int m = this.top * 16;
      float[] s = this.stack;
      s[m + 12] += s[m] * x + s[m + 4] * y + s[m + 8] * z;
      s[m + 13] += s[m + 1] * x + s[m + 5] * y + s[m + 9] * z;
      s[m + 14] += s[m + 2] * x + s[m + 6] * y + s[m + 10] * z;
      s[m + 15] += s[m + 3] * x + s[m + 7] * y + s[m + 11] * z;
   }

   public void scale(float x, float y, float z) {
      int m = this.top * 16;
      for (int i = 0; i < 4; i++) {
         this.stack[m + i] *= x;
         this.stack[m + 4 + i] *= y;
         this.stack[m + 8 + i] *= z;
      }
   }

   /** Same as glRotatef(degrees, x, y, z) for a unit axis. */
   public void rotate(float degrees, float x, float y, float z) {
      float radians = degrees / DEGREES;
      float c = (float)Math.cos(radians);
      float s = (float)Math.sin(radians);
      float t = 1.0F - c;
      float[] r = this.scratch;
      r[0] = t * x * x + c;     r[4] = t * x * y - s * z; r[8] = t * x * z + s * y;
      r[1] = t * x * y + s * z; r[5] = t * y * y + c;     r[9] = t * y * z - s * x;
      r[2] = t * x * z - s * y; r[6] = t * y * z + s * x; r[10] = t * z * z + c;
      int m = this.top * 16;
      float[] a = this.stack;
      for (int row = 0; row < 4; row++) {
         float a0 = a[m + row];
         float a1 = a[m + 4 + row];
         float a2 = a[m + 8 + row];
         a[m + row] = a0 * r[0] + a1 * r[1] + a2 * r[2];
         a[m + 4 + row] = a0 * r[4] + a1 * r[5] + a2 * r[6];
         a[m + 8 + row] = a0 * r[8] + a1 * r[9] + a2 * r[10];
      }
   }

   /** Mirrors ModelRenderer.render(scale). */
   public void part(ModelRenderer part, float scale) {
      if (part.isHidden || !part.showModel) {
         return;
      }
      this.translate(part.offsetX, part.offsetY, part.offsetZ);
      if (part.rotateAngleX == 0.0F && part.rotateAngleY == 0.0F && part.rotateAngleZ == 0.0F) {
         this.translate(part.rotationPointX * scale, part.rotationPointY * scale, part.rotationPointZ * scale);
         this.boxes(part, scale);
         this.children(part, scale);
         this.translate(-part.rotationPointX * scale, -part.rotationPointY * scale, -part.rotationPointZ * scale);
      } else {
         this.push();
         this.translate(part.rotationPointX * scale, part.rotationPointY * scale, part.rotationPointZ * scale);
         if (part.rotateAngleZ != 0.0F) {
            this.rotate(part.rotateAngleZ * DEGREES, 0.0F, 0.0F, 1.0F);
         }
         if (part.rotateAngleY != 0.0F) {
            this.rotate(part.rotateAngleY * DEGREES, 0.0F, 1.0F, 0.0F);
         }
         if (part.rotateAngleX != 0.0F) {
            this.rotate(part.rotateAngleX * DEGREES, 1.0F, 0.0F, 0.0F);
         }
         this.boxes(part, scale);
         this.children(part, scale);
         this.pop();
      }
      this.translate(-part.offsetX, -part.offsetY, -part.offsetZ);
   }

   /** Mirrors ModelRenderer.renderWithRotation(scale): Y, X, Z order, no offset and no children. */
   public void partWithRotation(ModelRenderer part, float scale) {
      if (part.isHidden || !part.showModel) {
         return;
      }
      this.push();
      this.translate(part.rotationPointX * scale, part.rotationPointY * scale, part.rotationPointZ * scale);
      if (part.rotateAngleY != 0.0F) {
         this.rotate(part.rotateAngleY * DEGREES, 0.0F, 1.0F, 0.0F);
      }
      if (part.rotateAngleX != 0.0F) {
         this.rotate(part.rotateAngleX * DEGREES, 1.0F, 0.0F, 0.0F);
      }
      if (part.rotateAngleZ != 0.0F) {
         this.rotate(part.rotateAngleZ * DEGREES, 0.0F, 0.0F, 1.0F);
      }
      this.boxes(part, scale);
      this.pop();
   }

   /** Emits one quad in the current transform with the given normal (local space). */
   public void quad(float nx, float ny, float nz,
                    double x0, double y0, double z0, double u0, double v0,
                    double x1, double y1, double z1, double u1, double v1,
                    double x2, double y2, double z2, double u2, double v2,
                    double x3, double y3, double z3, double u3, double v3) {
      this.normal(nx, ny, nz);
      this.vertex(x0, y0, z0, u0, v0);
      this.vertex(x1, y1, z1, u1, v1);
      this.vertex(x2, y2, z2, u2, v2);
      this.vertex(x3, y3, z3, u3, v3);
   }

   private void children(ModelRenderer part, float scale) {
      List<ModelRenderer> children = part.childModels;
      if (children != null) {
         for (int i = 0; i < children.size(); i++) {
            this.part(children.get(i), scale);
         }
      }
   }

   @SuppressWarnings("unchecked")
   private void boxes(ModelRenderer part, float scale) {
      List<ModelBox> cubes = part.cubeList;
      for (int i = 0; i < cubes.size(); i++) {
         TexturedQuad[] quads = ((ModelBoxAccessor)cubes.get(i)).riftflux$getQuadList();
         for (TexturedQuad quad : quads) {
            this.texturedQuad(quad, scale);
         }
      }
   }

   /** Mirrors TexturedQuad.draw: the normal is (v2 - v1) x (v0 - v1), normalized. */
   private void texturedQuad(TexturedQuad quad, float scale) {
      PositionTextureVertex[] v = quad.vertexPositions;
      Vec3 p0 = v[0].vector3D;
      Vec3 p1 = v[1].vector3D;
      Vec3 p2 = v[2].vector3D;
      double ax = p0.xCoord - p1.xCoord, ay = p0.yCoord - p1.yCoord, az = p0.zCoord - p1.zCoord;
      double bx = p2.xCoord - p1.xCoord, by = p2.yCoord - p1.yCoord, bz = p2.zCoord - p1.zCoord;
      double nx = by * az - bz * ay;
      double ny = bz * ax - bx * az;
      double nz = bx * ay - by * ax;
      double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
      if (length < 1.0E-4D) {
         nx = ny = nz = 0.0D;
      } else {
         nx /= length;
         ny /= length;
         nz /= length;
      }
      this.normal((float)nx, (float)ny, (float)nz);
      for (int i = 0; i < 4; i++) {
         Vec3 p = v[i].vector3D;
         this.vertex((float)p.xCoord * scale, (float)p.yCoord * scale, (float)p.zCoord * scale,
               v[i].texturePositionX, v[i].texturePositionY);
      }
   }

   private void normal(float x, float y, float z) {
      int m = this.top * 16;
      float[] s = this.stack;
      float nx = s[m] * x + s[m + 4] * y + s[m + 8] * z;
      float ny = s[m + 1] * x + s[m + 5] * y + s[m + 9] * z;
      float nz = s[m + 2] * x + s[m + 6] * y + s[m + 10] * z;
      float length = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
      if (length > 1.0E-6F) {
         nx /= length;
         ny /= length;
         nz /= length;
      }
      this.tessellator.setNormal(nx, ny, nz);
   }

   private void vertex(double x, double y, double z, double u, double v) {
      int m = this.top * 16;
      float[] s = this.stack;
      double tx = s[m] * x + s[m + 4] * y + s[m + 8] * z + s[m + 12];
      double ty = s[m + 1] * x + s[m + 5] * y + s[m + 9] * z + s[m + 13];
      double tz = s[m + 2] * x + s[m + 6] * y + s[m + 10] * z + s[m + 14];
      this.tessellator.addVertexWithUV(tx, ty, tz, u, v);
   }
}
