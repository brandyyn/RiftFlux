/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraft.world.gen.structure.MapGenVillage
 *  net.minecraft.world.gen.structure.StructureComponent
 *  net.minecraft.world.gen.structure.StructureStart
 *  net.minecraft.world.gen.structure.StructureVillagePieces$Road
 */
package diversity;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import diversity.configurations.ConfigGenerationRate;
import diversity.suppliers.EnumVillage;
import diversity.village.VillageTools;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public class MapGenVillageDiversity
extends MapGenVillage {
    private int terrainType;
    private final MapGenVillage vanillaGenerator;

    public MapGenVillageDiversity() {
        this.vanillaGenerator = null;
    }

    public MapGenVillageDiversity(MapGenVillage vanillaGenerator) {
        this.vanillaGenerator = vanillaGenerator;
    }

    public MapGenVillageDiversity(Map p_i2093_1_) {
        this();
    }

    public String func_143025_a() {
        return "Diversity.Village";
    }

    protected StructureStart getStructureStart(int coordX, int coordZ) {
        return new Start(this.worldObj, this.rand, coordX, coordZ, this.terrainType);
    }

    @Override
    public void func_151539_a(IChunkProvider chunkProvider, World world, int chunkX, int chunkZ, Block[] blocks) {
        if (this.vanillaGenerator != null) {
            this.vanillaGenerator.func_151539_a(chunkProvider, world, chunkX, chunkZ, blocks);
        }
        if (isDiversityDimension(world)) {
            super.func_151539_a(chunkProvider, world, chunkX, chunkZ, blocks);
        }
    }

    @Override
    public boolean generateStructuresInChunk(World world, Random random, int chunkX, int chunkZ) {
        boolean vanillaGenerated = this.vanillaGenerator != null
                && this.vanillaGenerator.generateStructuresInChunk(world, random, chunkX, chunkZ);
        boolean diversityGenerated = isDiversityDimension(world)
                && super.generateStructuresInChunk(world, random, chunkX, chunkZ);
        return vanillaGenerated || diversityGenerated;
    }

    @Override
    public boolean hasStructureAt(int x, int y, int z) {
        return (this.vanillaGenerator != null && this.vanillaGenerator.hasStructureAt(x, y, z))
                || isDiversityDimension(this.worldObj) && super.hasStructureAt(x, y, z);
    }

    protected boolean canSpawnStructureAtCoords(int x, int z) {
        if (!isDiversityDimension(this.worldObj)) {
            return false;
        }
        int maxDistanceBetweenVillages = ConfigGenerationRate.MAXDISTANCEBETWEENVILLAGES.getIntegerConfig();
        int minDistanceBetweenVillages = ConfigGenerationRate.MINDISTANCEBETWEENVILLAGES.getIntegerConfig();
        int coordX = x;
        int coordZ = z;
        if (x < 0) {
            x -= maxDistanceBetweenVillages - 1;
        }
        if (z < 0) {
            z -= maxDistanceBetweenVillages - 1;
        }
        int i1 = x / maxDistanceBetweenVillages;
        int j1 = z / maxDistanceBetweenVillages;
        Random random = this.worldObj.setRandomSeed(i1, j1, 14357621);
        i1 *= maxDistanceBetweenVillages;
        j1 *= maxDistanceBetweenVillages;
        if (coordX == (i1 += random.nextInt(maxDistanceBetweenVillages - minDistanceBetweenVillages))
                && coordZ == (j1 += random.nextInt(maxDistanceBetweenVillages - minDistanceBetweenVillages))) {
            BiomeGenBase biome = this.worldObj.getWorldChunkManager().getBiomeGenAt(
                    coordX * 16 + 8,
                    coordZ * 16 + 8
            );
            return StructureSpawnRules.isDrySurfaceLocation(this.worldObj, coordX, coordZ)
                    && EnumVillage.canSpawnInBiome(biome);
        }
        return false;
    }

    private static boolean isDiversityDimension(World world) {
        return world != null
                && DiversityConfig.isStructureDimensionAllowed(world.provider.dimensionId);
    }

    public static class Start
    extends StructureStart {
        private boolean hasMoreThanTwoComponents;

        public Start() {
        }

        public Start(World world, Random random, int coordX, int coordZ, int terrainType) {
            super(coordX, coordZ);
            int l;
            BiomeGenBase biome = world.getWorldChunkManager().getBiomeGenAt(coordX * 16 + 8, coordZ * 16 + 8);
            VillageTools villageInstance = EnumVillage.getRandomVillage(biome, random);
            if (villageInstance == null) {
                this.hasMoreThanTwoComponents = false;
                this.updateBoundingBox();
                return;
            }
            List list = villageInstance.getStructureVillageWeightedPieceList(random);
            VillageTools.GlobalStart start = villageInstance.getStart(world.getWorldChunkManager(), 0, random, (coordX << 4) + 2, (coordZ << 4) + 2, list, terrainType);
            this.components.add(start);
            start.buildComponent((StructureComponent)start, this.components, random);
            List basicComponents = start.field_74930_j;
            List pieceComponents = start.field_74932_i;
            while (!basicComponents.isEmpty() || !pieceComponents.isEmpty()) {
                StructureComponent structurecomponent;
                if (basicComponents.isEmpty()) {
                    l = random.nextInt(pieceComponents.size());
                    structurecomponent = (StructureComponent)pieceComponents.remove(l);
                    structurecomponent.buildComponent((StructureComponent)start, (List)this.components, random);
                    continue;
                }
                l = random.nextInt(basicComponents.size());
                structurecomponent = (StructureComponent)basicComponents.remove(l);
                structurecomponent.buildComponent((StructureComponent)start, (List)this.components, random);
            }
            l = 0;
            for (Object component : this.components) {
                StructureComponent structurecomponent1 = (StructureComponent)component;
                if (structurecomponent1 instanceof StructureVillagePieces.Road) continue;
                ++l;
            }
            this.hasMoreThanTwoComponents = l > 2;
            this.updateBoundingBox();
            if (this.hasMoreThanTwoComponents && !StructureSpawnRules.isDrySurfaceArea(world, this.getBoundingBox())) {
                this.components.clear();
                this.hasMoreThanTwoComponents = false;
            }
        }

        public boolean isSizeableStructure() {
            return this.hasMoreThanTwoComponents;
        }

        @Override
        public void generateStructure(World world, Random random, StructureBoundingBox boundingBox) {
            if (StructureSpawnRules.isDrySurfaceArea(world, boundingBox)) {
                super.generateStructure(world, random, boundingBox);
            }
        }

        public void func_143022_a(NBTTagCompound p_143022_1_) {
            super.func_143022_a(p_143022_1_);
            p_143022_1_.setBoolean("Valid", this.hasMoreThanTwoComponents);
        }

        public void func_143017_b(NBTTagCompound p_143017_1_) {
            super.func_143017_b(p_143017_1_);
            this.hasMoreThanTwoComponents = p_143017_1_.getBoolean("Valid");
        }
    }
}
