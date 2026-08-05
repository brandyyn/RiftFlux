package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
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
    public static int chargePerPoint = 6000;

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

        long worldAge = this.worldObj.getTotalWorldTime();
        boolean skybeam = this.worldObj.getBlock(this.xCoord, this.yCoord - 2, this.zCoord) == LegendGear.blockSkybeam
                && this.worldObj.canBlockSeeTheSky(this.xCoord, this.yCoord, this.zCoord);

        if (skybeam && this.contents != null && !this.worldObj.isRemote) {
            if (this.lastActiveWorldTime < worldAge - 2L) {
                this.storedCharge += worldAge - this.lastActiveWorldTime;
            } else if (this.worldObj.getClosestPlayer(this.xCoord, this.yCoord, this.zCoord, 128.0D) == null) {
                this.storedCharge++;
            }
        }

        this.lastActiveWorldTime = worldAge;

        int chargePoints = (int) (this.storedCharge / (long) chargePerPoint);
        this.storedCharge -= (long) chargePoints * (long) chargePerPoint;
        if (chargePoints > 0 && this.contents != null && this.contents.isItemStackDamageable() && !this.worldObj.isRemote) {
            this.contents.setItemDamage(Math.max(0, this.contents.getItemDamage() - chargePoints));
            this.markDirty();
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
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


