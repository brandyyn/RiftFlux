package com.voidsrift.riftflux.mixin.early;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.BiomeDictionary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(net.minecraft.world.biome.BiomeDecorator.class)
public abstract class MixinBiomeDecorator_LapisOnlyUnderOceans {
    @Shadow
    public WorldGenerator lapisGen;

    @Redirect(
            method = "genStandardOre2",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/WorldGenerator;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z"
            )
    )
    private boolean riftflux$generateLapisUnderOcean(
            WorldGenerator generator,
            World world,
            Random random,
            int x,
            int y,
            int z
    ) {
        if (generator != this.lapisGen) {
            return generator.generate(world, random, x, y, z);
        }

        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (!BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN)) {
            return false;
        }

        return generator.generate(world, random, x, y, z);
    }
}
