package com.voidsrift.riftflux.minecart.pattern.client;

import com.voidsrift.riftflux.minecart.pattern.PatternColors;
import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.mixin.accessor.ModelBoxAccessor;
import com.voidsrift.riftflux.minecart.client.GhostCartRenderer;
import com.voidsrift.riftflux.mixinhooks.ICartPattern;
import gravestone.config.GraveStoneConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;

/**
 * Draws a cart's pattern and paint on top of whatever model drew the cart, instead of replacing the cart model as CartLivery did.
 * Replacing the model is what clashed with Immersive Engineering's cart shaders and Railcraft's own cart models: only
 * the last mod to swap the model won.
 *
 * <p>Called inside the cart renderer's transform, right after the cart model renders. The paint is a slightly larger
 * copy of the vanilla cart in a bleached texture, tinted; the pattern is a box around the cart in the pattern
 * texture. A cart wearing an Immersive Engineering shader keeps the shader and only gets the pattern.</p>
 */
public final class PatternRenderer {
    private static final ResourceLocation BLEACHED = new ResourceLocation("riftflux", "textures/entity/minecart/minecart_bleached.png");
    private static final float MODEL_SCALE = 0.0625F;
    /**
     * The paint is the cart's own geometry drawn again: an inflated copy pushed the inside faces of the walls behind
     * the cart's grey ones, which then showed through. Same depth plus the polygon offset always wins.
     */
    private static final float PAINT_INFLATE = 1.0F;
    /**
     * The pattern box shares its faces' planes with the cart's sides, and Immersive Engineering's shader layers sit up
     * to 0.004 outside them; a fixed quarter-pixel margin keeps the pattern clear of both at any distance, where a
     * percentage inflation plus polygon offset still flickered.
     */
    private static final float PATTERN_INFLATE = 1.0F;
    private static final double PATTERN_MARGIN = 0.25D;
    /** Immersive Engineering's map of entity id to applied cart shader, or null without IE. */
    private static final MethodHandle IE_SHADED_CARTS = findIeShadedCarts();

    private static final ModelMinecart PAINT_MODEL = new ModelMinecart();


    private PatternRenderer() {
    }

    /** Draws the pattern and paint of a cart that has them; cheap no-op for plain carts. */
    public static void renderCartOverlay(EntityMinecart cart) {
        ICartPattern cartPattern = (ICartPattern) cart;
        if (!cartPattern.riftflux$hasPattern()) {
            return;
        }
        int base = cartPattern.riftflux$getPaint();
        if (!GhostCartRenderer.isGhost(cart)) {
            render(cart, isShaded(cart) ? -1 : base, cartPattern.riftflux$getPatternColor(), cartPattern.riftflux$getPattern());
            return;
        }
        // On a ghost cart the pattern is as see-through as the cart.
        alpha = (float) GraveStoneConfig.ghostPetInnerOpacity;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        try {
            render(cart, isShaded(cart) ? -1 : base, cartPattern.riftflux$getPatternColor(), cartPattern.riftflux$getPattern());
        } finally {
            alpha = 1.0F;
            GL11.glDepthMask(true);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }

    /** Opacity for the pattern layers: below 1 only while drawing on a ghost cart. */
    private static float alpha = 1.0F;

    /**
     * Draws paint and a pattern. {@code base} -1 skips the paint; {@code cart} may be null for previews.
     */
    public static void render(EntityMinecart cart, int base, int patternColor, String pattern) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourceLocation texture = PatternTextures.get(pattern);
        if (base < 0 && texture == null) {
            return;
        }
        // Each layer sits only a hair outside the cart, and Immersive Engineering's shader passes inflate the cart by
        // similar amounts, so depth alone flickers. Pull each layer towards the camera instead.
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        if (base >= 0) {
            color(base);
            mc.getTextureManager().bindTexture(BLEACHED);
            GL11.glPolygonOffset(-1.0F, -2.0F);
            GL11.glPushMatrix();
            GL11.glScalef(PAINT_INFLATE, PAINT_INFLATE, PAINT_INFLATE);
            PAINT_MODEL.render(cart, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, MODEL_SCALE);
            GL11.glPopMatrix();
        }
        if (texture != null) {
            color(patternColor);
            mc.getTextureManager().bindTexture(texture);
            GL11.glPolygonOffset(-2.0F, -8.0F);
            GL11.glPushMatrix();
            GL11.glScalef(PATTERN_INFLATE, PATTERN_INFLATE, PATTERN_INFLATE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            drawPatternBox();
            if (alpha >= 1.0F) {
                GL11.glDisable(GL11.GL_BLEND);
            }
            GL11.glPopMatrix();
        }
        GL11.glPolygonOffset(0.0F, 0.0F);
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void color(int dye) {
        int rgb = PatternColors.rgb(dye);
        GL11.glColor4f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, alpha);
    }

    @SuppressWarnings("rawtypes")
    private static boolean isShaded(EntityMinecart cart) {
        if (IE_SHADED_CARTS == null) {
            return false;
        }
        try {
            Map shaded = (Map) IE_SHADED_CARTS.invokeExact();
            // IE keys its map by boxed entity id; only painted carts get here.
            return shaded != null && shaded.get(cart.getEntityId()) != null;
        } catch (Throwable t) {
            throw new RuntimeException("Reading Immersive Engineering cart shaders failed", t);
        }
    }

    private static MethodHandle findIeShadedCarts() {
        try {
            Class<?> model = Class.forName("blusunrize.immersiveengineering.client.models.ModelShaderMinecart",
                    false, PatternRenderer.class.getClassLoader());
            return MethodHandles.publicLookup().findStaticGetter(model, "shadedCarts", HashMap.class)
                    .asType(java.lang.invoke.MethodType.methodType(Map.class));
        } catch (ClassNotFoundException e) {
            return null;
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("RiftFlux Minecart").warn("Immersive Engineering cart shaders not recognised; painted carts hide shaders", e);
            return null;
        }
    }

    /**
     * The box CartLivery drew patterns on: 20x10x16 pixels around the cart, on a 72x26 texture laid out like a model
     * box. Both long sides draw the front side's image, the far one mirrored, so a stripe or arrow sits at the same end
     * of the cart seen from either side, whatever the texture holds in its own far-side area.
     */
    private static void drawPatternBox() {
        if (MinecartConfig.optimizePatternRendering) {
            PatternPart.PART.render(MODEL_SCALE);
            return;
        }
        final double s = MODEL_SCALE;
        final double m = PATTERN_MARGIN;
        double x1 = -(10 + m) * s, x2 = (10 + m) * s, y1 = -(5 + m) * s, y2 = (5 + m) * s, z1 = -(8 + m) * s, z2 = (8 + m) * s;
        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        // Each face: four corners matched to uv corners (u2,v1), (u1,v1), (u1,v2), (u2,v2), as model boxes do.
        face(tess, 1, 0, 0, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, 36, 16, 52, 26);
        face(tess, -1, 0, 0, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, 0, 16, 16, 26);
        face(tess, 0, -1, 0, x2, y1, z2, x1, y1, z2, x1, y1, z1, x2, y1, z1, 16, 0, 36, 16);
        face(tess, 0, 1, 0, x2, y2, z1, x1, y2, z1, x1, y2, z2, x2, y2, z2, 36, 16, 56, 0);
        face(tess, 0, 0, -1, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, 16, 16, 36, 26);
        face(tess, 0, 0, 1, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, 36, 16, 16, 26);
        tess.draw();
    }

    /** Same six faces and UVs as the immediate path; ModelRenderer exposes them to Angelica's part cache. */
    private static final class PatternPart {
        private static final ModelRenderer PART = create();

        private static ModelRenderer create() {
            ModelRenderer part = new ModelRenderer(new ModelBase() {}, 0, 0);
            part.setTextureSize(72, 26);
            // Custom face UVs are not the ordinary cuboid layout. The subclass deliberately prevents
            // Angelica's standard-cuboid instancing shortcut from substituting its constructor's UVs.
            ModelBox box = new ModelBox(part, 0, 0, -10, -5, -8, 20, 10, 16, (float) PATTERN_MARGIN) {};
            float x1 = -10.25F, x2 = 10.25F, y1 = -5.25F, y2 = 5.25F, z1 = -8.25F, z2 = 8.25F;
            TexturedQuad[] quads = {
                    quad(x2,y1,z2, x2,y1,z1, x2,y2,z1, x2,y2,z2, 36,16,52,26),
                    quad(x1,y1,z1, x1,y1,z2, x1,y2,z2, x1,y2,z1, 0,16,16,26),
                    quad(x2,y1,z2, x1,y1,z2, x1,y1,z1, x2,y1,z1, 16,0,36,16),
                    quad(x2,y2,z1, x1,y2,z1, x1,y2,z2, x2,y2,z2, 36,16,56,0),
                    quad(x2,y1,z1, x1,y1,z1, x1,y2,z1, x2,y2,z1, 16,16,36,26),
                    quad(x1,y1,z2, x2,y1,z2, x2,y2,z2, x1,y2,z2, 36,16,16,26)
            };
            ((ModelBoxAccessor) box).riftflux$setQuadList(quads);
            part.cubeList.add(box);
            return part;
        }

        private static TexturedQuad quad(float ax,float ay,float az, float bx,float by,float bz,
                float cx,float cy,float cz, float dx,float dy,float dz, int u1,int v1,int u2,int v2) {
            return new TexturedQuad(new PositionTextureVertex[]{
                    new PositionTextureVertex(ax,ay,az,0,0), new PositionTextureVertex(bx,by,bz,0,0),
                    new PositionTextureVertex(cx,cy,cz,0,0), new PositionTextureVertex(dx,dy,dz,0,0)
            }, u1,v1,u2,v2,72,26);
        }
    }

    private static void face(Tessellator tess, float nx, float ny, float nz,
            double ax, double ay, double az, double bx, double by, double bz,
            double cx, double cy, double cz, double dx, double dy, double dz,
            double u1, double v1, double u2, double v2) {
        tess.setNormal(nx, ny, nz);
        tess.addVertexWithUV(ax, ay, az, u2 / 72.0D, v1 / 26.0D);
        tess.addVertexWithUV(bx, by, bz, u1 / 72.0D, v1 / 26.0D);
        tess.addVertexWithUV(cx, cy, cz, u1 / 72.0D, v2 / 26.0D);
        tess.addVertexWithUV(dx, dy, dz, u2 / 72.0D, v2 / 26.0D);
    }
}
