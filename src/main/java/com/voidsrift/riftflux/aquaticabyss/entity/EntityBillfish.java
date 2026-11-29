package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent;
import com.voidsrift.riftflux.aquaticabyss.bone.Euler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.init.Items;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * Sailfish and Swordfish (1.1.1 {@code Billfish}). They cruise in open water and, when provoked, charge and spear
 * whatever is in front of their bill.
 *
 * <p>In Aquatic Abyss billfish also hunted the mod's common fish, which RiftFlux does not port, so here they only
 * attack what hurts them.</p>
 */
public abstract class EntityBillfish extends EntityComplexCreature implements IAnimals {
    /** Server: ticksExisted at which the current lunge ends (a deadline; it was a per-tick countdown). */
    private int attackEndTick;
    public int maxDamageTime = 5;
    public boolean sword;
    public boolean sail;
    public boolean blue = true;
    public boolean banner;
    public boolean stripes;
    protected float billLength = 1.0F;

    protected EntityBillfish(World world, float[] partLength) {
        super(world, partLength);
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        setSize(0.7F, 0.6F);
    }

    /** Bill reaches about 21 px forward and the tail 41 px back; the sail makes it about 22 px tall. */
    private static final float[] MODEL_EXTENT = {21.0F, 41.0F, 22.0F};

    @Override
    protected float[] getModelExtentPixels() {
        return MODEL_EXTENT;
    }

    @Override
    public void setDetails(Random seed) {
        super.setDetails(seed);
        banner = seed.nextBoolean();
        stripes = seed.nextInt(3) == 0;
    }

    @Override
    public void updateYawRotations(float partialTick) {
        propagateTargetAngles(partialTick, false);
        Euler[] targetAngles = getTargetAngles();
        targetAngles[1].y = -(currentYaw - prevCurrentYaw) * 1.4F;
        targetAngles[0].y = (currentYaw - prevCurrentYaw) * 1.4F;
        float moveScale = Math.min(1.0F, prevLimbSwingAmount + (limbSwingAmount - prevLimbSwingAmount) * partialTick);
        float moveTick = limbSwing - limbSwingAmount * (1.0F - partialTick);

        for (int i = 0; i < boneList.length; ++i) {
            float breatheAnim = MathHelper.sin(0.1F * (ticksExisted + partialTick - i * 1.4F));
            float moveAnim = MathHelper.sin(0.7F * (moveTick - i * 1.4F)) * moveScale;
            Euler rotation = boneList[i].getRotation();
            rotation.y += breatheAnim * 1.1F;
            rotation.y += moveAnim * 8.0F;
        }
    }

    @Override
    protected void moveCreature() {
        super.moveCreature();
        if (attackTicksLeft() > maxDamageTime && isEntityAlive()) {
            float damage = (float)getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
            Entity entity = getPointedEntity(billLength);
            EntityComplexCreature base = entity instanceof EntityBodyPart ? ((EntityBodyPart)entity).getBase() : null;
            // Billfish of the same kind rarely spear each other unless one is the target.
            boolean attack = base == null || base.getClass() != getClass() || getAttackTarget() == base || rand.nextInt(160) == 0;
            if (entity != null && attack) {
                eatOrDamageEntity(entity, damage);
            }
        }
    }

    /** Ticks left in the current lunge, 0 when not lunging. */
    private int attackTicksLeft() {
        return Math.max(0, attackEndTick - ticksExisted);
    }

    @Override
    public double moveByTarget(EntityLivingBase target) {
        int attackTime = attackTicksLeft();
        if (attackTime > 0) {
            getLookHelper().setLookPositionWithEntity(target, attackTime > maxDamageTime ? 15.0F : 0.0F, 85.0F);
        } else {
            getLookHelper().setLookPositionWithEntity(target, 8.0F, 85.0F);
        }

        double strikeRange = getStrikeRange();
        if (attackTime <= 0 && getDistanceSqToEntity(target) < strikeRange * strikeRange && rand.nextInt(4) == 0) {
            double x = target.posX - posX;
            double y = target.posY - posY;
            double z = target.posZ - posZ;
            double d = Math.sqrt(x * x + y * y + z * z);
            double scale = getMovementSpeed() / 0.8D;
            motionX = x / d * scale;
            motionY = y / d * scale;
            motionZ = z / d * scale;
            attackEndTick = ticksExisted + 16 + rand.nextInt(5);
            return 0.0D;
        }
        return attackTime > 0 ? 0.0D : getMovementSpeed() * 1.2D;
    }

    @Override
    public boolean findNewPath() {
        return rand.nextInt(45) == 0 || onLand() && rand.nextInt(4) == 0;
    }

    @Override
    public boolean setRandomPath() {
        double x = posX + (6.0D + rand.nextFloat() * 6.0D) * (rand.nextBoolean() ? 1 : -1);
        double y = posY + (rand.nextFloat() - 0.5D) * 8.0D + addPathY();
        double z = posZ + (6.0D + rand.nextFloat() * 6.0D) * (rand.nextBoolean() ? 1 : -1);
        if (onLand()) {
            x = posX + (4.0D + rand.nextFloat() * 12.0D) * (rand.nextBoolean() ? 1 : -1);
            z = posZ + (4.0D + rand.nextFloat() * 12.0D) * (rand.nextBoolean() ? 1 : -1);
        }
        return trySetPath(x, y, z);
    }

    /** The first collidable entity along the look vector within {@code maxDist}, ignoring this fish's own parts. */
    private Entity getPointedEntity(float maxDist) {
        Vec3 pos = Vec3.createVectorHelper(posX, posY, posZ);
        Vec3 look = getLookVec();
        Vec3 end = pos.addVector(look.xCoord * maxDist, look.yCoord * maxDist, look.zCoord * maxDist);
        List<?> list = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                boundingBox.addCoord(look.xCoord * maxDist, look.yCoord * maxDist, look.zCoord * maxDist).expand(1.0D, 1.0D, 1.0D));
        Entity pointedEntity = null;
        double closest = maxDist;

        for (int i = 0; i < list.size(); ++i) {
            Entity entity = (Entity)list.get(i);
            if (entity instanceof EntityBodyPart && ((EntityBodyPart)entity).getBase() == this || !entity.canBeCollidedWith()) {
                continue;
            }
            float border = entity.getCollisionBorderSize();
            AxisAlignedBB box = entity.boundingBox.expand(border, border, border);
            MovingObjectPosition hit = box.calculateIntercept(pos, end);
            if (box.isVecInside(pos)) {
                if (closest >= 0.0D) {
                    pointedEntity = entity;
                    closest = 0.0D;
                }
            } else if (hit != null) {
                double distance = pos.distanceTo(hit.hitVec);
                if (distance < closest || closest == 0.0D) {
                    // A rider cannot be speared by its own mount unless nothing else is in the way.
                    if (entity == ridingEntity) {
                        if (closest == 0.0D) {
                            pointedEntity = entity;
                        }
                    } else {
                        pointedEntity = entity;
                        closest = distance;
                    }
                }
            }
        }
        return pointedEntity;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int lootLevel) {
        if (rand.nextInt(3) != 0) {
            dropItem(sword ? AquaticAbyssContent.longBillfishSpike : AquaticAbyssContent.shortBillfishSpike, 1);
        }
        if (rand.nextBoolean()) {
            dropItem(Items.fish, 1 + rand.nextInt(3));
        }
    }
}
