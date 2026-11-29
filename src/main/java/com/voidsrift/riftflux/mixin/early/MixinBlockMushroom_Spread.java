package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.plants.MushroomSpread;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMushroom;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla small-mushroom spreading goes through {@link MushroomSpread}: the same algorithm and random order,
 * with per-mushroom 1-in-X chances, the density-limit config and chunk-direct block reads.
 */
@Mixin(BlockMushroom.class)
public abstract class MixinBlockMushroom_Spread {
    /** Vanilla's roll, kept for BlockMushroom subclasses from other mods that inherit this tick. */
    private static final int VANILLA_SPREAD_CHANCE = 25;

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void riftflux$spread(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        Block self = (Block) (Object) this;
        int chance = self == Blocks.brown_mushroom ? ModConfig.brownMushroomSpreadChance
                : self == Blocks.red_mushroom ? ModConfig.redMushroomSpreadChance
                : VANILLA_SPREAD_CHANCE;
        MushroomSpread.tick(self, world, x, y, z, random, chance, false);
        ci.cancel();
    }
}
