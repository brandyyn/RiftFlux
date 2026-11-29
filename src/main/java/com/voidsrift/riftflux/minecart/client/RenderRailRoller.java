package com.voidsrift.riftflux.minecart.client;

import com.voidsrift.riftflux.client.voxel.VoxelRenderer;
import com.voidsrift.riftflux.client.voxel.VoxelShape;
import com.voidsrift.riftflux.client.voxel.VoxelShapes;
import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import com.voidsrift.riftflux.minecart.entity.EntityRollerCart;
import com.voidsrift.riftflux.minecart.item.ItemRailRoller;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Draws the Rail Roller: an octagonal wheel of eight solid rail pieces (powered rail for the powered roller) between
 * two black frames, with the roller's real cart riding on the inside track, drawn by the game's cart renderer. The wheel rolls with the distance travelled and
 * bobs as it tips from face to face, leans into turns and pitches in the air; the cart swings up the inside.
 */
public class RenderRailRoller extends Render {
    private static final ResourceLocation CART_TEXTURE = new ResourceLocation("textures/entity/minecart.png");
    private static final int SIDES = EntityRailRoller.SIDES;
    private static final double HALF_STEP = Math.PI / SIDES;
    /** Corner radius for a face at distance 1 from the hub. */
    private static final double CORNER_SCALE = 1.0D / Math.cos(HALF_STEP);
    /** Rails are one block wide. */
    private static final double HALF_WIDTH = 0.5D;
    private static final double FRAME_THICKNESS = 0.125D;
    /** How far the frames stand out past the rail band, inwards and outwards. */
    private static final double FRAME_LIP_IN = 0.06D;
    private static final double FRAME_LIP_OUT = 0.1D;

    private static final double OUTER = EntityRailRoller.APOTHEM;
    private static final double INNER = OUTER - EntityRailRoller.RING_THICKNESS;

    /** sin and cos of each corner's angle from straight down, forwards positive; the bottom face is flat. */
    private static final double[] SIN = new double[SIDES + 1];
    private static final double[] COS = new double[SIDES + 1];

    static {
        for (int i = 0; i <= SIDES; i++) {
            double angle = -HALF_STEP + i * 2.0D * HALF_STEP;
            SIN[i] = Math.sin(angle);
            COS[i] = Math.cos(angle);
        }
    }

    /** Plain cart for the item model, which has no cart entity to draw. */
    private static final ModelMinecart ITEM_CART = new ModelMinecart();
    /** Scratch corner array for {@link VoxelRenderer}; rendering runs on the client thread only. */
    private static final double[] CORNERS = new double[12];
    private static final float GHOST_SHELL_SCALE = 1.06F;

    public RenderRailRoller() {
        shadowSize = 1.0F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityRailRoller roller = (EntityRailRoller) entity;
        float roll = roller.prevRoll + (roller.roll - roller.prevRoll) * partialTicks;
        float swing = roller.prevSwing + (roller.swing - roller.prevSwing) * partialTicks;
        float pitch = roller.prevPitch + (roller.pitch - roller.prevPitch) * partialTicks;

        // An octagon rolling over the ground lifts its hub as it tips onto a corner.
        double tip = roll % (2.0D * HALF_STEP);
        if (tip > HALF_STEP) {
            tip -= 2.0D * HALF_STEP;
        } else if (tip < -HALF_STEP) {
            tip += 2.0D * HALF_STEP;
        }
        float hub = (float) (EntityRailRoller.CIRCUMRADIUS * Math.cos(HALF_STEP - Math.abs(tip)));

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        // Local +x is the way the roller drives, +z its right; the wheel stands in the x-y plane.
        GL11.glRotatef(-90.0F - yaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef((float) Math.toDegrees(roller.lean(partialTicks)), 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, hub, 0.0F);
        GL11.glRotatef((float) Math.toDegrees(pitch), 0.0F, 0.0F, 1.0F);

        EntityRollerCart cart = roller.cart();
        if (cart != null) {
            GL11.glPushMatrix();
            GL11.glRotatef((float) Math.toDegrees(swing), 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.0F, -EntityRailRoller.CART_RADIUS, 0.0F);
            // The game's own minecart renderer (vanilla, or Railcraft's), so liveries, Immersive Engineering shaders
            // and anything else hooked into cart rendering show on this cart too. Yaw 180 lines its model up with the
            // wheel's forward axis. A ghost roller's cart is drawn ghostly by the cart renderer hooks.
            Render cartRender = RenderManager.instance.getEntityClassRenderObject(EntityMinecart.class);
            cartRender.doRender(cart, 0.0D, 0.0D, 0.0D, 180.0F, partialTicks);
            GL11.glPopMatrix();
        }

        // Rolling forwards turns the wheel so its bottom moves backwards against the ground.
        GL11.glRotatef((float) -Math.toDegrees(roll), 0.0F, 0.0F, 1.0F);
        if (!roller.isGhost()) {
            drawWheel(roller.isPowered(), false);
        } else {
            // Like ghost pets: a see-through tinted wheel inside a faint glowing shell, in the glint rune's colour.
            int rune = roller.ghostColor();
            GhostCartRenderer.beginBody(rune);
            drawWheel(roller.isPowered(), true);
            GL11.glPushMatrix();
            GL11.glScalef(GHOST_SHELL_SCALE, GHOST_SHELL_SCALE, GHOST_SHELL_SCALE);
            GhostCartRenderer.beginShell(rune);
            drawWheel(roller.isPowered(), true);
            GL11.glPopMatrix();
            GhostCartRenderer.finish();
        }
        GL11.glPopMatrix();
    }

    /** The whole model at rest, hub at the origin: the item's 3D model. */
    static void drawModel(boolean powered) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, -EntityRailRoller.CART_RADIUS, 0.0F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(CART_TEXTURE);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        ITEM_CART.render(null, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
        drawWheel(powered, false);
    }

    /**
     * The wheel around its hub at the origin. Faces carry vanilla's directional shading as vertex colour (as blocks
     * do), so GL lighting is off for it; the entity's lightmap brightness still applies. Culling is off so every
     * face shows from both sides regardless of winding; the pieces are small closed solids.
     */
    /** @param flat true for the ghost passes: vertex colours off, so the current GL colour (with its alpha) tints all. */
    private static void drawWheel(boolean powered, boolean flat) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        IIcon rail = powered ? Blocks.golden_rail.getIcon(0, 8) : Blocks.rail.getIcon(0, 0);
        VoxelShape shape = VoxelShapes.get(rail);
        IIcon frame = Blocks.obsidian.getIcon(0, 0);

        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        if (flat) {
            tess.disableColor();
        }
        // The frames sit against the outermost opaque pixels of the rail texture, so they meet the rails whatever
        // margin the texture (or a resource pack's) leaves at its edges.
        double railLeft = shape == null ? -HALF_WIDTH : -HALF_WIDTH + shape.opaqueMinU;
        double railRight = shape == null ? HALF_WIDTH : -HALF_WIDTH + shape.opaqueMaxU;
        for (int i = 0; i < SIDES; i++) {
            drawFrames(tess, frame, i, railLeft, railRight);
        }
        if (shape != null) {
            // Each piece's outer face spans corner to corner of the outer octagon and its depth goes inwards, so
            // neighbouring pieces meet edge to edge on the outside and overlap slightly inside, never leaving a gap.
            double outer = OUTER * CORNER_SCALE;
            for (int i = 0; i < SIDES; i++) {
                // uv (0,0), (1,0), (1,1), (0,1): u across the wheel, v along the band.
                setCorner(0, SIN[i] * outer, -COS[i] * outer, -HALF_WIDTH);
                setCorner(1, SIN[i] * outer, -COS[i] * outer, HALF_WIDTH);
                setCorner(2, SIN[i + 1] * outer, -COS[i + 1] * outer, HALF_WIDTH);
                setCorner(3, SIN[i + 1] * outer, -COS[i + 1] * outer, -HALF_WIDTH);
                double midSin = SIN[i] + SIN[i + 1];
                double midCos = COS[i] + COS[i + 1];
                VoxelRenderer.render(tess, rail, shape, CORNERS, midSin, -midCos, 0.0D,
                        -EntityRailRoller.RING_THICKNESS, 0.0D);
            }
            tess.draw();
        } else {
            // No 3D shape for this sprite (unreadable resource pack texture): flat rails, seen from both sides.
            tess.draw();
            tess.startDrawingQuads();
            if (flat) {
                tess.disableColor();
            } else {
                tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            }
            double inner = INNER * CORNER_SCALE;
            double minU = rail.getMinU();
            double maxU = rail.getMaxU();
            double minV = rail.getMinV();
            double maxV = rail.getMaxV();
            for (int i = 0; i < SIDES; i++) {
                tess.addVertexWithUV(SIN[i] * inner, -COS[i] * inner, -HALF_WIDTH, minU, minV);
                tess.addVertexWithUV(SIN[i] * inner, -COS[i] * inner, HALF_WIDTH, maxU, minV);
                tess.addVertexWithUV(SIN[i + 1] * inner, -COS[i + 1] * inner, HALF_WIDTH, maxU, maxV);
                tess.addVertexWithUV(SIN[i + 1] * inner, -COS[i + 1] * inner, -HALF_WIDTH, minU, maxV);
            }
            tess.draw();
        }
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    /** The two frame pieces beside rail piece {@code i}: solid octagon segments. */
    private static void drawFrames(Tessellator tess, IIcon icon, int i, double railLeft, double railRight) {
        double in = (INNER - FRAME_LIP_IN) * CORNER_SCALE;
        double out = (OUTER + FRAME_LIP_OUT) * CORNER_SCALE;
        double s0 = SIN[i];
        double c0 = COS[i];
        double s1 = SIN[i + 1];
        double c1 = COS[i + 1];
        double u0 = icon.getMinU();
        double u1 = icon.getInterpolatedU(4.0D);
        double v0 = icon.getMinV();
        double v1 = icon.getMaxV();
        for (int side = -1; side <= 1; side += 2) {
            double near = side < 0 ? railLeft : railRight;
            double far = near + side * FRAME_THICKNESS;
            // Outside face of the frame, then the face towards the rails.
            tess.setColorOpaque_F(0.8F, 0.8F, 0.8F);
            face(tess, s0 * in, -c0 * in, s0 * out, -c0 * out, s1 * out, -c1 * out, s1 * in, -c1 * in, far, far,
                    u0, v0, u1, v1, side > 0);
            face(tess, s0 * in, -c0 * in, s0 * out, -c0 * out, s1 * out, -c1 * out, s1 * in, -c1 * in, near, near,
                    u0, v0, u1, v1, side < 0);
            // Rim and inner edge, shaded by how much they face up.
            float rimLight = edgeLight(-(c0 + c1) * 0.5D);
            tess.setColorOpaque_F(rimLight, rimLight, rimLight);
            face(tess, s0 * out, -c0 * out, s0 * out, -c0 * out, s1 * out, -c1 * out, s1 * out, -c1 * out, near, far,
                    u0, v0, u1, v1, side < 0);
            float innerLight = edgeLight((c0 + c1) * 0.5D);
            tess.setColorOpaque_F(innerLight, innerLight, innerLight);
            face(tess, s0 * in, -c0 * in, s0 * in, -c0 * in, s1 * in, -c1 * in, s1 * in, -c1 * in, near, far,
                    u0, v0, u1, v1, side > 0);
        }
    }

    /** Vanilla's face shading for a face whose normal has the given upward component and no east/west part. */
    private static float edgeLight(double up) {
        return (float) ((1.0D - up * up) * 0.8D + up * up * (up > 0.0D ? 1.0D : 0.5D));
    }

    /**
     * A quad through four x-y points. Flat faces (constant z) pass the same z twice; edge faces pass points 0/1 and
     * 2/3 equal and spread across z from {@code z0} to {@code z1}.
     */
    private static void face(Tessellator tess, double x0, double y0, double x1, double y1, double x2, double y2,
            double x3, double y3, double z0, double z1, double u0, double v0, double u1, double v1, boolean reverse) {
        if (reverse) {
            tess.addVertexWithUV(x3, y3, z0, u0, v1);
            tess.addVertexWithUV(x2, y2, z1, u1, v1);
            tess.addVertexWithUV(x1, y1, z1, u1, v0);
            tess.addVertexWithUV(x0, y0, z0, u0, v0);
        } else {
            tess.addVertexWithUV(x0, y0, z0, u0, v0);
            tess.addVertexWithUV(x1, y1, z1, u1, v0);
            tess.addVertexWithUV(x2, y2, z1, u1, v1);
            tess.addVertexWithUV(x3, y3, z0, u0, v1);
        }
    }

    private static void setCorner(int index, double x, double y, double z) {
        CORNERS[index * 3] = x;
        CORNERS[index * 3 + 1] = y;
        CORNERS[index * 3 + 2] = z;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return CART_TEXTURE;
    }

    /** The roller's cart is drawn by the roller inside its wheel; its own render pass draws nothing. */
    public static final class CartPass extends Render {
        public CartPass() {
            shadowSize = 0.0F;
        }

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
            if (!(entity.ridingEntity instanceof EntityRailRoller)) {
                // A cart left without its roller is an ordinary cart.
                RenderManager.instance.getEntityClassRenderObject(EntityMinecart.class).doRender(entity, x, y, z, yaw, partialTicks);
            }
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return CART_TEXTURE;
        }
    }

    /** The Rail Roller item as its 3D model in every view. */
    public static final class ItemModel implements IItemRenderer {
        @Override
        public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
            return type != ItemRenderType.FIRST_PERSON_MAP;
        }

        @Override
        public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
            return helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING
                    || helper == ItemRendererHelper.INVENTORY_BLOCK;
        }

        @Override
        public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
            GL11.glPushMatrix();
            switch (type) {
                case INVENTORY:
                    // The inventory helper centres a one-block cube on the origin; the wheel is about 2.6 blocks.
                    GL11.glScalef(0.38F, 0.38F, 0.38F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case ENTITY:
                    GL11.glScalef(0.3F, 0.3F, 0.3F);
                    GL11.glTranslatef(0.0F, EntityRailRoller.APOTHEM, 0.0F);
                    break;
                default:
                    // Held: the item space is the unit cube from the origin.
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                    GL11.glScalef(0.4F, 0.4F, 0.4F);
                    break;
            }
            drawModel(ItemRailRoller.isPowered(stack));
            GL11.glPopMatrix();
        }
    }
}
