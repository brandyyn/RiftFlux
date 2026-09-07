/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.EntityRegistry
 */
package diversity.suppliers;

import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import diversity.Diversity;
import diversity.entity.EntityApache;
import diversity.entity.EntityAztec;
import diversity.entity.EntityDwarf;
import diversity.entity.EntityEgyptian;
import diversity.entity.EntityGlobalVillager;
import diversity.entity.EntityInuit;
import diversity.entity.EntityLakeside;
import diversity.entity.EntitySettled;
import diversity.entity.EntityTibetan;
import diversity.entity.EntityZulu;
import diversity.suppliers.EnumVillager;
import diversity.utils.ResourceTools;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityList;

public enum EnumTribe {
    APACHE(10, "apache", EntityApache.class),
    AZTEC(20, "aztec", EntityAztec.class),
    EGYPTIAN(60, "egyptian", EntityEgyptian.class),
    INUIT(30, "inuit", EntityInuit.class),
    LAKESIDE(70, "lakeside", EntityLakeside.class),
    SETTLED(80, "settled", EntitySettled.class),
    TIBETAN(50, "tibetan", EntityTibetan.class),
    ZULU(40, "zulu", EntityZulu.class),
    DWARF(90, "dwarf", EntityDwarf.class);

    public final List<EnumVillager> villagers = new ArrayList<EnumVillager>();
    public final int id;
    public final String path;
    public final Class entityClass;

    private EnumTribe(int id, String path, Class entityClass) {
        this.id = id;
        this.path = path + "/";
        this.entityClass = entityClass;
        ResourceTools.register(entityClass, "textures/entities/villagers/" + this.path + "child" + ".png");
    }

    public EnumVillager getRandomVillager() {
        return this.villagers.get(new Random().nextInt(this.villagers.size()));
    }

    public static EnumTribe getEnumTribe(EntityGlobalVillager villager) {
        for (EnumTribe tribe : EnumTribe.values()) {
            if (!tribe.entityClass.isInstance((Object)villager)) continue;
            return tribe;
        }
        return null;
    }

    public EnumVillager findChief() {
        for (EnumVillager villager : this.villagers) {
            if (!villager.isChief) continue;
            return villager;
        }
        return null;
    }

    public static void register() {
        for (EnumTribe tribe : EnumTribe.values()) {
            RiftFluxEntityRegistry.registerModEntity(
                    tribe.entityClass,
                    "diversity." + tribe.name().toLowerCase(),
                    Diversity.instance,
                    64,
                    3,
                    true
            );
            EntityList.stringToClassMapping.put("diversity." + tribe.name().toLowerCase(), tribe.entityClass);
        }
    }
}
