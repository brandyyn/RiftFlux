package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.rose.RiftRoseContent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/** Adds rare Rift Rose patches to the vanilla poppy generation path. */
@Mixin(WorldGenFlowers.class)
public abstract class MixinWorldGenFlowers_RiftRose {
    @Unique
    private boolean riftflux$selectedRiftRose;

    @Shadow
    private Block field_150552_a;

    @Shadow
    private int field_150551_b;

    @Inject(method = "generate", at = @At("HEAD"))
    private void riftflux$selectRareRiftRosePatch(World world, Random random, int x, int y, int z,
                                               CallbackInfoReturnable<Boolean> callbackInfo) {
        this.riftflux$selectedRiftRose = false;
        if (RiftRoseContent.riftRose != null
                && this.field_150552_a == Blocks.red_flower
                && this.field_150551_b == 0
                && random.nextInt(Math.max(1, ModConfig.riftRoseNaturalSpawnRarity)) == 0) {
            this.field_150552_a = RiftRoseContent.riftRose;
            this.riftflux$selectedRiftRose = true;
        }
    }

    @Inject(method = "generate", at = @At("RETURN"))
    private void riftflux$restorePoppyGenerator(World world, Random random, int x, int y, int z,
                                                 CallbackInfoReturnable<Boolean> callbackInfo) {
        if (this.riftflux$selectedRiftRose) {
            this.field_150552_a = Blocks.red_flower;
            this.riftflux$selectedRiftRose = false;
        }
    }
}
