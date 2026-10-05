package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class TileEntityPedestal extends TileEntityJar {
    private static final int REDSTONE_PULSE_TICKS = 4;

    public long lastActiveWorldTime;
    public long storedCharge;
    private int redstonePulseTicks;
    /** Ticks per restored durability point; set from the pedestalTicksPerDurability config. */
    public static int chargePerPoint = 1200;
    /** Set from the pedestalLegacyCharging config: original unpowered-beam, no-player-nearby, 6000-tick rules. */
    public static boolean legacyCharging;
    private static final long LEGACY_CHARGE_PER_POINT = 6000L;
    /** Set from config: how far above a skybeam a pedestal can be and still sit in its beam. */
    public static int beamReach = 4;
    /** Set from config: durability-rate multipliers at full and new moon, interpolated by moon phase. */
    public static float fullMoonChargeMultiplier = 3.0F;
    public static float newMoonChargeMultiplier = 0.25F;
    private static final int CHARGE_INTERVAL = 100;
    /** Non-legacy charge is stored in hundredths of a tick so fractional multipliers accumulate exactly. */
    private static final long CHARGE_UNITS = 100L;

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
        return oldBlock != newBlock;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 4, tag);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return super.getRenderBoundingBox().expand(1.5D, 1.5D, 1.5D);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.lastActiveWorldTime = tag.getLong("lastWorldTime");
        if (this.lastActiveWorldTime == 0L && this.worldObj != null) {
            this.lastActiveWorldTime = this.worldObj.getTotalWorldTime();
        }
        this.storedCharge = tag.getLong("storedCharge");
        this.redstonePulseTicks = tag.getInteger("redstonePulseTicks");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setLong("lastWorldTime", this.lastActiveWorldTime);
        tag.setLong("storedCharge", this.storedCharge);
        tag.setInteger("redstonePulseTicks", this.redstonePulseTicks);
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (this.worldObj == null) {
            return;
        }

        if (!this.worldObj.isRemote && this.redstonePulseTicks > 0) {
            this.redstonePulseTicks--;
            if (this.redstonePulseTicks == 0) {
                this.notifyRedstoneNeighbors();
                this.markDirty();
            }
        }

        if (this.worldObj.isRemote) {
            return;
        }
        long worldAge = this.worldObj.getTotalWorldTime();
        long chargePerPointUnits;
        if (legacyCharging) {
            if (this.contents != null) {
                this.tickLegacyCharge(worldAge);
            }
            chargePerPointUnits = LEGACY_CHARGE_PER_POINT;
        } else {
            // Charge accrues over time, so it is sampled on a staggered interval rather than every tick.
            if (this.contents != null && (worldAge + this.xCoord + this.zCoord) % CHARGE_INTERVAL == 0L) {
                TileEntitySkybeam beam = this.findSkybeamBelow();
                if (beam != null && beam.getStrength() > 0) {
                    float multiplier = newMoonChargeMultiplier
                            + (fullMoonChargeMultiplier - newMoonChargeMultiplier) * beam.getMoonPhaseFactor();
                    this.storedCharge += Math.round(CHARGE_INTERVAL * CHARGE_UNITS * multiplier);
                }
            }
            chargePerPointUnits = (long) chargePerPoint * CHARGE_UNITS;
        }
        this.lastActiveWorldTime = worldAge;

        int chargePoints = (int) (this.storedCharge / chargePerPointUnits);
        this.storedCharge -= (long) chargePoints * chargePerPointUnits;
        if (chargePoints > 0 && this.contents != null && this.contents.isItemStackDamageable()) {
            this.contents.setItemDamage(Math.max(0, this.contents.getItemDamage() - chargePoints));
            this.markDirty();
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    /**
     * The skybeam at most {@link #beamReach} blocks below, or null. Blocks in between do not matter, but another
     * pedestal in between does: only the lowest pedestal above a beam charges.
     */
    private TileEntitySkybeam findSkybeamBelow() {
        for (int dy = 1; dy <= beamReach; dy++) {
            TileEntity tile = this.worldObj.getTileEntity(this.xCoord, this.yCoord - dy, this.zCoord);
            if (tile instanceof TileEntitySkybeam) {
                return (TileEntitySkybeam) tile;
            }
            if (tile instanceof TileEntityPedestal) {
                return null;
            }
        }
        return null;
    }

    /** Original rules: any skybeam two below with open sky, only while no player is within 128 blocks. */
    private void tickLegacyCharge(long worldAge) {
        if (this.worldObj.getBlock(this.xCoord, this.yCoord - 2, this.zCoord) != LegendGear.blockSkybeam
                || !this.worldObj.canBlockSeeTheSky(this.xCoord, this.yCoord, this.zCoord)) {
            return;
        }
        if (this.lastActiveWorldTime < worldAge - 2L) {
            // A gap means the chunk was unloaded, so that time is caught up.
            this.storedCharge += worldAge - this.lastActiveWorldTime;
        } else if ((worldAge + this.xCoord + this.zCoord) % 20L == 0L
                && this.worldObj.getClosestPlayer(this.xCoord, this.yCoord, this.zCoord, 128.0D) == null) {
            // Same average as one point per tick, but the 128-block player search runs once a second.
            this.storedCharge += 20L;
        }
    }

    public boolean isRedstonePulsing() {
        return this.redstonePulseTicks > 0;
    }

    public void triggerRedstonePulse() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }

        this.redstonePulseTicks = REDSTONE_PULSE_TICKS;
        this.markDirty();
        this.notifyRedstoneNeighbors();
    }

    private void notifyRedstoneNeighbors() {
        Block block = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, block);
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord - 1, this.zCoord, block);
        this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord - 2, this.zCoord, block);
        this.worldObj.func_147453_f(this.xCoord, this.yCoord, this.zCoord, block);
        this.worldObj.func_147453_f(this.xCoord, this.yCoord - 1, this.zCoord, block);
        this.worldObj.func_147453_f(this.xCoord, this.yCoord - 2, this.zCoord, block);
        this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }
}


