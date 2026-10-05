package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;

/**
 * A moonlit beam. Its strength is a pure function of world time, sky access and (without sky) a redstone signal from
 * below, so it is computed on demand and never ticks. {@link BlockSkybeam} schedules one block update for the moment
 * the redstone output next changes, so neighbours are only notified at real transitions.
 */
public class TileEntitySkybeam extends TileEntity {
    public static final int MAX_POWER = 15;
    /** Set from the skybeamRequiresSky config. When false, a beam without sky access needs a redstone signal from below. */
    public static boolean requiresSky;
    /** Resolution when searching ahead for the next output change; transitions are at most this many ticks late. */
    private static final int SEARCH_STEP = 20;
    private static final int SEARCH_LIMIT = 24000;

    /** Last redstone output the server announced to neighbours. */
    int announcedStrength;

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 65536.0D;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return INFINITE_EXTENT_AABB;
    }

    /** Beam level 0-1 right now: moon height scaled by phase, or 0 when the beam is off. */
    public float getLevel() {
        return this.isSwitchedOn() ? levelAt(this.worldObj.provider, this.worldObj.getWorldTime()) : 0.0F;
    }

    /** Redstone output and pedestal strength, 0-15. */
    public int getStrength() {
        return toStrength(this.getLevel());
    }

    /** Moon phase factor (1 full, 0 new) right now, for phase-scaled effects. */
    public float getMoonPhaseFactor() {
        return this.worldObj.getCurrentMoonPhaseFactor();
    }

    private boolean isSwitchedOn() {
        World world = this.worldObj;
        if (world.provider.hasNoSky) {
            return false;
        }
        if (world.canBlockSeeTheSky(this.xCoord, this.yCoord + 1, this.zCoord)) {
            return true;
        }
        // Read only from below: the beam powers its sides and top, so reading those would latch it on.
        return !requiresSky && world.getIndirectPowerLevelTo(this.xCoord, this.yCoord - 1, this.zCoord, 0) > 0;
    }

    /** Ticks until {@link #getStrength()} next changes while the switch state stays the same. */
    int ticksUntilStrengthChange() {
        if (!this.isSwitchedOn()) {
            return -1;
        }
        WorldProvider provider = this.worldObj.provider;
        long now = this.worldObj.getWorldTime();
        int current = toStrength(levelAt(provider, now));
        for (int delay = SEARCH_STEP; delay <= SEARCH_LIMIT; delay += SEARCH_STEP) {
            if (toStrength(levelAt(provider, now + delay)) != current) {
                return delay;
            }
        }
        return SEARCH_LIMIT;
    }

    private static float levelAt(WorldProvider provider, long worldTime) {
        float moonHeight = (float) -Math.cos(provider.calculateCelestialAngle(worldTime, 0.0F) * (float) Math.PI * 2.0F);
        if (moonHeight <= 0.0F) {
            return 0.0F;
        }
        // Full moon gives the full range; a new moon still gives a faint beam (a quarter of it).
        float phase = WorldProvider.moonPhaseFactors[provider.getMoonPhase(worldTime)];
        return moonHeight * (0.25F + 0.75F * phase);
    }

    private static int toStrength(float level) {
        return level <= 0.0F ? 0 : MathHelper.clamp_int(MathHelper.ceiling_float_int(MAX_POWER * level), 1, MAX_POWER);
    }
}
