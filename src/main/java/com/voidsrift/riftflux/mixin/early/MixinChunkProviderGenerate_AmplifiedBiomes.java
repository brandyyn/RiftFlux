package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.amplified.AmplifiedBiomes;
import com.voidsrift.riftflux.amplified.AmplifiedPatches;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderGenerate;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Amplified Biomes: applies the amplified world type's height boost per biome instead of world-wide.
 *
 * <p>{@code func_147423_a} builds the terrain density field from the biomes on a 10x10 grid around the chunk (4-block
 * cells). For each density column it reads every neighbour's {@code rootHeight} and {@code heightVariation}; amplified
 * worlds replace them with {@code 1 + 2 * root} and {@code 1 + 4 * variation} for land biomes. This scales that same
 * boost by the neighbour's amplification strength (decided per biome patch), so the vanilla blending still smooths
 * borders between amplified and normal terrain. Loaded only when Amplified Biomes is enabled.
 */
@Mixin(ChunkProviderGenerate.class)
public abstract class MixinChunkProviderGenerate_AmplifiedBiomes {
    private static final int GRID = 10;

    @Shadow
    private World worldObj;

    @Shadow
    private BiomeGenBase[] biomesForGeneration;

    /** Per-patch decisions for this generator's world, null when the world does not use Amplified Biomes. */
    @Unique
    private AmplifiedPatches riftflux$patches;
    @Unique
    private boolean riftflux$resolved;
    /** 4-block biome grid position of grid cell 0 for the current call. */
    @Unique
    private int riftflux$originX;
    @Unique
    private int riftflux$originZ;
    /** Grid index of the neighbour whose heights are being read. */
    @Unique
    private int riftflux$index;
    /** Strength per grid cell, valid where the stamp matches the current call. */
    @Unique
    private final float[] riftflux$strengths = new float[GRID * GRID];
    @Unique
    private final int[] riftflux$stamps = new int[GRID * GRID];
    @Unique
    private int riftflux$stamp;

    @Inject(method = "func_147423_a", at = @At("HEAD"))
    private void riftflux$beginDensity(int noiseX, int noiseY, int noiseZ, CallbackInfo ci) {
        if (!riftflux$resolved) {
            // Resolved on first use: every biome has registered by then, and a new world is already marked.
            riftflux$resolved = true;
            riftflux$patches = AmplifiedBiomes.patchesFor(worldObj);
        }
        if (riftflux$patches == null) {
            return;
        }
        // biomesForGeneration covers 4-block cells starting two cells before the chunk's first density column.
        riftflux$originX = noiseX - 2;
        riftflux$originZ = noiseZ - 2;
        riftflux$stamp++;
    }

    @Redirect(method = "func_147423_a",
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/world/gen/ChunkProviderGenerate;biomesForGeneration:[Lnet/minecraft/world/biome/BiomeGenBase;",
                    args = "array=get", ordinal = 1))
    private BiomeGenBase riftflux$neighbour(BiomeGenBase[] biomes, int index) {
        riftflux$index = index;
        return biomes[index];
    }

    @ModifyExpressionValue(method = "func_147423_a",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/biome/BiomeGenBase;rootHeight:F",
                    opcode = Opcodes.GETFIELD, ordinal = 0))
    private float riftflux$amplifyRoot(float root) {
        if (root <= 0.0F || riftflux$patches == null) {
            return root;
        }
        return root + riftflux$strength() * (1.0F + root);
    }

    @ModifyExpressionValue(method = "func_147423_a",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/biome/BiomeGenBase;heightVariation:F",
                    opcode = Opcodes.GETFIELD, ordinal = 0))
    private float riftflux$amplifyVariation(float variation) {
        // Amplified worlds only boost biomes above sea level (positive root height).
        if (riftflux$patches == null || biomesForGeneration[riftflux$index].rootHeight <= 0.0F) {
            return variation;
        }
        return variation + riftflux$strength() * (1.0F + 3.0F * variation);
    }

    @Unique
    private float riftflux$strength() {
        int index = riftflux$index;
        if (riftflux$stamps[index] == riftflux$stamp) {
            return riftflux$strengths[index];
        }
        float strength = riftflux$patches.strength(riftflux$originX + index % GRID, riftflux$originZ + index / GRID,
                biomesForGeneration[index].biomeID);
        riftflux$strengths[index] = strength;
        riftflux$stamps[index] = riftflux$stamp;
        return strength;
    }
}
