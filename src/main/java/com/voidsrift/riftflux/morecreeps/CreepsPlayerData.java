package com.voidsrift.riftflux.morecreeps;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/**
 * Per-player More Creeps state. Replaces the 1.12.2 player capabilities: {@code ILawyerFine},
 * {@code ICaveDrums} and {@code IPlayerJumping}. The fine and drum timer are saved with the player; the
 * jump flag is the live key state the client reports through {@code MessageSetJumping}.
 */
public final class CreepsPlayerData implements IExtendedEntityProperties {
    public static final String EXT_PROP_NAME = "RiftFluxMoreCreeps";

    private int fine;
    private int drumsTime;
    private boolean jumping;
    private boolean sprinting;
    /** Saved progress counters for tiered achievements (Floobs killed, prisoners freed, ...), keyed by counter name. */
    private final Object2IntOpenHashMap<String> counters = new Object2IntOpenHashMap<String>();

    /** Registered for every player in {@code EntityConstructing} by {@link MoreCreepsEvents}. */
    public static CreepsPlayerData get(EntityPlayer player) {
        return (CreepsPlayerData) player.getExtendedProperties(EXT_PROP_NAME);
    }

    public static void register(EntityPlayer player) {
        player.registerExtendedProperties(EXT_PROP_NAME, new CreepsPlayerData());
    }

    @Override
    public void saveNBTData(NBTTagCompound compound) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("LawyerFine", fine);
        tag.setInteger("CaveDrums", drumsTime);
        NBTTagCompound counterTag = new NBTTagCompound();
        for (Object2IntMap.Entry<String> entry : counters.object2IntEntrySet()) {
            counterTag.setInteger(entry.getKey(), entry.getIntValue());
        }
        tag.setTag("Counters", counterTag);
        compound.setTag(EXT_PROP_NAME, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound compound) {
        NBTTagCompound tag = compound.getCompoundTag(EXT_PROP_NAME);
        fine = tag.getInteger("LawyerFine");
        drumsTime = tag.getInteger("CaveDrums");
        counters.clear();
        NBTTagCompound counterTag = tag.getCompoundTag("Counters");
        for (Object key : counterTag.func_150296_c()) {
            counters.put((String) key, counterTag.getInteger((String) key));
        }
    }

    @Override
    public void init(Entity entity, World world) {
    }

    public int getFine() {
        return fine;
    }

    public void setFine(int value) {
        fine = Math.max(0, value);
    }

    public void addFine(int amount) {
        setFine(fine + amount);
    }

    public void takeFine(int amount) {
        setFine(fine - amount);
    }

    public int getDrumsTime() {
        return drumsTime;
    }

    public void setDrumsTime(int value) {
        drumsTime = value;
    }

    public boolean getJumping() {
        return jumping;
    }

    public void setJumping(boolean value) {
        jumping = value;
    }

    /** Live sprint key state reported with the jump key (steers galloping mounts). */
    public boolean getSprinting() {
        return sprinting;
    }

    public void setSprinting(boolean value) {
        sprinting = value;
    }

    public int getCounter(String key) {
        return counters.getInt(key);
    }

    public void copyCountersFrom(CreepsPlayerData other) {
        counters.clear();
        counters.putAll(other.counters);
    }

    /** Adds one to the counter and returns the new value. */
    public int incrementCounter(String key) {
        int value = counters.getInt(key) + 1;
        counters.put(key, value);
        return value;
    }
}
