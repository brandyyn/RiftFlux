package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.util.RFPlayerPlacedNetherrackData;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public class MixinBlock_NoNetherrackDropsOutsideNether {

    @Inject(method = "dropBlockAsItemWithChance", at = @At("HEAD"), cancellable = true)
    private void riftflux$blockNetherrackDropsOnlyInNether(
            World world,
            int x, int y, int z,
            int meta,
            float chance,
            int fortune,
            CallbackInfo ci
    ) {
        // Server only
        if (world == null || world.isRemote) return;

        // Only apply to Netherrack
        if ((Object) this != Blocks.netherrack) return;

        // Allow drops ONLY in the Nether dimension (-1)
        if (world.provider == null || world.provider.dimensionId != -1) {
            // Owner-placed Netherrack being harvested by its owner (only set when that option is on)
            if (RFPlayerPlacedNetherrackData.isOwnerHarvesting()) return;
            ci.cancel();
        }
    }

    /** Silk Touch harvests skip dropBlockAsItemWithChance and drop through here directly. */
    @Inject(method = "dropBlockAsItem(Lnet/minecraft/world/World;IIILnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$blockNetherrackStackDropsOnlyInNether(
            World world, int x, int y, int z, ItemStack stack, CallbackInfo ci) {
        if (world == null || world.isRemote) return;
        if ((Object) this != Blocks.netherrack) return;
        if (world.provider == null || world.provider.dimensionId != -1) {
            if (RFPlayerPlacedNetherrackData.isOwnerHarvesting()) return;
            ci.cancel();
        }
    }
}
