package com.voidsrift.riftflux.mixin.early.leaves;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Trunk climbing: a player touching a log counts as on a ladder. Only the player's own touching blocks are checked (at
 * most a 3x3 column footprint over two rows), with no tree scan and no change to Forge's global ladder setting.
 * Registered only when TrunkClimbing is enabled.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_TrunkClimbing {
    /** Reach past the player's box: covers the 1/32 thin-trunk inset plus a small contact margin. */
    private static final double REACH = 0.05D;

    @ModifyReturnValue(method = "isOnLadder", at = @At("RETURN"))
    private boolean riftflux$climbTrunks(boolean onLadder) {
        // Cheapest rejections first: real ladders, then non-players (every living entity calls this each tick).
        if (onLadder || !((Object) this instanceof EntityPlayer)) {
            return onLadder;
        }
        EntityPlayer player = (EntityPlayer) (Object) this;
        AxisAlignedBB box = player.boundingBox;
        World world = player.worldObj;
        int minX = MathHelper.floor_double(box.minX - REACH);
        int maxX = MathHelper.floor_double(box.maxX + REACH);
        int minZ = MathHelper.floor_double(box.minZ - REACH);
        int maxZ = MathHelper.floor_double(box.maxZ + REACH);
        int feetY = MathHelper.floor_double(box.minY);
        // Feet and body rows: a trunk beside the player at either height counts.
        for (int y = feetY; y <= feetY + 1; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (world.getBlock(x, y, z).isWood(world, x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
