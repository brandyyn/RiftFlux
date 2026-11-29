package com.voidsrift.riftflux.carvablepumpkins;

import java.util.Arrays;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Four world-facing, 16 by 16 carving masks. Rows run from top to bottom. */
public final class PumpkinFaceData {
    private static final String ITEM_TAG = "CarvablePumpkin";
    private static final String[] FACE_TAGS = {"Face2", "Face3", "Face4", "Face5"};
    private final int[][] faces = new int[4][16];
    public boolean lit;
    public boolean orangeOutline;
    public boolean outlineDisabled;
    public int tint = -1;

    public int[] face(int side) { return faces[side - 2]; }

    public void setFace(int side, int[] rows) {
        if (side < 2 || side > 5 || rows.length != 16) throw new IllegalArgumentException("Invalid pumpkin face");
        for (int i = 0; i < 16; i++) faces[side - 2][i] = rows[i] & 65535;
    }

    public boolean isEmpty() {
        for (int[] face : faces) for (int row : face) if (row != 0) return false;
        return true;
    }

    public void read(NBTTagCompound tag) {
        for (int side = 2; side <= 5; side++) {
            Arrays.fill(face(side), 0);
            if (!tag.hasKey(FACE_TAGS[side - 2], 11)) continue;
            int[] rows = tag.getIntArray(FACE_TAGS[side - 2]);
            if (rows.length == 16) setFace(side, rows);
        }
        lit = tag.getBoolean("Lit");
        orangeOutline = tag.getBoolean("OrangeOutline");
        outlineDisabled=tag.getBoolean("OutlineDisabled");
        tint = tag.hasKey("Tint", 3) ? tag.getInteger("Tint") : -1;
        if (tint != -1) tint &= 0xFFFFFF;
    }

    public void write(NBTTagCompound tag) {
        for (int side = 2; side <= 5; side++) tag.setIntArray(FACE_TAGS[side - 2], face(side).clone());
        tag.setBoolean("Lit", lit);
        tag.setBoolean("OrangeOutline", orangeOutline);
        tag.setBoolean("OutlineDisabled",outlineDisabled);
        tag.setInteger("Tint", tint);
    }

    /** Snapshot at pickup; blank, unlit pumpkins keep ordinary vanilla stacking. */
    public void writeToItem(ItemStack stack) {
        if (!lit && tint == -1 && !orangeOutline && !outlineDisabled && isEmpty()) {
            if (stack.hasTagCompound()) {
                stack.getTagCompound().removeTag(ITEM_TAG);
                if (stack.getTagCompound().hasNoTags()) stack.setTagCompound(null);
            }
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        write(tag);
        stack.setTagInfo(ITEM_TAG, tag);
    }

    /** Reads only existing item data. World-facing masks are deliberately not rotated. */
    public boolean readFromItem(ItemStack stack) {
        if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey(ITEM_TAG, 10)) return false;
        read(stack.getTagCompound().getCompoundTag(ITEM_TAG));
        return true;
    }

    // Vanilla pumpkin face, also used before client textures have been stitched.
    public static int[] vanillaFace() {
        return new int[] {0,0,0x0430,0x0E70,0x1E78,0x1E78,0x3E78,0x3C30,0,0x2928,0x3FFC,0x7FFC,0x6ED8,0x0848,0,0};
    }
}
