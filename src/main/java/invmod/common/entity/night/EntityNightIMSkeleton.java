package invmod.common.entity.night;

import invmod.common.entity.EntityIMSkeleton;
import invmod.common.nexus.INexusAccess;
import net.minecraft.world.World;

public class EntityNightIMSkeleton extends EntityIMSkeleton implements INightInvasionMob {
    public EntityNightIMSkeleton(World world) { super(world); }
    public EntityNightIMSkeleton(World world, INexusAccess nexus) { super(world, nexus); }

    @Override protected String getLivingSound() { return "invmod:night_skeleton_t1.say"; }
    @Override protected String getHurtSound() { return "invmod:night_skeleton_t1.hurt"; }
    @Override protected String getDeathSound() { return "invmod:night_skeleton_t1.death"; }
}
