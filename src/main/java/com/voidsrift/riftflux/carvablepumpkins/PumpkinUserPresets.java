package com.voidsrift.riftflux.carvablepumpkins;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** Personal presets live in the server's persistent player data. */
public final class PumpkinUserPresets {
    private static final String KEY = "RiftFluxPumpkinPresets";
    public static final int LIMIT = 256;
    public static final int ENTRY_BYTES = 33;

    private PumpkinUserPresets() {}

    static List<Entry> load(EntityPlayer player) {
        List<Entry> entries = new ArrayList<Entry>();
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data == null || !data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) return entries;
        NBTTagList tags = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getTagList(KEY, 10);
        for (int i = 0; i < tags.tagCount() && entries.size() < LIMIT; i++) {
            NBTTagCompound tag = tags.getCompoundTagAt(i);
            int[] rows = tag.getIntArray("Rows");
            if (rows.length == 16) {
                entries.add(new Entry(rows, tag.getBoolean("OrangeOutline"), tag.getBoolean("OutlineDisabled")));
            }
        }
        return entries;
    }

    static void store(EntityPlayer player, List<Entry> entries) {
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound persisted = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        NBTTagList tags = new NBTTagList();
        for (Entry entry : entries) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setIntArray("Rows", entry.rows.clone());
            tag.setBoolean("OrangeOutline", entry.orangeOutline);
            tag.setBoolean("OutlineDisabled", entry.outlineDisabled);
            tags.appendTag(tag);
        }
        if (entries.isEmpty()) persisted.removeTag(KEY);
        else persisted.setTag(KEY, tags);
        data.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
    }

    public static final class Entry {
        public final int[] rows;
        public final boolean orangeOutline, outlineDisabled;

        public Entry(int[] rows, boolean orangeOutline, boolean outlineDisabled) {
            this.rows = rows.clone();
            for (int i = 0; i < 16; i++) this.rows[i] &= 65535;
            this.orangeOutline = orangeOutline;
            this.outlineDisabled = outlineDisabled;
        }

        static Entry read(ByteBuf buf) {
            int style = buf.readUnsignedByte();
            if (style > 3) throw new IllegalArgumentException("Invalid pumpkin preset style");
            int[] rows = new int[16];
            for (int i = 0; i < rows.length; i++) rows[i] = buf.readUnsignedShort();
            return new Entry(rows, (style & 1) != 0, (style & 2) != 0);
        }

        void write(ByteBuf buf) {
            buf.writeByte((orangeOutline ? 1 : 0) | (outlineDisabled ? 2 : 0));
            for (int row : rows) buf.writeShort(row);
        }

        public boolean matches(Entry other) {
            return orangeOutline == other.orangeOutline && outlineDisabled == other.outlineDisabled
                    && java.util.Arrays.equals(rows, other.rows);
        }
    }
}
