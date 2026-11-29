package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.ladder.BlockFloatingLadder;
import com.voidsrift.riftflux.tweaks.ladder.client.RFRenderIds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockLadder.class)
public abstract class MixinBlockLadder_VanillaHanging extends Block {
    protected MixinBlockLadder_VanillaHanging(Material material) {
        super(material);
    }

    private boolean riftflux$isVanillaLadder() {
        return (Object) this == Blocks.ladder;
    }

    private static boolean riftflux$hasSupport(World world, int x, int y, int z, int side) {
        return side >= 2 && side <= 5 && !world.isAirBlock(x, y, z)
                && !(world.getBlock(x, y, z) instanceof BlockLadder);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        if (!ModConfig.laddersOnAnySurface || !riftflux$isVanillaLadder()) return super.canPlaceBlockOnSide(world, x, y, z, side);
        return riftflux$hasSupport(world, x + (side == 4 ? 1 : side == 5 ? -1 : 0), y,
                z + (side == 2 ? 1 : side == 3 ? -1 : 0), side);
    }

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void riftflux$checkSupports(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> result) {
        if (ModConfig.laddersOnAnySurface && riftflux$isVanillaLadder()) result.setReturnValue(
                canPlaceBlockOnSide(world, x, y, z, 2) || canPlaceBlockOnSide(world, x, y, z, 3)
                || canPlaceBlockOnSide(world, x, y, z, 4) || canPlaceBlockOnSide(world, x, y, z, 5));
    }

    @Inject(method = "onBlockPlaced", at = @At("HEAD"), cancellable = true)
    private void riftflux$orient(World world, int x, int y, int z, int side, float hitX, float hitY,
            float hitZ, int metadata, CallbackInfoReturnable<Integer> result) {
        if (!ModConfig.laddersOnAnySurface || !riftflux$isVanillaLadder()) return;
        if (canPlaceBlockOnSide(world, x, y, z, side)) {
            result.setReturnValue(side);
            return;
        }
        // Placement callers without a horizontal face still need valid metadata.
        for (int candidate = 2; candidate <= 5; candidate++) {
            if (canPlaceBlockOnSide(world, x, y, z, candidate)) {
                result.setReturnValue(candidate);
                return;
            }
        }
    }

    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void riftflux$retainSupportedLadder(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        if (!riftflux$isVanillaLadder()) return;
        int side = world.getBlockMetadata(x, y, z);
        if ((ModConfig.laddersOnAnySurface && canPlaceBlockOnSide(world, x, y, z, side))
                || (ModConfig.extendLaddersDownward && world.getBlock(x, y + 1, z) == Blocks.ladder
                        && world.getBlockMetadata(x, y + 1, z) == side)) {
            ci.cancel();
        }
    }

    @Inject(method = "isLadder", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$disableVanillaPlayerClamp(IBlockAccess world, int x, int y, int z,
            EntityLivingBase entity, CallbackInfoReturnable<Boolean> result) {
        if (ModConfig.ladderContactClimbing && riftflux$isVanillaLadder()) result.setReturnValue(BlockFloatingLadder.isMobInContact(world, x, y, z, entity));
    }

    @Inject(method = "getCollisionBoundingBoxFromPool", at = @At("HEAD"), cancellable = true)
    private void riftflux$thinCollision(World world, int x, int y, int z, CallbackInfoReturnable<AxisAlignedBB> result) {
        if (BlockFloatingLadder.usesThinCollision() && riftflux$isVanillaLadder()) result.setReturnValue(BlockFloatingLadder.contactCollision(world, x, y, z));
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (ModConfig.ladderContactClimbing && riftflux$isVanillaLadder()) BlockFloatingLadder.handleContact(world, x, y, z, entity);
        super.onEntityCollidedWithBlock(world, x, y, z, entity);
    }

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderBothSides(CallbackInfoReturnable<Integer> result) {
        if (riftflux$isVanillaLadder() && RFRenderIds.doubleSidedLadderRenderId >= 0) {
            result.setReturnValue(RFRenderIds.doubleSidedLadderRenderId);
        }
    }
}
