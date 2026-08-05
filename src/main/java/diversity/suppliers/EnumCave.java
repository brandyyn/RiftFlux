/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraft.world.gen.structure.MapGenStructureIO
 */
package diversity.suppliers;

import diversity.configurations.ConfigBiomeGroup;
import diversity.structure.DwarvenCave;
import diversity.structure.GlobalFeature;
import diversity.structure.JungleValley;
import diversity.structure.ShroomCave;
import diversity.structure.SpiderDen;
import diversity.structure.YetiDen;
import diversity.suppliers.EnumStructure;
import java.util.Random;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructureIO;

public enum EnumCave {
    DWARVEN_CAVE(ConfigBiomeGroup.DWARVEN_CAVE, DwarvenCave.class, EnumStructure.DWARVEN_CITY, EnumStructure.DWARVEN_SCAFFOLDING),
    JUNGLE_VALLEY(ConfigBiomeGroup.JUNGLE_VALLEY, JungleValley.class),
    SHROOM_CAVE(ConfigBiomeGroup.SHROOM_CAVE, ShroomCave.class, EnumStructure.WITCH_HOUSE),
    YETI_DEN(ConfigBiomeGroup.YETI_DEN, YetiDen.class),
    SPIDER_DEN(ConfigBiomeGroup.SPIDER_DEN, SpiderDen.class);

    private final ConfigBiomeGroup config;
    public final Class pieceClass;
    private EnumStructure[] structure;

    private EnumCave(ConfigBiomeGroup config, Class pieceClass) {
        this.config = config;
        this.pieceClass = pieceClass;
    }

    private EnumCave(ConfigBiomeGroup config, Class pieceClass, EnumStructure ... structure) {
        this.config = config;
        this.structure = structure;
        this.pieceClass = pieceClass;
    }

    public static void load() {
        // Selection reads the current weighted config directly.
    }

    public static boolean canSpawnInBiome(BiomeGenBase biome) {
        for (EnumCave cave : values()) {
            if (cave.config.getWeight(biome) > 0) {
                return true;
            }
        }
        return false;
    }

    public static EnumCave getRandomCave(BiomeGenBase biome, Random random) {
        int totalWeight = 0;
        for (EnumCave cave : values()) {
            totalWeight += cave.config.getWeight(biome);
        }
        if (totalWeight <= 0) {
            return null;
        }
        int selected = random.nextInt(totalWeight);
        for (EnumCave cave : values()) {
            selected -= cave.config.getWeight(biome);
            if (selected < 0) {
                return cave;
            }
        }
        return null;
    }

    public GlobalFeature getCaveComponent(Random random, int coordX, int coordZ) {
        if (this.pieceClass.equals(DwarvenCave.class)) {
            return new DwarvenCave(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(JungleValley.class)) {
            return new JungleValley(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(ShroomCave.class)) {
            return new ShroomCave(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(YetiDen.class)) {
            return new YetiDen(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(SpiderDen.class)) {
            return new SpiderDen(random, coordX, coordZ);
        }
        return null;
    }

    public GlobalFeature getStructureComponent(int structureNumber, Random random, int coordX, int coordZ) {
        if (this.structure != null) {
            return this.structure[structureNumber].getStructureComponent(random, coordX, coordZ);
        }
        return null;
    }

    public static void register() {
        for (EnumCave structure : EnumCave.values()) {
            MapGenStructureIO.func_143031_a((Class)structure.pieceClass, (String)structure.name());
        }
    }
}
