package com.voidsrift.riftflux.ferrets;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.block.material.Material;
import com.voidsrift.riftflux.pets.PetKnockdown;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;

/** Ferret entity behavior ported from Ferret Mod 1.0's EntityCustom. */
public class EntityFerret extends EntityTameable implements IEntityAdditionalSpawnData {
    public static final int TEXTURE_VARIANT_DEFAULT = 0;
    public static final int TEXTURE_VARIANT_BUTTERCUP = 1;
    public static final String NBT_TEXTURE_VARIANT = "FerretTextureVariant";
    private static final float LOOK_SMOOTHING = 0.25F;
    private static final double RENDER_CULLING_SIZE = 1.5D;
    private int textureVariant;
    private boolean renderLookInitialized;
    private int renderLookTick = Integer.MIN_VALUE;
    private float previousRenderLookYaw;
    private float previousRenderLookPitch;
    private float renderLookYaw;
    private float renderLookPitch;

    public EntityFerret(World world) {
        super(world);
        textureVariant = rand.nextInt(2);
        setSize(0.42F, 0.42F);
        getNavigator().setAvoidsWater(true);

        // Keep the useful tameable behavior explicitly without making the
        // ferret an EntityWolf subclass. The sit task must remain above the
        // wander task so a seated ferret cannot be moved by wander AI.
        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, aiSit);
        tasks.addTask(3, new EntityAILeapAtTarget(this, 0.4F));
        tasks.addTask(4, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(5, new EntityAIFollowOwner(this, 1.0D, 10.0F, 2.0F));
        tasks.addTask(6, new EntityAIMate(this, 1.0D));
        tasks.addTask(7, new EntityAIWander(this, 1.0D));
        tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(9, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(3, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(4, new EntityAITargetNonTamed(this, EntitySheep.class, 200, false));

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

    }

    /** Fall damage is skipped entirely when NoFallDamage is on, so ferrets can follow their owner down drops. */
    @Override
    protected void fall(float distance) {
        if (!com.voidsrift.riftflux.ModConfig.ferretNoFallDamage) {
            super.fall(distance);
        }
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    /**
     * Hats renders as a separate entity and may be drawn before the ferret's
     * model.  Updating the smoothed look state from the client entity tick
     * keeps both render paths on the same yaw/pitch snapshot; updating it only
     * from ModelFerret.render left the hat one render pass behind while the
     * ferret turned its head.
     */
    @Override
    public void onLivingUpdate() {
        // Ferrets are too small for vanilla swimming: it stops pushing up once the surface is less than 0.4 blocks
        // above the feet, but a ferret's eyes are only 0.36 up, so it sank or hovered with its eyes underwater and
        // drowned. Kick up while the eyes are under the surface, like vanilla swimming kicks (most ticks, not every
        // one): it settles at a rising speed of about 0.1 under water, then drops back once the eyes clear, so the
        // ferret bobs at the surface like a swimming wolf. Knocked-down pets float on their own.
        if (!worldObj.isRemote && isInsideOfMaterial(Material.water) && !PetKnockdown.isKnockedDown(this)
                && rand.nextFloat() < 0.8F) {
            motionY += 0.05D;
        }
        super.onLivingUpdate();
        if (worldObj != null && worldObj.isRemote) {
            updateRenderLook(rotationYawHead, rotationPitch, ticksExisted);
        }
    }

    @Override
    public void setTamed(boolean tamed) {
        super.setTamed(tamed);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(tamed ? 20.0D : 8.0D);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        int damage = isTamed() ? 4 : 2;
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) damage);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null
                && stack.getItem() instanceof ItemFood
                && ((ItemFood) stack.getItem()).isWolfsFavoriteMeat();
    }

    @Override
    public boolean canMateWith(EntityAnimal animal) {
        if (animal == this || !(animal instanceof EntityFerret)) {
            return false;
        }
        EntityFerret other = (EntityFerret) animal;
        return isTamed()
                && other.isTamed()
                && !isSitting()
                && !other.isSitting()
                && isInLove()
                && other.isInLove();
    }

    @Override
    public EntityFerret createChild(EntityAgeable mate) {
        EntityFerret child = new EntityFerret(worldObj);
        String ownerId = func_152113_b();
        if (ownerId != null && !ownerId.trim().isEmpty()) {
            child.func_152115_b(ownerId);
            child.setTamed(true);
        }
        return child;
    }

    @Override
    public boolean func_142018_a(EntityLivingBase target, EntityLivingBase owner) {
        if (target instanceof EntityCreeper || target instanceof EntityGhast) {
            return false;
        }
        if (target instanceof EntityHorse && ((EntityHorse) target).isTame()) {
            return false;
        }
        if (target instanceof EntityPlayer && owner instanceof EntityPlayer
                && !((EntityPlayer) owner).canAttackPlayer((EntityPlayer) target)) {
            return false;
        }
        return true;
    }

    @Override
    public float getEyeHeight() {
        return height * 0.8F;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (ItemFerret.isPickupInteraction(this, player)) {
            return ItemFerret.tryPickup(this, player);
        }

        ItemStack held = player.inventory.getCurrentItem();
        if (isTamed()) {
            if (held != null && held.getItem() instanceof ItemFood
                    && ((ItemFood) held.getItem()).isWolfsFavoriteMeat()
                    && getHealth() < getMaxHealth()) {
                ItemFood food = (ItemFood) held.getItem();
                if (!player.capabilities.isCreativeMode) {
                    --held.stackSize;
                }
                heal((float) food.func_150905_g(held));
                if (held.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
                return true;
            }

            // No wolf-style sit toggle with a held item: sitting is one of the pet roster's three modes, cycled by
            // sneak-right-clicking with an empty hand (a plain empty-hand click picks the ferret up).
            if (held != null && func_152114_e(player)) {
                // Accept the owner's click even when the held item does nothing here (leads still work through super).
                // Otherwise Battlegear/Backhand retry the click with the offhand, which is often empty and would pick
                // the ferret up although the player was holding an item.
                super.interact(player);
                return true;
            }
        } else if (held != null && held.getItem() == Items.bone) {
            if (!player.capabilities.isCreativeMode) {
                --held.stackSize;
            }
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            if (!worldObj.isRemote) {
                if (rand.nextInt(3) == 0) {
                    setTamed(true);
                    setPathToEntity((PathEntity) null);
                    setAttackTarget((EntityLivingBase) null);
                    aiSit.setSitting(true);
                    setHealth(getMaxHealth());
                    func_152115_b(player.getUniqueID().toString());
                    playTameEffect(true);
                    worldObj.setEntityState(this, (byte) 7);
                } else {
                    playTameEffect(false);
                    worldObj.setEntityState(this, (byte) 6);
                }
            }
            return true;
        }

        return super.interact(player);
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

    public int getTextureVariant() {
        return textureVariant;
    }

    public void setTextureVariant(int textureVariant) {
        this.textureVariant = MathHelper.clamp_int(textureVariant, TEXTURE_VARIANT_DEFAULT,
                TEXTURE_VARIANT_BUTTERCUP);
    }

    @Override
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte(NBT_TEXTURE_VARIANT, (byte) textureVariant);
    }

    @Override
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey(NBT_TEXTURE_VARIANT)) {
            setTextureVariant(tag.getByte(NBT_TEXTURE_VARIANT));
        }
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeByte(textureVariant);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        setTextureVariant(data.readUnsignedByte());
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

}
