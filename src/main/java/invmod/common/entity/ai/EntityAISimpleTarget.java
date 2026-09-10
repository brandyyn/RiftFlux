package invmod.common.entity.ai;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.AsyncMobDecisionPlanning;
import invmod.common.entity.EntityIMLiving;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class EntityAISimpleTarget extends EntityAIBase
        implements AsyncMobDecisionPlanning.TargetSelectionHandle {
	private final EntityIMLiving theEntity;
	private EntityLivingBase targetEntity;
	private Class<? extends EntityLivingBase> targetClass;
	private int outOfLosTimer;
	private float distance;
	private boolean needsLos;

	public EntityAISimpleTarget(EntityIMLiving entity, Class<? extends EntityLivingBase> targetType, float distance) {
		this(entity, targetType, distance, true);
	}

	public EntityAISimpleTarget(EntityIMLiving entity, Class<? extends EntityLivingBase> targetType, float distance, boolean needsLoS) {
		this.theEntity = entity;
		this.targetClass = targetType;
		this.outOfLosTimer = 0;
		this.distance = distance;
		this.needsLos = needsLoS;
		setMutexBits(1);
	}

	public EntityIMLiving getEntity() {
		return this.theEntity;
	}

	public boolean shouldExecute() {
		if (ModConfig.multithreadedMobTargetSelectionEnabled) {
			AsyncMobDecisionPlanning.TargetDispatchResult dispatch =
					AsyncMobDecisionPlanning.requestNearestTarget(this, this.theEntity, null);
			if (dispatch.status == AsyncMobDecisionPlanning.DECLINE) {
				List candidates = captureValidCandidates();
				dispatch = AsyncMobDecisionPlanning.requestNearestTarget(this, this.theEntity, candidates);
			}
			if (dispatch.status == AsyncMobDecisionPlanning.READY) {
				Entity entity = this.theEntity.worldObj.getEntityByID(dispatch.targetEntityId);
				if (entity instanceof EntityLivingBase
						&& this.targetClass.isAssignableFrom(entity.getClass())
						&& isValidTarget((EntityLivingBase) entity)
						&& (this.targetClass != EntityPlayer.class
						|| isWithinVulnerablePlayerRange((EntityPlayer) entity))) {
					this.targetEntity = (EntityLivingBase) entity;
					return true;
				}
				AsyncMobDecisionPlanning.rejectNearestTarget(this);
				return false;
			}
			if (dispatch.status == AsyncMobDecisionPlanning.PENDING
					|| dispatch.status == AsyncMobDecisionPlanning.NO_RESULT) {
				return false;
			}
		}

		if (this.targetClass == EntityPlayer.class) {
			EntityPlayer entityplayer = this.theEntity.worldObj.getClosestVulnerablePlayerToEntity(this.theEntity, this.distance);
			if (isValidTarget(entityplayer)) {
				this.targetEntity = entityplayer;
				return true;
			}
		}

        List list = this.theEntity.worldObj.getEntitiesWithinAABB(
                this.targetClass,
                this.theEntity.boundingBox.expand(this.distance, this.distance / 2.0F, this.distance)
        );
        EntityLivingBase nearest = null;
        double nearestDistanceSq = Double.MAX_VALUE;
        for (Object value : list) {
            if (!(value instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase entity = (EntityLivingBase) value;
            if (!isValidTarget(entity)) {
                continue;
            }
            double distanceSq = this.theEntity.getDistanceSqToEntity(entity);
            if (distanceSq < nearestDistanceSq) {
                nearestDistanceSq = distanceSq;
                nearest = entity;
            }
        }
        if (nearest != null) {
            this.targetEntity = nearest;
            return true;
        }
        return false;
	}

	private List captureValidCandidates() {
		World world = this.theEntity.worldObj;
		List candidates = world.getEntitiesWithinAABB(
				this.targetClass,
				this.theEntity.boundingBox.expand(
						this.distance,
						this.targetClass == EntityPlayer.class ? this.distance : this.distance / 2.0F,
						this.distance
				)
		);
        List<EntityLivingBase> valid = new ObjectArrayList<EntityLivingBase>(candidates.size());
		for (int i = 0; i < candidates.size(); i++) {
			Object value = candidates.get(i);
			if (!(value instanceof EntityLivingBase)) {
				continue;
			}
			EntityLivingBase entity = (EntityLivingBase) value;
			if (isValidTarget(entity)
					&& (this.targetClass != EntityPlayer.class
					|| isWithinVulnerablePlayerRange((EntityPlayer) entity))) {
				valid.add(entity);
			}
		}
		return valid;
	}

	private boolean isWithinVulnerablePlayerRange(EntityPlayer player) {
		double maxDistance = this.distance;
		if (player.isSneaking()) {
			maxDistance *= 0.8D;
		}
		if (player.isInvisible()) {
			float armorVisibility = Math.max(0.1F, player.getArmorVisibility());
			maxDistance *= 0.7D * armorVisibility;
		}
		double dx = player.posX - this.theEntity.posX;
		double dy = player.posY - this.theEntity.posY;
		double dz = player.posZ - this.theEntity.posZ;
		return dx * dx + dy * dy + dz * dz < maxDistance * maxDistance;
	}

	@Override
	public boolean continueExecuting() {
		EntityLivingBase entityliving = this.theEntity.getAttackTarget();
		if (entityliving == null) {
			return false;
		}
		if (!entityliving.isEntityAlive()) {
			return false;
		}
		if (this.theEntity.getDistanceSqToEntity(entityliving) > this.distance * this.distance) {
			return false;
		}
		if (this.needsLos) {
			if (!this.theEntity.getEntitySenses().canSee(entityliving)) {
				if (++this.outOfLosTimer > 60) {
					return false;
				}
			} else {
				this.outOfLosTimer = 0;
			}
		}

		return true;
	}

	@Override
	public void startExecuting() {
		this.theEntity.setAttackTarget(this.targetEntity);
		this.outOfLosTimer = 0;
	}

	@Override
	public void resetTask() {
		this.theEntity.setAttackTarget(null);
	}

	public Class<? extends EntityLivingBase> getTargetType() {
		return this.targetClass;
	}

	public float getAggroRange() {
		return this.distance;
	}

	protected void setTarget(EntityLivingBase entity) {
		this.targetEntity = entity;
	}

	protected boolean isValidTarget(EntityLivingBase entity) {
		if (entity == null) {
			return false;
		}
		if (entity == this.theEntity) {
			return false;
		}
		if (!entity.isEntityAlive()) {
			return false;
		}

        //players in creative mode won't be targeted 
        if(this.targetClass==EntityPlayer.class)
        {
        	if(((EntityPlayer)entity).capabilities.disableDamage)
        	{
        		return false;
        	}
        }
        
		if ((this.needsLos) && (!this.theEntity.getEntitySenses().canSee(entity))) {
			return false;
		}
		return true;
	}
}
