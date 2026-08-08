package invmod.common.entity.night;

import invmod.common.entity.EntityIMZombiePigman;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityNightIMZombiePigman extends EntityIMZombiePigman implements INightInvasionMob {
    public EntityNightIMZombiePigman(World world) { super(world); }
    public EntityNightIMZombiePigman(World world, INexusAccess nexus) { super(world, nexus); }

    @Override
    protected String getLivingSound() {
        if (getTier() == 3) return this.rand.nextInt(3) == 0 ? "invmod:night_zombie_pigman_t3.say" : null;
        if (getTier() == 2) return "invmod:night_zombie_pigman_t2.say";
        return "invmod:night_zombie_pigman_t1.say";
    }

    @Override
    protected String getHurtSound() {
        if (getTier() == 3) return "invmod:night_zombie_pigman_t3.hurt";
        if (getTier() == 2) return "invmod:night_zombie_pigman_t2.hurt";
        return "invmod:night_zombie_pigman_t1.hurt";
    }

    @Override
    protected String getDeathSound() {
        if (getTier() == 3) return "invmod:night_zombie_pigman_t3.death";
        if (getTier() == 2) return "invmod:night_zombie_pigman_t2.death";
        return "invmod:night_zombie_pigman_t1.death";
    }
}
