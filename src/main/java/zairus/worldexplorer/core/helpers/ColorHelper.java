/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package zairus.worldexplorer.core.helpers;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Map;
import org.lwjgl.opengl.GL11;

public class ColorHelper {
    private static final Map<String, Int2IntMap> cachedStartEndBitMaps = new Object2ObjectOpenHashMap<String, Int2IntMap>();

    public static void glSetColor(int color) {
        ColorHelper.glSetColor(color, 1.0f);
    }

    public static void glSetColor(int color, float alpha) {
        GL11.glColor4f((float)((float)ColorHelper.getRGB('r', color) / 255.0f), (float)((float)ColorHelper.getRGB('g', color) / 255.0f), (float)((float)ColorHelper.getRGB('b', color) / 255.0f), (float)alpha);
    }

    private static int getRGB(char rgb, int color) {
        switch (rgb) {
            case 'r': {
                return ColorHelper.getInteger(color, 16, 23);
            }
            case 'g': {
                return ColorHelper.getInteger(color, 8, 15);
            }
            case 'b': {
                return ColorHelper.getInteger(color, 0, 7);
            }
        }
        return 0;
    }

    private static int getInteger(int source, int start, int end) {
        return ColorHelper.getInteger(source, ColorHelper.getBitMap(start, end));
    }

    private static int getInteger(int source, Int2IntMap bitMap) {
        int output = 0;
        for (Int2IntMap.Entry entry : bitMap.int2IntEntrySet()) {
            int bitLocation = entry.getIntKey();
            boolean bit = (source & 1 << bitLocation) != 0;
            if (!bit) continue;
            output += 1 << entry.getIntValue();
        }
        return output;
    }

    private static Int2IntMap getBitMap(int start, int end) {
        Int2IntMap bitMap;
        String cacheKey = start + "," + end;
        if (cachedStartEndBitMaps.containsKey(cacheKey)) {
            bitMap = cachedStartEndBitMaps.get(cacheKey);
        } else {
            bitMap = new Int2IntOpenHashMap();
            for (int i = start; i <= end; ++i) {
                bitMap.put(i, i - start);
            }
            cachedStartEndBitMaps.put(cacheKey, bitMap);
        }
        return bitMap;
    }
}
