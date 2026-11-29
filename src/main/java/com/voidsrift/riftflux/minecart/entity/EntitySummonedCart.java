package com.voidsrift.riftflux.minecart.entity;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.minecart.MinecartSpeeds;
import com.voidsrift.riftflux.mixinhooks.ISummonedCart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * A cart of the Minecart module's own (the Wooden and Mechanical Minecarts). Summoned onto a rail it is a personal
 * cart: it drives itself while ridden (holding back brakes instead), and vanishes without drops when its rider gets off, because the
 * item it came from stays equipped. Placed from its item it is an ordinary cart that breaks back into that item, which
 * keeps the cart's pattern and shader. Holding back brakes, as in every cart (see
 * {@link com.voidsrift.riftflux.minecart.MinecartMovement#brake}).
 */
public abstract class EntitySummonedCart extends EntityMinecartEmpty {
    /** Push per tick while ridden; half of a powered rail's. */
    private static final double PROPEL = 0.03D;

    private double topSpeed = -1.0D;

    /** Summoned unless the placing item says otherwise; a loaded cart takes the flag from its save. */
    protected EntitySummonedCart(World world) {
        super(world);
        ((ISummonedCart) this).riftflux$setSummoned(true);
    }

    protected EntitySummonedCart(World world, double x, double y, double z) {
        super(world, x, y, z);
        ((ISummonedCart) this).riftflux$setSummoned(true);
    }

    /** The item this cart is placed from and breaks back into; null while that item is turned off. */
    protected abstract Item cartItem();

    /** Drag runs once per tick on rails, in both vanilla and improved movement, so the drive is applied here. */
    @Override
    protected void applyDrag() {
        super.applyDrag();
        // Drives on whenever ridden, so slow summoned carts still climb slopes; holding back brakes instead.
        if (!((ISummonedCart) this).riftflux$isSummoned() || !(riddenByEntity instanceof EntityPlayer)
                || ((EntityPlayer) riddenByEntity).moveForward < 0.0F) {
            return;
        }
        double speedSq = motionX * motionX + motionZ * motionZ;
        if (speedSq <= 1.0E-4D) {
            return;
        }
        double speed = Math.sqrt(speedSq);
        double driven = Math.min(speed + PROPEL, topSpeed());
        if (driven > speed) {
            motionX = motionX / speed * driven;
            motionZ = motionZ / speed * driven;
        }
    }

    /** A placed cart breaks into its own item, not a plain minecart (summoned ones never get here). */
    @Override
    public void killMinecart(DamageSource source) {
        Item item = cartItem();
        if (item == null) {
            super.killMinecart(source);
            return;
        }
        setDead();
        entityDropItem(getCartItem(), 0.0F);
    }

    @Override
    public ItemStack getCartItem() {
        Item item = cartItem();
        if (item == null) {
            return super.getCartItem();
        }
        ItemStack stack = new ItemStack(item);
        if (hasCustomInventoryName()) {
            stack.setStackDisplayName(getCommandSenderName());
        }
        return stack;
    }

    private double topSpeed() {
        if (topSpeed < 0.0D) {
            topSpeed = MinecartConfig.maxSpeed / 20.0D * MinecartSpeeds.forClass(getClass());
        }
        return topSpeed;
    }
}
