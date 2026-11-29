package com.voidsrift.riftflux.carvablepumpkins;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

/** Working copies belong to one editor; selecting presets never mutates the library. */
public final class PumpkinDrafts {
    private final Int2ObjectOpenHashMap<Draft> entries=new Int2ObjectOpenHashMap<Draft>();
    public Draft get(int preset) { return entries.get(preset); }
    public void remember(int preset,int[] rows,boolean orange) { remember(preset,rows,orange,false); }
    public void remember(int preset,int[] rows,boolean orange,boolean disabled) {
        Draft entry=entries.get(preset);
        if(entry==null) entries.put(preset,new Draft(rows,orange,disabled));
        else { System.arraycopy(rows,0,entry.rows,0,16);entry.orange=orange;entry.disabled=disabled; }
    }
    public void clearFrom(int first, int end) {
        for (int i = first; i < end; i++) entries.remove(i);
    }
    public void deleted(int preset,int previousCount) {
        entries.remove(preset);
        for(int i=preset+1;i<previousCount;i++) { Draft shifted=entries.remove(i);if(shifted!=null) entries.put(i-1,shifted); }
    }
    public static final class Draft {
        public final int[] rows;public boolean orange,disabled;
        private Draft(int[] rows,boolean orange,boolean disabled) { this.rows=rows.clone();this.orange=orange;this.disabled=disabled; }
    }
}
