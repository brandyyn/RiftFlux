package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * The raise is simulated on both sides like 1.12.2: a player victim's motion only takes effect on that
 * player's client, and the smoke particles are client-side. The victim, raise level and raise start are
 * synced when the server sets them; the raise counter then advances locally on both sides. Ritual timing
 * and block clearing are server-only.
 */
public class EntityPreacher extends EntityCreepBase implements IMob {
    private static final String[] TEXTURES = {
            "textures/entity/preacher0.png",
            "textures/entity/preacher1.png",
            "textures/entity/preacher2.png"
    };

    /** Search radius for a ritual sheep or pig; 1.12.2 scanned every loaded entity in the world. */
    private static final double RITUAL_SEARCH_RADIUS = 32.0D;

    private int raise;
    private int raiseLevel;
    private boolean hasVictim;
    private int victimId = -1;

    // Server-only.
    private boolean ritual;
    private int waitTime;

    public EntityPreacher(World world) {
        super(world);

        waitTime = rand.nextInt(500) + 500;

        creatureType = EnumCreatureType.monster;

        baseHealth = rand.nextInt(50) + 25.0F;

        baseSpeed = 0.35D;

        baseAttackDamage = 5.0D;

        experienceValue = 15;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("Raise", raise);
        tag.setInteger("RaiseLevel", raiseLevel);
        tag.setBoolean("HasVictim", hasVictim);
        tag.setInteger("VictimId", victimId);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        raise = tag.getInteger("Raise");
        raiseLevel = tag.getInteger("RaiseLevel");
        hasVictim = tag.getBoolean("HasVictim");
        victimId = tag.getInteger("VictimId");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
    }

    @Override
    protected void updateTexture() {
        setTexture(TEXTURES[rand.nextInt(TEXTURES.length)]);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        // The flickering texture is purely visual, so it is rolled on the client instead of re-synced every few ticks.
        if (worldObj.isRemote && rand.nextInt(4) == 0) {
            updateTexture();
        }

        if (handleLavaMovement()) {
            if (!worldObj.isRemote && rand.nextInt(25) == 0) {
                playSound(CreepsSounds.preacherBurnSound, getSoundVolume(), getSoundPitch());
            }

            setOnFireFromLava();

            // 1.2.5: lava is the one thing that wears a Preacher down, 1 health per tick.
            if (!worldObj.isRemote && getHealth() > 0.0F) {
                applyPreacherDamage(DamageSource.lava, 1.0F);
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        boolean server = !worldObj.isRemote;

        if (server && (inWater || isEntityInsideOpaqueBlock())) {
            int x = MathHelper.floor_double(posX);
            // 1.2.5 cleared the block two above his feet to climb out.
            int y = MathHelper.floor_double(boundingBox.minY) + 2;
            int z = MathHelper.floor_double(posZ);

            if (GriefingConfig.preacherBreaksBlocks && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") && !worldObj.isAirBlock(x, y, z)) {
                worldObj.func_147480_a(x, y, z, true);

                motionY += 0.5D;
            }
        }

        Entity victim = getVictim();

        if (getHasVictim() && victim != null) {
            motionX = 0.0D;

            motionY = 0.0D;

            motionZ = 0.0D;

            raise++;

            if (raise > getRaiseLevel()) {
                setHasVictim(false);

                ritual = false;

                victim.motionY = -0.80000001192092896D;

                setRaise(0);

                waitTime = rand.nextInt(500) + 500;
            } else {
                if (server && victim instanceof EntityPlayer) {
                    // 1.12.2 cleared the block two above the preacher; the victim's head room is what matters.
                    int x = MathHelper.floor_double(victim.posX);
                    int y = MathHelper.floor_double(victim.boundingBox.minY + 2.0D);
                    int z = MathHelper.floor_double(victim.posZ);

                    if (GriefingConfig.preacherBreaksBlocks && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") && !worldObj.isAirBlock(x, y, z)) {
                        worldObj.func_147480_a(x, y, z, true);
                    }
                }

                victim.motionY = 0.20000000298023224D;

                waitTime = 1000;

                if (!server) {
                    smokeVictim(victim);

                    smoke();
                }

                if (rand.nextInt(10) == 0) {
                    victim.motionX = rand.nextFloat() * 0.85F - 0.5F;
                } else if (rand.nextInt(10) == 0) {
                    victim.motionZ = rand.nextFloat() * 0.8F - 0.5F;
                }
            }
        }

        if (!server) {
            return;
        }

        if (getHasVictim() && victim == null) {
            setHasVictim(false);
        }

        // 1.12.2 tested "victim == null", so a surviving earlier victim blocked every later ritual; 1.2.5 tested the flag.
        if (ritual && !getHasVictim()) {
            List<?> animals = worldObj.getEntitiesWithinAABB(EntityAnimal.class,
                    boundingBox.expand(RITUAL_SEARCH_RADIUS, RITUAL_SEARCH_RADIUS, RITUAL_SEARCH_RADIUS));

            for (Object object : animals) {
                if (object instanceof EntitySheep || object instanceof EntityPig) {
                    Entity entity = (Entity) object;

                    setHasVictim(true);

                    setVictim(entity);

                    setRaiseLevel(rand.nextInt(50) + 50);

                    playSound(CreepsSounds.preacherRaiseSound, getSoundVolume(), getSoundPitch());

                    break;
                }
            }

            if (!getHasVictim()) {
                ritual = false;
            }
        } else if (rand.nextInt(2) == 0) {
            waitTime--;

            if (waitTime < 1) {
                ritual = true;

                waitTime = 1000;
            }
        }
    }

    public int getRaise() {
        return raise;
    }

    private void setRaise(int i) {
        if (raise != i) {
            raise = i;
            markSyncDirty();
        }
    }

    public int getRaiseLevel() {
        return raiseLevel;
    }

    private void setRaiseLevel(int i) {
        if (raiseLevel != i) {
            raiseLevel = i;
            markSyncDirty();
        }
    }

    public boolean getRitual() {
        return ritual;
    }

    public int getWaitTime() {
        return waitTime;
    }

    public boolean getHasVictim() {
        return hasVictim;
    }

    private void setHasVictim(boolean b) {
        if (hasVictim != b) {
            hasVictim = b;
            markSyncDirty();
        }
    }

    public Entity getVictim() {
        if (victimId < 0) {
            return null;
        }

        return worldObj.getEntityByID(victimId);
    }

    private void setVictim(Entity entity) {
        int id = entity.getEntityId();

        if (victimId != id) {
            victimId = id;
            markSyncDirty();
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.preacherSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.preacherHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.preacherDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(50) == 0) {
            dropItem(Items.diamond, rand.nextInt(2) + 1);
        }

        if (rand.nextInt(50) == 0) {
            entityDropItem(new ItemStack(Items.dye, 1, 4), 1.0F);
        }

        if (rand.nextInt(50) == 0) {
            entityDropItem(new ItemStack(Items.dye, 1, 3), 1.0F);
        }

        if (rand.nextInt(50) == 0) {
            entityDropItem(new ItemStack(Items.dye, 1, 1), 1.0F);
        }

        if (rand.nextInt(2) == 0) {
            dropItem(Items.gold_ingot, rand.nextInt(5) + 2);
        } else {
            dropItem(Items.book, 1);

            dropItem(Items.apple, 1);
        }
    }

    @Override
    public void knockBack(Entity entity, float strength, double xRatio, double zRatio) {
        motionX *= 1.5D;

        motionZ *= 1.5D;

        motionY += 0.5D;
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

    private void smokeVictim(Entity entity) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                double d = rand.nextGaussian() * 0.02D;
                double d1 = rand.nextGaussian() * 0.02D;
                double d2 = rand.nextGaussian() * 0.02D;
                worldObj.spawnParticle("explode", (entity.posX + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, (entity.posY + (double) (rand.nextFloat() * height) + (double) i) - 2D, (entity.posZ + (double) (rand.nextFloat() * width * 2.0F)) - (double) width, d, d1, d2);
            }
        }
    }

    /**
     * 1.2.5 damage model: a Preacher never takes normal damage. Each hit by a creature or player instead costs him
     * {@code nextInt(damage) - 1} health (so weak hits can even heal him; projectiles count as 2) and turns the
     * attacker into his next levitation victim. While he is raising a victim, hits only cost 1 health and fling the
     * attacker. Only lava (1 health per tick) and the void hurt him otherwise.
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (worldObj.isRemote) {
            return false;
        }

        if (source == DamageSource.outOfWorld || source.canHarmInCreative()) {
            return super.attackEntityFrom(source, amount);
        }

        if (isEntityInvulnerable() || isDead || getHealth() <= 0.0F) {
            return false;
        }

        Entity attacker = source.getEntity();
        Entity immediate = source.getSourceOfDamage();

        if (attacker == null) {
            return false;
        }

        if (!handleLavaMovement()) {
            playSound(CreepsSounds.preacherHurtSound, 1.0F, 1.0F);
        }

        if (attacker instanceof EntityPlayer) {
            recentlyHit = 100;
            attackingPlayer = (EntityPlayer) attacker;
        }

        boolean rocket = immediate instanceof EntityRocket;

        if (getHasVictim() && !rocket) {
            applyPreacherDamage(source, 1.0F);

            attacker.motionX += rand.nextFloat() * 1.98F;
            attacker.motionY += rand.nextFloat() * 1.98F;
            attacker.motionZ += rand.nextFloat() * 1.98F;
            // Server-side motion only reaches a player's client when flagged.
            attacker.velocityChanged = true;

            return true;
        }

        Entity victim = attacker;

        if (rocket) {
            // 1.2.5: a rocket hit makes the closest player (the rider who fired it) the victim.
            EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 30.0D);
            if (player != null) {
                player.mountEntity(null);
                victim = player;
            }
        }

        int damage = Math.max(1, (int) amount);
        if (immediate instanceof EntityGooDonut || rocket || immediate instanceof EntityRay) {
            damage = 2;
        }
        applyPreacherDamage(source, rand.nextInt(damage) - 1);

        if (isDead || getHealth() <= 0.0F) {
            return true;
        }

        setRaise(1);

        waitTime = 0;

        Hostiles2Util.smokeBurst(this);

        setHasVictim(true);

        setVictim(victim);

        victim.motionX = 0.0D;
        victim.motionY = 0.0D;
        victim.motionZ = 0.0D;
        victim.velocityChanged = true;

        setRaiseLevel(rand.nextInt(50) + 50);

        playSound(CreepsSounds.preacherRaiseSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);

        return true;
    }

    /** Removes (or, when negative, restores) health directly, dying through the normal death path. */
    private void applyPreacherDamage(DamageSource source, float amount) {
        float health = Math.min(getMaxHealth(), getHealth() - amount);
        setHealth(health);
        if (health <= 0.0F) {
            onDeath(source);
        }
    }

    /** 1.2.5: surface spawns in light above 10, never on sand or player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return worldObj.getBlock(x, y - 1, z) != Blocks.sand && Hostiles2Util.canSpawnOnSurface(this, 10);
    }
}
