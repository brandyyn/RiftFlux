package com.voidsrift.riftflux.minecart.client;

import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import com.voidsrift.riftflux.mixinhooks.IGhostCart;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import gravestone.config.GraveStoneConfig;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.entity.item.EntityMinecart;
import org.lwjgl.opengl.GL11;

/**
 * Ghost carts and Rail Rollers drawn like ghost pets: the body see-through and tinted (the ghost pets' inner tint and
 * opacity settings), inside a faint additive shell in the glint rune's colour. {@link #begin} and {@link #end} wrap the
 * cart renderer's model draw; they only touch GL state for ghost carts and restore the entity pass's state after.
 */
public final class GhostCartRenderer {
    private static final float SHELL_SCALE = 1.06F;
    private static final float SHELL_ALPHA = 0.18F;
    /** The ghost pets' default glow. */
    private static final float[] DEFAULT_GLOW = {0.0F, 0.88F, 1.0F};
    private static final float[][] RUNE_GLOWS = new float[16][];
    /** Scratch for the inner tint; rendering runs on the client thread only. */
    private static final float[] TINT = new float[3];
    private static final ModelMinecart SHELL = new ModelMinecart();

    static {
        for (int rune = 0; rune < RUNE_GLOWS.length; rune++) {
            RUNE_GLOWS[rune] = new float[]{GlintRuneColors.getRed(rune), GlintRuneColors.getGreen(rune), GlintRuneColors.getBlue(rune)};
        }
    }

    private GhostCartRenderer() {
    }

    /** A ghost cart, or the cart inside a ghost Rail Roller. */
    public static boolean isGhost(EntityMinecart cart) {
        if (cart.ridingEntity instanceof EntityRailRoller) {
            return ((EntityRailRoller) cart.ridingEntity).isGhost();
        }
        return cart instanceof IGhostCart && ((IGhostCart) cart).riftflux$isGhost();
    }

    private static int ghostColor(EntityMinecart cart) {
        return cart.ridingEntity instanceof EntityRailRoller ? ((EntityRailRoller) cart.ridingEntity).ghostColor()
                : ((IGhostCart) cart).riftflux$getGhostColor();
    }

    /** Before the cart model draws: makes it see-through and tinted if the cart is a ghost. */
    public static void begin(EntityMinecart cart) {
        if (isGhost(cart)) {
            beginBody(ghostColor(cart));
        }
    }

    /** After the cart model draws: adds the glowing shell and restores state, if the cart is a ghost. */
    public static void end(EntityMinecart cart) {
        if (!isGhost(cart)) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glScalef(SHELL_SCALE, SHELL_SCALE, SHELL_SCALE);
        beginShell(ghostColor(cart));
        SHELL.render(cart, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
        finish();
    }

    /** See-through tinted body: blend on, depth writes off, colour set; the caller draws, then the shell, then finish. */
    public static void beginBody(int rune) {
        float[] tint = tint(rune);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glColor4f(tint[0], tint[1], tint[2], (float) GraveStoneConfig.ghostPetInnerOpacity);
    }

    /** Additive untextured glow in the rune colour, for drawing the shell geometry. */
    public static void beginShell(int rune) {
        float[] glow = glow(rune);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glColor4f(glow[0], glow[1], glow[2], SHELL_ALPHA);
    }

    /** Back to the entity pass's state. */
    public static void finish() {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static float[] glow(int rune) {
        return rune >= 0 && rune < RUNE_GLOWS.length ? RUNE_GLOWS[rune] : DEFAULT_GLOW;
    }

    /** The ghost pets' inner tint setting, or the rune colour when that setting says to match it. */
    private static float[] tint(int rune) {
        if (GraveStoneConfig.ghostPetInnerTintMatchesGlowColor && rune >= 0 && rune < RUNE_GLOWS.length) {
            return RUNE_GLOWS[rune];
        }
        int tint = GraveStoneConfig.ghostPetInnerTint;
        TINT[0] = (tint >> 16 & 255) / 255.0F;
        TINT[1] = (tint >> 8 & 255) / 255.0F;
        TINT[2] = (tint & 255) / 255.0F;
        return TINT;
    }
}
