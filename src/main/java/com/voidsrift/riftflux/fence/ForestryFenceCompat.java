package com.voidsrift.riftflux.fence;

import forestry.api.arboriculture.EnumWoodType;
import forestry.arboriculture.render.IconProviderWood;
import forestry.arboriculture.tiles.TileWood;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/** Typed Forestry boundary; class loads only while rendering a Forestry fence. */
final class ForestryFenceCompat {
    private ForestryFenceCompat() {
    }

    static Object getWoodType(IBlockAccess blockAccess, int x, int y, int z) {
        TileWood tile = TileWood.getWoodTile(blockAccess, x, y, z);
        return tile == null ? null : tile.getWoodType();
    }

    static Object getWoodType(int metadata) {
        return EnumWoodType.VALUES[metadata >= 0 && metadata < EnumWoodType.VALUES.length ? metadata : 0];
    }

    static IIcon getBarkIcon(Object woodType) {
        return IconProviderWood.getBarkIcon((EnumWoodType)woodType);
    }

    static IIcon getPlankIcon(Object woodType) {
        return IconProviderWood.getPlankIcon((EnumWoodType)woodType);
    }
}
