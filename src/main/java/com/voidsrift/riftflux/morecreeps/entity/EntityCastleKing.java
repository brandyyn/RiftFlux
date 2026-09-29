package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCastleKing extends EntityCreepBase {
    /** Server-only countdown between intruder checks. */
    private int intruderCheck = 25;
    /** Server-only entity id of the last player seen in the throne room (0 when none). */
    private int intruderId;
    /** Set only while death drops are decided. */
    private EntityPlayer killer;

    public EntityCastleKing(World world) {
        super(world);

        baseSpeed = 0.0D;
        baseAttackDamage = 4.0D;
        baseHealth = (float) rand.nextInt(60) + 60.0F;

        // 1.2.5 used 2 x 1.6, about half the height of its model (a 2-block biped drawn at 2 x 1.5 x 2); the box
        // now covers the rendered king.
        setSize(2.0F, 3.0F);

        setCurrentItemOrArmor(0, new ItemStack(CreepsItems.gemSword));

        experienceValue = 20;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityCreepAIAttackMelee(this, 1.0D, 4.0D, true));
        tasks.addTask(3, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            // 1.2.5: a blue royal haze around the king every tick.
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE,
                    posX + rand.nextGaussian() * 0.5D - rand.nextGaussian() * 0.5D,
                    posY - 1.0D + rand.nextGaussian() * 0.5D - rand.nextGaussian() * 0.5D,
                    posZ + rand.nextGaussian() * 0.5D - rand.nextGaussian() * 0.5D,
                    0.0D, 0.0D, 0.0D, Hostiles2Util.SMOKE_BLUE, 0.55F);
            return;
        }

        if (intruderCheck > 0) {
            intruderCheck--;
        }

        if (intruderCheck < 1) {
            intruderCheck = 25;

            EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 10.0D);

            if (player != null && canEntityBeSeen(player)) {
                intruderId = player.getEntityId();
                baseSpeed = 0.222D;
                updateMoveSpeed();
            }
        }
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/castleking.png");
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.castleKingSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.castleKingHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.castleKingDeathSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5: the king never despawns, however he entered the world (castle, spawn egg). */
    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected void handleDeathDrops(DamageSource cause) {
        killer = cause.getEntity() instanceof EntityPlayer ? (EntityPlayer) cause.getEntity() : null;
        super.handleDeathDrops(cause);
        killer = null;
        Hostiles2Util.smokeBurst(this);
    }

    /** 1.2.5: carrying all five castle gems when the king falls wins the Gem Sword and a fortune. */
    @Override
    protected void dropItemsOnDeath() {
        EntityPlayer player = killer;

        if (player == null && intruderId != 0) {
            Entity entity = worldObj.getEntityByID(intruderId);
            if (entity instanceof EntityPlayer) {
                player = (EntityPlayer) entity;
            }
        }

        if (player != null && hasAllGems(player.inventory)) {
            dropItem(CreepsItems.gemSword, 1);
            dropItem(CreepsItems.money, rand.nextInt(100) + 50);
        } else {
            dropItem(Items.iron_sword, 1);
            dropItem(Items.book, 1);
        }
    }

    private static boolean hasAllGems(InventoryPlayer inventory) {
        return InventoryHelper.hasItem(inventory, CreepsItems.skyGem)
                && InventoryHelper.hasItem(inventory, CreepsItems.earthGem)
                && InventoryHelper.hasItem(inventory, CreepsItems.fireGem)
                && InventoryHelper.hasItem(inventory, CreepsItems.healingGem)
                && InventoryHelper.hasItem(inventory, CreepsItems.miningGem);
    }

    @Override
    protected void dropEquipment(boolean recentlyHit, int lootingModifier) {
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (getHammerSwing() == 0.0F) {
            setHammerSwing(-2.6F);
        }

        return super.attackEntityAsMob(entity);
    }
}
