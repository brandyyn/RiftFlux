package com.voidsrift.riftflux.mixin.late.railcraft;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FloatingRails for Railcraft tracks: ordinary tracks can be placed with nothing under them. Tracks with their own
 * placement rules (ITrackCustomPlaced) keep them. Loaded only when the option is on.
 */
@Pseudo
@Mixin(targets = "mods.railcraft.common.blocks.tracks.ItemTrack", remap = false)
public abstract class MixinItemTrack_Floating {
    @Redirect(method = "placeTrack(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;IIII)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;isSideSolid(IIILnet/minecraftforge/common/util/ForgeDirection;)Z"))
    private boolean riftflux$placeWithoutSupport(World world, int x, int y, int z, ForgeDirection side) {
        return true;
    }
}
