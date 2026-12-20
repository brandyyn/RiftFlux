package com.voidsrift.riftflux.mixin.early.leaves;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Trunk climbing, server side: a player touching a log counts as on a ladder so the server's own movement tick resets
 * fall distance while they climb or slide down a trunk. The client never takes this path; its climbing is the contact
 * movement in HangingLadderMovement, so vanilla's ladder clamp does not apply to trunks.
 *
 * <p>Hooked on ForgeHooks.isLivingOnLadder rather than EntityLivingBase.isOnLadder: mods such as Starminer insert their
 * own living-entity class with an isOnLadder that never calls the vanilla one, but every ladder check still ends here.
 * Registered only when TrunkClimbing is enabled.
 */
@Mixin(value = ForgeHooks.class, remap = false)
public abstract class MixinForgeHooks_TrunkClimbing {
    /** Reach past the player's box: covers the 1/32 thin-trunk inset plus a small contact margin. */
    private static final double REACH = 0.05D;

    @ModifyReturnValue(method = "isLivingOnLadder", at = @At("RETURN"))
    private static boolean riftflux$climbTrunks(boolean onLadder, Block block, World world, int x, int y, int z,
            EntityLivingBase entity) {
        // Cheapest rejections first: real ladders, non-players (every living entity asks each tick), the client, then
        // players on the ground (nothing to reset).
        if (onLadder || !(entity instanceof EntityPlayer) || world.isRemote || entity.onGround) {
            return onLadder;
        }
        AxisAlignedBB box = entity.boundingBox;
        int minX = MathHelper.floor_double(box.minX - REACH);
        int maxX = MathHelper.floor_double(box.maxX + REACH);
        int minZ = MathHelper.floor_double(box.minZ - REACH);
        int maxZ = MathHelper.floor_double(box.maxZ + REACH);
        int feetY = MathHelper.floor_double(box.minY);
        for (int cy = feetY; cy <= feetY + 1; cy++) {
            for (int cx = minX; cx <= maxX; cx++) {
                for (int cz = minZ; cz <= maxZ; cz++) {
                    if (world.getBlock(cx, cy, cz).isWood(world, cx, cy, cz)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
