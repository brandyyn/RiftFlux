package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityPrisoner extends EntityCreepBase {
    private static final String[] textures = {
            "textures/entity/prisoner1",
            "textures/entity/prisoner2",
            "textures/entity/prisoner3",
            "textures/entity/prisoner4",
            "textures/entity/prisoner5"
    };

    private static final int[] PRISONER_TIERS = {1, 5, 10};

    // Server-only state (1.12.2 DataParameters that no client code reads).
    private boolean evil;
    private boolean saved;
    private int timeOnLand = 0;

    public EntityPrisoner(World world) {
        super(world);

        evil = rand.nextInt(2) == 0;

        experienceValue = evil ? 5 : 1;

        baseHealth = (float) rand.nextInt(10) + 15.0F;

        baseSpeed = 0.25D;

        updateAttributes();

        // The base constructor built the AI before the evil roll; rebuild so evil prisoners target players.
        if (worldObj != null && !worldObj.isRemote) {
            initEntityAI();
        }
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));

        if (getEvil()) {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(5) == 0) {
            return CreepsSounds.prisonerSound;
        }

        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.prisonerHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.prisonerDeathSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    public boolean getEvil() {
        return evil;
    }

    private void setEvil(boolean b) {
        evil = b;
    }

    public boolean getSaved() {
        return saved;
    }

    private void setSaved(boolean b) {
        saved = b;
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        if (!worldObj.isRemote && damageSource.getEntity() instanceof EntityPlayer && !getEvil()) {
            setEvil(true);

            initEntityAI();
        }

        return super.attackEntityFrom(damageSource, amt);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsPrisoner");

        props.setBoolean("Evil", getEvil());

        props.setBoolean("Saved", getSaved());

        compound.setTag("MoreCreepsPrisoner", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsPrisoner");

        if (props.hasKey("Evil")) {
            setEvil(props.getBoolean("Evil"));
        }

        if (props.hasKey("Saved")) {
            setSaved(props.getBoolean("Saved"));
        }

        // 1.12.2 built the AI before reading NBT, so a saved evil flag never reached the target tasks.
        if (!worldObj.isRemote) {
            initEntityAI();
        }
    }

    public void smoke() {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 2; j++) {
                double d = rand.nextGaussian() * 0.02D;
                double d1 = rand.nextGaussian() * 0.02D;
                double d2 = rand.nextGaussian() * 0.02D;
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", ((posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width) + (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F) + (double) i) - (double) width, d, d1, d2);
                worldObj.spawnParticle("explode", (posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width - (double) i, posY + (double) (rand.nextFloat() * height), (posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) i - (double) width, d, d1, d2);
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!worldObj.isRemote && !isInWater() && !getEvil() && !getSaved()) {
            // 1.2.5: a friendly prisoner thanks the first player who stands within 3 blocks after 50 ticks on land.
            EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 3.0D);

            if (player != null && player.getHealth() > 0.0F && canEntityBeSeen(player) && timeOnLand++ > 50) {
                giveReward(player);
            }
        }
    }

    private void giveReward(EntityPlayer player) {
        if (worldObj.isRemote) {
            return;
        } else if (rand.nextInt(4) == 0) {
            playSound(CreepsSounds.prisonerSorrySound, 1.0F, 1.0F);

            return;
        }

        playSound(CreepsSounds.prisonerRewardSound, 1.0F, 1.0F);

        setSaved(true);

        // 1.2.5 counted a rescue on every reward tick in a global counter; each freed prisoner counts once, per player.
        MoreCreepsAchievements.progress(player, MoreCreepsAchievements.COUNT_PRISONERS, PRISONER_TIERS,
                MoreCreepsAchievements.prisoner1, MoreCreepsAchievements.prisoner5, MoreCreepsAchievements.prisoner10);

        faceEntity(player, 0.0F, 0.0F);

        EntityItem item;

        switch (rand.nextInt(4) + 1) {
            case 1:
                item = entityDropItem(new ItemStack(CreepsItems.lolly, rand.nextInt(2) + 1), 1.0F);
                break;
            case 2:
                item = entityDropItem(new ItemStack(Items.bread, 1), 1.0F);
                break;
            case 3:
                item = entityDropItem(new ItemStack(Items.cake, 1), 1.0F);
                break;
            case 4:
                item = entityDropItem(new ItemStack(CreepsItems.money, rand.nextInt(20) + 1), 1.0F);
                break;
            default:
                item = entityDropItem(new ItemStack(CreepsItems.money, rand.nextInt(5) + 1), 1.0F);
                break;
        }

        if (item == null) {
            return;
        }

        double d = -MathHelper.sin((player.rotationYaw * (float) Math.PI) / 180.0F);

        double d1 = MathHelper.cos((player.rotationYaw * (float) Math.PI) / 180.0F);

        // 1.12.2 assigned posX/Y/Z directly, which the next move reset to the old bounding box.
        item.setPosition(player.posX + d * 0.5D, player.posY + 0.5D, player.posZ + d1 * 0.5D);
    }
}
