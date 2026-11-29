package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.util.RFPlayerPlacedNetherrackData;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tracks who placed Netherrack outside the Nether so the Netherrack tweak lets that player
 * harvest it back. Registered only with enableNetherrackTweak and
 * allowOwnerPlacedNetherrackDrops.
 */
@Mixin(Block.class)
public abstract class MixinBlock_OwnerPlacedNetherrackDrops {

    private static boolean riftflux$isTrackedNetherrack(Object block, World world) {
        return block == Blocks.netherrack
                && world != null
                && !world.isRemote
                && world.provider != null
                && world.provider.dimensionId != -1;
    }

    @Inject(method = "onBlockPlacedBy", at = @At("HEAD"))
    private void riftflux$markNetherrackOwner(World world, int x, int y, int z,
                                              EntityLivingBase placer, ItemStack stack,
                                              CallbackInfo ci) {
        if (!riftflux$isTrackedNetherrack(this, world) || !(placer instanceof EntityPlayer)) return;
        RFPlayerPlacedNetherrackData.markPlaced(world, x, y, z, (EntityPlayer) placer);
    }

    @Inject(method = "breakBlock", at = @At("HEAD"))
    private void riftflux$clearNetherrackOwner(World world, int x, int y, int z,
                                               Block block, int meta, CallbackInfo ci) {
        if (!riftflux$isTrackedNetherrack(this, world)) return;
        RFPlayerPlacedNetherrackData.onBroken(world, x, y, z);
    }

    @Inject(method = "harvestBlock", at = @At("HEAD"))
    private void riftflux$beginOwnerHarvest(World world, EntityPlayer player,
                                            int x, int y, int z, int meta, CallbackInfo ci) {
        if (!riftflux$isTrackedNetherrack(this, world)) return;
        RFPlayerPlacedNetherrackData.beginHarvest(world, player, x, y, z);
    }

    @Inject(method = "harvestBlock", at = @At("RETURN"))
    private void riftflux$endOwnerHarvest(World world, EntityPlayer player,
                                          int x, int y, int z, int meta, CallbackInfo ci) {
        if ((Object) this != Blocks.netherrack) return;
        RFPlayerPlacedNetherrackData.endHarvest();
    }
}
