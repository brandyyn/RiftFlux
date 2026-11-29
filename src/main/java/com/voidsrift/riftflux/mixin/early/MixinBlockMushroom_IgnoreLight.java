package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.BlockMushroom;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockMushroom.class)
public abstract class MixinBlockMushroom_IgnoreLight {

    /** Treats every position as dark enough so mushrooms survive and place under any light level. */
    @Redirect(
            method = "canBlockStay",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getFullBlockLightValue(III)I")
    )
    private int riftflux$ignoreLight(World world, int x, int y, int z) {
        // Natural spreading may keep the light rule (MushroomsSpreadUseNaturalRules).
        return com.voidsrift.riftflux.plants.MushroomSpread.ignoreLight() ? 0 : world.getFullBlockLightValue(x, y, z);
    }
}
