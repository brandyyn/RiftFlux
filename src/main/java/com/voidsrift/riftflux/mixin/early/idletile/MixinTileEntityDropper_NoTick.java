package com.voidsrift.riftflux.mixin.early.idletile;

import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Vanilla TileEntityDropper inherits the empty TileEntity.updateEntity(), yet Forge's default canUpdate() puts it in the
 * world tick list. Returning false keeps it out of that list. Only the exact vanilla class opts out: mod subclasses
 * may add their own ticking and keep the inherited default, which is true: TileEntityDispenser only opts out its
 * exact class, and nothing else between it and TileEntity overrides canUpdate. Registered only when its
 * IdleTileEntitiesSkipTicking toggle is on.
 */
@Mixin(TileEntityDropper.class)
public abstract class MixinTileEntityDropper_NoTick extends TileEntityDispenser {

    @Override
    public boolean canUpdate() {
        return (Class<?>) getClass() != TileEntityDropper.class;
    }
}
