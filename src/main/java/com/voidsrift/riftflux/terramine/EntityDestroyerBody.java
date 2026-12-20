package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.List;

public class EntityDestroyerBody extends EntityDestroyerBase {
    private static final ResourceLocation DESTROYER_BODY_TEXTURE = new ResourceLocation("riftflux:textures/entities/destroyer/body.png");
    private static final ResourceLocation DESTROYER_BODY_GOLD_TEXTURE = new ResourceLocation("riftflux:textures/entities/destroyer/bodyGold.png");

    private Entity followedEntity;
    private EntityDestroyerHead followedHead;
    private int missingHeadTicks;

    public EntityDestroyerBody(World world) {
        super(world);
        this.setSize(2.0F, 2.0F);
    }

    @Override
    public ResourceLocation getTexture() {
        return this.isArmoredClient() ? DESTROYER_BODY_GOLD_TEXTURE : DESTROYER_BODY_TEXTURE;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        setBaseAttribute(SharedMonsterAttributes.maxHealth, Math.max(1.0D, ModConfig.destroyerHealth));
        setBaseAttribute(SharedMonsterAttributes.attackDamage, this.getContactDamage());
        setBaseAttribute(SharedMonsterAttributes.followRange, 128.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (this.getHealth() <= 0.0F) {
            return;
        }

        if (this.worldObj.isRemote) {
            return;
        }

        EntityDestroyerHead head = this.followedHead;
        if (head == null || head.isDead || head.getHealth() <= 0.0F) {
            if (++this.missingHeadTicks > 60) {
                this.setDead();
                return;
            }
        } else {
            this.missingHeadTicks = 0;
            this.destroyerTarget = head.getDestroyerTarget();
            boolean canFire = this.shouldShootBodyLaser() && this.destroyerTarget != null && this.canSeeTarget(this.destroyerTarget);
            if (this.updateLaserAttackCounter(canFire, 10, Math.max(0, ModConfig.destroyerBodyLaserCooldownTicks - 10))) {
                this.shootDestroyerLaser(
                        this.destroyerTarget,
                        Math.max(0.0F, ModConfig.destroyerBodyLaserDamage),
                        2.5F,
                        4.0F,
                        false
                );
            }
        }

        if (head != null) {
            this.setHealth(head.getHealth());
        }
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (!this.worldObj.isRemote) {
            this.updateOriginalBodyMovement();
        }
    }

    private void updateOriginalBodyMovement() {
        if (this.ticksExisted == 1
                || this.ticksExisted % 60 == 0
                || this.followedEntity == null
                || this.followedEntity.isDead
                || this.followedHead == null
                || this.followedHead.isDead) {
            this.resolveFollowedEntities();
        }

        if (this.followedEntity != null
                && !this.followedEntity.isDead
                && this.getDistanceSqToEntity(this.followedEntity) < 128.0D * 128.0D) {
            this.waypointX = this.followedEntity.posX;
            this.waypointY = this.followedEntity.posY;
            this.waypointZ = this.followedEntity.posZ;
            this.faceEntity(this.followedEntity, 180.0F, 180.0F);
        }

        double dx = this.waypointX - this.posX;
        double dy = this.waypointY - this.posY;
        double dz = this.waypointZ - this.posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
        if (distance < 0.001D) {
            distance = 0.001D;
        }

        double desired = Math.max(0.5D, ModConfig.destroyerSegmentDistance);
        double speed = Math.max(0.0D, Math.min(distance - desired, 1.4D));
        if (distance < desired * 0.895D) {
            this.motionX *= 0.8D;
            this.motionY *= 0.8D;
            this.motionZ *= 0.8D;
        } else {
            this.motionX = dx / distance * speed;
            this.motionY = dy / distance * speed;
            this.motionZ = dz / distance * speed;
        }
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        double drag = this.isCourseTraversable() ? 0.98D : 0.995D;
        drag *= 0.9D;
        this.moveFlying(strafe, forward, 0.02F);
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= drag;
        this.motionY *= drag;
        this.motionZ *= drag;
    }

    /**
     * Staggers each segment's first shot across one cooldown window. Every segment acquires the head's target on
     * the same tick, so without a phase offset all of them fire together and spawn one laser per segment at once
     * (issue #80). The offset only shifts the first shot; the per-segment rate stays one shot per cooldown.
     */
    @Override
    public void setPartId(int partId) {
        super.setPartId(partId);
        int cooldown = Math.max(1, ModConfig.destroyerBodyLaserCooldownTicks);
        this.laserAttackCounter = -((partId * 7) % cooldown);
    }

    private boolean shouldShootBodyLaser() {
        int every = Math.max(1, ModConfig.destroyerBodyLaserEverySegments);
        return this.partId % every == 0;
    }

    public void setFollowedEntity(Entity followedEntity) {
        this.followedEntity = followedEntity;
        if (followedEntity instanceof EntityDestroyerHead) {
            this.followedHead = (EntityDestroyerHead) followedEntity;
            this.cacheDestroyerHead(this.followedHead);
        } else if (followedEntity instanceof EntityDestroyerBase) {
            EntityDestroyerHead head = ((EntityDestroyerBase) followedEntity).getCachedDestroyerHead();
            if (head != null) {
                this.followedHead = head;
                this.cacheDestroyerHead(head);
            }
        }
    }

    private void resolveFollowedEntities() {
        List parts = this.worldObj.getEntitiesWithinAABB(
                EntityDestroyerBase.class,
                this.boundingBox.expand(70.0D, 70.0D, 70.0D)
        );
        for (Object obj : parts) {
            EntityDestroyerBase part = (EntityDestroyerBase) obj;
            if (part == this || part.getUniqueWormId() != this.getUniqueWormId()) {
                continue;
            }
            if (part instanceof EntityDestroyerHead) {
                this.followedHead = (EntityDestroyerHead) part;
                this.cacheDestroyerHead(this.followedHead);
                if (this.partId == 0) {
                    this.followedEntity = part;
                }
            } else if (part instanceof EntityDestroyerBody
                    && ((EntityDestroyerBody) part).getPartId() == this.partId - 1) {
                this.followedEntity = part;
                EntityDestroyerHead head = ((EntityDestroyerBody) part).getCachedDestroyerHead();
                if (head != null) {
                    this.followedHead = head;
                    this.cacheDestroyerHead(head);
                }
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == null || this.isEntityInvulnerable()) {
            return false;
        }
        EntityDestroyerHead head = this.findDestroyerHead();
        if (head != null && !head.isDead) {
            boolean hit = head.attackEntityFrom(source, MathHelper.ceiling_float_int(amount * 0.7F));
            if (hit) {
                this.hurtTime = this.maxHurtTime = 10;
            }
            return hit;
        }
        return false;
    }

    @Override
    protected boolean attackDestroyerTarget(EntityLivingBase target, float damage) {
        float scaledDamage = Math.max(0.0F, ModConfig.destroyerBodyContactDamage)
                + target.getHealth() * Math.max(0.0F, ModConfig.destroyerBodyContactHealthPercent);
        return super.attackDestroyerTarget(target, scaledDamage);
    }
    @Override
    protected float getContactDamage() {
        return Math.max(0.0F, ModConfig.destroyerBodyContactDamage);
    }

    @Override
    protected void despawnEntity() {
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("WormID", this.getUniqueWormId());
        tag.setInteger("PartID", this.getPartId());
        if (this.getCachedDestroyerHeadId() >= 0) {
            tag.setInteger("HeadEntityID", this.getCachedDestroyerHeadId());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setUniqueWormId(tag.getInteger("WormID"));
        this.setPartId(tag.getInteger("PartID"));
        if (tag.hasKey("HeadEntityID")) {
            this.restoreCachedDestroyerHeadId(tag.getInteger("HeadEntityID"));
        }
    }
}
