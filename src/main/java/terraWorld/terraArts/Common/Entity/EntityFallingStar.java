package terraWorld.terraArts.Common.Entity;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityFallingStar extends EntityThrowable {
    public EntityFallingStar(World world) {
        super(world);
        this.setSize(0.25F, 0.25F);
    }

    public EntityFallingStar(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    /** Spawns the Star Cloak/Star Veil volley of 1-5 stars above a hurt player. Server only. */
    public static void spawnVolley(EntityPlayer player) {
        World world = player.worldObj;
        if (world.isRemote) return;
        int count = 1 + world.rand.nextInt(5);
        for (int i = 0; i < count; i++) {
            EntityFallingStar star = new EntityFallingStar(world, player);
            star.setPositionAndRotation(player.posX + (world.rand.nextDouble() * 2.0D - 1.0D) * 4.0D,
                    player.posY + 32.0D, player.posZ + (world.rand.nextDouble() * 2.0D - 1.0D) * 4.0D, 0.0F, 0.0F);
            star.motionX = 0.0D;
            star.motionZ = 0.0D;
            world.spawnEntityInWorld(star);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.motionY -= 0.1D;
        if (this.worldObj.isRemote) {
            // Sound is client presentation; the server's playSound is a no-op.
            if (this.rand.nextFloat() < 0.1F) {
                this.worldObj.playSound(this.posX, this.posY, this.posZ, "fireworks.launch", 1.5F, 0.1F, true);
            }
            return;
        }
        // Damage is server-authoritative, so the area query runs only there.
        List<?> hits = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, AxisAlignedBB.getBoundingBox(
                this.posX - 2.0D, this.posY - 2.0D, this.posZ - 2.0D,
                this.posX + 2.0D, this.posY + 2.0D, this.posZ + 2.0D));
        EntityLivingBase thrower = this.getThrower();
        for (int i = 0; i < hits.size(); i++) {
            Object hit = hits.get(i);
            if (!(hit instanceof EntityLivingBase) || hit == thrower) continue;
            ((EntityLivingBase) hit).attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), 5.0F);
            this.setDead();
            break;
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        this.setDead();
    }
}
