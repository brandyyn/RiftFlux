/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.IProjectile
 *  net.minecraft.entity.monster.EntityEnderman
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.network.Packet
 *  net.minecraft.network.play.server.S2BPacketChangeGameState
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EntityDamageSourceIndirect
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 */
package zairus.worldexplorer.archery.entity;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IThrowableEntity;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import zairus.worldexplorer.archery.items.CapturedEnderChestItem;
import zairus.worldexplorer.archery.items.SlingshotAmmoHelper;

public class EntityPebble
extends Entity
implements IProjectile, IThrowableEntity, IEntitySyncData, IEntityAdditionalSpawnData {
    private int positionX = -1;
    private int positionY = -1;
    private int positionZ = -1;
    private Block field_145790_g;
    private int inData;
    private boolean inGround;
    public int canBePickedUp;
    public int arrowShake;
    public Entity shootingEntity;

    @Override
    public Entity getThrower() {
        return this.shootingEntity;
    }

    @Override
    public void setThrower(Entity entity) {
        this.shootingEntity = entity;
    }
    private int ticksInGround;
    private int ticksInAir;
    private double damage = 1.0;
    private int knockbackStrength;
    private boolean fixedDamage;
    private float specialKnockbackStrength;
    private float explosionStrength;
    private ItemStack pickupStack;
    private boolean critical;
    private static final int THROWN_SPAWN_DATA_BYTES = 104;

    public EntityPebble(World world) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.setSize(0.5f, 0.5f);
    }

    public EntityPebble(World world, double posX, double posY, double posZ) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.setSize(0.5f, 0.5f);
        this.setPosition(posX, posY, posZ);
        this.yOffset = 0.0f;
    }

    public EntityPebble(World world, EntityLivingBase p_i1755_2_, EntityLivingBase p_i1755_3_, float p_i1755_4_, float p_i1755_5_) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.shootingEntity = p_i1755_2_;
        this.pickupStack = SlingshotAmmoHelper.defaultPickupStack();
        this.syncPickupStack();
        if (p_i1755_2_ instanceof EntityPlayer) {
            this.canBePickedUp = 1;
        }
        this.posY = p_i1755_2_.posY + (double)p_i1755_2_.getEyeHeight() - (double)0.1f;
        double d0 = p_i1755_3_.posX - p_i1755_2_.posX;
        double d1 = p_i1755_3_.boundingBox.minY + (double)(p_i1755_3_.height / 3.0f) - this.posY;
        double d2 = p_i1755_3_.posZ - p_i1755_2_.posZ;
        double d3 = MathHelper.sqrt_double((double)(d0 * d0 + d2 * d2));
        if (d3 >= 1.0E-7) {
            float f2 = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0f;
            float f3 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            double d4 = d0 / d3;
            double d5 = d2 / d3;
            this.setLocationAndAngles(p_i1755_2_.posX + d4, this.posY, p_i1755_2_.posZ + d5, f2, f3);
            this.yOffset = 0.0f;
            float f4 = (float)d3 * 0.2f;
            this.setThrowableHeading(d0, d1 + (double)f4, d2, p_i1755_4_, p_i1755_5_);
        }
    }

    public EntityPebble(World world, EntityLivingBase entity, float f) {
        super(world);
        this.renderDistanceWeight = 10.0;
        this.shootingEntity = entity;
        this.pickupStack = SlingshotAmmoHelper.defaultPickupStack();
        this.syncPickupStack();
        if (entity instanceof EntityPlayer) {
            this.canBePickedUp = 1;
        }
        this.setSize(0.5f, 0.5f);
        this.setLocationAndAngles(entity.posX, entity.posY + (double)entity.getEyeHeight(), entity.posZ, entity.rotationYaw, entity.rotationPitch);
        this.posX -= (double)(MathHelper.cos((float)(this.rotationYaw / 180.0f * (float)Math.PI)) * 0.16f);
        this.posY -= (double)0.1f;
        this.posZ -= (double)(MathHelper.sin((float)(this.rotationYaw / 180.0f * (float)Math.PI)) * 0.16f);
        this.setPosition(this.posX, this.posY, this.posZ);
        this.yOffset = 0.0f;
        this.motionX = -MathHelper.sin((float)(this.rotationYaw / 180.0f * (float)Math.PI)) * MathHelper.cos((float)(this.rotationPitch / 180.0f * (float)Math.PI));
        this.motionZ = MathHelper.cos((float)(this.rotationYaw / 180.0f * (float)Math.PI)) * MathHelper.cos((float)(this.rotationPitch / 180.0f * (float)Math.PI));
        this.motionY = -MathHelper.sin((float)(this.rotationPitch / 180.0f * (float)Math.PI));
        this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, f * 1.5f, 1.0f);
        this.fallDistance = 0.0f;
        this.isAirBorne = true;
        this.velocityChanged = true;
        this.resetInterpolationToCurrentPosition();
    }

    protected void entityInit() {
    }

    public void setThrowableHeading(double p_70186_1_, double p_70186_3_, double p_70186_5_, float p_70186_7_, float p_70186_8_) {
        float f2 = MathHelper.sqrt_double((double)(p_70186_1_ * p_70186_1_ + p_70186_3_ * p_70186_3_ + p_70186_5_ * p_70186_5_));
        p_70186_1_ /= (double)f2;
        p_70186_3_ /= (double)f2;
        p_70186_5_ /= (double)f2;
        float inaccuracy = ModConfig.riftExplorerPebbleInaccuracy;
        p_70186_1_ += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075f * (double)inaccuracy;
        p_70186_3_ += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075f * (double)inaccuracy;
        p_70186_5_ += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075f * (double)inaccuracy;
        this.motionX = p_70186_1_ *= (double)p_70186_7_;
        this.motionY = p_70186_3_ *= (double)p_70186_7_;
        this.motionZ = p_70186_5_ *= (double)p_70186_7_;
        float f3 = MathHelper.sqrt_double((double)(p_70186_1_ * p_70186_1_ + p_70186_5_ * p_70186_5_));
        this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(p_70186_1_, p_70186_5_) * 180.0 / Math.PI);
        this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(p_70186_3_, f3) * 180.0 / Math.PI);
        this.ticksInGround = 0;
    }

    @SideOnly(value=Side.CLIENT)
    public void setPositionAndRotation2(double p_70056_1_, double p_70056_3_, double p_70056_5_, float p_70056_7_, float p_70056_8_, int p_70056_9_) {
        this.setRotation(p_70056_7_, p_70056_8_);
        double deltaX = p_70056_1_ - this.posX;
        double deltaY = p_70056_3_ - this.posY;
        double deltaZ = p_70056_5_ - this.posZ;
        double deltaSq = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
        if (deltaSq > 4.0D) {
            this.setPosition(p_70056_1_, p_70056_3_, p_70056_5_);
            this.resetInterpolationToCurrentPosition();
        }
    }

    @SideOnly(value=Side.CLIENT)
    public void setVelocity(double p_70016_1_, double p_70016_3_, double p_70016_5_) {
        this.motionX = p_70016_1_;
        this.motionY = p_70016_3_;
        this.motionZ = p_70016_5_;
        if (this.prevRotationPitch == 0.0f && this.prevRotationYaw == 0.0f) {
            float f = MathHelper.sqrt_double((double)(p_70016_1_ * p_70016_1_ + p_70016_5_ * p_70016_5_));
            this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(p_70016_1_, p_70016_5_) * 180.0 / Math.PI);
            this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(p_70016_3_, f) * 180.0 / Math.PI);
            this.prevRotationPitch = this.rotationPitch;
            this.prevRotationYaw = this.rotationYaw;
            this.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
            this.ticksInGround = 0;
        }
    }

    private void resetInterpolationToCurrentPosition() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.lastTickPosX = this.posX;
        this.lastTickPosY = this.posY;
        this.lastTickPosZ = this.posZ;
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
    }

    public void onUpdate() {
        Block block;
        super.onUpdate();
        if (this.prevRotationPitch == 0.0f && this.prevRotationYaw == 0.0f) {
            float f = MathHelper.sqrt_double((double)(this.motionX * this.motionX + this.motionZ * this.motionZ));
            this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
            this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(this.motionY, f) * 180.0 / Math.PI);
        }
        if ((block = this.worldObj.getBlock(this.positionX, this.positionY, this.positionZ)).getMaterial() != Material.air) {
            boolean c_flag = block.getMaterial() == Blocks.glass.getMaterial() || block.getMaterial() == Blocks.glass_pane.getMaterial();
            if (c_flag) {
                this.spawnBlockImpactParticles(
                        this.positionX + 0.5,
                        this.positionY + 0.5,
                        this.positionZ + 0.5,
                        Block.getIdFromBlock(block),
                        this.worldObj.getBlockMetadata(this.positionX, this.positionY, this.positionZ)
                );
                this.worldObj.setBlockToAir(this.positionX, this.positionY, this.positionZ);
            }
            block.setBlockBoundsBasedOnState((IBlockAccess)this.worldObj, this.positionX, this.positionY, this.positionZ);
            AxisAlignedBB axisalignedbb = block.getCollisionBoundingBoxFromPool(this.worldObj, this.positionX, this.positionY, this.positionZ);
            if (axisalignedbb != null && axisalignedbb.isVecInside(Vec3.createVectorHelper((double)this.posX, (double)this.posY, (double)this.posZ))) {
                this.inGround = true;
            }
        }
        if (this.arrowShake > 0) {
            --this.arrowShake;
        }
        if (this.inGround) {
            int j = this.worldObj.getBlockMetadata(this.positionX, this.positionY, this.positionZ);
            if (block == this.field_145790_g && j == this.inData) {
                if (!this.isDead) {
                    if (!this.worldObj.isRemote && this.canBePickedUp > 0) {
                        ItemStack pickupItem = this.getPickupStack();
                        if (pickupItem != null) {
                            this.entityDropItem(pickupItem, 0.0f);
                        }
                    }
                    this.setDead();
                }
            } else {
                this.inGround = false;
                this.motionX *= (double)(this.rand.nextFloat() * 0.2f);
                this.motionY *= (double)(this.rand.nextFloat() * 0.2f);
                this.motionZ *= (double)(this.rand.nextFloat() * 0.2f);
                this.ticksInGround = 0;
                this.ticksInAir = 0;
            }
        } else {
            float f1;
            int i;
            ++this.ticksInAir;
            Vec3 vec31 = Vec3.createVectorHelper((double)this.posX, (double)this.posY, (double)this.posZ);
            Vec3 vec3 = Vec3.createVectorHelper((double)(this.posX + this.motionX), (double)(this.posY + this.motionY), (double)(this.posZ + this.motionZ));
            MovingObjectPosition movingobjectposition = this.worldObj.func_147447_a(vec31, vec3, false, true, false);
            vec31 = Vec3.createVectorHelper((double)this.posX, (double)this.posY, (double)this.posZ);
            vec3 = Vec3.createVectorHelper((double)(this.posX + this.motionX), (double)(this.posY + this.motionY), (double)(this.posZ + this.motionZ));
            if (movingobjectposition != null) {
                vec3 = Vec3.createVectorHelper((double)movingobjectposition.hitVec.xCoord, (double)movingobjectposition.hitVec.yCoord, (double)movingobjectposition.hitVec.zCoord);
            }
            Entity entity = null;
            List list = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
            double d0 = 0.0;
            for (i = 0; i < list.size(); ++i) {
                double d1;
                AxisAlignedBB axisalignedbb1;
                MovingObjectPosition movingobjectposition1;
                Entity entity1 = (Entity)list.get(i);
                if (!entity1.canBeCollidedWith() || entity1 == this.shootingEntity && this.ticksInAir < 5 || (movingobjectposition1 = (axisalignedbb1 = entity1.boundingBox.expand((double)(f1 = 0.3f), (double)f1, (double)f1)).calculateIntercept(vec31, vec3)) == null || !((d1 = vec31.distanceTo(movingobjectposition1.hitVec)) < d0) && d0 != 0.0) continue;
                entity = entity1;
                d0 = d1;
            }
            if (entity != null) {
                movingobjectposition = new MovingObjectPosition(entity);
            }
            if (movingobjectposition != null && movingobjectposition.entityHit != null && movingobjectposition.entityHit instanceof EntityPlayer) {
                EntityPlayer entityplayer = (EntityPlayer)movingobjectposition.entityHit;
                if (entityplayer.capabilities.disableDamage || this.shootingEntity instanceof EntityPlayer && !((EntityPlayer)this.shootingEntity).canAttackPlayer(entityplayer)) {
                    movingobjectposition = null;
                }
            }
            if (movingobjectposition != null) {
                if (movingobjectposition.entityHit != null) {
                    if (this.handleSpecialEntityHit(movingobjectposition)) {
                        return;
                    }
                    float f2 = MathHelper.sqrt_double((double)(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ));
                    int k = this.fixedDamage ? MathHelper.ceiling_double_int((double)this.damage) : MathHelper.ceiling_double_int((double)((double)f2 * this.damage));
                    if (this.getIsCritical() && !this.fixedDamage && ModConfig.riftExplorerSlingshotCriticalHits) {
                        int minimumBonus = Math.max(0, ModConfig.riftExplorerSlingshotCriticalDamageMin);
                        int maximumBonus = Math.max(minimumBonus, ModConfig.riftExplorerSlingshotCriticalDamageMax);
                        k += minimumBonus;
                        if (maximumBonus > minimumBonus) {
                            k += this.rand.nextInt(maximumBonus - minimumBonus + 1);
                        }
                    }
                    DamageSource damagesource = null;
                    damagesource = this.shootingEntity == null ? new EntityDamageSourceIndirect("pebble", (Entity)this, (Entity)this).setProjectile() : new EntityDamageSourceIndirect("pebble", (Entity)this, this.shootingEntity).setProjectile();
                    if (this.isBurning() && !(movingobjectposition.entityHit instanceof EntityEnderman)) {
                        movingobjectposition.entityHit.setFire(5);
                    }
                    if (movingobjectposition.entityHit.attackEntityFrom(damagesource, (float)k)) {
                        if (movingobjectposition.entityHit instanceof EntityLivingBase) {
                            float f4;
                            EntityLivingBase entitylivingbase = (EntityLivingBase)movingobjectposition.entityHit;
                            float totalKnockback = (float)this.knockbackStrength + this.specialKnockbackStrength;
                            if (totalKnockback > 0.0f && (f4 = MathHelper.sqrt_double((double)(this.motionX * this.motionX + this.motionZ * this.motionZ))) > 0.0f) {
                                movingobjectposition.entityHit.addVelocity(this.motionX * (double)totalKnockback * (double)0.6f / (double)f4, 0.1, this.motionZ * (double)totalKnockback * (double)0.6f / (double)f4);
                            }
                            if (this.shootingEntity != null && this.shootingEntity instanceof EntityLivingBase) {
                                EnchantmentHelper.func_151384_a((EntityLivingBase)entitylivingbase, (Entity)this.shootingEntity);
                                EnchantmentHelper.func_151385_b((EntityLivingBase)((EntityLivingBase)this.shootingEntity), (Entity)entitylivingbase);
                            }
                            if (this.shootingEntity != null && movingobjectposition.entityHit != this.shootingEntity && movingobjectposition.entityHit instanceof EntityPlayer && this.shootingEntity instanceof EntityPlayerMP) {
                                ((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.sendPacket((Packet)new S2BPacketChangeGameState(6, 0.0f));
                            }
                        }
                        this.playSound("worldexplorer:pebble_hit_1", 1.0f, 1.2f / (this.rand.nextFloat() * 0.2f + 0.9f));
                        this.explodeOnImpact(movingobjectposition.hitVec.xCoord, movingobjectposition.hitVec.yCoord, movingobjectposition.hitVec.zCoord);
                        if (!(movingobjectposition.entityHit instanceof EntityEnderman)) {
                            this.setDead();
                        }
                    } else {
                        this.motionX *= (double)-0.1f;
                        this.motionY *= (double)-0.1f;
                        this.motionZ *= (double)-0.1f;
                        this.rotationYaw += 180.0f;
                        this.prevRotationYaw += 180.0f;
                        this.ticksInAir = 0;
                    }
                } else {
                    this.positionX = movingobjectposition.blockX;
                    this.positionY = movingobjectposition.blockY;
                    this.positionZ = movingobjectposition.blockZ;
                    this.field_145790_g = this.worldObj.getBlock(this.positionX, this.positionY, this.positionZ);
                    this.inData = this.worldObj.getBlockMetadata(this.positionX, this.positionY, this.positionZ);
                    this.motionX = (float)(movingobjectposition.hitVec.xCoord - this.posX);
                    this.motionY = (float)(movingobjectposition.hitVec.yCoord - this.posY);
                    this.motionZ = (float)(movingobjectposition.hitVec.zCoord - this.posZ);
                    float f2 = MathHelper.sqrt_double((double)(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ));
                    this.posX -= this.motionX / (double)f2 * (double)0.05f;
                    this.posY -= this.motionY / (double)f2 * (double)0.05f;
                    this.posZ -= this.motionZ / (double)f2 * (double)0.05f;
                    this.spawnBlockImpactParticles(
                            movingobjectposition.hitVec.xCoord,
                            movingobjectposition.hitVec.yCoord,
                            movingobjectposition.hitVec.zCoord,
                            Block.getIdFromBlock(this.field_145790_g),
                            this.inData
                    );
                    this.playSound("worldexplorer:pebble_hit_1", 1.0f, 1.2f / (this.rand.nextFloat() * 0.2f + 0.9f));
                    if (this.releaseCapturedEntity(movingobjectposition.hitVec.xCoord, movingobjectposition.hitVec.yCoord, movingobjectposition.hitVec.zCoord)) {
                        this.setDead();
                        return;
                    }
                    SlingshotAmmoHelper.SpecialAmmoBehavior blockBehavior = SlingshotAmmoHelper.getSpecialBehavior(this.getPickupStack());
                    if (blockBehavior != null && blockBehavior.isShooterTeleport()) {
                        this.teleportShooterTo(movingobjectposition.hitVec.xCoord, movingobjectposition.hitVec.yCoord, movingobjectposition.hitVec.zCoord);
                        this.setDead();
                        return;
                    }
                    if (blockBehavior != null && blockBehavior.isTeleport()) {
                        this.setDead();
                        return;
                    }
                    if (this.explosionStrength > 0.0f) {
                        this.explodeOnImpact(movingobjectposition.hitVec.xCoord, movingobjectposition.hitVec.yCoord, movingobjectposition.hitVec.zCoord);
                        this.setDead();
                        return;
                    }
                    this.inGround = true;
                    this.arrowShake = 0;
                    this.setIsCritical(false);
                    if (this.field_145790_g.getMaterial() != Material.air) {
                        this.field_145790_g.onEntityCollidedWithBlock(this.worldObj, this.positionX, this.positionY, this.positionZ, (Entity)this);
                    }
                }
            }
            if (this.getIsCritical()) {
                for (i = 0; i < 1; ++i) {
                    this.worldObj.spawnParticle("crit", this.posX + this.motionX * (double)i / 4.0, this.posY + this.motionY * (double)i / 4.0, this.posZ + this.motionZ * (double)i / 4.0, -this.motionX, -this.motionY + 0.2, -this.motionZ);
                }
            }
            this.posX += this.motionX;
            this.posY += this.motionY;
            this.posZ += this.motionZ;
            float f2 = MathHelper.sqrt_double((double)(this.motionX * this.motionX + this.motionZ * this.motionZ));
            this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
            this.rotationPitch = (float)(Math.atan2(this.motionY, f2) * 180.0 / Math.PI);
            while (this.rotationPitch - this.prevRotationPitch < -180.0f) {
                this.prevRotationPitch -= 360.0f;
            }
            while (this.rotationPitch - this.prevRotationPitch >= 180.0f) {
                this.prevRotationPitch += 360.0f;
            }
            while (this.rotationYaw - this.prevRotationYaw < -180.0f) {
                this.prevRotationYaw -= 360.0f;
            }
            while (this.rotationYaw - this.prevRotationYaw >= 180.0f) {
                this.prevRotationYaw += 360.0f;
            }
            this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2f;
            this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2f;
            float f3 = 0.99f;
            f1 = 0.05f;
            if (this.isInWater()) {
                for (int l = 0; l < 4; ++l) {
                    float f4 = 0.25f;
                    this.worldObj.spawnParticle("bubble", this.posX - this.motionX * (double)f4, this.posY - this.motionY * (double)f4, this.posZ - this.motionZ * (double)f4, this.motionX, this.motionY, this.motionZ);
                }
                f3 = 0.8f;
            }
            if (this.isWet()) {
                this.extinguish();
            }
            this.motionX *= (double)f3;
            this.motionY *= (double)f3;
            this.motionZ *= (double)f3;
            this.motionY -= (double)f1;
            this.setPosition(this.posX, this.posY, this.posZ);
            this.func_145775_I();
        }
    }

    public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
        p_70014_1_.setShort("xTile", (short)this.positionX);
        p_70014_1_.setShort("yTile", (short)this.positionY);
        p_70014_1_.setShort("zTile", (short)this.positionZ);
        p_70014_1_.setShort("life", (short)this.ticksInGround);
        p_70014_1_.setByte("inTile", (byte)Block.getIdFromBlock((Block)this.field_145790_g));
        p_70014_1_.setByte("inData", (byte)this.inData);
        p_70014_1_.setByte("shake", (byte)this.arrowShake);
        p_70014_1_.setByte("inGround", (byte)(this.inGround ? 1 : 0));
        p_70014_1_.setByte("pickup", (byte)this.canBePickedUp);
        p_70014_1_.setDouble("damage", this.damage);
        p_70014_1_.setBoolean("fixedDamage", this.fixedDamage);
        p_70014_1_.setFloat("specialKnockbackStrength", this.specialKnockbackStrength);
        p_70014_1_.setFloat("explosionStrength", this.explosionStrength);
        if (this.pickupStack != null && this.pickupStack.getItem() != null) {
            NBTTagCompound pickupTag = new NBTTagCompound();
            this.pickupStack.writeToNBT(pickupTag);
            p_70014_1_.setTag("pickupStack", pickupTag);
        }
    }

    public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
        this.positionX = p_70037_1_.getShort("xTile");
        this.positionY = p_70037_1_.getShort("yTile");
        this.positionZ = p_70037_1_.getShort("zTile");
        this.ticksInGround = p_70037_1_.getShort("life");
        this.field_145790_g = Block.getBlockById((int)(p_70037_1_.getByte("inTile") & 0xFF));
        this.inData = p_70037_1_.getByte("inData") & 0xFF;
        this.arrowShake = p_70037_1_.getByte("shake") & 0xFF;
        boolean bl = this.inGround = p_70037_1_.getByte("inGround") == 1;
        if (p_70037_1_.hasKey("damage", 99)) {
            this.damage = p_70037_1_.getDouble("damage");
        }
        if (p_70037_1_.hasKey("fixedDamage", 99)) {
            this.fixedDamage = p_70037_1_.getBoolean("fixedDamage");
        }
        if (p_70037_1_.hasKey("specialKnockbackStrength", 99)) {
            this.specialKnockbackStrength = Math.max(0.0f, p_70037_1_.getFloat("specialKnockbackStrength"));
        }
        if (p_70037_1_.hasKey("explosionStrength", 99)) {
            this.explosionStrength = Math.max(0.0f, p_70037_1_.getFloat("explosionStrength"));
        }
        if (p_70037_1_.hasKey("pickup", 99)) {
            this.canBePickedUp = p_70037_1_.getByte("pickup");
        } else if (p_70037_1_.hasKey("player", 99)) {
            this.canBePickedUp = p_70037_1_.getBoolean("player") ? 1 : 0;
        }
        if (p_70037_1_.hasKey("pickupStack", 10)) {
            this.pickupStack = ItemStack.loadItemStackFromNBT((NBTTagCompound)p_70037_1_.getCompoundTag("pickupStack"));
        } else {
            this.pickupStack = SlingshotAmmoHelper.defaultPickupStack();
        }
        this.syncPickupStack();
    }

    public void onCollideWithPlayer(EntityPlayer player) {
        if (!this.worldObj.isRemote && this.inGround && this.arrowShake <= 0) {
            boolean flag;
            boolean bl = flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && player.capabilities.isCreativeMode;
            ItemStack pickupItem = this.getPickupStack();
            if (this.canBePickedUp == 1 && (pickupItem == null || !player.inventory.addItemStackToInventory(pickupItem.copy()))) {
                flag = false;
            }
            if (flag) {
                this.playSound("random.pop", 0.2f, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
                player.onItemPickup((Entity)this, 1);
                this.setDead();
            }
        }
    }

    protected boolean canTriggerWalking() {
        return false;
    }

    @SideOnly(value=Side.CLIENT)
    public float getShadowSize() {
        return 0.0f;
    }

    public void setDamage(double p_70239_1_) {
        this.damage = p_70239_1_;
    }

    public double getDamage() {
        return this.damage;
    }

    public void setKnockbackStrength(int p_70240_1_) {
        this.knockbackStrength = p_70240_1_;
    }

    public void setFixedDamage(boolean fixedDamage) {
        this.fixedDamage = fixedDamage;
    }

    public void setSpecialKnockbackStrength(float strength) {
        this.specialKnockbackStrength = Math.max(0.0f, strength);
    }

    public void setExplosionStrength(float strength) {
        this.explosionStrength = Math.max(0.0f, strength);
    }

    public boolean canAttackWithItem() {
        return false;
    }

    public void setIsCritical(boolean p_70243_1_) {
        if (this.critical == p_70243_1_) {
            return;
        }
        this.critical = p_70243_1_;
        EntitySyncHelper.sync(this);
    }

    public boolean getIsCritical() {
        return this.critical;
    }

    public void setPickupStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            this.pickupStack = null;
            this.syncPickupStack();
            return;
        }
        this.pickupStack = stack.copy();
        this.pickupStack.stackSize = 1;
        this.syncPickupStack();
    }

    private ItemStack getPickupStack() {
        if (this.pickupStack == null || this.pickupStack.getItem() == null) {
            this.pickupStack = SlingshotAmmoHelper.defaultPickupStack();
        }
        if (this.pickupStack == null || this.pickupStack.getItem() == null) {
            return null;
        }
        ItemStack stack = this.pickupStack.copy();
        stack.stackSize = 1;
        return stack;
    }

    @SideOnly(value=Side.CLIENT)
    public ItemStack getRenderStack() {
        return this.getPickupStack();
    }

    private void syncPickupStack() {
        EntitySyncHelper.sync(this);
    }

    private boolean handleSpecialEntityHit(MovingObjectPosition hit) {
        SlingshotAmmoHelper.SpecialAmmoBehavior behavior = SlingshotAmmoHelper.getSpecialBehavior(this.getPickupStack());
        if (behavior == null || hit == null || hit.entityHit == null) {
            return false;
        }

        if (behavior.isRelease()) {
            this.releaseCapturedEntity(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
            this.setDead();
            return true;
        }

        if (behavior.isShooterTeleport()) {
            if (this.swapShooterWith(hit.entityHit)) {
                this.playSound("mob.endermen.portal", 1.0f, 1.0f);
            }
            this.setDead();
            return true;
        }

        if (behavior.isTeleport()) {
            if (this.teleportEntityRandomly(hit.entityHit)) {
                this.playSound("mob.endermen.portal", 1.0f, 1.0f);
            }
            this.setDead();
            return true;
        }

        if (behavior.isCapture() && hit.entityHit instanceof EntityLivingBase && hit.entityHit != this.shootingEntity) {
            ItemStack captured = CapturedEnderChestItem.captureEntity((EntityLivingBase)hit.entityHit);
            if (captured == null) {
                return false;
            }
            CapturedEnderChestItem.dropCapturedEntityItem((EntityLivingBase)hit.entityHit, captured);
            hit.entityHit.setDead();
            this.playSound("mob.endermen.portal", 1.0f, 1.0f);
            this.setDead();
            return true;
        }
        return false;
    }

    private boolean releaseCapturedEntity(double x, double y, double z) {
        ItemStack pickup = this.getPickupStack();
        if (pickup == null || pickup.getItem() == null || !CapturedEnderChestItem.hasCapturedEntity(pickup)) {
            return false;
        }
        EntityPlayer owner = this.shootingEntity instanceof EntityPlayer ? (EntityPlayer)this.shootingEntity : null;
        return CapturedEnderChestItem.releaseCapturedEntity(pickup, this.worldObj, x, y, z, owner);
    }

    private boolean teleportShooterTo(double x, double y, double z) {
        if (this.shootingEntity == null || this.worldObj == null || this.worldObj.isRemote) {
            return false;
        }
        this.worldObj.playSoundEffect(this.shootingEntity.posX, this.shootingEntity.posY, this.shootingEntity.posZ, "mob.endermen.portal", 1.0f, 1.0f);
        this.moveEntityInstantly(this.shootingEntity, x, y, z, this.shootingEntity.rotationYaw, this.shootingEntity.rotationPitch);
        this.worldObj.playSoundEffect(x, y, z, "mob.endermen.portal", 1.0f, 1.0f);
        return true;
    }

    private boolean swapShooterWith(Entity target) {
        if (this.shootingEntity == null || target == null || target == this.shootingEntity || this.worldObj == null || this.worldObj.isRemote) {
            return false;
        }

        double shooterX = this.shootingEntity.posX;
        double shooterY = this.shootingEntity.posY;
        double shooterZ = this.shootingEntity.posZ;
        float shooterYaw = this.shootingEntity.rotationYaw;
        float shooterPitch = this.shootingEntity.rotationPitch;

        double targetX = target.posX;
        double targetY = target.posY;
        double targetZ = target.posZ;
        float targetYaw = target.rotationYaw;
        float targetPitch = target.rotationPitch;

        this.worldObj.playSoundEffect(shooterX, shooterY, shooterZ, "mob.endermen.portal", 1.0f, 1.0f);
        this.worldObj.playSoundEffect(targetX, targetY, targetZ, "mob.endermen.portal", 1.0f, 1.0f);
        this.moveEntityInstantly(this.shootingEntity, targetX, targetY, targetZ, shooterYaw, shooterPitch);
        this.moveEntityInstantly(target, shooterX, shooterY, shooterZ, targetYaw, targetPitch);
        return true;
    }

    private void moveEntityInstantly(Entity entity, double x, double y, double z, float yaw, float pitch) {
        if (entity instanceof EntityPlayerMP) {
            ((EntityPlayerMP)entity).playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
        } else {
            entity.setLocationAndAngles(x, y, z, yaw, pitch);
        }
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
        entity.fallDistance = 0.0f;
    }

    private boolean teleportEntityRandomly(Entity entity) {
        if (entity == null || this.worldObj == null || this.worldObj.isRemote) {
            return false;
        }
        for (int i = 0; i < 32; i++) {
            double targetX = entity.posX + (this.rand.nextDouble() - 0.5D) * 32.0D;
            double targetY = entity.posY + (double)(this.rand.nextInt(33) - 16);
            double targetZ = entity.posZ + (this.rand.nextDouble() - 0.5D) * 32.0D;
            int blockX = MathHelper.floor_double(targetX);
            int blockY = MathHelper.floor_double(targetY);
            int blockZ = MathHelper.floor_double(targetZ);
            if (blockY < 1 || blockY >= this.worldObj.getHeight() - 1) {
                continue;
            }
            while (blockY > 1 && !this.worldObj.getBlock(blockX, blockY - 1, blockZ).getMaterial().blocksMovement()) {
                --blockY;
                targetY = (double)blockY;
            }
            if (this.worldObj.getBlock(blockX, blockY - 1, blockZ).getMaterial().blocksMovement()
                    && !this.worldObj.getBlock(blockX, blockY, blockZ).getMaterial().blocksMovement()
                    && !this.worldObj.getBlock(blockX, blockY + 1, blockZ).getMaterial().blocksMovement()) {
                if (entity instanceof EntityPlayerMP) {
                    ((EntityPlayerMP)entity).playerNetServerHandler.setPlayerLocation(targetX, (double)blockY, targetZ, entity.rotationYaw, entity.rotationPitch);
                } else {
                    entity.setPosition(targetX, (double)blockY, targetZ);
                }
                this.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "mob.endermen.portal", 1.0f, 1.0f);
                return true;
            }
        }
        return false;
    }

    private void spawnBlockImpactParticles(double x, double y, double z, int blockId, int meta) {
        String particle = "blockcrack_" + blockId + "_" + meta;
        for (int i = 0; i < 16; i++) {
            double vx = -this.motionX * 0.2 + (this.rand.nextDouble() - 0.5) * 0.04;
            double vy = -this.motionY * 0.2 + (this.rand.nextDouble() - 0.5) * 0.04;
            double vz = -this.motionZ * 0.2 + (this.rand.nextDouble() - 0.5) * 0.04;
            this.worldObj.spawnParticle(particle, x, y, z, vx, vy, vz);
        }
    }

    private void explodeOnImpact(double x, double y, double z) {
        if (this.explosionStrength <= 0.0f || this.worldObj.isRemote) {
            return;
        }
        boolean damageTerrain = this.shootingEntity instanceof EntityPlayer;
        this.worldObj.newExplosion((Entity)this, x, y, z, this.explosionStrength, false, damageTerrain);
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        tag.setBoolean("Critical", this.critical);
        if (this.pickupStack != null && this.pickupStack.getItem() != null) {
            NBTTagCompound pickupTag = new NBTTagCompound();
            this.pickupStack.writeToNBT(pickupTag);
            tag.setTag("PickupStack", pickupTag);
        }
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        this.critical = tag.getBoolean("Critical");
        if (tag.hasKey("PickupStack", 10)) {
            this.pickupStack = ItemStack.loadItemStackFromNBT((NBTTagCompound)tag.getCompoundTag("PickupStack"));
        } else {
            this.pickupStack = SlingshotAmmoHelper.defaultPickupStack();
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeBoolean(this.critical);
        buffer.writeFloat(this.explosionStrength);
        if (this.pickupStack != null && this.pickupStack.getItem() != null) {
            NBTTagCompound pickupTag = new NBTTagCompound();
            this.pickupStack.writeToNBT(pickupTag);
            ByteBufUtils.writeTag(buffer, pickupTag);
        } else {
            ByteBufUtils.writeTag(buffer, null);
        }
        buffer.writeDouble(this.posX);
        buffer.writeDouble(this.posY);
        buffer.writeDouble(this.posZ);
        buffer.writeDouble(this.motionX);
        buffer.writeDouble(this.motionY);
        buffer.writeDouble(this.motionZ);
        buffer.writeDouble(this.prevPosX);
        buffer.writeDouble(this.prevPosY);
        buffer.writeDouble(this.prevPosZ);
        buffer.writeDouble(this.lastTickPosX);
        buffer.writeDouble(this.lastTickPosY);
        buffer.writeDouble(this.lastTickPosZ);
        buffer.writeFloat(this.rotationYaw);
        buffer.writeFloat(this.rotationPitch);
        buffer.writeInt(0);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.critical = buffer.readBoolean();
        this.explosionStrength = Math.max(0.0f, buffer.readFloat());
        NBTTagCompound pickupTag = ByteBufUtils.readTag(buffer);
        if (pickupTag != null) {
            this.pickupStack = ItemStack.loadItemStackFromNBT(pickupTag);
        } else {
            this.pickupStack = SlingshotAmmoHelper.defaultPickupStack();
        }
        if (buffer.readableBytes() < THROWN_SPAWN_DATA_BYTES) {
            return;
        }
        this.setPosition(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        this.motionX = buffer.readDouble();
        this.motionY = buffer.readDouble();
        this.motionZ = buffer.readDouble();
        this.prevPosX = buffer.readDouble();
        this.prevPosY = buffer.readDouble();
        this.prevPosZ = buffer.readDouble();
        this.lastTickPosX = buffer.readDouble();
        this.lastTickPosY = buffer.readDouble();
        this.lastTickPosZ = buffer.readDouble();
        this.rotationYaw = buffer.readFloat();
        this.prevRotationYaw = this.rotationYaw;
        this.rotationPitch = buffer.readFloat();
        this.prevRotationPitch = this.rotationPitch;
        this.isAirBorne = Math.abs(this.motionX) + Math.abs(this.motionY) + Math.abs(this.motionZ) > 0.0D;
        if (buffer.readableBytes() >= 4) {
            buffer.readInt();
        }
        this.resetInterpolationToCurrentPosition();
    }
}
