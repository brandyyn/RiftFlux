package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

/**
 * Schlump raised from a Big Baby: lives in its owner's house and periodically hands out rewards. The house
 * checks, rewards and timers run on the server; only the age (which grows the model's hair) is synced.
 *
 * <p>The Schlump only remembers the player who placed it ({@link #getOwnerPlayer()}); it is not tamable, so
 * {@link #advertisesOwner()} is false and it never reports an owner through {@code IEntityOwnable}. That was the
 * reported "vanishes but stays in the pet pages" bug: the RiftFlux pet roster tracked the placed Schlump as a pet,
 * but the Schlump's own life cycle removes it without a death (bad house after 200 ticks, water, old age, jarred),
 * which the roster never saw. The removal effects (smoke and death sound) are now sent by the server at those
 * moments only; before, the client played them from {@code setDead()}, so a Schlump that merely left tracking range
 * or an unloaded chunk also looked as if it had died.</p>
 */
public class EntitySchlump extends EntityCreepBaseOwnable {
    /** Age (in 50-tick steps) after which the owner earns the Schlump achievement (1.2.5). */
    private static final int ACHIEVEMENT_AGE = 6000;

    private int age;
    private int ageTimer;
    private boolean placed;
    private int deathTimer;

    public EntitySchlump(World worldIn) {
        super(worldIn);

        baseSpeed = 0.0D;
        baseHealth = (float) rand.nextInt(10) + 10.0F;
        setModelSize(0.4F);
        setSize(width * 0.4F, height * 0.4F);

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("SchlumpAge", age);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        age = tag.getInteger("SchlumpAge");
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/schlump.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (inWater && !worldObj.isRemote) {
            vanish();
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        ignoreFrustumCheck = true;

        if (worldObj.isRemote || isDead) {
            return;
        }

        ageTimer++;

        if (ageTimer > 50) {
            if (getAge() < 22000) {
                setAge(getAge() + 1);
            }

            if (getAge() > 20000) {
                vanish();
                return;
            }

            if (getAge() > ACHIEVEMENT_AGE) {
                EntityPlayer owner = getOwnerPlayer();
                if (owner != null) {
                    MoreCreepsAchievements.grant(owner, MoreCreepsAchievements.schlump);
                }
            }

            if (getModelSize() < 3.5F) {
                setModelSize(getModelSize() + 0.001F);
            }

            ageTimer = 0;

            int i = (getAge() / 100) * 2;
            if (i > 150) {
                i = 150;
            }

            if (getAge() > 200 && rand.nextInt(200 - i) == 0) {
                giveReward();
            }
        }

        if (!placed) {
            placed = true;

            if (!checkHouse()) {
                deathTimer = 200;
            }
        } else if (deathTimer > 0) {
            deathTimer--;

            if (deathTimer == 0) {
                vanish();
            }
        }
    }

    @Override
    protected boolean canDespawn() {
        return getHealth() < 1.0F;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String getLivingSound() {
        if (rand.nextInt(5) == 0) {
            return CreepsSounds.schlumpSound;
        }
        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.schlumpHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.schlumpDeathSound;
    }

    /** Server side: removes the Schlump without a death, with the 1.2.5 smoke and death sound. */
    private void vanish() {
        if (isDead) {
            return;
        }

        String deathSound = getDeathSound();
        if (deathSound != null) {
            playSound(deathSound, getSoundVolume(), getSoundPitch());
        }

        smoke();
        setDead();
    }

    /** 1.2.5 took at least 1 damage from every hit and puffed smoke. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, Math.max(1.0F, amount));
        if (hurt && !worldObj.isRemote) {
            smoke();
        }
        return hurt;
    }

    private boolean checkItems() {
        int count = 0;

        @SuppressWarnings("unchecked")
        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(6.0D, 6.0D, 6.0D));
        for (Entity entity : entities) {
            if (entity instanceof EntityItem) {
                count++;
            }
        }

        return count > 25;
    }

    /** Explosion puffs around the Schlump, sent from the server to nearby clients (1.2.5 {@code smoke()}). */
    public void smoke() {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a("explode", posX, posY + height * 0.5D, posZ, 80,
                    width + 2.0D, height * 0.5D, width + 2.0D, 0.02D);
        }
    }

    /** 1.2.5 reward confetti: a shower of about 200 pieces above the Schlump. */
    private void smallConfetti() {
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.CONFETTI, posX, posY + 8.0D, posZ,
                0.0D, 0.0D, 0.0D, rand.nextInt(99), 1.0F, 190, 4.0F, 0.0F);
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return getHealth() <= 0.0F;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int i) {
        if (age != i) {
            age = i;
            markSyncDirty();
        }
    }

    public boolean getPlaced() {
        return placed;
    }

    private void sendOwnerMessage(EntityPlayer owner, String key) {
        if (owner != null) {
            owner.addChatMessage(new ChatComponentTranslation(key));
        }
    }

    /** Server side: whether the surroundings are a good home, telling the owner what is wrong otherwise. */
    private boolean checkHouse() {
        EntityPlayer owner = getOwnerPlayer();

        @SuppressWarnings("unchecked")
        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(16.0D, 16.0D, 16.0D));
        for (Entity entity : entities) {
            if (entity instanceof EntitySchlump && !entity.isDead) {
                sendOwnerMessage(owner, "entity.morecreeps.schlump.overload");
                playSound(CreepsSounds.schlumpOverloadSound, getSoundVolume(), getSoundPitch());
                return false;
            }
        }

        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);

        if (worldObj.canBlockSeeTheSky(x, y, z)) {
            sendOwnerMessage(owner, "entity.morecreeps.schlump.indoors");
            playSound(CreepsSounds.schlumpIndoorsSound, getSoundVolume(), getSoundPitch());
            return false;
        } else if (worldObj.getBlockLightValue(x, y, z) > 11) {
            // 1.12.2 tested the block's light opacity here; the check is about brightness, as in 1.2.5.
            sendOwnerMessage(owner, "entity.morecreeps.schlump.bright");
            playSound(CreepsSounds.schlumpBrightSound, getSoundVolume(), getSoundPitch());
            return false;
        }

        int baseX = MathHelper.floor_double(posX);
        int baseY = MathHelper.floor_double(posY);
        int baseZ = MathHelper.floor_double(posZ);

        int airBlocks = 0;
        for (int i = -2; i < 2; i++) {
            for (int k = -2; k < 2; k++) {
                for (int q = 0; q < 5; q++) {
                    if (worldObj.isAirBlock(baseX + i, baseY + q, baseZ + k)) {
                        airBlocks++;
                    }
                }
            }
        }

        if (airBlocks < 60) {
            sendOwnerMessage(owner, "entity.morecreeps.schlump.room");
            playSound(CreepsSounds.schlumpRoomSound, getSoundVolume(), getSoundPitch());
            return false;
        }

        int goodness = 0;
        for (int i = -5; i < 5; i++) {
            for (int k = -5; k < 5; k++) {
                for (int q = -5; q < 5; q++) {
                    goodness += getHomeValue(worldObj.getBlock(baseX + i, baseY + q, baseZ + k));
                }
            }
        }

        if (goodness > 275) {
            if (getAge() < 10) {
                sendOwnerMessage(owner, "entity.morecreeps.schlump.great");
                playSound(CreepsSounds.schlumpOkSound, getSoundVolume(), getSoundPitch());
            }
            return true;
        }

        sendOwnerMessage(owner, "entity.morecreeps.schlump.bad");
        playSound(CreepsSounds.schlumpSucksSound, getSoundVolume(), getSoundPitch());
        return false;
    }

    /** 1.2.5 décor values of the blocks around the Schlump. */
    private static int getHomeValue(Block block) {
        if (block == Blocks.wooden_door || block == Blocks.cake || block == Blocks.furnace || block == Blocks.crafting_table) {
            return 10;
        } else if (block == Blocks.iron_door || block == Blocks.bed) {
            return 20;
        } else if (block == Blocks.chest || block == Blocks.bookshelf || block == Blocks.lit_furnace) {
            return 15;
        } else if (block == Blocks.glass || block == Blocks.yellow_flower || block == Blocks.red_flower) {
            return 5;
        } else if (block == Blocks.brick_block || block == Blocks.planks) {
            return 3;
        } else if (block == Blocks.wool || block == Blocks.double_stone_slab || block == Blocks.stone_slab
                || block == Blocks.double_wooden_slab || block == Blocks.wooden_slab) {
            return 2;
        }
        return 0;
    }

    /** Server side. */
    private void giveReward() {
        EntityPlayer owner = getOwnerPlayer();

        if (!checkHouse()) {
            deathTimer = 200;
            return;
        } else if (checkItems()) {
            return;
        }

        playSound(CreepsSounds.schlumpRewardSound, 1.0F, 1.0F);

        smallConfetti();

        if (owner == null) {
            return;
        }

        // 1.2.5 rolled 0..age/100, with 0 falling to the default reward. 1.12.2 rolled nextInt(age/100) + 1,
        // which threw below age 100 and made the default case unreachable.
        int roll = rand.nextInt(getAge() / 100 + 1);
        if (roll > 42) {
            roll = 42;
        }

        EntityItem entityItem = entityDropItem(getReward(roll), 1.0F);

        if (entityItem != null) {
            double d = -MathHelper.sin((rotationYaw * (float) Math.PI) / 180.0F);
            double d1 = MathHelper.cos((rotationYaw * (float) Math.PI) / 180.0F);

            // Delivered next to the owner; 1.12.2 wrote the owner's Z into posY and never set Z.
            entityItem.setPosition(owner.posX + d * 0.5D, entityItem.posY, owner.posZ + d1 * 0.5D);
            entityItem.motionX += (rand.nextFloat() - rand.nextFloat()) * 0.15F;
            entityItem.motionZ += (rand.nextFloat() - rand.nextFloat()) * 0.15F;
        }
    }

    /** The 1.2.5 42-entry reward table (0 and anything unlisted is the default few dollars). */
    private ItemStack getReward(int roll) {
        switch (roll) {
            case 1:
            case 18:
                return new ItemStack(CreepsItems.lolly, rand.nextInt(2) + 1);
            case 2:
            case 3:
            case 4:
            case 5:
                return new ItemStack(Items.wheat, 1);
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
                return new ItemStack(CreepsItems.bandaid, 1);
            case 11:
            case 12:
            case 13:
            case 14:
                return new ItemStack(Items.bread, 1);
            case 15:
            case 16:
            case 17:
                return new ItemStack(CreepsItems.money, rand.nextInt(4) + 1);
            case 19:
            case 20:
                return new ItemStack(Items.apple, 1);
            case 21:
            case 25:
            case 26:
                return new ItemStack(Items.porkchop, 1);
            case 22:
            case 23:
                return new ItemStack(Items.coal, 1);
            case 24:
                return new ItemStack(Items.wheat_seeds, 1);
            case 27:
                return new ItemStack(Items.iron_ingot, 1);
            case 28:
                return new ItemStack(Items.fish, 1);
            case 29:
                return new ItemStack(CreepsItems.evilEgg, rand.nextInt(5) + 1);
            case 30:
                return new ItemStack(Items.cooked_fished, 1);
            case 31:
                return new ItemStack(CreepsItems.gun, 1);
            case 32:
                return new ItemStack(CreepsItems.extinguisher, rand.nextInt(2) + 1);
            case 33:
                return new ItemStack(CreepsItems.rocket, 1);
            case 34:
                return new ItemStack(CreepsItems.atom, rand.nextInt(7) + 1);
            case 35:
            case 37:
                return new ItemStack(CreepsItems.armyGem, 1);
            case 36:
                return new ItemStack(CreepsItems.money, rand.nextInt(24) + 1);
            case 38:
                return new ItemStack(CreepsItems.horseHeadGem, 1);
            case 39:
                return new ItemStack(Items.gold_ingot, 1);
            case 40:
                return new ItemStack(Items.diamond, 1);
            case 41:
                return new ItemStack(CreepsItems.raygun, 1);
            case 42:
                return new ItemStack(CreepsItems.money, rand.nextInt(49) + 1);
            default:
                return new ItemStack(CreepsItems.money, rand.nextInt(3) + 1);
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (itemStack != null && itemStack.getItem() == CreepsItems.babyJarEmpty) {
            if (!worldObj.isRemote) {
                if (getModelSize() > 0.5F) {
                    player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.schlump.big"));
                    playSound(CreepsSounds.schlumpBigSound, getSoundVolume(), getSoundPitch());
                } else {
                    vanish();
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(CreepsItems.babyJarFull));
                }
            }
            return true;
        }

        return super.interact(player);
    }

    @Override
    public void onDeath(DamageSource cause) {
        // The client also runs onDeath from the death status packet; rewards and house messages are server-side.
        if (!worldObj.isRemote && !dead) {
            giveReward();
        }

        super.onDeath(cause);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsSchlump");
        props.setInteger("Age", getAge());
        props.setInteger("DeathTimer", deathTimer);
        compound.setTag("MoreCreepsSchlump", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsSchlump");

        if (props.hasKey("Age")) {
            setAge(props.getInteger("Age"));
        }

        if (props.hasKey("DeathTimer")) {
            deathTimer = props.getInteger("DeathTimer");
        }
    }
}
