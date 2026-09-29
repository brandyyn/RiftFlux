package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiSneakySal;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Sneaky Sal (1.2.5 {@code CREEPSEntitySneakySal} + {@code CREEPSGUISneakySal}): a 24-item shop reshuffled on every
 * restock with a 0.75-1.25 markup, of which the first ten are on offer. Ripping him off costs one of his 1-4 "disses":
 * 1 time in 9 he drops a free item, otherwise a Rat Man ambush jumps out. Out of disses, or hit by a player, he turns
 * hostile: he chases, punches and shoots bullets.
 *
 * <p>The shop list, sale price, Black Friday flag, disses left and shooting pose are synced for the GUI and model; the
 * restock countdown and shot timer are server-only. 1.12.2 made Sal invulnerable from the client GUI, which never
 * reached the server. Here the server marks the shopping player when it opens the shop and keeps Sal invulnerable
 * until that player closes the screen, rips him off, hits him, dies or walks out of reach.</p>
 */
public class EntitySneakySal extends EntityCreepBase implements IEntityCanChangeSize {
    /** 1.2.5 {@code salprices}. */
    public static final int[] itemPrices = {
            10, 200, 100, 20, 175, 150, 225, 50, 350, 100,
            150, 10, 200, 150, 250, 100, 10, 150, 220, 200,
            150, 250, 75, 15
    };
    /** 1.2.5 {@code salitems} (the popsicle is listed twice, as in 1.2.5). */
    public static final Item[] itemDefinitions = {
            CreepsItems.blorpCola,
            CreepsItems.armyGem,
            CreepsItems.horseHeadGem,
            CreepsItems.bandaid,
            CreepsItems.shrinkRay,
            CreepsItems.extinguisher,
            CreepsItems.growRay,
            CreepsItems.frisbee,
            CreepsItems.lifeGem,
            CreepsItems.gun,
            CreepsItems.raygun,
            CreepsItems.popsicle,
            CreepsItems.earthGem,
            CreepsItems.fireGem,
            CreepsItems.skyGem,
            CreepsItems.cavemanClub,
            CreepsItems.popsicle,
            CreepsItems.boomBox,
            CreepsItems.armSword,
            CreepsItems.lovePotion,
            CreepsItems.peeBucket,
            CreepsItems.mobilePhone,
            CreepsItems.medicine,
            CreepsItems.sundae
    };
    /** Items on offer after each restock (the first entries of the shuffled list). */
    public static final int SHOWN_ITEMS = 10;

    /** Squared distance at which an open shop is considered abandoned. */
    private static final double SHOP_REACH_SQ = 8.0D * 8.0D;

    /** Cigar tip in model pixels (ModelSneakySal {@code cigar} box front face) and the cigar's fixed X/Z tilt. */
    private static final double CIGAR_X = 0.5D;
    private static final double CIGAR_Y = -1.5D;
    private static final double CIGAR_Z = -6.75D;
    private static final double CIGAR_PIVOT_Y = 7.0D;
    private static final double CIGAR_ROT_X = 0.04886922D;
    private static final double CIGAR_ROT_Z = 0.09308422D;

    // Synced.
    private int dissedMax;
    private float salePrice;
    private boolean shooting;
    private final int[] shopItems = new int[30];
    private boolean blackFriday;
    /** Bumped on every restock so an open shop screen knows to rebuild its buttons. */
    private int restockCount;

    // Server-only.
    private int sale;
    private int shootingDelay;
    private int bulletTime;
    private EntityPlayer shopper;

    public EntitySneakySal(World world) {
        super(world);

        dissedMax = rand.nextInt(4) + 1;

        sale = rand.nextInt(2000) + 100;

        setSize(1.5F, 2.5F);

        setModelSize(1.5F);

        setCurrentItemOrArmor(0, new ItemStack(CreepsItems.salGun));

        baseHealth = (float) rand.nextInt(50) + 50.0F;

        baseAttackDamage = 3.0D;

        baseSpeed = 0.3F;

        experienceValue = 10;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("DissedMax", dissedMax);
        tag.setFloat("SalePrice", salePrice);
        tag.setBoolean("Shooting", shooting);
        tag.setIntArray("Items", shopItems);
        tag.setBoolean("BlackFriday", blackFriday);
        tag.setInteger("Restock", restockCount);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        dissedMax = tag.getInteger("DissedMax");
        salePrice = tag.getFloat("SalePrice");
        shooting = tag.getBoolean("Shooting");
        int[] items = tag.getIntArray("Items");
        System.arraycopy(items, 0, shopItems, 0, Math.min(items.length, shopItems.length));
        blackFriday = tag.getBoolean("BlackFriday");
        restockCount = tag.getInteger("Restock");
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/sneakysal.png");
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
    }

    /** 1.2.5 bullet: from chest height, aimed at the middle of the target. */
    private void shootBullet(EntityLivingBase target) {
        setShooting(true);

        shootingDelay = 10;

        playSound(CreepsSounds.bulletSound, 0.5F, 0.4F / (rand.nextFloat() * 0.4F + 0.8F));

        EntityBullet bullet = new EntityBullet(worldObj, this);

        double startY = posY + (double) (height / 2.0F) + 0.5D + (double) (getModelSize() - 1.5F);
        bullet.setPosition(posX, startY, posZ);

        double d0 = target.posX - posX;
        double d1 = target.boundingBox.minY + (double) (target.height / 2.0F) - startY;
        double d2 = target.posZ - posZ;
        bullet.setThrowableHeading(d0, d1, d2, 1.6F, 0.0F);

        rotationYaw = renderYawOffset = -((float) Math.atan2(d0, d2)) * 180.0F / (float) Math.PI;

        worldObj.spawnEntityInWorld(bullet);
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(10) == 0) {
            return CreepsSounds.giraffeSound;
        }

        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.salHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.salDeadSound;
    }

    /** 1.2.5: surface spawns in light above 8, never on snow layers or player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return worldObj.getBlock(x, y - 1, z) != Blocks.snow_layer && Hostiles2Util.canSpawnOnSurface(this, 8);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (getDissedMax() > 0) {
            if (!worldObj.isRemote) {
                // Black Friday only matters for restocking and the shop screen, so it is checked here instead of every tick.
                setBlackFriday(Hostiles2Config.salBlackFriday && MoreCreeps.isBlackFriday());

                if (getSalePrice() == 0.0F || sale < 1) {
                    restock();
                }

                if (!(getAttackTarget() instanceof EntityPlayer) && player instanceof EntityPlayerMP) {
                    EntityPlayerMP playerMP = (EntityPlayerMP) player;

                    shopper = player;

                    // Send the fresh shop state ahead of the open packet so the screen never shows stale prices.
                    EntitySyncHelper.syncTo(this, playerMP);

                    CreepsNetwork.CHANNEL.sendTo(new MessageOpenGuiSneakySal(getEntityId()), playerMP);
                }
            }

            return true;
        }

        return super.interact(player);
    }

    @Override
    public boolean isEntityInvulnerable() {
        return shopper != null || super.isEntityInvulnerable();
    }

    /** Ends the shopping session opened for {@code player}; Sal can be hurt again afterwards. */
    public void onShopClosed(EntityPlayer player) {
        if (shopper == player) {
            shopper = null;
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            if (rand.nextInt(10) == 0) {
                spawnCigarSmoke();
            }
            return;
        }

        if (shopper != null && (shopper.isDead || shopper.worldObj != worldObj || shopper.getDistanceSqToEntity(this) > SHOP_REACH_SQ)) {
            shopper = null;
        }

        if (shootingDelay > 0) {
            shootingDelay--;

            if (shootingDelay < 1) {
                setShooting(false);
            }
        }

        if (sale > 0) {
            sale--;
        }

        if (getDissedMax() < 1 && getAttackTarget() == null && ticksExisted % 10 == 0) {
            EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 16.0D);

            if (player != null && canEntityBeSeen(player) && !player.capabilities.disableDamage) {
                setAttackTarget(player);
            }
        }

        EntityLivingBase target = getAttackTarget();

        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage) {
            setAttackTarget(null);
            target = null;
        }

        // 1.2.5 fired every 25-74 ticks at a visible player target between ~1.7 and 64 blocks away.
        if (bulletTime > 0) {
            bulletTime--;
        } else if (getDissedMax() < 1) {
            bulletTime = rand.nextInt(50) + 25;
            if (target instanceof EntityPlayer && target.isEntityAlive() && canEntityBeSeen(target)) {
                double distanceSq = target.getDistanceSqToEntity(this);
                if (distanceSq > 3.0D && distanceSq < 64.0D * 64.0D) {
                    shootBullet(target);
                }
            }
        }
    }

    /**
     * 1.2.5 puffed white smoke from the cigar every tenth tick. The tip is found by running the cigar box through the
     * same transforms the renderer applies: cigar pivot and rotations (head yaw), the 1/16 model scale and offset, Sal's
     * model scale ({@code modelSize}, height +0.1), the upside-down model flip and the body yaw. Client only.
     */
    private void spawnCigarSmoke() {
        double headYaw = MathHelper.wrapAngleTo180_float(rotationYawHead - renderYawOffset) * Math.PI / 180.0D;

        // Cigar-local rotations, applied X, then Y, then Z (GL order Z*Y*X).
        double x = CIGAR_X;
        double y = CIGAR_Y;
        double z = CIGAR_Z;

        double cos = Math.cos(CIGAR_ROT_X);
        double sin = Math.sin(CIGAR_ROT_X);
        double ty = y * cos - z * sin;
        double tz = y * sin + z * cos;
        y = ty;
        z = tz;

        cos = Math.cos(headYaw);
        sin = Math.sin(headYaw);
        double tx = x * cos + z * sin;
        tz = -x * sin + z * cos;
        x = tx;
        z = tz;

        cos = Math.cos(CIGAR_ROT_Z);
        sin = Math.sin(CIGAR_ROT_Z);
        tx = x * cos - y * sin;
        ty = x * sin + y * cos;
        x = tx;
        y = ty;

        // Pivot, pixels to blocks, the living-renderer offset.
        y += CIGAR_PIVOT_Y;
        x /= 16.0D;
        y = y / 16.0D - 1.5078125D;
        z /= 16.0D;

        // RenderSneakySal scale, then the upside-down flip.
        double scale = getModelSize();
        x *= -scale;
        y *= -(scale + 0.1D);
        z *= scale;

        // Body rotation (RendererLivingEntity rotates by 180 - renderYawOffset).
        double bodyAngle = (180.0D - renderYawOffset) * Math.PI / 180.0D;
        cos = Math.cos(bodyAngle);
        sin = Math.sin(bodyAngle);
        double worldX = x * cos + z * sin;
        double worldZ = -x * sin + z * cos;

        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX + worldX, boundingBox.minY + y, posZ + worldZ,
                0.0D, 0.02D, 0.0D, Hostiles2Util.SMOKE_WHITE, 0.5F);
    }

    private void restock() {
        sale = rand.nextInt(2000) + 100;

        if (isBlackFriday()) {
            salePrice = 0.5F;
        } else {
            salePrice = 1.0F - (rand.nextFloat() * 0.25F - rand.nextFloat() * 0.25F);
        }

        int count = itemDefinitions.length;

        for (int i = 0; i < count; i++) {
            shopItems[i] = i;
        }

        for (int i = 0; i < count; i++) {
            int k = rand.nextInt(count);

            int l = shopItems[i];

            shopItems[i] = shopItems[k];

            shopItems[k] = l;
        }

        restockCount++;

        markSyncDirty();
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.rocket, rand.nextInt(5) + 1);
        }
    }

    @Override
    protected void dropEquipment(boolean recentlyHit, int lootingModifier) {
        // The held Sal gun is a display item; 1.2.5 never dropped it.
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!worldObj.isRemote && !dead) {
            Hostiles2Util.particleBurst(this, "largesmoke", 80, 0.06D);
        }
        super.onDeath(cause);
    }

    public boolean getShooting() {
        return shooting;
    }

    private void setShooting(boolean b) {
        if (shooting != b) {
            shooting = b;
            markSyncDirty();
        }
    }

    /** The shuffled shop: indices into {@link #itemDefinitions} / {@link #itemPrices}; the GUI lists the first ten. */
    public int[] getShopItems() {
        return shopItems;
    }

    /** Changes every time Sal restocks. */
    public int getRestockCount() {
        return restockCount;
    }

    public float getSalePrice() {
        return salePrice;
    }

    /** Price in money for shop slot {@code slot} at the current markup. */
    public int getPrice(int slot) {
        return Math.round((float) itemPrices[shopItems[slot]] * getSalePrice());
    }

    /** 1.2.5 rip-off: one diss used up; 1 in 9 a free item, otherwise a Rat Man ambush. Closes the shop. */
    public void ripOff(EntityPlayer player) {
        onShopClosed(player);

        if (getDissedMax() < 1) {
            return;
        }

        setDissedMax(getDissedMax() - 1);

        if (rand.nextInt(Hostiles2Config.salRipOffChance) == 0) {
            playSound("mob.chicken.plop", 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);

            if (Hostiles2Config.salRipOffFromShop) {
                dropItem(itemDefinitions[getShopItems()[rand.nextInt(SHOWN_ITEMS)]], 1);
                return;
            }

            switch (rand.nextInt(15) + 1) {
                case 1:
                    dropItem(CreepsItems.armyGem, 1);
                    break;
                case 2:
                    dropItem(CreepsItems.horseHeadGem, 1);
                    break;
                case 4:
                    dropItem(CreepsItems.shrinkRay, 1);
                    break;
                case 5:
                    dropItem(CreepsItems.extinguisher, 1);
                    break;
                case 6:
                    dropItem(CreepsItems.growRay, 1);
                    break;
                case 7:
                    dropItem(CreepsItems.frisbee, 1);
                    break;
                case 8:
                    dropItem(CreepsItems.lifeGem, 1);
                    break;
                case 9:
                    dropItem(CreepsItems.gun, 1);
                    break;
                case 10:
                    dropItem(CreepsItems.raygun, 1);
                    break;
                case 3:
                default:
                    dropItem(CreepsItems.bandaid, 1);
                    break;
            }

            return;
        }

        int randInt = rand.nextInt(15) + 5;

        double d = -MathHelper.sin((rotationYaw * (float) Math.PI) / 180.0F);

        double d1 = MathHelper.cos((rotationYaw * (float) Math.PI) / 180.0F);

        for (int i = 0; i < randInt; i++) {
            EntityRatMan ratMan = new EntityRatMan(worldObj);

            // 1.2.5 used Sal's Y minus one, which buried the rats before the upward kick; they start at his feet.
            ratMan.setLocationAndAngles((posX + d * 1.0D + (double) rand.nextInt(4)) - 2.0D, posY, (posZ + d1 * 1.0D + (double) rand.nextInt(4)) - 2.0D, rotationYaw, 0.0F);

            ratMan.motionY = 1.0D;

            ratMan.determineBaseTexture();

            ratMan.setInitialHealth();

            worldObj.spawnEntityInWorld(ratMan);

            ratMan.setAttackTarget(player);
        }

        playSound(CreepsSounds.salRatsSound, 1.0F, 1.0F);
    }

    /** 1.2.5 purchase; the shop stays open afterwards. */
    public void buyItem(EntityPlayer player, int slot) {
        if (getDissedMax() < 1 || slot < 0 || slot >= SHOWN_ITEMS || salePrice == 0.0F) {
            return;
        }

        int item = getShopItems()[slot];

        if (InventoryHelper.takeItem(player.inventory, CreepsItems.money, getPrice(slot))) {
            dropItem(itemDefinitions[item], 1);

            playSound(CreepsSounds.salSaleSound, 1.0F, 1.0F);
        } else {
            playSound(CreepsSounds.salNoMoneySound, 1.0F, 1.0F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsSneakySal");

        props.setInteger("Sale", sale);

        props.setFloat("SalePrice", getSalePrice());

        props.setInteger("DissedMax", getDissedMax());

        compound.setTag("MoreCreepsSneakySal", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsSneakySal");

        if (props.hasKey("Sale")) {
            sale = props.getInteger("Sale");
        }

        if (props.hasKey("DissedMax")) {
            setDissedMax(props.getInteger("DissedMax"));
        }

        // 1.2.5 cleared the price on load so the next customer triggers a fresh restock.
        salePrice = 0.0F;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        if (worldObj.isRemote) {
            return super.attackEntityFrom(damageSource, amt);
        }

        Entity attacker = damageSource.getEntity();

        // The shopper can only swing at Sal once the shop screen is closed.
        if (shopper != null && attacker == shopper) {
            shopper = null;
        }

        if (isEntityInvulnerable()) {
            return false;
        }

        if (!super.attackEntityFrom(damageSource, amt)) {
            return false;
        }

        if (attacker instanceof EntityPlayer) {
            setDissedMax(0);
        }

        if (attacker instanceof EntityLivingBase && attacker != this) {
            setAttackTarget((EntityLivingBase) attacker);
        }

        return true;
    }

    public boolean isBlackFriday() {
        return blackFriday;
    }

    private void setBlackFriday(boolean b) {
        if (blackFriday != b) {
            blackFriday = b;
            markSyncDirty();
        }
    }

    public int getDissedMax() {
        return dissedMax;
    }

    public void setDissedMax(int i) {
        if (dissedMax != i) {
            dissedMax = i;
            markSyncDirty();
        }
    }

    @Override
    public float maxShrink() {
        return 0.6F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 6.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        setDissedMax(0);
    }

    /** 1.2.5: shrinking Sal makes him hostile, and half the time he complains that nobody shrinks Sal. */
    @Override
    public void onShrink(EntityShrink source) {
        setDissedMax(0);

        if (rand.nextInt(2) == 0) {
            playSound(CreepsSounds.salNobodyShrinksSound, 0.5F, 1.0F);
        }
    }
}
