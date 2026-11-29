package com.voidsrift.riftflux.deepresonance.radiation;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap3D;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.util.Constants;

/**
 * Radiation sources of one world (the original kept every dimension in one map keyed by dimension). Saved per world;
 * worlds with sources are tracked by {@link RadiationEvents} so the periodic tick never scans idle worlds.
 */
public final class RadiationManager extends WorldSavedData {
    private static final String DATA_ID = "riftflux_deepresonance_radiation";

    final HashMap3D<RadiationSource> sources = new HashMap3D<RadiationSource>();

    public RadiationManager(String id) {
        super(id);
    }

    public static RadiationManager get(World world) {
        RadiationManager data = (RadiationManager) world.perWorldStorage.loadData(RadiationManager.class, DATA_ID);
        if (data == null) {
            data = new RadiationManager(DATA_ID);
            world.perWorldStorage.setData(DATA_ID, data);
        }
        if (!data.sources.isEmpty()) {
            RadiationEvents.track(world);
        }
        return data;
    }

    public static float radiusFor(float efficiency, float purity) {
        float radius = DeepResonanceConfig.minRadiationRadius
                + efficiency / 100.0F * (DeepResonanceConfig.maxRadiationRadius - DeepResonanceConfig.minRadiationRadius);
        return radius + radius * (100.0F - purity) * 0.002F;
    }

    public static float strengthFor(float strength, float purity) {
        float s = DeepResonanceConfig.minRadiationStrength
                + strength / 100.0F * (DeepResonanceConfig.maxRadiationStrength - DeepResonanceConfig.minRadiationStrength);
        return s + s * (100.0F - purity) * 0.005F;
    }

    /** Creates or feeds the source at a position. */
    public static void feed(World world, int x, int y, int z, float radius, float strength, int ticks) {
        if (!DeepResonanceConfig.radiation || world.isRemote) {
            return;
        }
        RadiationManager manager = get(world);
        RadiationSource source = manager.sources.get(x, y, z);
        if (source == null) {
            source = new RadiationSource(x, y, z);
            manager.sources.put(x, y, z, source);
            RadiationEvents.track(world);
        }
        source.update(radius, strength, ticks);
        manager.markDirty();
    }

    public int clear() {
        int count = sources.size();
        sources.clear();
        markDirty();
        return count;
    }

    public Iterable<RadiationSource> all() {
        return sources.values();
    }

    /** Highest strength felt at a point from any source, or 0. */
    public float strengthAt(World world, double x, double y, double z) {
        float max = 0.0F;
        ObjectIterator<RadiationSource> it = sources.values().iterator();
        while (it.hasNext()) {
            max = Math.max(max, it.next().strengthAt(world, x, y, z));
        }
        return max;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        sources.clear();
        NBTTagList list = tag.getTagList("sources", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound e = list.getCompoundTagAt(i);
            RadiationSource source = new RadiationSource(e.getInteger("x"), e.getInteger("y"), e.getInteger("z"));
            source.radius = e.getFloat("radius");
            source.maxStrength = e.getFloat("maxStrength");
            source.strength = e.getFloat("strength");
            sources.put(source.x, source.y, source.z, source);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        ObjectIterator<RadiationSource> it = sources.values().iterator();
        while (it.hasNext()) {
            RadiationSource source = it.next();
            NBTTagCompound e = new NBTTagCompound();
            e.setInteger("x", source.x);
            e.setInteger("y", source.y);
            e.setInteger("z", source.z);
            e.setFloat("radius", source.radius);
            e.setFloat("maxStrength", source.maxStrength);
            e.setFloat("strength", source.strength);
            list.appendTag(e);
        }
        tag.setTag("sources", list);
    }
}
