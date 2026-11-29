package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.ladder.HangingVines;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Hanging vine tweaks. Targets BlockVine so modded vines that extend it inherit the
 * behaviour unless they override the same methods.
 */
@Mixin(BlockVine.class)
public abstract class MixinBlockVine_Hanging extends Block {
    protected MixinBlockVine_Hanging(Material material) {
        super(material);
    }

    @Inject(method = "canPlaceBlockOnSide", at = @At("HEAD"), cancellable = true)
    private void riftflux$anySurface(World world, int x, int y, int z, int side, CallbackInfoReturnable<Boolean> result) {
        if (!ModConfig.vinesOnAnySurface || side < 2 || side > 5) return;
        result.setReturnValue(HangingVines.isAnySurfaceSupport(world, x + (side == 4 ? 1 : side == 5 ? -1 : 0), y,
                z + (side == 2 ? 1 : side == 3 ? -1 : 0)));
    }

    /**
     * Vanilla support pruning with the any-surface rule for side faces. Faces still hang
     * from a matching face in the vine above, as in vanilla; the ceiling rule is unchanged.
     */
    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void riftflux$retainAnySurface(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        if (!ModConfig.vinesOnAnySurface || world.isRemote) return;
        ci.cancel();
        int metadata = world.getBlockMetadata(x, y, z);
        Block above = world.getBlock(x, y + 1, z);
        int aboveMeta = above == (Object) this ? world.getBlockMetadata(x, y + 1, z) : 0;
        int kept = metadata;
        for (int j = 0; j <= 3; j++) {
            int bit = 1 << j;
            if ((metadata & bit) != 0 && (aboveMeta & bit) == 0
                    && !HangingVines.isAnySurfaceSupport(world, x + Direction.offsetX[j], y, z + Direction.offsetZ[j])) {
                kept &= ~bit;
            }
        }
        if ((kept & 15) == 0 && !(above.renderAsNormalBlock() && above.getMaterial().blocksMovement())) {
            dropBlockAsItem(world, x, y, z, metadata, 0);
            world.setBlockToAir(x, y, z);
        } else if (kept != metadata) {
            world.setBlockMetadataWithNotify(x, y, z, kept, 2);
        }
    }

    @Inject(method = "isLadder", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$contactLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity,
            CallbackInfoReturnable<Boolean> result) {
        // Ceiling-only vines have no side face to contact and keep vanilla climbing.
        if (HangingVines.usesContactClimbing() && HangingVines.hasFaces(world.getBlockMetadata(x, y, z))) {
            result.setReturnValue(HangingVines.isMobInContact(world, x, y, z, entity));
        }
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity) {
        if (HangingVines.usesThinCollision()) {
            HangingVines.addCollisionBoxes(world, x, y, z, mask, list);
            return;
        }
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (HangingVines.usesContactClimbing()) HangingVines.handleContact(world, x, y, z, entity);
        super.onEntityCollidedWithBlock(world, x, y, z, entity);
    }
}
