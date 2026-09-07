package com.voidsrift.riftflux.ferrets;

import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Ferret entity behavior ported from Ferret Mod 1.0's EntityCustom. */
public class EntityFerret extends EntityWolf {
    private static final float LOOK_SMOOTHING = 0.25F;
    private static final double RENDER_CULLING_SIZE = 1.5D;
    private boolean renderLookInitialized;
    private int renderLookTick = Integer.MIN_VALUE;
    private float previousRenderLookYaw;
    private float previousRenderLookPitch;
    private float renderLookYaw;
    private float renderLookPitch;

    public EntityFerret(World world) {
        super(world);
        setSize(0.42F, 0.42F);
        // 1.7.10 frustum culling reads the collision AABB directly. The
        // scaled model's tail extends well beyond that deliberately small box.
        // Keep collision and interaction size unchanged while allowing the
        // complete model to remain visible at the edge of the camera frustum.
        ignoreFrustumCheck = true;
        experienceValue = 5;
        isImmuneToFire = false;
        setTamed(false);
        aiSit.setSitting(false);
        func_110163_bv();

        // 1.12's initEntityAI adds these tasks after EntityWolf's own task list.
        tasks.addTask(1, new EntityAIWander(this, 1.0D));
        tasks.addTask(2, new EntityAILookIdle(this));
        tasks.addTask(3, new EntityAISwimming(this));
        tasks.addTask(4, new EntityAILeapAtTarget(this, 0.5F));
        tasks.addTask(5, new EntityAIPanic(this, 1.0D));
    }

    @Override
    public boolean isInRangeToRenderDist(double distance) {
        double renderDistance = RENDER_CULLING_SIZE * 64.0D * renderDistanceWeight;
        return distance < renderDistance * renderDistance;
    }

    /** Update client-only model look state once per entity tick. */
    public void updateRenderLook(float targetYaw, float targetPitch, int tick) {
        if (!renderLookInitialized) {
            previousRenderLookYaw = targetYaw;
            previousRenderLookPitch = targetPitch;
            renderLookYaw = targetYaw;
            renderLookPitch = targetPitch;
            renderLookTick = tick;
            renderLookInitialized = true;
            return;
        }
        if (renderLookTick == tick) {
            return;
        }

        previousRenderLookYaw = renderLookYaw;
        previousRenderLookPitch = renderLookPitch;
        renderLookYaw += MathHelper.wrapAngleTo180_float(targetYaw - renderLookYaw) * LOOK_SMOOTHING;
        renderLookPitch += (targetPitch - renderLookPitch) * LOOK_SMOOTHING;
        renderLookTick = tick;
    }

    public float getRenderLookYaw(float partialTicks) {
        return previousRenderLookYaw
                + MathHelper.wrapAngleTo180_float(renderLookYaw - previousRenderLookYaw) * partialTicks;
    }

    public float getRenderLookPitch(float partialTicks) {
        return previousRenderLookPitch + (renderLookPitch - previousRenderLookPitch) * partialTicks;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4D);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0D);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEFINED;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    protected String getLivingSound() {
        return "ferretmod:entity.ferret.ambi";
    }

    @Override
    protected String getHurtSound() {
        return "ferretmod:entity.ferret.hurt";
    }

    @Override
    protected String getDeathSound() {
        // Source mod returns an empty SoundEvent for death.
        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 1.0F;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (ItemFerret.isPickupInteraction(this, player)) {
            return ItemFerret.tryPickup(this, player);
        }
        return super.interact(player);
    }
}
