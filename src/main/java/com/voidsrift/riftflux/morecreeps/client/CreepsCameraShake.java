package com.voidsrift.riftflux.morecreeps.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;

/**
 * Camera-only version of the 1.2.5 shrink/grow ray shake. 1.2.5 jolted the shooter's position fields (up to about a
 * block up or down and a quarter block back and forth every tick), which also moved the player model and whipped the
 * view around. Here each bolt tick kicks a small view-space offset that the camera applies before it is oriented
 * ({@code MixinEntityRenderer_CreepsCameraShake}); the player never moves and the kick fades within a few ticks.
 * Registered on the FML bus by {@link MoreCreepsClient}.
 */
@SideOnly(Side.CLIENT)
public final class CreepsCameraShake {
    /** Vertical kick scale in blocks (1.2.5 used 0.35 on the player position). */
    private static final float VERTICAL = 0.06F;
    /** Back and forth kick in blocks (1.2.5 used 0.25). */
    private static final float DEPTH = 0.04F;
    /** Share of the offset kept per tick. */
    private static final float DECAY = 0.45F;
    private static final float SETTLED = 1.0E-4F;

    private static float offsetY;
    private static float offsetZ;
    private static float prevOffsetY;
    private static float prevOffsetZ;

    /** Kicks the view once; {@code direction} alternates between 1 and -1 like the 1.2.5 {@code vibrate} field. */
    public static void kick(int direction, Random rand) {
        offsetY = (float) (rand.nextGaussian() * VERTICAL * direction);
        offsetZ = DEPTH * direction;
    }

    /** View-space vertical offset for this frame. */
    public static float getOffsetY(float partialTicks) {
        return prevOffsetY + (offsetY - prevOffsetY) * partialTicks;
    }

    /** View-space depth offset for this frame. */
    public static float getOffsetZ(float partialTicks) {
        return prevOffsetZ + (offsetZ - prevOffsetZ) * partialTicks;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        if (offsetY == 0.0F && offsetZ == 0.0F && prevOffsetY == 0.0F && prevOffsetZ == 0.0F) {
            return;
        }
        prevOffsetY = offsetY;
        prevOffsetZ = offsetZ;
        // Multiplying never reaches zero; settle an imperceptible offset so an idle client does no work here.
        offsetY = Math.abs(offsetY) < SETTLED ? 0.0F : offsetY * DECAY;
        offsetZ = Math.abs(offsetZ) < SETTLED ? 0.0F : offsetZ * DECAY;
    }
}
