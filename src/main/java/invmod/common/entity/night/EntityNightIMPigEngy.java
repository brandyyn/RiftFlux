package invmod.common.entity.night;

import invmod.common.entity.EntityIMPigEngy;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityNightIMPigEngy extends EntityIMPigEngy implements INightInvasionMob {
    public EntityNightIMPigEngy(World world) { super(world); }
    public EntityNightIMPigEngy(World world, INexusAccess nexus) { super(world, nexus); }

    @Override protected String getLivingSound() { return "invmod:night_pig_engineer_t1.say"; }
    @Override protected String getHurtSound() { return "invmod:night_pig_engineer_t1.hurt"; }
    @Override protected String getDeathSound() { return "invmod:night_pig_engineer_t1.death"; }
}
