package com.voidsrift.riftflux.deepresonance.generator;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.radiation.RadiationManager;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import com.voidsrift.riftflux.deepresonance.tile.TileDR;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;

/**
 * Sits on a generator and drains nearby crystals into its network. Crystal positions are packed relative offsets
 * (one byte per axis) with a parallel array of cached crystal tiles, so the per-tick drain does no world lookups. The
 * crystal search runs only when the network switches on or off, as in the original.
 */
public class TileEnergyCollector extends TileDR {
    private static final int DRAIN_INTERVAL = 20;
    private final IntArrayList crystals = new IntArrayList();
    private TileCrystal[] crystalTiles = new TileCrystal[0];
    private boolean lasersActive;
    private int laserStartup;
    private int networkId = -1;
    private TileGenerator generatorBelow;
    private boolean generatorChecked;

    public static int pack(int dx, int dy, int dz) {
        return (dx & 255) << 16 | (dy & 255) << 8 | dz & 255;
    }

    public static int unpackX(int packed) {
        return (byte) (packed >> 16);
    }

    public static int unpackY(int packed) {
        return (byte) (packed >> 8);
    }

    public static int unpackZ(int packed) {
        return (byte) packed;
    }

    /** Client beam cache: 0 no crystal, 1 solid beam, 2 star beam; colours as beam RGB. */
    public static final byte BEAM_NONE = 0;
    public static final byte BEAM_SOLID = 1;
    public static final byte BEAM_STAR = 2;
    private byte[] beamKinds = new byte[0];
    private int[] beamColors = new int[0];
    private int beamGeneration = -1;

    /** Rebuilds the client beam cache only after a crystal changed somewhere ({@link TileCrystal#clientGeneration}). */
    @SideOnly(Side.CLIENT)
    public void refreshBeams() {
        if (beamGeneration == TileCrystal.clientGeneration && beamKinds.length == crystals.size()) {
            return;
        }
        beamGeneration = TileCrystal.clientGeneration;
        int n = crystals.size();
        if (beamKinds.length != n) {
            beamKinds = new byte[n];
            beamColors = new int[n];
        }
        for (int i = 0; i < n; i++) {
            int p = crystals.getInt(i);
            TileCrystal crystal = TileCrystal.at(worldObj, xCoord + unpackX(p), yCoord + unpackY(p), zCoord + unpackZ(p));
            if (crystal == null) {
                beamKinds[i] = BEAM_NONE;
            } else {
                beamKinds[i] = crystal.isStarry() ? BEAM_STAR : BEAM_SOLID;
                beamColors[i] = com.voidsrift.riftflux.deepresonance.DRColor.beam(crystal.getColor());
            }
        }
    }

    public byte beamKind(int i) {
        return beamKinds[i];
    }

    public int beamColor(int i) {
        return beamColors[i];
    }

    public IntArrayList getCrystals() {
        return crystals;
    }

    public boolean areLasersActive() {
        return lasersActive;
    }

    public int getLaserStartup() {
        return laserStartup;
    }

    @Override
    public void onNeighborChanged() {
        generatorChecked = false;
    }

    private TileGenerator generator() {
        if (!generatorChecked || generatorBelow != null && generatorBelow.isInvalid()) {
            generatorChecked = true;
            TileEntity te = worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
            generatorBelow = te instanceof TileGenerator ? (TileGenerator) te : null;
        }
        return generatorBelow;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) {
            if (laserStartup > 0) {
                laserStartup--;
            }
            if (lasersActive && DeepResonanceConfig.powderStarBeams) {
                com.voidsrift.riftflux.deepresonance.client.StarBeamParticles.tick(this);
            }
            return;
        }
        boolean active = false;
        int startup = 0;
        GeneratorNetwork.Network network = null;
        GeneratorNetwork data = null;
        TileGenerator generator = generator();
        if (generator != null) {
            data = data();
            if (networkId != generator.getNetworkId()) {
                if (networkId >= 0 && data.get(networkId) != null) {
                    data.get(networkId).collectorBlocks--;
                }
                networkId = generator.getNetworkId();
                if (networkId >= 0) {
                    data.getOrCreate(networkId).collectorBlocks++;
                }
                data.markDirty();
                markDirty();
            }
            network = generator.getNetwork();
            if (network != null) {
                if (network.active) {
                    // Crystals drain in one-second batches (same total RF, one world write per crystal per second
                    // instead of every tick); the generator's buffer smooths delivery. Staggered per collector.
                    if ((worldObj.getTotalWorldTime() + xCoord + zCoord & 0x7FFFFFFF) % DRAIN_INTERVAL == 0) {
                        int rf = drainCrystals(DRAIN_INTERVAL);
                        network.lastRfPerTick = rf / DRAIN_INTERVAL;
                        int newEnergy = (int) Math.min((long) network.energy + rf, network.maxEnergy());
                        if (newEnergy != network.energy) {
                            network.energy = newEnergy;
                            data.markDirty();
                        }
                    }
                    active = true;
                } else {
                    network.lastRfPerTick = 0;
                }
                startup = network.startupCounter;
            }
        } else if (networkId >= 0) {
            networkId = -1;
            markDirty();
        }
        boolean startupBegan = startup > 0 && laserStartup == 0;
        if (active != lasersActive || startupBegan || startup == 0 && laserStartup != 0) {
            boolean doFind = lasersActive != active || startup > DeepResonanceConfig.startupTime - 5;
            lasersActive = active;
            laserStartup = startup;
            markDirty();
            if (doFind && network != null) {
                findCrystals(network);
            }
            // The client counts the start-up down itself; only phase changes are sent.
            sync();
        } else {
            laserStartup = startup;
        }
    }

    /** Drains every powered crystal by {@code ticks} ticks; returns the RF of the whole batch. */
    private int drainCrystals(int ticks) {
        long rf = 0;
        boolean changed = false;
        // Radiation is fed once per batch (once a second, as originally), from impure crystals only.
        boolean doRadiation = DeepResonanceConfig.radiation;
        float radiationRadius = 0.0F;
        float radiationStrength = 0.0F;
        for (int i = crystals.size() - 1; i >= 0; i--) {
            TileCrystal crystal = crystalTile(i);
            if (crystal == null || crystal.getPower() <= TileCrystal.MIN_POWER) {
                if (crystal != null) {
                    crystal.setGlowing(false);
                }
                removeCrystal(i);
                changed = true;
                continue;
            }
            crystal.setGlowing(true);
            float power = crystal.getPower();
            float drain = crystal.getPowerPerTick() * ticks;
            if (power < drain) {
                // Last partial batch: only the ticks the remaining power covers.
                rf += (long) (crystal.getRfPerTick() * (power / crystal.getPowerPerTick()));
                crystal.setPower(0.0F);
            } else {
                crystal.setPower(power - drain);
                rf += (long) crystal.getRfPerTick() * ticks;
                if (doRadiation && crystal.getPurity() < 99.0F) {
                    radiationRadius = Math.max(radiationRadius, RadiationManager.radiusFor(crystal.getEfficiency(), crystal.getPurity()));
                    radiationStrength += RadiationManager.strengthFor(crystal.getStrength(), crystal.getPurity());
                }
            }
        }
        if (radiationRadius > 0.1F) {
            RadiationManager.feed(worldObj, xCoord, yCoord, zCoord, radiationRadius, radiationStrength, ticks);
        }
        if (changed) {
            markDirty();
            sync();
        }
        return (int) Math.min(Integer.MAX_VALUE, rf);
    }

    private TileCrystal crystalTile(int i) {
        TileCrystal crystal = crystalTiles[i];
        if (crystal == null || crystal.isInvalid()) {
            int packed = crystals.getInt(i);
            crystal = TileCrystal.at(worldObj, xCoord + unpackX(packed), yCoord + unpackY(packed), zCoord + unpackZ(packed));
            crystalTiles[i] = crystal;
        }
        return crystal;
    }

    private void removeCrystal(int i) {
        crystals.removeInt(i);
        TileCrystal[] next = new TileCrystal[crystals.size()];
        System.arraycopy(crystalTiles, 0, next, 0, i);
        System.arraycopy(crystalTiles, i + 1, next, i, next.length - i);
        crystalTiles = next;
    }

    public void disableCrystalGlow() {
        for (int i = 0; i < crystals.size(); i++) {
            TileCrystal crystal = crystalTile(i);
            if (crystal != null) {
                crystal.setGlowing(false);
            }
        }
    }

    /** Adds a crystal placed by a pedestal when the network supports it. */
    public void addCrystal(int x, int y, int z) {
        GeneratorNetwork.Network network = networkId < 0 ? null : data().get(networkId);
        if (network == null) {
            return;
        }
        int supportedRf = network.generatorBlocks * DeepResonanceConfig.maxRFInputPerBlock;
        for (int i = 0; i < crystals.size(); i++) {
            TileCrystal crystal = crystalTile(i);
            if (crystal != null && crystal.getPower() > TileCrystal.MIN_POWER) {
                supportedRf -= crystal.getRfPerTick();
            }
        }
        IntArrayList next = new IntArrayList(crystals);
        if (tryAdd(x, y, z, network, next, supportedRf) >= 0 && next.size() != crystals.size()) {
            setCrystals(next);
            markDirty();
            sync();
        }
    }

    private static final int TOO_MANY = -1;
    private static final int TOO_MUCH_POWER = -2;

    private int tryAdd(int x, int y, int z, GeneratorNetwork.Network network, IntArrayList target, int supportedRf) {
        TileCrystal crystal = TileCrystal.at(worldObj, x, y, z);
        if (crystal == null || crystal.getPower() <= TileCrystal.MIN_POWER) {
            return supportedRf;
        }
        int packed = pack(x - xCoord, y - yCoord, z - zCoord);
        if (crystal.isGlowing() && !crystals.contains(packed)) {
            // Already powering another generator.
            return supportedRf;
        }
        if (target.contains(packed)) {
            return supportedRf;
        }
        if (target.size() >= network.generatorBlocks * DeepResonanceConfig.maxCrystalsPerBlock) {
            crystal.setGlowing(false);
            return TOO_MANY;
        }
        if (crystal.getRfPerTick() > supportedRf) {
            crystal.setGlowing(false);
            return TOO_MUCH_POWER;
        }
        target.add(packed);
        crystal.setGlowing(lasersActive);
        return supportedRf - crystal.getRfPerTick();
    }

    private void findCrystals(GeneratorNetwork.Network network) {
        IntArrayList found = new IntArrayList();
        int supportedRf = network.generatorBlocks * DeepResonanceConfig.maxRFInputPerBlock;
        boolean tooMany = false;
        boolean tooMuch = false;
        int h = DeepResonanceConfig.collectorHorizontalRange;
        int v = DeepResonanceConfig.collectorVerticalRange;
        for (int y = Math.max(0, yCoord - v); y <= Math.min(worldObj.getHeight() - 1, yCoord + v); y++) {
            for (int x = xCoord - h; x <= xCoord + h; x++) {
                for (int z = zCoord - h; z <= zCoord + h; z++) {
                    if (worldObj.getBlock(x, y, z) == DeepResonanceContent.crystal) {
                        int result = tryAdd(x, y, z, network, found, supportedRf);
                        if (result == TOO_MANY) {
                            tooMany = true;
                        } else if (result == TOO_MUCH_POWER) {
                            tooMuch = true;
                        } else {
                            supportedRf = result;
                        }
                    }
                }
            }
        }
        if (!found.equals(crystals)) {
            for (int i = 0; i < crystals.size(); i++) {
                if (!found.contains(crystals.getInt(i))) {
                    TileCrystal old = crystalTile(i);
                    if (old != null) {
                        old.setGlowing(false);
                    }
                }
            }
            setCrystals(found);
            markDirty();
        }
        if (lasersActive && (tooMany || tooMuch)) {
            ChatComponentTranslation message = new ChatComponentTranslation(tooMany
                    ? "riftflux.deepresonance.too_many_crystals" : "riftflux.deepresonance.too_powerful_crystals");
            for (Object o : worldObj.getEntitiesWithinAABB(net.minecraft.entity.player.EntityPlayer.class,
                    AxisAlignedBB.getBoundingBox(xCoord - 10, yCoord - 10, zCoord - 10, xCoord + 11, yCoord + 11, zCoord + 11))) {
                ((net.minecraft.entity.player.EntityPlayer) o).addChatComponentMessage(message);
            }
        }
    }

    private void setCrystals(IntArrayList values) {
        crystals.clear();
        crystals.addAll(values);
        crystalTiles = new TileCrystal[crystals.size()];
        beamGeneration = -1;
    }

    /** Called when the collector block breaks. */
    public void onRemoved() {
        disableCrystalGlow();
        if (networkId >= 0 && !worldObj.isRemote) {
            GeneratorNetwork data = data();
            GeneratorNetwork.Network network = data.get(networkId);
            if (network != null) {
                network.collectorBlocks--;
                data.markDirty();
            }
        }
    }

    /** The world's network data, looked up once per tile (the instance lives as long as the world). */
    private GeneratorNetwork networkData;

    private GeneratorNetwork data() {
        if (networkData == null) {
            networkData = GeneratorNetwork.get(worldObj);
        }
        return networkData;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        tag.setInteger("networkId", networkId);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        networkId = tag.hasKey("networkId") ? tag.getInteger("networkId") : -1;
    }

    @Override
    protected void writeSync(NBTTagCompound tag) {
        tag.setIntArray("crystals", crystals.toIntArray());
        tag.setBoolean("active", lasersActive);
        tag.setInteger("startup", laserStartup);
    }

    @Override
    protected void readSync(NBTTagCompound tag) {
        setCrystals(new IntArrayList(tag.getIntArray("crystals")));
        lasersActive = tag.getBoolean("active");
        laserStartup = tag.getInteger("startup");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        int h = DeepResonanceConfig.collectorHorizontalRange;
        int v = DeepResonanceConfig.collectorVerticalRange;
        return AxisAlignedBB.getBoundingBox(xCoord - h, yCoord - v, zCoord - h, xCoord + h + 1, yCoord + v + 2, zCoord + h + 1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 128.0D * 128.0D;
    }
}
