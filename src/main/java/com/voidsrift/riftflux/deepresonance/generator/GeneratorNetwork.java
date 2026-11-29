package com.voidsrift.riftflux.deepresonance.generator;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.util.Constants;

/**
 * Generator multiblock networks of one world: block counts and the shared RF buffer. Stored per world (the original
 * used one static instance for every dimension, which mixed network IDs between dimensions).
 */
public final class GeneratorNetwork extends WorldSavedData {
    private static final String DATA_ID = "riftflux_deepresonance_generators";

    private final Int2ObjectOpenHashMap<Network> networks = new Int2ObjectOpenHashMap<Network>();
    private int lastId;

    public GeneratorNetwork(String id) {
        super(id);
    }

    public static GeneratorNetwork get(World world) {
        GeneratorNetwork data = (GeneratorNetwork) world.perWorldStorage.loadData(GeneratorNetwork.class, DATA_ID);
        if (data == null) {
            data = new GeneratorNetwork(DATA_ID);
            world.perWorldStorage.setData(DATA_ID, data);
        }
        return data;
    }

    public Network getOrCreate(int id) {
        Network network = networks.get(id);
        if (network == null) {
            network = new Network();
            networks.put(id, network);
        }
        return network;
    }

    public Network get(int id) {
        return networks.get(id);
    }

    public int newId() {
        markDirty();
        return ++lastId;
    }

    /** Drops networks that lost all their blocks. */
    void removeEmpty() {
        ObjectIterator<Int2ObjectMap.Entry<Network>> it = networks.int2ObjectEntrySet().fastIterator();
        while (it.hasNext()) {
            if (it.next().getValue().generatorBlocks <= 0) {
                it.remove();
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        networks.clear();
        NBTTagList list = tag.getTagList("networks", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            Network network = new Network();
            network.generatorBlocks = entry.getInteger("blocks");
            network.collectorBlocks = entry.getInteger("collectors");
            network.energy = entry.getInteger("energy");
            network.active = entry.getBoolean("active");
            network.startupCounter = entry.getInteger("startup");
            network.shutdownCounter = entry.getInteger("shutdown");
            networks.put(entry.getInteger("id"), network);
        }
        lastId = tag.getInteger("lastId");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        ObjectIterator<Int2ObjectMap.Entry<Network>> it = networks.int2ObjectEntrySet().fastIterator();
        while (it.hasNext()) {
            Int2ObjectMap.Entry<Network> e = it.next();
            Network network = e.getValue();
            NBTTagCompound entry = new NBTTagCompound();
            entry.setInteger("id", e.getIntKey());
            entry.setInteger("blocks", network.generatorBlocks);
            entry.setInteger("collectors", network.collectorBlocks);
            entry.setInteger("energy", network.energy);
            entry.setBoolean("active", network.active);
            entry.setInteger("startup", network.startupCounter);
            entry.setInteger("shutdown", network.shutdownCounter);
            list.appendTag(entry);
        }
        tag.setTag("networks", list);
        tag.setInteger("lastId", lastId);
    }

    public static final class Network {
        public int generatorBlocks;
        public int collectorBlocks;
        public int energy;
        public boolean active;
        public int startupCounter;
        public int shutdownCounter;
        /** Not saved: last collector RF/t, for tooltips. */
        public int lastRfPerTick;

        public int maxEnergy() {
            return generatorBlocks * com.voidsrift.riftflux.deepresonance.DeepResonanceConfig.rfPerGeneratorBlock;
        }
    }
}
