package invmod.common.entity.night;

import invmod.common.entity.EntityIMThrower;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityNightIMThrower extends EntityIMThrower implements INightInvasionMob {
    public EntityNightIMThrower(World world) { super(world); }
    public EntityNightIMThrower(World world, INexusAccess nexus) { super(world, nexus); }

    @Override protected String getLivingSound() { return getTier() == 2 ? "invmod:night_thrower_t2.say" : "invmod:night_thrower_t1.say"; }
    @Override protected String getHurtSound() { return getTier() == 2 ? "invmod:night_thrower_t2.hurt" : "invmod:night_thrower_t1.hurt"; }
    @Override protected String getDeathSound() { return getTier() == 2 ? "invmod:night_thrower_t2.death" : "invmod:night_thrower_t1.death"; }
}
