package com.voidsrift.riftflux.morecreeps.util;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageCreepsEffect;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.world.World;

/**
 * Side-safe spawning of the 1.2.5 More Creeps particle effects ({@code CREEPSFx*}). Called on the client it spawns
 * the particles directly; called on the server it sends one packet per burst to players within
 * {@link #RANGE} blocks, which spawn {@code count} particles locally.
 *
 * <p>Each particle starts at {@code (x, y, z)} offset by a uniform random amount of up to {@code spread} blocks on
 * every axis; {@code (vx, vy, vz)} plus a Gaussian jitter of {@code jitter} per axis is added to the particle's own random
 * starting motion, as 1.2.5 did. {@code part} and
 * {@code scale} are the 1.2.5 constructor arguments (texture index and size) where the effect uses them.</p>
 */
public final class CreepsEffects {
    public static final double RANGE = 64.0D;

    public enum Effect {
        /** 1.2.5 CREEPSFxAtoms: atom packet cloud. */
        ATOMS,
        /** 1.2.5 CREEPSFxBlood. */
        BLOOD,
        /** 1.2.5 CREEPSFxBubblegum. */
        BUBBLEGUM,
        /** 1.2.5 CREEPSFxBubbles. */
        BUBBLES,
        /** 1.2.5 CREEPSFxConfetti (trophies, slot machine wins, Lolliman). */
        CONFETTI,
        /** 1.2.5 CREEPSFxDirt. */
        DIRT,
        /** 1.2.5 CREEPSFxFoam (extinguisher). */
        FOAM,
        /** 1.2.5 CREEPSFxPee. */
        PEE,
        /** 1.2.5 CREEPSFxSmoke (coloured smoke; {@code part} picks the colour sprite). */
        SMOKE,
        /** 1.2.5 CREEPSFxSpit (camel spit). */
        SPIT;

        private static final Effect[] VALUES = values();

        public static Effect byId(int id) {
            return id >= 0 && id < VALUES.length ? VALUES[id] : null;
        }
    }

    private CreepsEffects() {
    }

    public static void spawn(World world, Effect effect, double x, double y, double z,
                             double vx, double vy, double vz, int part, float scale,
                             int count, float spread, float jitter) {
        if (world == null || effect == null || count <= 0) {
            return;
        }
        if (world.isRemote) {
            CreepsClientEffects.spawnEffect(world, effect, x, y, z, vx, vy, vz, part, scale, count, spread, jitter);
        } else {
            CreepsNetwork.CHANNEL.sendToAllAround(
                    new MessageCreepsEffect(effect, x, y, z, vx, vy, vz, part, scale, count, spread, jitter),
                    new NetworkRegistry.TargetPoint(world.provider.dimensionId, x, y, z, RANGE));
        }
    }

    /** One particle, no randomisation. */
    public static void spawn(World world, Effect effect, double x, double y, double z,
                             double vx, double vy, double vz, int part, float scale) {
        spawn(world, effect, x, y, z, vx, vy, vz, part, scale, 1, 0.0F, 0.0F);
    }
}
