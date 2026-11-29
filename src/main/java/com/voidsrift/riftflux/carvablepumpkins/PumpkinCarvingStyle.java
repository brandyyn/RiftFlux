package com.voidsrift.riftflux.carvablepumpkins;

/** Shared pixel colours for the editor, held items, and world geometry. */
public final class PumpkinCarvingStyle {
    private PumpkinCarvingStyle() {}
    public static int fill(boolean lit, int tint) { return !lit ? 0x170600 : tint < 0 ? 0xFFD34D : tint; }
    public static boolean darkPixel(int[] rows,int u,int v) {
        // A bottom-edge pixel must not acquire a stray left shadow.
        boolean below=v<15 && (rows[v+1]&(1<<u))!=0;
        boolean right=u<15 && (rows[v]&(1<<(u+1)))!=0;
        boolean above=v>0 && (rows[v-1]&(1<<u))!=0;
        boolean left=u>0 && (rows[v]&(1<<(u-1)))!=0;
        return below && (!above || (!left && right));
    }
    public static int pixel(int[] rows,int u,int v,boolean lit,int tint,boolean orange) {
        int mid=!lit&&orange?0x8F430D:fill(lit,tint);
        return darkPixel(rows,u,v)?outline(lit,tint,orange):mid;
    }
    public static int pixel(int[] rows,int u,int v,boolean lit,int tint,boolean orange,boolean disabled) {
        // The two persisted style flags encode dark, orange, off, and black.
        if(disabled) {
            if(orange && darkPixel(rows,u,v)) return lit&&tint>=0?shade(tint,.06F):0x000000;
            return fill(lit,tint);
        }
        return pixel(rows,u,v,lit,tint,orange);
    }
    public static int outline(boolean lit, int tint, boolean orangeOutline) {
        if (!lit) return orangeOutline ? 0x562407 : 0x0D0300;
        if (tint < 0) return orangeOutline ? 0xF09C37 : 0x4A1706;
        return shade(tint, orangeOutline ? .65F : .18F);
    }
    private static int shade(int rgb, float amount) {
        return (int)(((rgb >> 16) & 255) * amount) << 16
                | (int)(((rgb >> 8) & 255) * amount) << 8 | (int)((rgb & 255) * amount);
    }
}
