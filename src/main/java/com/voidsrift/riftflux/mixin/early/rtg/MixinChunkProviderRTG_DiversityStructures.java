package com.voidsrift.riftflux.mixin.early.rtg;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import com.voidsrift.riftflux.diversity.RtgDiversityCompat;
import diversity.MapGenStructureDiversity;
import diversity.MapGenVillageDiversity;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenVillage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * Keeps Diversity generation independent from RTG's optional vanilla feature
 * switches. RTG still owns the original generators and their configuration.
 */
@Mixin(targets = "rtg.world.gen.ChunkProviderRTG", remap = false)
@Pseudo
public abstract class MixinChunkProviderRTG_DiversityStructures {
    @Shadow
    private World worldObj;

    @Shadow
    @Final
    @Mutable
    private MapGenVillage villageGenerator;

    @Shadow
    @Final
    @Mutable
    private MapGenScatteredFeature scatteredFeatureGenerator;

    @Shadow
    @Final
    private Random rand;

    @Shadow
    private boolean mapFeaturesEnabled;

    @Unique
    private MapGenVillageDiversity riftflux$independentVillageGenerator;

    @Unique
    private MapGenStructureDiversity riftflux$independentStructureGenerator;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void riftflux$installDiversityGenerators(World world, long seed, CallbackInfo callbackInfo) {
        if (!DiversityConfig.enableDiversity
                || world == null
                || !DiversityConfig.isStructureDimensionAllowed(world.provider.dimensionId)) {
            return;
        }

        if (!RtgDiversityCompat.generateVillages || !this.mapFeaturesEnabled) {
            this.riftflux$independentVillageGenerator = new MapGenVillageDiversity();
        } else if (!(this.villageGenerator instanceof MapGenVillageDiversity)) {
            this.villageGenerator = new MapGenVillageDiversity(this.villageGenerator);
        }
        if (!RtgDiversityCompat.generateScatteredFeatures || !this.mapFeaturesEnabled) {
            this.riftflux$independentStructureGenerator = new MapGenStructureDiversity();
        } else if (!(this.scatteredFeatureGenerator instanceof MapGenStructureDiversity)) {
            this.scatteredFeatureGenerator = new MapGenStructureDiversity(this.scatteredFeatureGenerator);
        }
    }

    @Inject(method = "provideChunk", at = @At("TAIL"))
    private void riftflux$prepareIndependentStructures(int chunkX, int chunkZ, CallbackInfo callbackInfo) {
        if (this.riftflux$independentVillageGenerator != null) {
            this.riftflux$prepare(this.riftflux$independentVillageGenerator, chunkX, chunkZ);
        }
        if (this.riftflux$independentStructureGenerator != null) {
            this.riftflux$prepare(this.riftflux$independentStructureGenerator, chunkX, chunkZ);
        }
    }

    @Inject(method = "doPopulate", at = @At("TAIL"))
    private void riftflux$generateIndependentStructures(IChunkProvider chunkProvider, int chunkX, int chunkZ,
                                                         CallbackInfo callbackInfo) {
        if (this.riftflux$independentVillageGenerator != null) {
            this.riftflux$independentVillageGenerator.generateStructuresInChunk(
                    this.worldObj, this.rand, chunkX, chunkZ);
        }
        if (this.riftflux$independentStructureGenerator != null) {
            this.riftflux$independentStructureGenerator.generateStructuresInChunk(
                    this.worldObj, this.rand, chunkX, chunkZ);
        }
    }

    @Inject(method = "recreateStructures", at = @At("TAIL"))
    private void riftflux$recreateIndependentStructures(int chunkX, int chunkZ, CallbackInfo callbackInfo) {
        if (this.riftflux$independentVillageGenerator != null) {
            this.riftflux$prepare(this.riftflux$independentVillageGenerator, chunkX, chunkZ);
        }
        if (this.riftflux$independentStructureGenerator != null) {
            this.riftflux$prepare(this.riftflux$independentStructureGenerator, chunkX, chunkZ);
        }
    }

    @Unique
    private void riftflux$prepare(net.minecraft.world.gen.MapGenBase generator, int chunkX, int chunkZ) {
        generator.func_151539_a(
                (IChunkProvider) (Object) this,
                this.worldObj,
                chunkX,
                chunkZ,
                (Block[]) null
        );
    }
}
