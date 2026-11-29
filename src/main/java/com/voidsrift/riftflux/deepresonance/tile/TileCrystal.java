package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Resonating crystal. Characteristics are percentages (0..100). Colour is the block metadata; the client only mirrors
 * the empty flag (texture) and the star-beam flag, both synced on change. Crystals never tick: an energy collector
 * drains them.
 *
 * <p>Max RF = FullMax * S/100 * (P+30)/130; RF/t = FullRFTick * E/100.1 * (P+2)/102 + 1.
 */
public class TileCrystal extends TileDR {
    public static final float MIN_POWER = 0.00001F;

    private float strength = 1.0F;
    private float power = 1.0F;
    private float efficiency = 1.0F;
    private float purity = 1.0F;
    private boolean empty;
    private boolean starry;
    private boolean glowing;
    /** ForgeDirection ordinal the crystal grows towards (1 = up, standing on a floor). */
    private byte facing = 1;
    /** {@link DRColor} index; natural by default. */
    private byte color = (byte) DRColor.NATURAL;
    private boolean overchargedClient;
    private float powerPerTick = -1.0F;
    private int rfPerTick = -1;

    @Override
    public boolean canUpdate() {
        return false;
    }

    public static TileCrystal at(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileCrystal ? (TileCrystal) te : null;
    }

    public float getStrength() {
        return strength;
    }

    public float getPower() {
        return power;
    }

    public float getEfficiency() {
        return efficiency;
    }

    public float getPurity() {
        return purity;
    }

    public boolean isEmpty() {
        return empty;
    }

    public boolean isStarry() {
        return starry;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        color = DRColor.clamp(color);
        if (this.color != color) {
            this.color = (byte) color;
            markDirty();
            sync();
        }
    }

    public int getFacing() {
        return facing;
    }

    public void setFacing(int facing) {
        if (facing >= 0 && facing < 6 && this.facing != facing) {
            this.facing = (byte) facing;
            markDirty();
            sync();
        }
    }

    /** True while an active collector powers this crystal (server side). */
    public boolean isGlowing() {
        return glowing;
    }

    public void setGlowing(boolean glowing) {
        this.glowing = glowing;
    }

    public void setStarry(boolean starry) {
        if (this.starry != starry) {
            this.starry = starry;
            markDirty();
            sync();
        }
    }

    public void setStats(float strength, float power, float efficiency, float purity) {
        this.strength = strength;
        this.efficiency = efficiency;
        this.purity = purity;
        powerPerTick = -1.0F;
        rfPerTick = -1;
        setPower(power);
        sync();
    }

    public void setPower(float power) {
        this.power = power;
        markChunkDirty();
        boolean nowEmpty = power <= MIN_POWER;
        if (nowEmpty != empty) {
            empty = nowEmpty;
            sync();
        }
    }

    public float getPowerPerTick() {
        if (powerPerTick < 0.0F) {
            powerPerTick = 100.0F / (getTotalPower(strength, purity) / getRfPerTick());
        }
        return powerPerTick;
    }

    public int getRfPerTick() {
        if (rfPerTick < 0) {
            rfPerTick = getRfPerTick(efficiency, purity);
        }
        return rfPerTick;
    }

    public static float getTotalPower(float strength, float purity) {
        return 1000.0F * DeepResonanceConfig.maximumKiloRF * strength / 100.0F * (purity + 30.0F) / 130.0F;
    }

    public static int getRfPerTick(float efficiency, float purity) {
        return (int) (DeepResonanceConfig.maximumRFPerTick * efficiency / 100.1F * (purity + 2.0F) / 102.0F + 1);
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        writeStats(tag);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        readStats(tag);
    }

    /** The stat tag shared with the crystal item. */
    public void writeStats(NBTTagCompound tag) {
        tag.setFloat("strength", strength);
        tag.setFloat("power", power);
        tag.setFloat("efficiency", efficiency);
        tag.setFloat("purity", purity);
        if (starry) {
            tag.setBoolean("starry", true);
        }
    }

    public void readStats(NBTTagCompound tag) {
        strength = tag.getFloat("strength");
        power = tag.getFloat("power");
        efficiency = tag.getFloat("efficiency");
        purity = tag.getFloat("purity");
        starry = tag.getBoolean("starry");
        empty = power <= MIN_POWER;
        powerPerTick = -1.0F;
        rfPerTick = -1;
    }

    @Override
    protected void writeSync(NBTTagCompound tag) {
        tag.setBoolean("E", empty);
        tag.setBoolean("S", starry);
        tag.setByte("F", facing);
        tag.setByte("C", color);
        tag.setBoolean("O", strength > 100.0F);
    }

    @Override
    protected void readSync(NBTTagCompound tag) {
        empty = tag.getBoolean("E");
        starry = tag.getBoolean("S");
        facing = tag.hasKey("F") ? tag.getByte("F") : 1;
        color = (byte) DRColor.clamp(tag.hasKey("C") ? tag.getByte("C") : DRColor.NATURAL);
        overchargedClient = tag.getBoolean("O");
    }

    @Override
    protected void onClientSync() {
        worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
        clientGeneration++;
    }

    /**
     * Bumped whenever a client crystal appears, disappears or changes colour or star flag, so collectors rebuild their
     * cached beam colours only then instead of looking crystals up every frame.
     */
    public static int clientGeneration;

    /**
     * Client: the last crystal removed, so break particles that arrive after the tile is gone (other players' breaks,
     * explosions) still use its colour.
     */
    public static int lastRemovedX;
    public static int lastRemovedY = -1;
    public static int lastRemovedZ;
    public static int lastRemovedColor = DRColor.NATURAL;
    public static boolean lastRemovedEmpty;

    @Override
    public void validate() {
        super.validate();
        if (worldObj != null && worldObj.isRemote) {
            clientGeneration++;
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (worldObj != null && worldObj.isRemote) {
            clientGeneration++;
            lastRemovedX = xCoord;
            lastRemovedY = yCoord;
            lastRemovedZ = zCoord;
            lastRemovedColor = color;
            lastRemovedEmpty = empty;
        }
    }

    /**
     * Places a random natural crystal: weak and partly charged, as in the original worldgen. An overcharged crystal
     * instead holds more than 100% strength and full power, with middling efficiency and low purity.
     */
    public static void spawnRandom(World world, Random random, int x, int y, int z, int color, int facing, boolean overcharged) {
        world.setBlock(x, y, z, DeepResonanceContent.crystal, 0, 2);
        TileCrystal crystal = at(world, x, y, z);
        if (crystal != null) {
            crystal.color = (byte) DRColor.clamp(color);
            crystal.facing = (byte) facing;
            if (overcharged) {
                float min = DeepResonanceConfig.overchargeMinStrength;
                float max = Math.max(min, DeepResonanceConfig.overchargeMaxStrength);
                crystal.setStats(min + random.nextFloat() * (max - min), 100.0F,
                        30.0F + random.nextFloat() * 50.0F, 5.0F + random.nextFloat() * 10.0F);
            } else {
                crystal.setStats(random.nextFloat() * 3.0F + 0.01F, random.nextFloat() * 60.0F + 0.2F,
                        random.nextFloat() * 3.0F + 0.1F, random.nextFloat() * 10.0F + 5.0F);
            }
        }
    }

    /** Sends the client mirror (empty, star, facing, colour, overcharge) after external stat changes. */
    public void syncNow() {
        sync();
    }

    /** Above 100% strength. */
    public boolean isOvercharged() {
        return strength > 100.0F;
    }

    /** Client mirror of {@link #isOvercharged()} for its sparks. */
    public boolean isOverchargedClient() {
        return overchargedClient;
    }
}
