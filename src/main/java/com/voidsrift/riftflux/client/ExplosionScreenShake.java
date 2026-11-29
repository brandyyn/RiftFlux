package com.voidsrift.riftflux.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;

/**
 * Explosion camera shake, ported from Crow Edition. The client computes the shake from the vanilla explosion packet
 * ({@code MixinNetHandlerPlayClient_ExplosionShake}), so no extra network traffic or server-side player scans are
 * needed; the camera applies it in view space before orientation ({@code MixinEntityRenderer_ExplosionShake}).
 * Registered on the FML bus only when {@code ExplosionScreenShake} is enabled.
 */
@SideOnly(Side.CLIENT)
public final class ExplosionScreenShake {
    private static final double MAX_DISTANCE = 50.0D;
    private static final float MIN_INTENSITY = 0.3F;
    private static final float FALLOFF = 2.5F;
    /** Skip shakes right after joining, when chunk-load explosions would otherwise jolt the view. */
    private static final int JOIN_GRACE_TICKS = 60;

    private static final List<Shake> ACTIVE = new ArrayList<Shake>();
    private static float pitch;
    private static float yaw;
    private static float roll;
    private static float prevPitch;
    private static float prevYaw;
    private static float prevRoll;

    /** Called from the explosion packet handler on the client thread. */
    public static void onExplosion(double x, double y, double z, float strength, int affectedBlocks) {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.ticksExisted < JOIN_GRACE_TICKS) {
            return;
        }
        double distanceSq = player.getDistanceSq(x, y, z);
        if (distanceSq >= MAX_DISTANCE * MAX_DISTANCE) {
            return;
        }
        // Terrain-damaging explosions scale with destroyed blocks; others (empty block list) with their strength.
        float size = affectedBlocks > 0 ? (float) Math.sqrt(affectedBlocks / 3.0D) : strength * 2.5F;
        size = Math.max(2.0F, Math.min(size, 10.0F));
        float proximity = (float) (1.0D - Math.sqrt(distanceSq) / MAX_DISTANCE);
        proximity *= proximity;
        float intensity = size * 1.5F * proximity;
        int duration = Math.min(30, (int) ((int) (10.0F + size * 2.0F) * (0.3D + proximity * 0.3D)));
        if (intensity < MIN_INTENSITY || duration <= 0) {
            return;
        }
        ACTIVE.add(new Shake(intensity, duration));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        prevPitch = pitch;
        prevYaw = yaw;
        prevRoll = roll;
        pitch = 0.0F;
        yaw = 0.0F;
        roll = 0.0F;
        if (ACTIVE.isEmpty()) {
            return;
        }
        if (Minecraft.getMinecraft().theWorld == null) {
            ACTIVE.clear();
            return;
        }
        for (int i = ACTIVE.size() - 1; i >= 0; i--) {
            Shake shake = ACTIVE.get(i);
            shake.tick();
            if (shake.ticksRemaining <= 0) {
                ACTIVE.remove(i);
                continue;
            }
            float strength = shake.currentIntensity();
            pitch += noise(shake.offsetX) * strength;
            yaw += noise(shake.offsetY) * strength;
            roll += noise(shake.offsetZ) * strength * 0.5F;
        }
    }

    public static float getPitch(float partialTicks) {
        return prevPitch + (pitch - prevPitch) * partialTicks;
    }

    public static float getYaw(float partialTicks) {
        return prevYaw + (yaw - prevYaw) * partialTicks;
    }

    public static float getRoll(float partialTicks) {
        return prevRoll + (roll - prevRoll) * partialTicks;
    }

    private static float noise(float t) {
        return (float) (Math.sin(t * 0.5D) + Math.sin(t * 1.2D) * 0.6D + Math.sin(t * 2.1D) * 0.4D);
    }

    private static final class Shake {
        final float intensity;
        final int maxDuration;
        final float speed;
        int ticksRemaining;
        float offsetX;
        float offsetY;
        float offsetZ;

        Shake(float intensity, int duration) {
            this.intensity = intensity;
            this.maxDuration = duration;
            this.ticksRemaining = duration;
            this.offsetX = (float) (Math.random() * 1000.0D);
            this.offsetY = (float) (Math.random() * 1000.0D);
            this.offsetZ = (float) (Math.random() * 1000.0D);
            this.speed = 1.5F + (float) (Math.random() * 1.5D);
        }

        void tick() {
            --this.ticksRemaining;
            this.offsetX += this.speed;
            this.offsetY += this.speed;
            this.offsetZ += this.speed;
        }

        float currentIntensity() {
            float remaining = (float) this.ticksRemaining / (float) this.maxDuration;
            return this.intensity * (float) Math.pow(remaining, FALLOFF);
        }
    }
}
