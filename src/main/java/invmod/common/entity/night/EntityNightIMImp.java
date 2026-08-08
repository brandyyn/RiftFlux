package invmod.common.entity.night;

import invmod.common.entity.EntityIMImp;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityNightIMImp extends EntityIMImp implements INightInvasionMob {
    public EntityNightIMImp(World world) { super(world); }
    public EntityNightIMImp(World world, INexusAccess nexus) { super(world, nexus); }

    @Override protected String getLivingSound() { return "invmod:night_imp_t1.say"; }
    @Override protected String getHurtSound() { return "invmod:night_imp_t1.hurt"; }
    @Override protected String getDeathSound() { return "invmod:night_imp_t1.death"; }
}
