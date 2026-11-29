package com.voidsrift.riftflux.client.hud;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

/**
 * Drowning vision: once the local player's air falls below {@code DrowningVisionAirPercent}, darkness closes in from
 * the screen edges and corners towards the centre over {@code DrowningVisionFadeSeconds}, up to
 * {@code DrowningVisionMaxDarkness}. It recedes once the air recovers past that point. Drawn just before the helmet overlay, so the world darkens while the hotbar, air bubbles
 * and other HUD elements stay readable. Registered only when enabled.
 *
 * <p>The fade level advances on client ticks (air only changes per tick) and is interpolated with the frame's partial
 * tick, so the edge moves smoothly instead of stepping.
 */
public final class DrowningVisionOverlay {
    private static final DrowningVisionOverlay INSTANCE = new DrowningVisionOverlay();
    private static boolean bootstrapped;

    /** Recovery is quicker than the drowning fade: the darkness clears in 1.5 seconds once air returns. */
    private static final int FADE_OUT_TICKS = 30;
    /** Width of the soft edge, in units where the screen's side midpoints sit at radius 1 and corners at ~1.41. */
    private static final float SOFTNESS = 0.8F;
    /** The darkness edge starts just outside the corners, so it appears there first with zero opacity. */
    private static final float EDGE_START = 1.42F;
    private static final float RING_STEP = 0.1F;
    /** Rings out to 1.5 cover the corners (radius ~1.41) with one ring to spare. */
    private static final int RINGS = 15;
    private static final int SEGMENTS = 32;
    private static final float[] COS = new float[SEGMENTS + 1];
    private static final float[] SIN = new float[SEGMENTS + 1];
    /** Per-frame scratch: darkness alpha at each ring radius. Render thread only. */
    private static final float[] RING_ALPHA = new float[RINGS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            double angle = Math.PI * 2.0D * i / SEGMENTS;
            COS[i] = (float) Math.cos(angle);
            SIN[i] = (float) Math.sin(angle);
        }
    }

    private float fade;
    private float prevFade;

    private DrowningVisionOverlay() {
    }

    public static void bootstrap() {
        if (bootstrapped || !ModConfig.drowningVision) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
        FMLCommonHandler.instance().bus().register(INSTANCE);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        prevFade = fade;
        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null) {
            fade = 0.0F;
            prevFade = 0.0F;
            return;
        }
        if (mc.isGamePaused()) {
            return;
        }
        // Time-based rather than air-based: once drowning, vanilla cycles air between 0 and -20 while dealing damage,
        // so only elapsed time can keep the darkness closing in. Creative players and water breathers stay at full
        // air, which the strict comparison (start air is at most 300) always excludes.
        if (player.getAir() < ModConfig.drowningVisionStartAir) {
            fade = Math.min(1.0F, fade + 1.0F / ModConfig.drowningVisionFadeTicks);
        } else if (fade > 0.0F) {
            fade = Math.max(0.0F, fade - 1.0F / FADE_OUT_TICKS);
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HELMET || (fade <= 0.0F && prevFade <= 0.0F)) {
            return;
        }
        float level = prevFade + (fade - prevFade) * event.partialTicks;
        // Smoothstep in time: the edge eases in from nothing and settles gently at full darkness.
        level = level * level * (3.0F - 2.0F * level);
        float maxDarkness = ModConfig.drowningVisionMaxDarkness;
        if (level <= 0.0F || maxDarkness <= 0.0F) {
            return;
        }

        // Inner edge of the soft band travels from just past the corners to fully past the centre.
        float edge = EDGE_START - level * (EDGE_START + SOFTNESS);
        boolean any = false;
        for (int ring = 0; ring <= RINGS; ring++) {
            float t = (ring * RING_STEP - edge) / SOFTNESS;
            float alpha;
            if (t <= 0.0F) {
                alpha = 0.0F;
            } else if (t >= 1.0F) {
                alpha = maxDarkness;
            } else {
                alpha = maxDarkness * t * t * (3.0F - 2.0F * t);
            }
            RING_ALPHA[ring] = alpha;
            any |= alpha > 0.0F;
        }
        if (!any) {
            return;
        }

        float halfW = event.resolution.getScaledWidth() * 0.5F;
        float halfH = event.resolution.getScaledHeight() * 0.5F;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glShadeModel(GL11.GL_SMOOTH);

        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        for (int ring = 0; ring < RINGS; ring++) {
            float innerAlpha = RING_ALPHA[ring];
            float outerAlpha = RING_ALPHA[ring + 1];
            if (innerAlpha <= 0.0F && outerAlpha <= 0.0F) {
                continue;
            }
            float innerRx = ring * RING_STEP * halfW;
            float innerRy = ring * RING_STEP * halfH;
            float outerRx = innerRx + RING_STEP * halfW;
            float outerRy = innerRy + RING_STEP * halfH;
            for (int seg = 0; seg < SEGMENTS; seg++) {
                float c0 = COS[seg];
                float s0 = SIN[seg];
                float c1 = COS[seg + 1];
                float s1 = SIN[seg + 1];
                // Same winding as Gui.drawRect, so the quads survive face culling under the GUI projection.
                tess.setColorRGBA_F(0.0F, 0.0F, 0.0F, innerAlpha);
                tess.addVertex(halfW + c0 * innerRx, halfH + s0 * innerRy, 0.0D);
                tess.addVertex(halfW + c1 * innerRx, halfH + s1 * innerRy, 0.0D);
                tess.setColorRGBA_F(0.0F, 0.0F, 0.0F, outerAlpha);
                tess.addVertex(halfW + c1 * outerRx, halfH + s1 * outerRy, 0.0D);
                tess.addVertex(halfW + c0 * outerRx, halfH + s0 * outerRy, 0.0D);
            }
        }
        tess.draw();

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
