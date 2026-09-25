package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pistonpress.SmallPlatePresserLogic;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds the optional downward-facing plate press to vanilla pistons. */
@Mixin(BlockPistonBase.class)
public abstract class MixinBlockPistonBase_SmallPlatePresser {
    @Inject(
            method = "onNeighborBlockChange(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;)V",
            at = @At("HEAD"))
    private void riftflux$trySmallPlatePressOnNeighbor(
            World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        SmallPlatePresserLogic.tryPressOnNeighborUpdate(
                (BlockPistonBase)(Object)this, world, x, y, z);
    }

    @Inject(
            method = "onBlockPlacedBy(Lnet/minecraft/world/World;IIILnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;)V",
            at = @At("TAIL"))
    private void riftflux$trySmallPlatePressOnPlacement(
            World world,
            int x,
            int y,
            int z,
            EntityLivingBase placer,
            ItemStack stack,
            CallbackInfo ci) {
        SmallPlatePresserLogic.tryPressOnPlacement(
                (BlockPistonBase)(Object)this, world, x, y, z);
    }

    @Inject(
            method = "onBlockEventReceived(Lnet/minecraft/world/World;IIIII)Z",
            at = @At("HEAD"))
    private void riftflux$trySmallPlatePress(
            World world,
            int x,
            int y,
            int z,
            int eventId,
            int eventParameter,
            CallbackInfoReturnable<Boolean> cir) {
        if (eventId == 0) {
            SmallPlatePresserLogic.tryPress(
                    (BlockPistonBase)(Object)this, world, x, y, z, eventParameter);
        }
    }
}
