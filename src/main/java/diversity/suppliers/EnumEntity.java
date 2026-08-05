/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.EntityRegistry
 *  net.minecraft.entity.EntityList
 *  net.minecraft.entity.EntityList$EntityEggInfo
 *  net.minecraft.entity.EnumCreatureType
 *  net.minecraft.world.biome.BiomeGenBase
 */
package diversity.suppliers;

import cpw.mods.fml.common.registry.EntityRegistry;
import diversity.Diversity;
import diversity.configurations.ConfigBiomeGroup;
import diversity.entity.EntityDarkSpider;
import diversity.entity.EntityMummy;
import diversity.entity.EntityTzitzimime;
import diversity.entity.EntityWarriorSkeleton;
import diversity.entity.EntityWorshipper;
import diversity.entity.EntityYeti;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

public enum EnumEntity {
    MUMMY(EntityMummy.class),
    TZITZIMIME(EntityTzitzimime.class),
    WARRIOR_SKELETON(EntityWarriorSkeleton.class, 75, 2, 5, EnumCreatureType.monster, BiomeGenBase.swampland),
    WORSHIPPER(EntityWorshipper.class, 25, 1, 2, EnumCreatureType.monster, ConfigBiomeGroup.WITCH_HUTT),
    DARKSPIDER(EntityDarkSpider.class),
    YETI(EntityYeti.class);

    public final Class entityClass;
    public final String resourcePath;
    public final int weight;
    public final int min;
    public final int max;
    public final EnumCreatureType spawnList;
    public final BiomeGenBase[] biomes;
    public final ConfigBiomeGroup config;
    static int startEntityId;

    private EnumEntity(Class entityClass) {
        this(entityClass, 0, 0, 0, (EnumCreatureType)null, (ConfigBiomeGroup)null, (BiomeGenBase[])null);
    }

    private EnumEntity(Class entityClass, int weight, int min, int max, EnumCreatureType spawnList, BiomeGenBase ... biomes) {
        this(entityClass, weight, min, max, spawnList, (ConfigBiomeGroup)null, biomes);
    }

    private EnumEntity(Class entityClass, int weight, int min, int max, EnumCreatureType spawnList, ConfigBiomeGroup config) {
        this(entityClass, weight, min, max, spawnList, config, (BiomeGenBase[])null);
    }

    private EnumEntity(Class entityClass, int weight, int min, int max, EnumCreatureType spawnList, ConfigBiomeGroup config, BiomeGenBase ... biomes) {
        this.entityClass = entityClass;
        this.resourcePath = "textures/entities/monsters/" + this.name().toLowerCase() + ".png";
        this.weight = weight;
        this.min = min;
        this.max = max;
        this.spawnList = spawnList;
        this.config = config;
        this.biomes = biomes;
    }

    public static void register() {
        for (EnumEntity entity : EnumEntity.values()) {
            Diversity.proxy.registerEntityResource(entity);
            int id = EnumEntity.getUniqueEntityId();
            Integer[] eggcolor = Diversity.proxy.searchEggColor(entity);
            EntityRegistry.registerModEntity((Class)entity.entityClass, (String)entity.name().toLowerCase(), (int)id, (Object)Diversity.instance, (int)64, (int)3, (boolean)true);
            EntityList.IDtoClassMapping.put(id, entity.entityClass);
            EntityList.entityEggs.put(id, new EntityList.EntityEggInfo(id, eggcolor[0].intValue(), eggcolor[1].intValue()));
        }
    }

    public static int getUniqueEntityId() {
        while (EntityList.getStringFromID((int)(++startEntityId)) != null) {
        }
        return startEntityId;
    }

    public static void load() {
        for (EnumEntity entity : EnumEntity.values()) {
            if (entity.biomes != null && entity.biomes.length > 0) {
                EntityRegistry.addSpawn((Class)entity.entityClass, (int)entity.weight, (int)entity.min, (int)entity.max, (EnumCreatureType)entity.spawnList, (BiomeGenBase[])entity.biomes);
                continue;
            }
            if (entity.config == null) continue;
            EntityRegistry.addSpawn((Class)entity.entityClass, (int)entity.weight, (int)entity.min, (int)entity.max, (EnumCreatureType)entity.spawnList, (BiomeGenBase[])entity.config.getBiomes());
        }
    }

    static {
        startEntityId = 300;
    }
}
