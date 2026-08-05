package net.nmccoy.legendgear.legacy.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.List;

public class EntityEnderBomb extends Entity {
    public int lifespan_timer;
    public int EXPAND_TIME = 110;
    public int COLLAPSE_TIME = 10;
    public double MAX_RADIUS = 10.0D;
    public double radius;
    private Entity thrower;
    private boolean noFF;
    private double anchorX;
    private double anchorY;
    private double anchorZ;

    public EntityEnderBomb(World world) {
        super(world);
        this.noClip = true;
        this.setSize(10.0F, 10.0F);
    }

    public EntityEnderBomb(World world, double x, double y, double z) {
        this(world);
        this.setPosition(x, y, z);
    }

    public EntityEnderBomb(World world, double x, double y, double z, Entity responsible, boolean safeToUser) {
        this(world, x, y, z);
        this.thrower = responsible;
        this.noFF = safeToUser;
    }

    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        this.anchorX = x;
        this.anchorY = y;
        this.anchorZ = z;
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        this.setPosition(x, y, z);
        this.setRotation(yaw, pitch);
    }

    protected boolean teleportEntityTo(Entity entity, double x, double y, double z) {
        double oldX = entity.posX;
        double oldY = entity.posY;
        double oldZ = entity.posZ;
        entity.posX = x;
        entity.posY = y;
        entity.posZ = z;
        boolean solid = false;
        int ix = MathHelper.floor_double(entity.posX);
        int iy = MathHelper.floor_double(entity.posY);
        int iz = MathHelper.floor_double(entity.posZ);

        if (entity.worldObj.blockExists(ix, iy, iz)) {
            boolean foundGround = false;
            while (!foundGround && iy > 0) {
                Block below = entity.worldObj.getBlock(ix, iy - 1, iz);
                if (below != null && below.getMaterial().blocksMovement()) {
                    foundGround = true;
                } else {
                    entity.posY -= 1.0D;
                    iy--;
                }
            }

            if (foundGround) {
                entity.setPosition(entity.posX, entity.posY, entity.posZ);
                if (entity.worldObj.getCollidingBoundingBoxes(entity, entity.boundingBox).isEmpty()
                        && !entity.worldObj.isAnyLiquid(entity.boundingBox)) {
                    solid = true;
                }
            }
        }

        if (!solid) {
            entity.setPosition(oldX, oldY, oldZ);
            return false;
        }

        int particles = 128;
        for (int i = 0; i < particles; i++) {
            double progress = (double) i / ((double) particles - 1.0D);
            float vx = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float vy = (this.rand.nextFloat() - 0.5F) * 0.2F;
            float vz = (this.rand.nextFloat() - 0.5F) * 0.2F;
            double px = oldX + (entity.posX - oldX) * progress + (this.rand.nextDouble() - 0.5D) * entity.width * 2.0D;
            double py = oldY + (entity.posY - oldY) * progress + this.rand.nextDouble() * entity.height;
            double pz = oldZ + (entity.posZ - oldZ) * progress + (this.rand.nextDouble() - 0.5D) * entity.width * 2.0D;
            this.worldObj.spawnParticle("portal", px, py, pz, vx, vy, vz);
        }

        this.worldObj.playSoundEffect(oldX, oldY, oldZ, "mob.endermen.portal", 1.0F, 1.0F);
        this.playSound("mob.endermen.portal", 1.0F, 1.0F);
        return true;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        super.setPosition(this.anchorX, this.anchorY, this.anchorZ);
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
        this.ticksExisted++;

        if (this.lifespan_timer < this.EXPAND_TIME) {
            if (this.lifespan_timer == 0) {
                for (int i = 0; i < 15; i++) {
                    LegendGear.proxy.addRuneParticle(
                            this.worldObj,
                            this.posX + this.rand.nextGaussian() * 0.3D,
                            this.posY,
                            this.posZ + this.rand.nextGaussian() * 0.3D,
                            0.0D,
                            this.rand.nextDouble(),
                            0.0D,
                            1.5F
                    );
                }
                this.worldObj.playSoundAtEntity(this, "mob.endermen.stare", 3.0F, 2.0F);
            }
            this.radius = (double) this.lifespan_timer / (double) this.EXPAND_TIME * this.MAX_RADIUS;
        } else {
            this.radius = this.MAX_RADIUS * (double) (this.COLLAPSE_TIME - (this.lifespan_timer - this.EXPAND_TIME)) / (double) this.COLLAPSE_TIME;
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(
                    this.anchorX - this.MAX_RADIUS,
                    this.anchorY - this.MAX_RADIUS,
                    this.anchorZ - this.MAX_RADIUS,
                    this.anchorX + this.MAX_RADIUS,
                    this.anchorY + this.MAX_RADIUS,
                    this.anchorZ + this.MAX_RADIUS
            );
            List entities = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
            for (Object object : entities) {
                EntityLivingBase living = (EntityLivingBase) object;
                boolean isThrower = living.equals(this.thrower);
                double distance = isThrower && !this.noFF ? this.MAX_RADIUS : living.getDistanceToEntity(this);
                if (distance <= this.MAX_RADIUS && distance >= this.radius && !(living.equals(this.thrower) && this.noFF)) {
                    double randX = living.posX + this.rand.nextGaussian() * 20.0D;
                    double randZ = living.posZ + this.rand.nextGaussian() * 20.0D;
                    double randY = living.posY + 18.0D;
                    this.teleportEntityTo(living, randX, randY, randZ);
                }
            }
        }

        if (this.lifespan_timer > this.EXPAND_TIME + this.COLLAPSE_TIME) {
            this.setDead();
        }

        this.lifespan_timer++;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.lifespan_timer = tag.getInteger("life");
        this.noFF = tag.getBoolean("safeToUser");
        if (tag.hasKey("anchorX")) {
            this.setPosition(tag.getDouble("anchorX"), tag.getDouble("anchorY"), tag.getDouble("anchorZ"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("life", this.lifespan_timer);
        tag.setBoolean("safeToUser", this.noFF);
        tag.setDouble("anchorX", this.anchorX);
        tag.setDouble("anchorY", this.anchorY);
        tag.setDouble("anchorZ", this.anchorZ);
    }
}
