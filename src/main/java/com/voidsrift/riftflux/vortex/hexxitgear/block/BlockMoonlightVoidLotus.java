package com.voidsrift.riftflux.vortex.hexxitgear.block;

import com.voidsrift.riftflux.ModConfig;

/**
 * Moonlit Void Lotus variant. The client renderer adds a full-bright overlay
 * at night so the original hexbiscus pixels glow without emitting block light.
 */
public final class BlockMoonlightVoidLotus extends BlockVoidLotus {
    public BlockMoonlightVoidLotus() {
        super(ModConfig.moonlightVoidLotusDropChancePercent);
    }
}
