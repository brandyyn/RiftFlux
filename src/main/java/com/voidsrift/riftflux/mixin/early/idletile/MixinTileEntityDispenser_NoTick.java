package com.voidsrift.riftflux.mixin.early.idletile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Vanilla TileEntityDispenser inherits the empty TileEntity.updateEntity(), yet Forge's default canUpdate() puts it in the
 * world tick list. Returning false keeps it out of that list. Only the exact vanilla class opts out: mod subclasses
 * may add their own ticking and keep the inherited default (true; no vanilla class between it and TileEntity
 * overrides canUpdate). Registered only when its IdleTileEntitiesSkipTicking toggle is on.
 */
@Mixin(TileEntityDispenser.class)
public abstract class MixinTileEntityDispenser_NoTick extends TileEntity {

    @Override
    public boolean canUpdate() {
        return (Class<?>) getClass() != TileEntityDispenser.class;
    }
}
