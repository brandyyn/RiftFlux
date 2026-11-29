package com.voidsrift.riftflux.drawncarts.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Invisible rider placed on the animal pulling an {@link EntityAnimalCart} while a player rides the cart. It copies
 * the player's facing and forward input, which a saddled horse reads from its rider, so the player steers from the
 * cart. It is never saved and removes itself once nobody drives. Port of AstikorCarts' {@code PostilionEntity}.
 */
public final class EntityPostilion extends EntityLivingBase {
    private static final ItemStack[] NO_ITEMS = new ItemStack[5];

    public EntityPostilion(World world) {
        super(world);
        setSize(0.25F, 0.25F);
        setInvisible(true);
    }

    @Override
    public double getYOffset() {
        return 0.125D;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            return;
        }
        EntityLivingBase coachman = getCoachman();
        if (coachman != null) {
            this.rotationYaw = coachman.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;
            this.rotationPitch = coachman.rotationPitch * 0.5F;
            this.moveForward = coachman.moveForward;
            this.moveStrafing = 0.0F;
        } else {
            setDead();
        }
    }

    /** Nullable. */
    private EntityLivingBase getCoachman() {
        Entity mount = this.ridingEntity;
        if (mount == null) {
            return null;
        }
        CartTracker tracker = CartTracker.peek(this.worldObj);
        EntityDrawn cart = tracker == null ? null : tracker.getDrawn(mount);
        return cart == null ? null : cart.getControllingPassenger();
    }

    /**
     * Saves the mount in place of this entity. A ridden 1.7.10 entity is only saved through its rider, so returning
     * false here would drop the horse from the chunk; writing the mount alone keeps it and leaves the postilion out.
     */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound compound) {
        return this.ridingEntity != null && this.ridingEntity.writeMountToNBT(compound);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
    }

    @Override
    public ItemStack getHeldItem() {
        return null;
    }

    @Override
    public ItemStack getEquipmentInSlot(int slot) {
        return null;
    }

    @Override
    public void setCurrentItemOrArmor(int slot, ItemStack stack) {
    }

    @Override
    public ItemStack[] getLastActiveItems() {
        return NO_ITEMS;
    }

    @Override
    public boolean isEntityInvulnerable() {
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithNearbyEntities() {
    }

    @Override
    public void applyEntityCollision(Entity entity) {
    }

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return false;
    }

    @Override
    public boolean doesEntityNotTriggerPressurePlate() {
        return true;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean isInvisible() {
        return true;
    }
}
