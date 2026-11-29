package com.voidsrift.riftflux.cardinal;

import java.util.List;
import net.minecraftforge.common.BiomeManager.BiomeEntry;

/** Implemented on the Biomes O' Plenty selector when its optional mixin is active. */
public interface BopBiomePools {
    List<BiomeEntry>[] riftflux$getBopPools();
}
