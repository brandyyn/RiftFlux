/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.GameRegistry
 */
package terraWorld.terraArts.Common.Registry;

import cpw.mods.fml.common.registry.GameRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Common.Tile.TileEntityTACombiner;

public class TileRegistry {
    public static void register() {
        GameRegistry.registerTileEntity(TileEntityTAChest.class, (String)"TA.Tile.Chest");
        GameRegistry.registerTileEntity(TileEntityTACombiner.class, (String)"TA.Tile.Combiner");
    }
}

