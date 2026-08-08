/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraftforge.common.BiomeManager
 */
package diversity.suppliers;

import diversity.configurations.ConfigBiomeGroup;
import diversity.suppliers.EnumVillageBasicPiece;
import diversity.suppliers.EnumVillagePiece;
import diversity.village.VillageApache;
import diversity.village.VillageAztec;
import diversity.village.VillageEgyptian;
import diversity.village.VillageInuit;
import diversity.village.VillageLakeside;
import diversity.village.VillageSettled;
import diversity.village.VillageTibetan;
import diversity.village.VillageTools;
import diversity.village.VillageZulu;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.biome.BiomeGenBase;

public enum EnumVillage {
    APACHE(VillageApache.class, ConfigBiomeGroup.APACHE_VILLAGE, true),
    AZTEC(VillageAztec.class, ConfigBiomeGroup.AZTEC_VILLAGE, true),
    INUIT(VillageInuit.class, ConfigBiomeGroup.INUIT_VILLAGE, true),
    SETTLED(VillageSettled.class, ConfigBiomeGroup.SETTLED_VILLAGE, true),
    ZULU(VillageZulu.class, ConfigBiomeGroup.ZULU_VILLAGE, true),
    TIBETAN(VillageTibetan.class, ConfigBiomeGroup.TIBETAN_VILLAGE, true),
    EGYPTIAN(VillageEgyptian.class, ConfigBiomeGroup.EGYPTIAN_VILLAGE, true),
    LAKESIDE(VillageLakeside.class, ConfigBiomeGroup.LAKESIDE_VILLAGE, true);

    public VillageTools instance;
    private final boolean canSpawnRandomly;
    private final ConfigBiomeGroup config;
    public final List<EnumVillagePiece> pieces = new ArrayList<EnumVillagePiece>();
    public final List<EnumVillageBasicPiece> defaultPieces = new ArrayList<EnumVillageBasicPiece>();

    private EnumVillage(Class villageClass, ConfigBiomeGroup config, boolean canSpawnRandomly) {
        if (villageClass == VillageApache.class) this.instance = new VillageApache(this);
        else if (villageClass == VillageAztec.class) this.instance = new VillageAztec(this);
        else if (villageClass == VillageInuit.class) this.instance = new VillageInuit(this);
        else if (villageClass == VillageSettled.class) this.instance = new VillageSettled(this);
        else if (villageClass == VillageZulu.class) this.instance = new VillageZulu(this);
        else if (villageClass == VillageTibetan.class) this.instance = new VillageTibetan(this);
        else if (villageClass == VillageEgyptian.class) this.instance = new VillageEgyptian(this);
        else if (villageClass == VillageLakeside.class) this.instance = new VillageLakeside(this);
        this.config = config;
        this.canSpawnRandomly = canSpawnRandomly;
    }

    public static void load() {
        // Selection reads the current weighted config directly.
    }

    public static boolean canSpawnInBiome(BiomeGenBase biome) {
        for (EnumVillage village : values()) {
            if (village.canSpawnRandomly && village.config.getWeight(biome) > 0) {
                return true;
            }
        }
        return false;
    }

    public List<BiomeGenBase> getViableBiomes() {
        return this.config.getViableBiomes();
    }

    public static VillageTools getRandomVillage(BiomeGenBase biome, Random rand) {
        int totalWeight = 0;
        for (EnumVillage village : values()) {
            if (village.canSpawnRandomly) {
                totalWeight += village.config.getWeight(biome);
            }
        }
        if (totalWeight <= 0) {
            return null;
        }
        int selected = rand.nextInt(totalWeight);
        for (EnumVillage village : values()) {
            if (!village.canSpawnRandomly) {
                continue;
            }
            selected -= village.config.getWeight(biome);
            if (selected < 0) {
                return village.instance;
            }
        }
        return null;
    }
}
