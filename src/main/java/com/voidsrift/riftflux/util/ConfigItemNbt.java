package com.voidsrift.riftflux.util;

import cpw.mods.fml.common.FMLLog;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Shared NBT syntax for configured item outputs. An item may carry NBT written
 * straight after its ID, exactly as in /give:
 * {@code Thaumcraft:ItemWispEssence{Aspects:[{key:"ordo",amount:2}]}}.
 *
 * Parsers call {@link #extract} on a raw config entry before splitting it, so
 * separators such as '|', ',', '@' or '*' inside the NBT never break a row.
 * The tag is parsed once at config load; each produced stack gets its own copy.
 */
public final class ConfigItemNbt {
    private ConfigItemNbt() {
    }

    /** A config entry with its NBT block removed. */
    public static final class Entry {
        /** The entry text without the NBT block, ready for the normal parser. */
        public final String text;
        /** The parsed tag, or null when the entry has no NBT. */
        public final NBTTagCompound tag;

        private Entry(String text, NBTTagCompound tag) {
            this.text = text;
            this.tag = tag;
        }
    }

    /**
     * Removes the first top-level {@code {...}} block from an entry and parses
     * it. Returns the entry unchanged when it has no NBT, or null after logging
     * a warning when the NBT is unbalanced or invalid, so the caller can skip
     * the row instead of producing an item without its intended data.
     */
    public static Entry extract(String entry, String setting) {
        if (entry == null) {
            return null;
        }
        int start = entry.indexOf('{');
        if (start < 0) {
            return new Entry(entry, null);
        }
        int end = matchingBrace(entry, start);
        if (end < 0) {
            FMLLog.warning("[RiftFlux] Ignoring %s entry with unbalanced NBT braces: %s", setting, entry);
            return null;
        }
        NBTTagCompound tag = parse(entry.substring(start, end + 1));
        if (tag == null) {
            FMLLog.warning("[RiftFlux] Ignoring %s entry with invalid NBT: %s", setting, entry);
            return null;
        }
        return new Entry(entry.substring(0, start) + entry.substring(end + 1), tag);
    }

    /** Gives the stack its own copy of a configured tag; a null tag leaves it unchanged. */
    public static ItemStack apply(ItemStack stack, NBTTagCompound tag) {
        if (stack != null && tag != null) {
            stack.setTagCompound((NBTTagCompound) tag.copy());
        }
        return stack;
    }

    private static NBTTagCompound parse(String nbt) {
        try {
            NBTBase parsed = JsonToNBT.func_150315_a(nbt);
            return parsed instanceof NBTTagCompound ? (NBTTagCompound) parsed : null;
        } catch (NBTException exception) {
            return null;
        }
    }

    /** Finds the brace closing the one at {@code start}, skipping quoted text. */
    private static int matchingBrace(String text, int start) {
        int depth = 0;
        boolean quoted = false;
        for (int index = start; index < text.length(); index++) {
            char character = text.charAt(index);
            if (quoted) {
                if (character == '\\') {
                    index++;
                } else if (character == '"') {
                    quoted = false;
                }
            } else if (character == '"') {
                quoted = true;
            } else if (character == '{') {
                depth++;
            } else if (character == '}' && --depth == 0) {
                return index;
            }
        }
        return -1;
    }
}
