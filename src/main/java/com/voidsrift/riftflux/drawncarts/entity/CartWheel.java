package com.voidsrift.riftflux.drawncarts.entity;

import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;

/** Client-side wheel spin and dust for a pulled cart. Port of AstikorCarts' {@code CartWheel}. */
public final class CartWheel {
    private final EntityDrawn cart;
    private final float offsetX;
    private final float offsetZ;
    private final float circumference;
    private float rotation;
    private float rotationIncrement;
    private double posX;
    private double posZ;
    private double prevPosX;
    private double prevPosZ;

    public CartWheel(EntityDrawn cart, float offsetX) {
        this(cart, offsetX, 0.0F, 3.9269907F);
    }

    public CartWheel(EntityDrawn cart, float offsetX, float offsetZ, float circumference) {
        this.cart = cart;
        this.offsetX = offsetX;
        this.offsetZ = offsetZ;
        this.circumference = circumference;
        this.posX = this.prevPosX = cart.posX;
        this.posZ = this.prevPosZ = cart.posZ;
    }

    public void tick() {
        this.rotation += this.rotationIncrement;
        this.prevPosX = this.posX;
        this.prevPosZ = this.posZ;
        float yaw = (float) Math.toRadians(this.cart.rotationYaw);
        float nx = -MathHelper.sin(yaw);
        float nz = MathHelper.cos(yaw);
        this.posX = this.cart.posX + nx * this.offsetZ - nz * this.offsetX;
        this.posZ = this.cart.posZ + nz * this.offsetZ + nx * this.offsetX;
        double dx = this.posX - this.prevPosX;
        double dz = this.posZ - this.prevPosZ;
        float distance = (float) Math.sqrt(dx * dx + dz * dz);
        if (distance <= 0.0F) {
            this.rotationIncrement = 0.0F;
            return;
        }
        float forward = Math.signum((float) ((dx * nx + dz * nz) / distance));
        if (distance > 0.2F) {
            int x = MathHelper.floor_double(this.posX);
            int y = MathHelper.floor_double(this.cart.posY - 0.2D);
            int z = MathHelper.floor_double(this.posZ);
            Block block = this.cart.worldObj.getBlock(x, y, z);
            if (block.getMaterial() != net.minecraft.block.material.Material.air && block.getRenderType() != -1) {
                this.cart.worldObj.spawnParticle("blockcrack_" + Block.getIdFromBlock(block) + "_"
                                + this.cart.worldObj.getBlockMetadata(x, y, z),
                        this.posX, this.cart.posY, this.posZ, dx, distance, dz);
            }
        }
        this.rotationIncrement = forward * distance * this.circumference * 0.2F;
    }

    public void clearIncrement() {
        this.rotationIncrement = 0.0F;
    }

    public float getRotation() {
        return this.rotation;
    }

    public float getRotationIncrement() {
        return this.rotationIncrement;
    }
}
