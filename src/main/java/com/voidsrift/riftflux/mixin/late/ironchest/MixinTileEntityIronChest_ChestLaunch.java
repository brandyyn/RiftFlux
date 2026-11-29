package com.voidsrift.riftflux.mixin.late.ironchest;

import com.voidsrift.riftflux.server.ChestLaunchSource;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Exposes Iron Chests' stored front to chest launching through a typed shadow
 * instead of reflection. Iron chests store vanilla chest facing values (2-5)
 * and never form double chests.
 */
@Pseudo
@Mixin(targets = "cpw.mods.ironchest.TileEntityIronChest", remap = false)
public abstract class MixinTileEntityIronChest_ChestLaunch implements ChestLaunchSource {

    @Shadow(remap = false)
    private int facing;

    @Override
    public int riftflux$getLaunchFacing() {
        return (facing >= 2 && facing <= 5) ? facing : -1;
    }

    @Override
    public TileEntity riftflux$getLaunchPartner() {
        return null;
    }
}
