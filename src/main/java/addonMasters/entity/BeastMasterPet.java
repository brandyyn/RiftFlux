/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.EntityAIAttackOnCollide
 *  net.minecraft.entity.ai.EntityAIBase
 *  net.minecraft.entity.ai.EntityAIControlledByPlayer
 *  net.minecraft.entity.ai.EntityAIFollowOwner
 *  net.minecraft.entity.ai.EntityAIHurtByTarget
 *  net.minecraft.entity.ai.EntityAILeapAtTarget
 *  net.minecraft.entity.ai.EntityAILookIdle
 *  net.minecraft.entity.ai.EntityAIMate
 *  net.minecraft.entity.ai.EntityAINearestAttackableTarget
 *  net.minecraft.entity.ai.EntityAIOwnerHurtByTarget
 *  net.minecraft.entity.ai.EntityAIOwnerHurtTarget
 *  net.minecraft.entity.ai.EntityAISwimming
 *  net.minecraft.entity.ai.EntityAITempt
 *  net.minecraft.entity.ai.EntityAIWander
 *  net.minecraft.entity.ai.EntityAIWatchClosest
 *  net.minecraft.entity.item.EntityXPOrb
 *  net.minecraft.entity.monster.IMob
 *  net.minecraft.entity.passive.EntityAnimal
 *  net.minecraft.entity.passive.EntityTameable
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemFood
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.world.World
 */
package addonMasters.entity;

import addonMasters.RpgMastersAddon;
import addonMasters.entity.EntityPetXP;
import addonMasters.entity.IPet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIControlledByPlayer;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public abstract class BeastMasterPet
extends EntityTameable
implements IPet {
    public int mobType;
    private float experience;
    private int experienceTotal;
    private int prevTicksExisted = 0;
    private final EntityAIControlledByPlayer aiControlledByPlayer;
    int sprintToggleTimer;
    boolean jumping = false;
    public double speedBonus;
    private int xpThrottle = 5;
    int healthregen = 0;
    int levelcheck = 0;
    int prevLevel = 0;
    int jumpTicks;
    protected float moveSpeed = 0.35f;
    protected float petSize = 0.5f;
    protected int previousLevel = 0;

    private BeastMasterPet(World par1World) {
        super(par1World);
        this.tasks.addTask(1, (EntityAIBase)new EntityAISwimming((EntityLiving)this));
        this.tasks.addTask(2, (EntityAIBase)this.aiSit);
        this.tasks.addTask(3, (EntityAIBase)new EntityAILeapAtTarget((EntityLiving)this, 0.4f));
        this.tasks.addTask(4, (EntityAIBase)new EntityAIAttackOnCollide((EntityCreature)this, 1.0, true));
        this.tasks.addTask(5, (EntityAIBase)new EntityAIFollowOwner((EntityTameable)this, 1.0, 5.0f, 2.0f));
        this.tasks.addTask(6, (EntityAIBase)new EntityAIMate((EntityAnimal)this, 1.0));
        this.tasks.addTask(7, (EntityAIBase)new EntityAIWander((EntityCreature)this, 1.0));
        this.tasks.addTask(8, (EntityAIBase)new EntityAITempt((EntityCreature)this, 0.5, RpgMastersAddon.whistle, false));
        this.tasks.addTask(9, (EntityAIBase)new EntityAIWatchClosest((EntityLiving)this, EntityLivingBase.class, 8.0f));
        this.tasks.addTask(9, (EntityAIBase)new EntityAILookIdle((EntityLiving)this));
        this.targetTasks.addTask(1, (EntityAIBase)new EntityAIOwnerHurtByTarget((EntityTameable)this));
        this.targetTasks.addTask(2, (EntityAIBase)new EntityAIOwnerHurtTarget((EntityTameable)this));
        this.targetTasks.addTask(3, (EntityAIBase)new EntityAIHurtByTarget((EntityCreature)this, true));
        this.aiControlledByPlayer = new EntityAIControlledByPlayer((EntityLiving)this, 0.1f);
        this.tasks.addTask(1, (EntityAIBase)this.aiControlledByPlayer);
        this.targetTasks.addTask(2, (EntityAIBase)new EntityAINearestAttackableTarget((EntityCreature)this, IMob.class, 0, true));
    }

    public BeastMasterPet(World par1World, int mobType, EntityPlayer owner, ItemStack is) {
        this(par1World);
        boolean sizeSet = false;
        this.mobType = mobType;
        if (owner != null) {
            try {
                if (is != null) {
                    if (is.getTagCompound().hasKey("RPGPetInfo")) {
                        this.readEntityFromNBT(is.getTagCompound().getCompoundTag("RPGPetInfo"));
                    }
                    if (is.getTagCompound().hasKey("PetLevel")) {
                        int level = is.getTagCompound().getInteger("PetLevel");
                        this.setSize(this.getBaseWidth() + (float)(level / 200) * 2.0f, this.getBaseHeight() + (float)(level / 200) * 2.0f);
                        sizeSet = true;
                    }
                }
            }
            catch (Throwable ex) {
                // empty catch block
            }
            this.func_152115_b(owner.getDisplayName());
            IPet.playersWithActivePets.put(owner.getDisplayName(), new IPet.PetID(this.dimension, this.getEntityId()));
        }
        if (!sizeSet) {
            this.setSize(this.getBaseWidth(), this.getBaseHeight());
        }
    }

    @Override
    public void addExperienceLevel(int numLevels) {
        this.experienceValue = numLevels < 0 ? this.xpBarCap() - this.experienceTotal : 0;
        int exp = this.getLevel();
        if ((exp += numLevels) < 0) {
            exp = 0;
            this.experience = 0.0f;
            this.experienceTotal = 0;
        } else {
            this.heal(200.0f);
        }
        if (numLevels > 0 && exp % 5 == 0 && (float)this.prevTicksExisted < (float)this.ticksExisted - 100.0f) {
            float var2 = exp > 30 ? 1.0f : (float)exp / 30.0f;
            this.worldObj.playSoundAtEntity((Entity)this, "random.levelup", var2 * 0.75f, 1.0f);
            this.prevTicksExisted = this.ticksExisted;
        }
        if (!this.worldObj.isRemote) {
            this.setLevel(exp);
        }
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2);
    }

    public boolean attackEntityAsMob(Entity par1Entity) {
        if (par1Entity instanceof EntityLiving) {
            EntityLiving el = (EntityLiving)par1Entity;
            el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)this.getOwner())), (float)this.getAttackDamage());
        }
        return par1Entity.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)this.getOwner())), 0.0f);
    }

    public boolean canAttackClass(Class par1Class) {
        return true;
    }

    public boolean canBeSteered() {
        return true;
    }

    protected boolean canTriggerWalking() {
        return false;
    }

    public EntityAgeable createChild(EntityAgeable var1) {
        return null;
    }

    protected void entityInit() {
        super.entityInit();
        if (this.getHealth() <= 0.0f) {
            this.heal(1.0f);
        }
        this.dataWatcher.addObject(20, (Object)0);
        this.dataWatcher.addObject(21, (Object)this.getDefaultName());
        this.dataWatcher.addObject(24, (Object)0);
        this.dataWatcher.addObject(25, (Object)String.valueOf(0.0f));
        this.dataWatcher.addObject(23, (Object)0);
    }

    public abstract int getAttackDamage();

    protected abstract float getBaseHeight();

    protected abstract float getBaseWidth();

    public abstract String getDefaultName();

    public String getEntityName() {
        return this.dataWatcher.getWatchableObjectString(21);
    }

    protected int getExperiencePoints(EntityPlayer par1EntityPlayer) {
        return this.experienceValue;
    }

    @Override
    public float getHP() {
        return this.getHealth();
    }

    @Override
    public int getLevel() {
        return this.levelcheck;
    }

    @SideOnly(value=Side.CLIENT)
    public abstract ModelBase getModel();

    @Deprecated
    public abstract float getMountedSpeed();

    public abstract double getMountedYOffset();

    public EntityLivingBase getOwner() {
        Object player = this.worldObj.isRemote ? this.worldObj.getPlayerEntityByName(this.func_152113_b()) : MinecraftServer.getServer().getConfigurationManager().func_152612_a(this.func_152113_b());
        return (EntityLivingBase)player;
    }

    @Override
    public abstract float getPetSize();

    @Override
    public boolean isSaddled() {
        return this.dataWatcher.getWatchableObjectByte(23) == 1;
    }

    public abstract ResourceLocation getTexture();

    @Override
    public int getTotalXP() {
        return this.dataWatcher.getWatchableObjectInt(24);
    }

    @Override
    public int getType() {
        return this.mobType;
    }

    @Override
    public void giveXP(int amount) {
        if (!this.worldObj.isRemote) {
            if (this.getLevel() < 200) {
                int var2 = Integer.MAX_VALUE - this.experienceTotal;
                if (amount > var2) {
                    amount = var2;
                }
                this.experience += (float)amount / (float)this.xpBarCap();
                this.experienceTotal += amount;
                while (this.experience >= 1.0f) {
                    this.experience = (this.experience - 1.0f) * (float)this.xpBarCap();
                    this.addExperienceLevel(1);
                    this.experience /= (float)this.xpBarCap();
                }
                this.dataWatcher.updateObject(25, (Object)String.valueOf(this.experience));
                this.dataWatcher.updateObject(24, (Object)this.experienceTotal);
            }
            if (this.getLevel() >= 200) {
                this.dataWatcher.updateObject(20, (Object)200);
            }
        }
    }

    public boolean hitByEntity(Entity par1Entity) {
        try {
            if (((EntityPlayer)par1Entity).isRiding() && this.func_152113_b().equals(((EntityPlayer)par1Entity).getDisplayName())) {
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return super.hitByEntity(par1Entity);
    }

    public boolean interact(EntityPlayer par1EntityPlayer) {
        if (!this.isDead()) {
            ItemStack var2 = par1EntityPlayer.inventory.getCurrentItem();
            if (var2 != null) {
                if (this.getHealth() < this.getMaxHealth() && var2.getItem() instanceof ItemFood) {
                    ItemFood var3 = (ItemFood)var2.getItem();
                    if (--var2.stackSize == 0) {
                        par1EntityPlayer.inventory.setInventorySlotContents(par1EntityPlayer.inventory.currentItem, (ItemStack)null);
                    }
                    if (!this.worldObj.isRemote) {
                        this.heal(var3.func_150905_g(var2));
                    }
                    return true;
                }
                if (!this.isSaddled() && this.getLevel() >= 50 && var2.getItem() == Items.saddle) {
                    this.setSaddled(true);
                    if (!par1EntityPlayer.capabilities.isCreativeMode) {
                        --var2.stackSize;
                        if (var2.stackSize <= 0) {
                            par1EntityPlayer.inventory.setInventorySlotContents(par1EntityPlayer.inventory.currentItem, (ItemStack)null);
                        }
                    }
                }
                if (par1EntityPlayer.getCurrentEquippedItem() != null && par1EntityPlayer.getCurrentEquippedItem().getItem() == RpgMastersAddon.petCandy && this.getLevel() <= 200) {
                    this.addExperienceLevel(1);
                    if (!par1EntityPlayer.capabilities.isCreativeMode) {
                        --par1EntityPlayer.getCurrentEquippedItem().stackSize;
                    }
                }
            } else if (this.isSaddled() && !this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == par1EntityPlayer)) {
                par1EntityPlayer.mountEntity((Entity)this);
                return true;
            }
        }
        return super.interact(par1EntityPlayer);
    }

    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean isDead() {
        return this.isDead;
    }

    protected boolean isMovementBlocked() {
        return false;
    }

    public void jump(Boolean flag) {
        if (this.onGround && this.jumpTicks == 0) {
            super.jump();
            if (flag.booleanValue()) {
                this.motionY += (double)(this.jumpHeight() / 200.0f * (float)this.getLevel());
            }
            this.jumpTicks = 10;
        }
    }

    protected abstract float jumpHeight();

    public void moveEntity(double d, double d1, double d2) {
        if (this.riddenByEntity != null) {
            EntityPlayer entityRider = (EntityPlayer)this.riddenByEntity;
            this.rotationYaw = this.prevRotationYaw = entityRider.rotationYaw;
            entityRider.prevCameraYaw = this.prevRotationYaw;
            if (this.onGround && !this.isSprinting() && !this.isInWeb && this.sprintToggleTimer == 0) {
                this.sprintToggleTimer = 7;
            }
            Block j = this.worldObj.getBlock(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.boundingBox.minY) - 1, MathHelper.floor_double((double)this.posZ));
            float f = 1.0f;
            if (j == Blocks.ice) {
                f = j.slipperiness * 0.5f;
            }
            this.speedBonus = 1.0;
            if (this.isSprinting() && this.onGround) {
                this.motionX += this.riddenByEntity.motionX * this.speedBonus * (double)f;
                this.motionZ += this.riddenByEntity.motionZ * this.speedBonus * (double)f;
            } else if (this.onGround && !this.onIce()) {
                this.motionX += this.riddenByEntity.motionX * 7.0 * (double)f;
                this.motionZ += this.riddenByEntity.motionZ * 7.0 * (double)f;
            } else {
                this.motionX += this.riddenByEntity.motionX;
                this.motionZ += this.riddenByEntity.motionZ;
            }
            this.setSprinting(entityRider.isSprinting());
            this.setSneaking(entityRider.isSneaking());
            if (this.isSprinting() && this.inWater || this.isSprinting() && this.isInWeb) {
                this.setSprinting(false);
            }
            if (this.isCollidedHorizontally) {
                this.jump(false);
            }
            if (((EntityPlayer)this.riddenByEntity).isAirBorne) {
                this.jump(true);
            }
            super.moveEntity(this.motionX, this.motionY, this.motionZ);
        } else {
            super.moveEntity(d, d1, d2);
        }
    }

    public void moveEntityWithHeading(float par1, float par2) {
        if (this.riddenByEntity != null && this.dataWatcher.getWatchableObjectByte(23) == 1) {
            this.prevRotationYaw = this.rotationYaw = this.riddenByEntity.rotationYaw;
            this.rotationPitch = this.riddenByEntity.rotationPitch * 0.5f;
            this.setRotation(this.rotationYaw, this.rotationPitch);
            this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
            par1 = ((EntityLivingBase)this.riddenByEntity).moveStrafing * 0.5f;
            par2 = ((EntityLivingBase)this.riddenByEntity).moveForward;
            this.stepHeight = 1.0f;
            this.jumpMovementFactor = this.getAIMoveSpeed() * 0.1f;
            if (!this.worldObj.isRemote) {
                float speed = (float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() / 4.0f;
                this.setAIMoveSpeed(speed);
                super.moveEntityWithHeading(par1, par2);
            }
            this.prevLimbSwingAmount = this.limbSwingAmount;
            double d0 = this.posX - this.prevPosX;
            double d1 = this.posZ - this.prevPosZ;
            float f4 = MathHelper.sqrt_double((double)(d0 * d0 + d1 * d1)) * 4.0f;
            if (f4 > 1.0f) {
                f4 = 1.0f;
            }
            this.limbSwingAmount += (f4 - this.limbSwingAmount) * 0.4f;
            this.limbSwing += this.limbSwingAmount;
        } else {
            this.stepHeight = 0.5f;
            this.jumpMovementFactor = 0.02f;
            super.moveEntityWithHeading(par1, par2);
        }
    }

    public void onDeath(DamageSource par1DamageSource) {
        super.onDeath(par1DamageSource);
    }

    protected boolean onIce() {
        int k;
        int j;
        int i = MathHelper.floor_double((double)this.posX);
        return this.worldObj.getBlock(i, (j = MathHelper.floor_double((double)this.posY)) - 1, k = MathHelper.floor_double((double)this.posZ)) == Blocks.ice;
    }

    public void onKillEntity(EntityLivingBase par1EntityLiving) {
        super.onKillEntity(par1EntityLiving);
    }

    public void onLivingUpdate() {
        List<EntityPetXP> xps;
        EntityPlayer player = (EntityPlayer)this.getOwner();
        if (!RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSBEASTMASTER) && !this.worldObj.isRemote) {
            try {
                PlayerRpgInventory inv = PlayerRpgInventory.get(player);
                inv.setInventorySlotContents(6, this.writePetToItemStack());
            }
            catch (Throwable ex) {
                // empty catch block
            }
            this.setDead();
            return;
        }
        if (!(this.worldObj.isRemote || IPet.playersWithActivePets.containsKey(this.func_152113_b()) && this.dimension == this.getOwner().dimension)) {
            this.setDead();
            return;
        }
        if (this.healthregen-- <= 0) {
            this.heal(1.0f);
            this.healthregen = this.regenDelay();
        }
        this.prevLevel = this.dataWatcher.getWatchableObjectInt(20);
        if (this.prevLevel != this.levelcheck) {
            if (!this.worldObj.isRemote) {
                this.prevLevel = this.levelcheck;
                this.dataWatcher.updateObject(20, (Object)this.levelcheck);
            }
            this.levelcheck = this.prevLevel;
            this.setSize(this.getBaseWidth() + (float)this.levelcheck / 200.0f * (1.0f + this.getBaseWidth()), this.getBaseHeight() + (float)this.levelcheck / 200.0f * (1.0f + this.getBaseHeight()));
        }
        if (this.sprintToggleTimer > 0) {
            --this.sprintToggleTimer;
        }
        if (this.jumpTicks > 0) {
            --this.jumpTicks;
        }
        if ((xps = this.worldObj.getEntitiesWithinAABB(EntityPetXP.class, this.boundingBox.copy().expand(0.5, 0.5, 0.5))) != null && xps.size() > 0 && --this.xpThrottle <= 0) {
            for (EntityPetXP xp : xps) {
                this.xpThrottle = 5;
                this.giveXP(xp.getXpValue());
                xp.setDead();
            }
        }
        List<EntityXPOrb> a = this.worldObj.getEntitiesWithinAABB(EntityXPOrb.class, this.boundingBox.copy().expand(0.5, 0.5, 0.5));
        int totalXP = 0;
        for (EntityXPOrb orb : a) {
            totalXP += orb.getXpValue();
            orb.setDead();
        }
        while (totalXP > 0 && !this.worldObj.isRemote) {
            int partialXP = EntityXPOrb.getXPSplit((int)totalXP);
            totalXP -= partialXP;
            this.giveXP(partialXP);
        }
        if (this.getLevel() < 20) {
            this.setGrowingAge(-5);
        }
        super.onLivingUpdate();
    }

    public void onUpdate() {
        super.onUpdate();
        if (this.riddenByEntity != null) {
            this.rotationPitch = 0.0f;
            this.rotationYaw = this.prevRotationYaw = this.riddenByEntity.rotationYaw;
        }
        if (this.previousLevel < this.getLevel()) {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(this.getHealthIncreaseForLeveling());
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(this.getSpeedIncreaseForLeveling());
            this.previousLevel = this.getLevel();
        }
    }

    public final void readEntityFromNBT(NBTTagCompound par1NBTTagCompound) {
        super.readEntityFromNBT(par1NBTTagCompound);
        this.dataWatcher.updateObject(21, (Object)par1NBTTagCompound.getString("Name"));
        this.experience = par1NBTTagCompound.getFloat("PercentToNextLevel");
        this.dataWatcher.updateObject(25, (Object)String.valueOf(this.experience));
        int levelid = par1NBTTagCompound.getInteger("XpLevel");
        this.dataWatcher.updateObject(20, (Object)(levelid < 200 ? levelid : 200));
        this.experienceTotal = par1NBTTagCompound.getInteger("XpTotal");
        this.dataWatcher.updateObject(24, (Object)this.experienceTotal);
        this.prevTicksExisted = par1NBTTagCompound.getInteger("prevTicksExisted");
        this.setSaddled(par1NBTTagCompound.getBoolean("Saddle"));
    }

    public abstract int regenDelay();

    public void setDead() {
        if (IPet.playersWithActivePets.containsKey(this.func_152113_b())) {
            PlayerRpgInventory inv = PlayerRpgInventory.get((EntityPlayer)this.getOwner());
            ItemStack itemizedPet = this.writePetToItemStack(new ItemStack(RpgMastersAddon.crystal));
            inv.setInventorySlotContents(6, itemizedPet);
            IPet.playersWithActivePets.remove(this.func_152113_b());
        }
        super.setDead();
    }

    @Override
    public void setLevel(int Level2) {
        this.levelcheck = Level2;
        this.dataWatcher.updateObject(20, (Object)Level2);
    }

    @Override
    public void setName(String name) {
        if (!this.worldObj.isRemote) {
            this.dataWatcher.updateObject(21, (Object)name);
        }
    }

    @Override
    public void setSaddled(boolean par1) {
        if (!this.worldObj.isRemote) {
            this.dataWatcher.updateObject(23, (Object)(par1 ? (byte)1 : 0));
        }
    }

    public boolean shouldRiderSit() {
        return true;
    }

    public void writeEntityToNBT(NBTTagCompound par1NBTTagCompound) {
        super.writeEntityToNBT(par1NBTTagCompound);
        par1NBTTagCompound.setBoolean("PersistanceRequired", true);
        par1NBTTagCompound.setString("Name", this.dataWatcher.getWatchableObjectString(21));
        try {
            par1NBTTagCompound.setFloat("PercentToNextLevel", Float.valueOf(this.dataWatcher.getWatchableObjectString(25)).floatValue());
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        par1NBTTagCompound.setInteger("XpLevel", this.dataWatcher.getWatchableObjectInt(20));
        par1NBTTagCompound.setInteger("XpTotal", this.dataWatcher.getWatchableObjectInt(24));
        par1NBTTagCompound.setInteger("prevTicksExisted", this.prevTicksExisted);
        par1NBTTagCompound.setBoolean("Saddle", this.isSaddled());
    }

    @Override
    public ItemStack writePetToItemStack() {
        NBTTagCompound petnbt = new NBTTagCompound();
        NBTTagCompound itemstacknbt = new NBTTagCompound();
        this.writeEntityToNBT(petnbt);
        itemstacknbt.setTag("RPGPetInfo", (NBTBase)petnbt);
        itemstacknbt.setInteger("PetLevel", this.dataWatcher.getWatchableObjectInt(20));
        itemstacknbt.setString("PetName", this.getEntityName());
        itemstacknbt.setString("OwnerName", this.func_152113_b());
        itemstacknbt.setInteger("PetAttack", this.getAttackDamage());
        itemstacknbt.setFloat("PetMaxHealth", this.getMaxHealth());
        itemstacknbt.setFloat("PetHealth", this.getHealth());
        itemstacknbt.setBoolean("isSaddled", this.isSaddled());
        ItemStack newIteamstack = new ItemStack(RpgMastersAddon.crystal, 1, this.getType());
        newIteamstack.setTagCompound(itemstacknbt);
        newIteamstack.setStackDisplayName(this.getEntityName());
        return newIteamstack;
    }

    @Override
    public ItemStack writePetToItemStack(ItemStack is) {
        return this.writePetToItemStack();
    }

    public int xpBarCap() {
        int exp = this.getLevel();
        return exp >= 30 ? 62 + (exp - 30) * 7 : (exp >= 15 ? 17 + (exp - 15) * 3 : 17);
    }

    protected ModelBase getModel(int id) {
        return RpgMastersAddon.proxy.getpetmodel(id);
    }
}
