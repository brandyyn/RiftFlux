package com.voidsrift.riftflux.drawncarts.entity;

import com.voidsrift.riftflux.drawncarts.DrawnCartsContent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * A cart for two passengers: players, or smaller mobs that bump into it. A player riding it steers the animal pulling
 * it through an invisible {@link EntityPostilion}. Port of AstikorCarts' {@code AnimalCartEntity}; the second passenger
 * rides an {@link EntityCartSeat} because a 1.7.10 entity carries one rider.
 */
public final class EntityAnimalCart extends EntityDrawn {
    private EntityCartSeat seat;

    public EntityAnimalCart(World world) {
        super(world);
        setSize(1.3F, 1.4F);
    }

    @Override
    protected PullRules getRules() {
        return PullRules.ANIMAL_CART;
    }

    @Override
    public Item getCartItem() {
        return DrawnCartsContent.animalCart;
    }

    /** Called by the seat once it found this cart (both sides). */
    void attachSeat(EntityCartSeat seat) {
        this.seat = seat;
    }

    /** True when a different live seat already carries this cart's second passenger. */
    boolean hasOtherSeat(EntityCartSeat seat) {
        return this.seat != null && this.seat != seat && !this.seat.isDead && this.seat.riddenByEntity != null;
    }

    @Override
    public Entity getSecondPassenger() {
        return this.seat == null || this.seat.isDead ? null : this.seat.riddenByEntity;
    }

    @Override
    public boolean isPassenger(Entity entity) {
        if (entity == null) {
            return false;
        }
        return entity == this.riddenByEntity || entity == this.seat && this.seat != null
                || this.seat != null && entity == this.seat.riddenByEntity;
    }

    private int passengerCount() {
        return (this.riddenByEntity != null ? 1 : 0) + (getSecondPassenger() != null ? 1 : 0);
    }

    /** Server: seats {@code entity} in the cart, or on the second seat when the cart already carries someone. */
    private void board(Entity entity) {
        if (this.riddenByEntity == null) {
            entity.mountEntity(this);
            return;
        }
        if (this.seat == null || this.seat.isDead) {
            this.seat = new EntityCartSeat(this.worldObj, this);
            this.worldObj.spawnEntityInWorld(this.seat);
        }
        entity.mountEntity(this.seat);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            return;
        }
        if (this.seat != null && (this.seat.isDead || this.seat.riddenByEntity == null)) {
            this.seat.setDead();
            this.seat = null;
        }
        EntityLivingBase coachman = getControllingPassenger();
        Entity puller = this.pulling;
        if (coachman != null && puller instanceof EntityLiving && puller.riddenByEntity == null) {
            EntityPostilion postilion = new EntityPostilion(this.worldObj);
            postilion.setLocationAndAngles(puller.posX, puller.posY, puller.posZ, coachman.rotationYaw, coachman.rotationPitch);
            this.worldObj.spawnEntityInWorld(postilion);
            postilion.mountEntity(puller);
        }
    }

    @Override
    public void setDead() {
        super.setDead();
        if (this.seat != null) {
            this.seat.setDead();
            this.seat = null;
        }
    }

    @Override
    protected boolean interactBody(EntityPlayer player) {
        if (player.isSneaking()) {
            if (!this.worldObj.isRemote) {
                unloadMob(this.riddenByEntity);
                unloadMob(getSecondPassenger());
            }
            return true;
        }
        if (useBanner(player)) {
            return true;
        }
        if (this.pulling == player || isPassenger(player) || passengerCount() >= 2) {
            return false;
        }
        if (!this.worldObj.isRemote) {
            board(player);
        }
        return true;
    }

    private static void unloadMob(Entity passenger) {
        if (passenger != null && !(passenger instanceof EntityPlayer)) {
            passenger.mountEntity(null);
        }
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        if (isPassenger(entity) || entity.riddenByEntity == this) {
            return;
        }
        if (!this.worldObj.isRemote && this.pulling != entity && getControllingPassenger() == null && passengerCount() < 2
                && entity.ridingEntity == null && entity.width < this.width && entity instanceof EntityLivingBase
                && !(entity instanceof EntityWaterMob) && !(entity instanceof EntityPlayer)) {
            board(entity);
        } else {
            super.applyEntityCollision(entity);
        }
    }

    @Override
    public double getMountedYOffset() {
        return 0.6875D;
    }

    @Override
    public void updateRiderPosition() {
        positionPassenger(this.riddenByEntity);
        positionPassenger(getSecondPassenger());
    }

    /** Front and back places with two passengers, the middle with one, as in the original. */
    void positionPassenger(Entity passenger) {
        if (passenger == null) {
            return;
        }
        boolean two = passengerCount() > 1;
        double f = -0.1D;
        if (two) {
            f = passenger == this.riddenByEntity ? 0.2D : -0.6D;
            if (passenger instanceof EntityAnimal) {
                f += 0.2D;
            }
        }
        positionRider(passenger, f + Math.sin(Math.toRadians(this.rotationPitch)) * 0.7D, 0.0D, 0.0F);
        if (two && passenger instanceof EntityAnimal) {
            EntityAnimal animal = (EntityAnimal) passenger;
            int turn = animal.getEntityId() % 2 == 0 ? 90 : 270;
            animal.renderYawOffset += turn;
            animal.rotationYawHead = animal.rotationYaw + turn;
        }
    }
}
