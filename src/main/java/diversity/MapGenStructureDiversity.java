/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraft.world.chunk.IChunkProvider
 *  net.minecraft.world.gen.structure.MapGenScatteredFeature
 *  net.minecraft.world.gen.structure.StructureStart
 */
package diversity;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import diversity.configurations.ConfigGenerationRate;
import diversity.structure.GlobalFeature;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import diversity.suppliers.EnumStructure;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenStructureDiversity
    extends MapGenScatteredFeature {
    /** Rejected candidates, remembered because MapGenStructure re-checks every uncached spot per nearby chunk; capped, and reset per world. */
    private static final int MAX_REJECTED_CANDIDATES = 256;
    private final HashSet2D rejectedCandidates = new HashSet2D();
    private World rejectedCandidatesWorld;
    private final MapGenScatteredFeature vanillaGenerator;
    private final MapGenCaveDiversity caveGenerator;

    public MapGenStructureDiversity() {
        this.vanillaGenerator = null;
        this.caveGenerator = new MapGenCaveDiversity();
    }

    public MapGenStructureDiversity(MapGenScatteredFeature vanillaGenerator) {
        this.vanillaGenerator = vanillaGenerator;
        this.caveGenerator = new MapGenCaveDiversity();
    }

    public MapGenStructureDiversity(Map p_i2061_1_) {
        this();
    }

    public String func_143025_a() {
        return "Diversity.Structure";
    }

    protected boolean canSpawnStructureAtCoords(int x, int z) {
        if (!isDiversityDimension(this.worldObj)) {
            return false;
        }
        int maxDistanceBetweenScatteredFeatures = ConfigGenerationRate.MAXDISTANCEBETWEENSTRUCTURES.getIntegerConfig();
        int minDistanceBetweenScatteredFeatures = ConfigGenerationRate.MINDISTANCEBETWEENSTRUCTURES.getIntegerConfig();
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
        Random random = this.worldObj.setRandomSeed(x1, z1, 14357619);
        x1 *= maxDistanceBetweenScatteredFeatures;
        z1 *= maxDistanceBetweenScatteredFeatures;
        if (coordX == (x1 += random.nextInt(maxDistanceBetweenScatteredFeatures - minDistanceBetweenScatteredFeatures)) && coordZ == (z1 += random.nextInt(maxDistanceBetweenScatteredFeatures - minDistanceBetweenScatteredFeatures))) {
            if (this.rejectedCandidatesWorld != this.worldObj) {
                this.rejectedCandidates.clear();
                this.rejectedCandidatesWorld = this.worldObj;
            }
            if (this.rejectedCandidates.contains(coordX, coordZ)) {
                return false;
            }
            // One cached biome lookup first; the surface scan reads five columns.
            BiomeGenBase biome = this.worldObj.getWorldChunkManager().getBiomeGenAt(coordX * 16 + 8, coordZ * 16 + 8);
            if (EnumStructure.canSpawnInBiome(biome)
                    && StructureSpawnRules.isDrySurfaceLocation(this.worldObj, coordX, coordZ)) {
                return true;
            }
            if (this.rejectedCandidates.size() >= MAX_REJECTED_CANDIDATES) {
                this.rejectedCandidates.clear();
            }
            this.rejectedCandidates.add(coordX, coordZ);
            return false;
        }
        return false;
    }

    protected StructureStart getStructureStart(int coordX, int coordZ) {
        return new Start(this.worldObj, this.rand, coordX, coordZ);
    }

    public boolean func_143030_a(int p_143030_1_, int p_143030_2_, int p_143030_3_) {
        return this.vanillaGenerator != null
                && this.vanillaGenerator.func_143030_a(p_143030_1_, p_143030_2_, p_143030_3_);
    }

    @Override
    public boolean hasStructureAt(int x, int y, int z) {
        return (this.vanillaGenerator != null && this.vanillaGenerator.hasStructureAt(x, y, z))
                || isDiversityDimension(this.worldObj)
                && (this.caveGenerator.hasStructureAt(x, y, z) || super.hasStructureAt(x, y, z));
    }

    public void func_151539_a(IChunkProvider chunkProvider, World world, int chunkX, int chunkZ, Block[] blocks) {
        if (this.vanillaGenerator != null) {
            this.vanillaGenerator.func_151539_a(chunkProvider, world, chunkX, chunkZ, blocks);
        }
        if (isDiversityDimension(world)) {
            this.caveGenerator.func_151539_a(chunkProvider, world, chunkX, chunkZ, blocks);
            super.func_151539_a(chunkProvider, world, chunkX, chunkZ, blocks);
        }
    }

    public boolean generateStructuresInChunk(World world, Random random, int p_75051_3_, int p_75051_4_) {
        boolean vanillaGenerated = this.vanillaGenerator != null
                && this.vanillaGenerator.generateStructuresInChunk(world, random, p_75051_3_, p_75051_4_);
        boolean allowed = isDiversityDimension(world);
        boolean caveGenerated = allowed
                && this.caveGenerator.generateStructuresInChunk(world, random, p_75051_3_, p_75051_4_);
        boolean structureGenerated = allowed
                && super.generateStructuresInChunk(world, random, p_75051_3_, p_75051_4_);
        return vanillaGenerated || caveGenerated || structureGenerated;
    }

    private static boolean isDiversityDimension(World world) {
        return world != null
                && DiversityConfig.isStructureDimensionAllowed(world.provider.dimensionId);
    }

    public static class Start
    extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int coordX, int coordZ) {
            super(coordX, coordZ);
            BiomeGenBase biome = world.getBiomeGenForCoords(coordX * 16 + 8, coordZ * 16 + 8);
            EnumStructure structure = EnumStructure.getRandomStructure(biome, random);
            if (structure == null) {
                this.updateBoundingBox();
                return;
            }
            GlobalFeature feature = structure.getStructureComponent(random, coordX * 16, coordZ * 16);
            if (feature != null) {
                this.components.add(feature);
            }
            this.updateBoundingBox();
            if (!this.components.isEmpty()
                    && !StructureSpawnRules.isDrySurfaceArea(world, this.getBoundingBox())) {
                this.components.clear();
            }
        }
    }
}
