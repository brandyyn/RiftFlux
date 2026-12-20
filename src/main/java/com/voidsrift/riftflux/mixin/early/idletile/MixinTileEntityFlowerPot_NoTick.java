package com.voidsrift.riftflux.mixin.early.idletile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Vanilla TileEntityFlowerPot inherits the empty TileEntity.updateEntity(), yet Forge's default canUpdate() puts it in the
 * world tick list. Returning false keeps it out of that list. Only the exact vanilla class opts out: mod subclasses
 * may add their own ticking and keep the inherited default (true; no vanilla class between it and TileEntity
 * overrides canUpdate). Registered only when its IdleTileEntitiesSkipTicking toggle is on.
 */
@Mixin(TileEntityFlowerPot.class)
public abstract class MixinTileEntityFlowerPot_NoTick extends TileEntity {

    @Override
    public boolean canUpdate() {
        return (Class<?>) getClass() != TileEntityFlowerPot.class;
    }
}
