/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraft.world.gen.structure.MapGenScatteredFeature
 *  net.minecraft.world.gen.structure.StructureStart
 */
package diversity;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import diversity.configurations.ConfigGenerationRate;
import diversity.structure.DwarvenCave;
import diversity.structure.GlobalFeature;
import diversity.suppliers.EnumCave;
import diversity.utils.Point;
import java.util.Map;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenCaveDiversity
extends MapGenScatteredFeature {
    public MapGenCaveDiversity() {
    }

    public MapGenCaveDiversity(Map p_i2061_1_) {
        this();
    }

    public String func_143025_a() {
        return "Diversity.CaveStructure";
    }

    protected boolean canSpawnStructureAtCoords(int x, int z) {
        if (this.worldObj == null
                || !DiversityConfig.isStructureDimensionAllowed(this.worldObj.provider.dimensionId)) {
            return false;
        }
        int maxDistanceBetweenScatteredFeatures = ConfigGenerationRate.MAXDISTANCEBETWEENCAVES.getIntegerConfig();
        int minDistanceBetweenScatteredFeatures = ConfigGenerationRate.MINDISTANCEBETWEENCAVES.getIntegerConfig();
        int coordX = x;
        int coordZ = z;
        if (x < 0) {
            x -= maxDistanceBetweenScatteredFeatures - 1;
        }
        if (z < 0) {
            z -= maxDistanceBetweenScatteredFeatures - 1;
        }
        int x1 = x / maxDistanceBetweenScatteredFeatures;
        int z1 = z / maxDistanceBetweenScatteredFeatures;
        Random random = this.worldObj.setRandomSeed(x1, z1, 9707617);
        x1 *= maxDistanceBetweenScatteredFeatures;
        z1 *= maxDistanceBetweenScatteredFeatures;
        if (coordX == (x1 += random.nextInt(maxDistanceBetweenScatteredFeatures - minDistanceBetweenScatteredFeatures)) && coordZ == (z1 += random.nextInt(maxDistanceBetweenScatteredFeatures - minDistanceBetweenScatteredFeatures))) {
            BiomeGenBase biome = this.worldObj.getWorldChunkManager().getBiomeGenAt(coordX * 16 + 8, coordZ * 16 + 8);
            return EnumCave.canSpawnInBiome(biome);
        }
        return false;
    }

    protected StructureStart getStructureStart(int coordX, int coordZ) {
        return new Start(this.worldObj, this.rand, coordX, coordZ);
    }

    public boolean func_143030_a(int p_143030_1_, int p_143030_2_, int p_143030_3_) {
        return false;
    }

    public static class Start
    extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int coordX, int coordZ) {
            super(coordX, coordZ);
            BiomeGenBase biome = world.getBiomeGenForCoords(coordX * 16 + 8, coordZ * 16 + 8);
            EnumCave cave = EnumCave.getRandomCave(biome, random);
            if (cave == null) {
                this.updateBoundingBox();
                return;
            }
            GlobalFeature feature = cave.getCaveComponent(random, coordX * 16, coordZ * 16);
            if (feature != null) {
                this.components.add(feature);
                GlobalFeature structureFeature = cave.getStructureComponent(0, random, coordX * 16, coordZ * 16);
                if (structureFeature != null) {
                    this.components.add(structureFeature);
                }
                if (feature instanceof DwarvenCave) {
                    for (Point point : ((DwarvenCave)feature).scaffoldingPoint) {
                        structureFeature = cave.getStructureComponent(1, random, point.x, point.z);
                        if (structureFeature == null) continue;
                        this.components.add(structureFeature);
                    }
                }
            }
            this.updateBoundingBox();
        }
    }
}
