package com.voidsrift.riftflux.morecreeps.client.model;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;

/**
 * Time-based replacements for the per-frame animation accumulators of the 1.2.5 models.
 *
 * <p>1.2.5 models advanced fields such as {@code tailwag += 0.001F} on every render call. A model instance is shared
 * by every entity of its type, so the motion ran faster with more creatures on screen, depended on the frame rate
 * and continued while the game was paused. These helpers compute the same waveforms from {@code ageInTicks} (the
 * third model argument), which is per-entity, interpolated and frozen while paused. Per-frame steps are converted
 * with {@link #FRAMES_PER_TICK}, the frame rate the original motion was tuned for.</p>
 */
@SideOnly(Side.CLIENT)
public final class CreepsModelAnim {
    /** 60 frames per second, i.e. three rendered frames per game tick. */
    public static final float FRAMES_PER_TICK = 3.0F;

    private CreepsModelAnim() {
    }

    /**
     * Triangle wave reproducing {@code v += step} each frame, reversing once {@code v} passes {@code +-amplitude}:
     * starts at 0 rising, peaks at {@code amplitude}, falls to {@code -amplitude} and returns.
     */
    public static float pingPong(float ageInTicks, float stepPerFrame, float amplitude) {
        float period = 4.0F * amplitude;
        float t = (ageInTicks * FRAMES_PER_TICK * stepPerFrame) % period;
        if (t < 0.0F) {
            t += period;
        }
        if (t < amplitude) {
            return t;
        }
        if (t < 3.0F * amplitude) {
            return 2.0F * amplitude - t;
        }
        return t - period;
    }

    /**
     * Triangle wave between {@code min} and {@code max}, starting at {@code start} and moving towards {@code max},
     * for 1.2.5 accumulators with asymmetric bounds.
     */
    public static float pingPong(float ageInTicks, float stepPerFrame, float min, float max, float start) {
        float range = max - min;
        if (range <= 0.0F) {
            return min;
        }
        float period = 2.0F * range;
        float t = ((start - min) + ageInTicks * FRAMES_PER_TICK * stepPerFrame) % period;
        if (t < 0.0F) {
            t += period;
        }
        return t < range ? min + t : max - (t - range);
    }

    /**
     * Running sum of {@link #pingPong(float, float, float)} over the elapsed frames, reproducing 1.2.5 code that added
     * the triangle wave to a rotation point every frame ({@code part.rotationPointY += tailwag}). Oscillates smoothly
     * between 0 and {@code amplitude * amplitude / stepPerFrame}, peaking half-way through each cycle.
     */
    public static float pingPongSum(float ageInTicks, float stepPerFrame, float amplitude) {
        float a = amplitude;
        float p = (ageInTicks * FRAMES_PER_TICK * stepPerFrame) % (4.0F * a);
        if (p < 0.0F) {
            p += 4.0F * a;
        }
        float sum;
        if (p < a) {
            sum = p * p * 0.5F;
        } else if (p < 3.0F * a) {
            float q = p - a;
            sum = a * a * 0.5F + a * q - q * q * 0.5F;
        } else {
            float q = 4.0F * a - p;
            sum = q * q * 0.5F;
        }
        return sum / stepPerFrame;
    }

    /** Sawtooth reproducing {@code v += step} each frame, wrapping from {@code max} back to 0. */
    public static float sawtooth(float ageInTicks, float stepPerFrame, float max) {
        float t = (ageInTicks * FRAMES_PER_TICK * stepPerFrame) % max;
        return t < 0.0F ? t + max : t;
    }

    /**
     * The creep's hammer swing angle ({@link EntityCreepBase#getHammerSwing()}, negative while swinging and
     * advanced by {@code stepPerTick} towards 0 every tick on both sides), interpolated within the current tick so
     * the swing is smooth at any frame rate.
     */
    public static float hammerSwing(Entity entity, float ageInTicks, float stepPerTick) {
        if (!(entity instanceof EntityCreepBase)) {
            return 0.0F;
        }
        float swing = ((EntityCreepBase) entity).getHammerSwing();
        if (swing >= 0.0F) {
            return swing;
        }
        float partialTicks = ageInTicks - entity.ticksExisted;
        return Math.min(0.0F, swing + stepPerTick * partialTicks);
    }

    /**
     * Index of a step that advances every {@code ticksPerStep} ticks, offset per entity so creatures of the same
     * type do not change in lockstep. Replaces 1.2.5 {@code rand.nextInt(n) == 0} per-frame triggers.
     */
    public static int step(float ageInTicks, float ticksPerStep, int entityId) {
        return (int) Math.floor(ageInTicks / ticksPerStep) + (entityId & 0xFF);
    }
}
