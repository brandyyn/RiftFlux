package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * The achievement Trophy. 1.2.5: it throws heavy confetti for 40-70 ticks and must be smashed (1 health) within 80
 * ticks for 10-34 money, after which it vanishes empty-handed. With {@link PetsConfig#TROPHY_AUTO_PAYOUT} it behaves
 * like 1.12.2 instead: invulnerable, paying out on its own after 75 ticks.
 */
public class EntityTrophy extends EntityCreepBase {
    /** 1.12.2 auto-payout delay. */
    private static final int defaultLifetime = 75;
    /** 1.2.5 smashing window. */
    private static final int smashLifetime = 80;

    /** Confetti ticks left; set on the server, sent with the spawn data, then counted down on both sides. */
    private int partyTime;

    /** Server-only ticks until the trophy vanishes (1.2.5) or pops into money (auto payout). */
    private int trophyLifespan = PetsConfig.TROPHY_AUTO_PAYOUT ? defaultLifetime : smashLifetime;

    /** Spin angle, advanced identically on both sides every tick. */
    private float rotationDegrees;

    public EntityTrophy(World world) {
        super(world);

        partyTime = rand.nextInt(30) + 40;

        setModelSize(1.5F);

        experienceValue = 0;

        baseHealth = 1.0F;

        baseSpeed = 0.0D;

        setSize(1.0F, 5.0F);

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("PartyTime", partyTime);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        partyTime = tag.getInteger("PartyTime");
    }

    /** Only the 1.12.2 auto-payout trophy is invulnerable ({@code setEntityInvulnerable(true)}). */
    @Override
    public boolean isEntityInvulnerable() {
        return PetsConfig.TROPHY_AUTO_PAYOUT;
    }

    /** 1.2.5: any hit smashes the trophy. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return super.attackEntityFrom(source, Math.max(amount, getMaxHealth()));
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.trophySmashSound;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/trophy.png");
    }

    /** Deliberately skips the living update (as 1.12.2 did): the trophy only spins, throws confetti and expires. */
    @Override
    public void onLivingUpdate() {
        float rotationCurr = rotationDegrees;
        if (rotationCurr < 360.0F) {
            rotationDegrees = rotationCurr + 9.0F;
        } else {
            rotationDegrees = rotationCurr - 351.0F;
        }

        rotationYawHead = rotationCurr;
        renderYawOffset = rotationCurr;
        setRotation(rotationCurr, 0.0F);

        motionX = 0.0D;
        motionZ = 0.0D;
        if (motionY > 0.0D) {
            motionY = 0.0D;
        }

        if (partyTime > 1) {
            partyTime--;
            if (worldObj.isRemote) {
                spawnConfetti();
            }
        }

        if (worldObj.isRemote || getHealth() <= 0.0F) {
            return;
        }

        if (trophyLifespan > 0) {
            trophyLifespan--;

            if (trophyLifespan < 1) {
                setDead();

                if (PetsConfig.TROPHY_AUTO_PAYOUT) {
                    dropMoney();
                }
            }
        }
    }

    private void dropMoney() {
        int amt = rand.nextInt(25) + 10;
        for (int i = 0; i < amt; i++) {
            dropItem(CreepsItems.money, 1);
        }
    }

    /** 1.2.5 smash reward: 10-34 money. */
    @Override
    protected void dropItemsOnDeath() {
        dropMoney();
    }

    /**
     * Client only (runs on every client from the synced party time, so no packets). 1.2.5 threw 90 confetti bits a
     * tick, 4-7 blocks above the trophy and up to 8 blocks around it, each with its own random item sprite.
     */
    private void spawnConfetti() {
        for (int i = 0; i < 90; ++i) {
            double x = posX + (rand.nextFloat() * 8.0F - rand.nextFloat() * 8.0F);
            double y = posY + rand.nextInt(4) + 4.0D;
            double z = posZ + (rand.nextFloat() * 8.0F - rand.nextFloat() * 8.0F);
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.CONFETTI, x, y, z,
                    rand.nextGaussian() * 0.06D, 0.1D, rand.nextGaussian() * 0.06D, rand.nextInt(99), 1.0F);
        }
    }


    public void positionCorrectlyAround(EntityPlayer player) {
        World world = player.worldObj;

        Vec3 look = player.getLook(1.0F);

        int result = -1;
        int yChange = 0;

        // At most TrophyDistance blocks ahead (1.2.5: three); 1.12.2 searched ten, which often put it far away.
        for (int i = 1; i <= PetsConfig.TROPHY_DISTANCE; ++i) {
            int x = MathHelper.floor_double(player.posX + look.xCoord * i);
            int y = (int) player.posY;
            int z = MathHelper.floor_double(player.posZ + look.zCoord * i);

            // 1.12.2 BlockPos(xv, yv +/- n, zv) with yv = 0.01 + (int) posY floors to (int) posY +/- n.
            if (!world.blockExists(x, y + 1, z) || !world.blockExists(x, y - 1, z)
                    || !world.blockExists(x, y - 2, z) || !world.blockExists(x, y + 2, z)) {
                break;
            }

            if (!world.isAirBlock(x, y + 1, z)) {
                break;
            }

            if (world.isAirBlock(x, y, z)) {
                if (world.isAirBlock(x, y - 1, z)) {
                    if (world.isAirBlock(x, y - 2, z)) {
                        break;
                    }

                    yChange = -1;
                    result = i;
                    continue;
                } else {
                    yChange = 0;
                    result = i;
                    continue;
                }
            } else if (world.isAirBlock(x, y + 2, z)) {
                yChange = 1;
                result = i;
                continue;
            }

            break;
        }

        if (result == -1) {
            setPosition(player.posX, player.posY, player.posZ);
        } else {
            setPosition(player.posX + look.xCoord * result,
                    0.001D + ((int) player.posY) + yChange,
                    player.posZ + look.zCoord * result);
        }
    }
}
