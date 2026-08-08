package invmod.common.entity.night;

import invmod.common.entity.EntityIMSpider;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityNightIMSpider extends EntityIMSpider implements INightInvasionMob {
    public EntityNightIMSpider(World world) { super(world); }
    public EntityNightIMSpider(World world, INexusAccess nexus) { super(world, nexus); }

    @Override protected String getLivingSound() {
        if (getTier() == 1 && getFlavour() == 1) return "invmod:night_spider_t1_baby.say";
        if (getTier() == 2 && getFlavour() == 0) return "invmod:night_spider_t2_jumping.say";
        if (getTier() == 2 && getFlavour() == 1) return "invmod:night_spider_t2_mother.say";
        return "invmod:night_spider_t1.say";
    }

    @Override protected String getHurtSound() {
        if (getTier() == 1 && getFlavour() == 1) return "invmod:night_spider_t1_baby.hurt";
        if (getTier() == 2 && getFlavour() == 0) return "invmod:night_spider_t2_jumping.hurt";
        if (getTier() == 2 && getFlavour() == 1) return "invmod:night_spider_t2_mother.hurt";
        return "invmod:night_spider_t1.hurt";
    }

    @Override protected String getDeathSound() {
        if (getTier() == 1 && getFlavour() == 1) return "invmod:night_spider_t1_baby.death";
        if (getTier() == 2 && getFlavour() == 0) return "invmod:night_spider_t2_jumping.death";
        if (getTier() == 2 && getFlavour() == 1) return "invmod:night_spider_t2_mother.death";
        return "invmod:night_spider_t1.death";
    }
}
