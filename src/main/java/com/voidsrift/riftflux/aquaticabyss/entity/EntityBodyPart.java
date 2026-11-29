package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent;
import com.voidsrift.riftflux.entity.IEntityPart;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;


/**
 * Invisible hitbox for one segment of an {@link EntityComplexCreature} (1.1.1 {@code BodyPart}). Players hit the
 * parts; the parts push and hurt what they touch. The size and owner id travel in the spawn packet instead of
 * DataWatcher entries. Parts are never saved: the creature spawns fresh ones after loading.
 */
public class EntityBodyPart extends Entity implements IEntityAdditionalSpawnData, IEntityPart {
    public boolean spawned;
    private int inWaterTick;
    private boolean prevInWater;
    private EntityComplexCreature base;
    private int baseId = -1;
    /** Hitbox size at body scale 1. */
    private float baseSize;

    public EntityBodyPart(World world) {
        super(world);
        spawned = true;
    }

    public EntityBodyPart(EntityComplexCreature creature, float size) {
        super(creature.worldObj);
        spawned = false;
        base = creature;
        baseSize = size;
        setSize(size, size);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeFloat(baseSize);
        buffer.writeInt(base == null ? -1 : base.getEntityId());
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        baseSize = buffer.readFloat();
        setSize(baseSize, baseSize);
        baseId = buffer.readInt();
    }

    public EntityComplexCreature getBase() {
        return base;
    }

    @Override
    public Entity getPartOwner() {
        return base;
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        return base != null && base.interactFromPart(player);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    /**
     * Parts are invisible hitboxes (RenderBodyPart draws nothing): the world renderer skips them before its frustum
     * test instead of checking and "drawing" every part every frame.
     */
    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public boolean isInRangeToRender3d(double x, double y, double z) {
        return false;
    }

    /** Shows the creature's name (e.g. in WAILA and death messages) rather than a generic part name. */
    @Override
    public String getCommandSenderName() {
        return base != null ? base.getCommandSenderName() : super.getCommandSenderName();
    }

    @Override
    public void onUpdate() {
        // No vanilla entity tick: the creature repositions its parts every tick, so the water-movement, lava, fire and
        // portal scans it ran per part, on both sides, did nothing useful. Only the bookkeeping vanilla needs remains.
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        ++ticksExisted;
        if (posY < -64.0D) {
            kill();
        }

        if (base == null && baseId != -1) {
            Entity entity = worldObj.getEntityByID(baseId);
            if (entity instanceof EntityComplexCreature) {
                base = (EntityComplexCreature)entity;
            }
        }
        if (base != null && base.isDead) {
            setDead();
        }
        if (!worldObj.isRemote && base == null) {
            // A part always belongs to a creature on the server; without one it is left over and must go.
            setDead();
            return;
        }

        if (base != null) {
            float size = baseSize * base.getBodyScale();
            if (size != width) {
                setSize(size, size);
                setPosition(posX, posY, posZ);
            }
        }

        if (!worldObj.isRemote) {
            return;
        }
        // Client: splash particles when the part enters or leaves water (the server has nothing to show).
        boolean wasInWater = prevInWater;
        boolean inWaterNow = isWaterAt(boundingBox.minY);
        --inWaterTick;
        if (inWaterNow) {
            inWaterTick = 20;
            if (!wasInWater) {
                for (int i = 0; i < 12; ++i) {
                    float x = (width * 0.4F + rand.nextFloat() * 0.6F) * (rand.nextBoolean() ? 1 : -1);
                    float z = (width * 0.4F + rand.nextFloat() * 0.6F) * (rand.nextBoolean() ? 1 : -1);
                    AquaticAbyssContent.particles.water(this, posX + x, posY + 0.5D + 0.5D * width * rand.nextFloat(), posZ + z,
                            x * 0.1F, 0.1F + 0.3F * width * rand.nextFloat(), z * 0.1F);
                }
            }
        } else if (inWaterTick > 0) {
            for (int i = 0; i < 4; ++i) {
                float x = width * 1.2F * (rand.nextFloat() - 0.5F);
                float y = width * 0.4F * rand.nextFloat();
                float z = width * 1.2F * (rand.nextFloat() - 0.5F);
                AquaticAbyssContent.particles.splash(this, posX + x, boundingBox.minY + y, posZ + z);
            }
        }
        prevInWater = inWaterNow;
    }

    private boolean isWaterAt(double y) {
        return worldObj.getBlock((int)posX, (int)y, (int)posZ).getMaterial() == Material.water;
    }

    /** Whether {@code entity} belongs to the same creature as this part (the creature or one of its parts). */
    boolean isSameCreature(Entity entity) {
        return entity == base || entity instanceof EntityBodyPart && ((EntityBodyPart)entity).base == base;
    }

    /**
     * This part touched {@code entity}: push it and let the creature react (bite, tail slap). The creature finds the
     * touching entities for all its parts with one search (EntityComplexCreature#collidePartsWithEntities).
     */
    void collideWith(Entity entity) {
        boolean pushed = entity.canBePushed();
        if (pushed) {
            entity.applyEntityCollision(this);
        }
        base.collideWithEntity(this, entity, pushed);
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        if (entity.riddenByEntity == this || entity.ridingEntity == this) {
            return;
        }
        double d0 = entity.posX - posX;
        double d1 = entity.posZ - posZ;
        double d2 = MathHelper.abs_max(d0, d1);
        if (d2 >= 0.01F) {
            d2 = MathHelper.sqrt_double(d2);
            d0 /= d2;
            d1 /= d2;
            double d3 = 1.0D / d2;
            if (d3 > 1.0D) {
                d3 = 1.0D;
            }
            d0 *= d3 * 0.05F * (1.0F - entityCollisionReduction);
            d1 *= d3 * 0.05F * (1.0F - entityCollisionReduction);
            entity.addVelocity(d0, 0.0D, d1);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return base != null && base.attackEntityFromPart(this, source, damage);
    }

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
    }
}
