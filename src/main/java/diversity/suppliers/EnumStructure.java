/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraft.world.gen.structure.MapGenStructureIO
 */
package diversity.suppliers;

import diversity.configurations.ConfigBiomeGroup;
import diversity.structure.AztecPyramid;
import diversity.structure.Catacomb;
import diversity.structure.DwarvenCity;
import diversity.structure.DwarvenScaffolding;
import diversity.structure.EgyptianPyramid;
import diversity.structure.GlobalFeature;
import diversity.structure.Inn;
import diversity.structure.WitchHouse;
import diversity.structure.WitchHutt;
import java.util.Random;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructureIO;

public enum EnumStructure {
    EGYPTIAN_PYRAMID(ConfigBiomeGroup.EGYPTIAN_PYRAMID, EgyptianPyramid.class),
    AZTEC_PYRAMID(ConfigBiomeGroup.AZTEC_PYRAMID, AztecPyramid.class),
    CATACOMB(ConfigBiomeGroup.CATACOMB, Catacomb.class),
    WITCH_HUTT(ConfigBiomeGroup.WITCH_HUTT, WitchHutt.class),
    INN(ConfigBiomeGroup.INN, Inn.class),
    DWARVEN_CITY(DwarvenCity.class),
    DWARVEN_SCAFFOLDING(DwarvenScaffolding.class),
    WITCH_HOUSE(WitchHouse.class);

    public int totalWeight;
    private final ConfigBiomeGroup config;
    public final Class pieceClass;

    private EnumStructure(ConfigBiomeGroup config, Class pieceClass) {
        this.config = config;
        this.pieceClass = pieceClass;
    }

    private EnumStructure(Class pieceClass) {
        this(null, pieceClass);
    }

    public static void load() {
        // Selection reads the current weighted config directly.
    }

    public static boolean canSpawnInBiome(BiomeGenBase biome) {
        for (EnumStructure structure : values()) {
            if (structure.config != null && structure.config.getWeight(biome) > 0) {
                return true;
            }
        }
        return false;
    }

    public static EnumStructure getRandomStructure(BiomeGenBase biome, Random random) {
        int totalWeight = 0;
        for (EnumStructure structure : values()) {
            if (structure.config != null) {
                totalWeight += structure.config.getWeight(biome);
            }
        }
        if (totalWeight <= 0) {
            return null;
        }
        int selected = random.nextInt(totalWeight);
        for (EnumStructure structure : values()) {
            if (structure.config == null) {
                continue;
            }
            selected -= structure.config.getWeight(biome);
            if (selected < 0) {
                return structure;
            }
        }
        return null;
    }

    public GlobalFeature getStructureComponent(Random random, int coordX, int coordZ) {
        if (this.pieceClass.equals(EgyptianPyramid.class)) {
            return new EgyptianPyramid(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(AztecPyramid.class)) {
            return new AztecPyramid(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(Catacomb.class)) {
            return new Catacomb(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(WitchHutt.class)) {
            return new WitchHutt(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(Inn.class)) {
            return new Inn(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(DwarvenCity.class)) {
            return new DwarvenCity(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(DwarvenScaffolding.class)) {
            return new DwarvenScaffolding(random, coordX, coordZ);
        }
        if (this.pieceClass.equals(WitchHouse.class)) {
            return new WitchHouse(random, coordX, coordZ);
        }
        return null;
    }

    public static void register() {
        for (EnumStructure structure : EnumStructure.values()) {
            MapGenStructureIO.func_143031_a((Class)structure.pieceClass, (String)structure.name());
        }
    }
}
