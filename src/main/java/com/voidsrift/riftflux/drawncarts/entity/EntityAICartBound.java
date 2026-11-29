package com.voidsrift.riftflux.drawncarts.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;

/**
 * Holds the movement (and look or jump) mutex of a mob that pulls or rides a cart, so its own AI does not walk it
 * away. Port of AstikorCarts' {@code PullCartGoal} and {@code RideCartGoal}. The cart adds it when the mob starts and
 * removes it when it stops; the checks below only cover a cart that vanished without telling the mob.
 */
final class EntityAICartBound extends EntityAIBase {
    final EntityLiving owner;
    private final EntityDrawn cart;
    private final boolean pulling;

    EntityAICartBound(EntityLiving owner, EntityDrawn cart, boolean pulling) {
        this.owner = owner;
        this.cart = cart;
        this.pulling = pulling;
        // 1 = move, 2 = look, 4 = jump/swim
        setMutexBits(pulling ? 3 : 5);
    }

    @Override
    public boolean shouldExecute() {
        if (this.cart.isDead) {
            return false;
        }
        return this.pulling ? this.cart.getPulling() == this.owner : this.cart.isPassenger(this.owner);
    }
}
