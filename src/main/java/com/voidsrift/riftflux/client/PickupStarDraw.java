package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Shared draw state for pickup stars (inventory screens and the hotbar HUD). Render thread only.
 * <p>
 * Callers reach {@link #begin} only after confirming a visible star, so nothing here runs while no star is shown.
 * State handling is kept to what the star draw actually changes:
 * <ul>
 *     <li>the attribute stack covers only enable flags, blend function, colour and shade model
 *     ({@code ENABLE | COLOR_BUFFER | CURRENT | LIGHTING}), not {@code GL_ALL_ATTRIB_BITS};</li>
 *     <li>the active unit and its binding come from Angelica's state cache when present (no driver query), and
 *     the unit is only switched/restored when it is not already unit 0;</li>
 *     <li>the matrix mode and client-array unit are never touched, so they are neither queried nor restored.</li>
 * </ul>
 * The texture binding is restored explicitly because the attribute stack above deliberately excludes
 * {@code GL_TEXTURE_BIT}, and later GUI code (tooltips, other mods' overlays) may draw without rebinding.
 */
public final class PickupStarDraw {
    private static final ResourceLocation TEX =
            new ResourceLocation(Constants.MODID, "textures/gui/pickup_star.png"); // 16x16
    private static final int ATTRIB_BITS =
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

    private static int savedActiveTexture;
    private static int savedTexture;
    private static boolean drawing;

    private PickupStarDraw() {
    }

    /** Sets star draw state and starts a quad batch. Must be paired with {@link #end} in a finally block. */
    public static void begin(Minecraft mc) {
        savedActiveTexture = GlTextureStateCompat.activeTexture();
        if (savedActiveTexture != OpenGlHelper.defaultTexUnit) {
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        }
        savedTexture = GlTextureStateCompat.boundTexture(OpenGlHelper.defaultTexUnit);
        GL11.glPushAttrib(ATTRIB_BITS);
        mc.getTextureManager().bindTexture(TEX);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        Tessellator.instance.startDrawingQuads();
        drawing = true;
    }

    /** Adds one 16x16 star quad at GUI coordinates. */
    public static void quad(int x, int y) {
        Tessellator t = Tessellator.instance;
        t.addVertexWithUV(x, y + 16, 0, 0, 1);
        t.addVertexWithUV(x + 16, y + 16, 0, 1, 1);
        t.addVertexWithUV(x + 16, y, 0, 1, 0);
        t.addVertexWithUV(x, y, 0, 0, 0);
    }

    /** Draws the batch and restores exactly the state {@link #begin} changed. */
    public static void end() {
        if (drawing) {
            // Also closes the batch if a quad call threw, so the next Tessellator user does not fail.
            drawing = false;
            Tessellator.instance.draw();
        }
        GL11.glPopAttrib();
        GlTextureStateCompat.bind(savedTexture);
        if (savedActiveTexture != OpenGlHelper.defaultTexUnit) {
            GlTextureStateCompat.activate(savedActiveTexture);
        }
    }
}
