package com.voidsrift.riftflux.deepresonance.generator;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileDR;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Starts and stops adjacent generator networks with a redstone signal. The redstone state is read on neighbour change,
 * not polled. The client only mirrors the phase (idle, starting, running, stopping) for the engine sounds and receives
 * it when the phase changes, not every start-up tick.
 */
public class TileGeneratorController extends TileDR {
    public static final int IDLE = 0;
    public static final int STARTING = 1;
    public static final int RUNNING = 2;
    public static final int STOPPING = 3;

    private static final ForgeDirection[] DIRS = ForgeDirection.VALID_DIRECTIONS;

    private boolean powered;
    private boolean poweredChecked;
    private int phase;
    private long nextWarning;
    private final int[] seen = new int[6];
    private Object sounds;

    public int getPhase() {
        return phase;
    }

    public boolean isPowered() {
        return powered;
    }

    @Override
    public void onNeighborChanged() {
        boolean now = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
        if (now != powered) {
            powered = now;
            markDirty();
            int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, now ? meta | 4 : meta & ~4, 2);
        }
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) {
            updateSounds();
            return;
        }
        if (!poweredChecked) {
            // Neighbour events cover later changes; the first check covers a controller placed next to a live signal.
            poweredChecked = true;
            onNeighborChanged();
        }
        int seenCount = 0;
        int newPhase = IDLE;
        boolean dirty = false;
        GeneratorNetwork data = null;
        for (ForgeDirection dir : DIRS) {
            int x = xCoord + dir.offsetX, y = yCoord + dir.offsetY, z = zCoord + dir.offsetZ;
            if (worldObj.getBlock(x, y, z) != DeepResonanceContent.generator) {
                continue;
            }
            TileEntity te = worldObj.getTileEntity(x, y, z);
            if (!(te instanceof TileGenerator)) {
                continue;
            }
            TileGenerator generator = (TileGenerator) te;
            int id = generator.getNetworkId();
            if (id < 0 || contains(seen, seenCount, id)) {
                continue;
            }
            seen[seenCount++] = id;
            if (data == null) {
                data = GeneratorNetwork.get(worldObj);
            }
            GeneratorNetwork.Network network = data.getOrCreate(id);
            if (powered && network.collectorBlocks == 1) {
                dirty |= handleActivate(network, generator);
            } else {
                if (powered) {
                    warn(network.collectorBlocks < 1 ? "riftflux.deepresonance.no_collector"
                            : "riftflux.deepresonance.too_many_collectors");
                }
                dirty |= handleDeactivate(network, generator);
            }
            newPhase = phaseOf(network);
        }
        if (dirty) {
            data.markDirty();
        }
        if (newPhase != phase) {
            phase = newPhase;
            markDirty();
            sync();
        }
    }

    private static int phaseOf(GeneratorNetwork.Network network) {
        if (network.startupCounter > 0) {
            return STARTING;
        }
        if (network.shutdownCounter > 0) {
            return STOPPING;
        }
        return network.active ? RUNNING : IDLE;
    }

    private static boolean contains(int[] values, int count, int value) {
        for (int i = 0; i < count; i++) {
            if (values[i] == value) {
                return true;
            }
        }
        return false;
    }

    private boolean handleActivate(GeneratorNetwork.Network network, TileGenerator generator) {
        if (network.active && network.shutdownCounter == 0) {
            return false;
        }
        int startup = network.startupCounter == 0 ? DeepResonanceConfig.startupTime : network.startupCounter;
        startup--;
        if (startup <= 0) {
            startup = 0;
            generator.activate(true);
        }
        network.shutdownCounter = 0;
        network.startupCounter = startup;
        return true;
    }

    private boolean handleDeactivate(GeneratorNetwork.Network network, TileGenerator generator) {
        if (!network.active && network.shutdownCounter == 0 && network.startupCounter == 0) {
            return false;
        }
        int shutdown = network.shutdownCounter;
        if (network.active || network.startupCounter != 0) {
            shutdown = DeepResonanceConfig.shutdownTime;
            generator.activate(false);
        }
        shutdown = Math.max(0, shutdown - 1);
        network.startupCounter = 0;
        network.shutdownCounter = shutdown;
        return true;
    }

    /** Chat warning to nearby players, at most every 5 seconds. */
    private void warn(String key) {
        long now = worldObj.getTotalWorldTime();
        if (now < nextWarning) {
            return;
        }
        nextWarning = now + 100;
        for (Object o : worldObj.getEntitiesWithinAABB(EntityPlayer.class, AxisAlignedBB.getBoundingBox(
                xCoord - 10, yCoord - 10, zCoord - 10, xCoord + 11, yCoord + 11, zCoord + 11))) {
            ((EntityPlayer) o).addChatComponentMessage(new ChatComponentTranslation(key));
        }
    }

    @SideOnly(Side.CLIENT)
    private void updateSounds() {
        if (DeepResonanceConfig.generatorVolume < 0.01F) {
            return;
        }
        if (sounds == null) {
            sounds = new com.voidsrift.riftflux.deepresonance.client.ControllerSounds(this);
        }
        ((com.voidsrift.riftflux.deepresonance.client.ControllerSounds) sounds).update(phase);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (worldObj != null && worldObj.isRemote && sounds != null) {
            stopSounds();
        }
    }

    @SideOnly(Side.CLIENT)
    private void stopSounds() {
        ((com.voidsrift.riftflux.deepresonance.client.ControllerSounds) sounds).stopAll();
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        tag.setBoolean("powered", powered);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        powered = tag.getBoolean("powered");
    }

    @Override
    protected void writeSync(NBTTagCompound tag) {
        tag.setByte("phase", (byte) phase);
    }

    @Override
    protected void readSync(NBTTagCompound tag) {
        phase = tag.getByte("phase");
    }
}
