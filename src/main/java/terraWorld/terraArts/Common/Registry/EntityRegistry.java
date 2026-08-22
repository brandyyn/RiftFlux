/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.EntityRegistry
 */
package terraWorld.terraArts.Common.Registry;

import terraWorld.terraArts.Common.Entity.EntityFallingStar;
import terraWorld.terraArts.Mod.TerraArts;
import terraWorld.terraArts.Utils.TAConfig;

public class EntityRegistry {
    public static void register() {
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(EntityFallingStar.class, (String)"fallingstar", (int)TAConfig.mobID[0], (Object)TerraArts.instance, (int)32, (int)1, (boolean)true);
    }
}

