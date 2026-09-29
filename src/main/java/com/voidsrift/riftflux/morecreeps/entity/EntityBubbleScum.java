package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Bubble Scum: can be picked up (empty hand) to ride on the player's head, stacked on other Bubble Scums, and thrown
 * off in the look direction (right-click, handled by the client input event which sends
 * {@code MessageDismountEntity}). A thrown scum that falls far enough earns the thrower the 1.2.5 bubble
 * achievements (10, 25, 50 and 100 blocks). It trails bubbles and drops gum.
 */
public class EntityBubbleScum extends EntityCreepBase implements IEntityCanChangeSize {
    /** 1.2.5 {@code partBubble} / {@code partRed} sprite ids for {@link CreepsEffects} (declaration order in 1.2.5). */
    private static final int PART_BUBBLE = 0;
    private static final int PART_RED = 2;

    private static final int[] TOSS_DISTANCES = {10, 25, 50, 100};

    /** Server-only: the player who threw this scum, until it lands or earns one achievement. */
    private EntityPlayer thrower;

    public EntityBubbleScum(World worldIn) {
        super(worldIn);

        setSize(0.5F, 0.5F);

        baseSpeed = 0.3D;

        baseHealth = (float) rand.nextInt(15) + 5.0F;

        fallDistance = -5.0F;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        getNavigator().setBreakDoors(true);

        if (!isRiding()) {
            tasks.addTask(1, new EntityAISwimming(this));
            tasks.addTask(2, new EntityAIBreakDoor(this));
            tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
            tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
            tasks.addTask(5, new EntityAIWander(this, 1.0D));
            tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
            tasks.addTask(6, new EntityAILookIdle(this));
            targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        }
    }

    @Override
    public boolean canMount(Entity entity) {
        if (getAttackTarget() instanceof EntityPlayer) {
            return false;
        }

        return super.canMount(entity);
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }

    /** 1.2.5 piled Bubble Scums on top of each other on the player's head. */
    @Override
    public boolean isStackable() {
        return true;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (player.inventory.getCurrentItem() == null && isEntityAlive() && !isRidingStackOf(player)) {
            // 1.2.5 refused to be picked up by the player it is fighting.
            if (getAttackTarget() instanceof EntityPlayer) {
                return false;
            }

            if (player.riddenByEntity != null && !(player.riddenByEntity instanceof EntityBubbleScum)) {
                if (!worldObj.isRemote) {
                    player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.bubblescum.passenger"));
                }
                return true;
            }
        }

        return super.interact(player);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5 spawn rules: a lit spot with room. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsSpawnRules.hasRoom(this) && CreepsSpawnRules.fullLight(this) > 9;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            if (rand.nextInt(3) == 0) {
                double xHeading = -MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
                double zHeading = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
                CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BUBBLES,
                        posX + xHeading * 0.5D, posY + 0.75D, posZ + zHeading * 0.5D, 0.0D, 0.0D, 0.0D, PART_BUBBLE, 0.7F);
            }
            return;
        }

        if (thrower != null) {
            if (onGround || thrower.isDead) {
                thrower = null;
            } else {
                checkTossAchievements();
            }
        }
    }

    /** 1.2.5: while a thrown scum falls, the first tier not yet earned whose distance is passed is granted. */
    private void checkTossAchievements() {
        Achievement[] tiers = {
                MoreCreepsAchievements.bubble10, MoreCreepsAchievements.bubble25,
                MoreCreepsAchievements.bubble50, MoreCreepsAchievements.bubble100
        };

        for (int i = 0; i < TOSS_DISTANCES.length; i++) {
            if (fallDistance > TOSS_DISTANCES[i] && !MoreCreepsAchievements.hasAchievement(thrower, tiers[i])) {
                MoreCreepsAchievements.grant(thrower, tiers[i]);
                thrower = null;
                return;
            }
        }
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(4) == 0) {
            dropItem(CreepsItems.gum, 1);
        }

        if (rand.nextInt(25) == 0) {
            dropItem(Items.cookie, 1);
        }
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!worldObj.isRemote && !dead) {
            // 1.2.5 death: a puff of smoke and a burst of red bubbles.
            if (worldObj instanceof WorldServer) {
                ((WorldServer) worldObj).func_147487_a("explode", posX, posY + height * 0.5D, posZ, 40, width, height * 0.5D + 1.0D, width, 0.02D);
            }

            double xHeading = -MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
            double zHeading = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BUBBLES, posX + xHeading * 0.5D, posY, posZ + zHeading * 0.5D,
                    0.0D, 0.0D, 0.0D, PART_RED, 0.5F, 25, 0.0F, 0.0F);
        }

        super.onDeath(cause);
    }

    @Override
    protected String getLivingSound() {
        if (!isRiding()) {
            return CreepsSounds.bubbleScumSound;
        }

        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.bubbleScumHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.bubbleScumDeathSound;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/bubblescum.png");
    }

    @Override
    protected String getMountSound() {
        return CreepsSounds.bubbleScumPickupSound;
    }

    @Override
    protected String getUnmountSound() {
        return CreepsSounds.bubbleScumPutDownSound;
    }

    /**
     * Riding offset from 1.2.5 ({@code P()}): 1.7.10 client players have their position at eye level exactly
     * like 1.2.5, so the scum sits on the head with the same formula. Stacked on another creature it uses
     * that creature's mounted offset only.
     */
    @Override
    public double getYOffset() {
        if (ridingEntity instanceof EntityPlayer) {
            float modelSize = getModelSize();
            float bubbleOffset = 1.0F - modelSize;
            if (modelSize > 1.0F) {
                bubbleOffset *= 0.55F;
            }
            return yOffset - 1.5F + bubbleOffset * 0.6F;
        }

        return yOffset;
    }

    @Override
    public double getMountedYOffset() {
        return 0.5D * com.voidsrift.riftflux.entity.EntityScale.get(this);
    }

    /** Thrown off in the look direction of the player it rode (1.12.2 {@code onDismount}). */
    @Override
    protected void onDismount(Entity entity) {
        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);

        double d1 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);

        double d2 = -MathHelper.sin((entity.rotationPitch / 180.0F) * (float) Math.PI);

        motionX = 1.0D * d;

        motionZ = 1.0D * d1;

        motionY = 1.0D * d2;

        // 1.2.5 reset a thrown scum's fall to -5, so the toss achievements count real drop height.
        fallDistance = -5.0F;

        if (!worldObj.isRemote && entity instanceof EntityPlayer) {
            thrower = (EntityPlayer) entity;
        }

        // Server-side motion changes on living entities only reach the client through velocity packets.
        velocityChanged = true;
    }

    @Override
    public float maxShrink() {
        return 0.3F;
    }

    @Override
    public float getRayAmount() {
        return 0.15F;
    }

    @Override
    public float maxGrowth() {
        return 3.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
