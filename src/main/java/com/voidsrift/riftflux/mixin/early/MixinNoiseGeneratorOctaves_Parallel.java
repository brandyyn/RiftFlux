package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.ParallelOctaves;
import net.minecraft.world.gen.NoiseGeneratorImproved;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseGeneratorOctaves.class)
public abstract class MixinNoiseGeneratorOctaves_Parallel {
    @Shadow private NoiseGeneratorImproved[] generatorCollection;
    @Shadow private int octaves;
    @Unique private static final ParallelOctaves riftflux$noise =
            new ParallelOctaves(ModConfig.parallelNoiseWorkers);

    @Inject(method = "generateNoiseOctaves([DIIIIIIDDD)[D", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$parallelNoise(double[] target, int x, int y, int z, int nx, int ny, int nz,
                                        double sx, double sy, double sz, CallbackInfoReturnable<double[]> cir) {
        if (((Object) this).getClass() != NoiseGeneratorOctaves.class) return;
        double[] result = riftflux$noise.generate(generatorCollection, octaves, target, x, y, z, nx, ny, nz, sx, sy, sz);
        if (result != null) cir.setReturnValue(result);
    }
}
