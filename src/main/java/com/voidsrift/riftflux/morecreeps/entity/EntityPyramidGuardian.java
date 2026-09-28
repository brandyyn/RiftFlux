package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Guardian sealed inside a generated pyramid. As in 1.2.5 only players can hurt it; killing it earns the Pyramid
 * achievement and opens the tomb.
 */
public class EntityPyramidGuardian extends EntityCreepBase {
    public EntityPyramidGuardian(World world) {
        super(world);

        setSize(0.4F, 0.4F);
        baseSpeed = 0.0D;
        baseHealth = 15.0F;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);

        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIAttackOnCollide(this, 0.4D, true));
        targetTasks.addTask(0, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false, true));
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.pyramidSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.pyramidHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.pyramidDeathSound;
    }

    /** 1.2.5: only players can damage the guardian. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return source.getEntity() instanceof EntityPlayer && super.attackEntityFrom(source, amount);
    }

    /** 1.2.5 guardians never despawned. */
    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!dead && !worldObj.isRemote) {
            if (cause.getEntity() instanceof EntityPlayer) {
                MoreCreepsAchievements.grant((EntityPlayer) cause.getEntity(), MoreCreepsAchievements.pyramid);
            }
            openTomb();
        }

        super.onDeath(cause);
    }

    /**
     * Turns the pyramid's bedrock seal into sandstone and, when the seal was found, carves the passage to the
     * burial chamber and populates it: jack-o'-lanterns and a bed as in 1.2.5, or the 1.12.2 glowstone without a bed
     * ({@link HostilesConfig#pyramidGlowstoneTomb}).
     */
    private void openTomb() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);

        int bedrockCounter = 0;
        int alternate = 1;

        if (posY > 60.0D) {
            for (int i = -4; i < 6; i++) {
                for (int j = -40; j < 40; j++) {
                    for (int q = -40; q < 40; q++) {
                        if (worldObj.getBlock(x + j, y + i, z + q) == Blocks.bedrock) {
                            bedrockCounter++;
                            worldObj.setBlock(x + j, y + i, z + q, Blocks.sandstone);
                        }
                    }
                }
            }
        }

        if (bedrockCounter <= 50) {
            return;
        }

        for (int i = 3; i < 11; i++) {
            for (int j = 9; j < 24; j++) {
                for (int q = 9; q < 25; q++) {
                    worldObj.setBlockToAir(x - j, y + i, z - q);
                }
            }
        }

        worldObj.setBlock(x - 2, y, z - 2, Blocks.sandstone);
        worldObj.setBlockToAir(x - 2, y + 1, z - 1);
        worldObj.setBlockToAir(x - 2, y + 1, z - 2);
        worldObj.setBlockToAir(x - 2, y + 2, z - 1);
        worldObj.setBlockToAir(x - 2, y + 2, z - 2);
        worldObj.setBlock(x - 2, y + 1, z - 3, Blocks.sandstone);
        worldObj.setBlockToAir(x - 2, y + 2, z - 3);
        worldObj.setBlock(x - 2, y + 2, z - 4, Blocks.sandstone);
        worldObj.setBlockToAir(x - 2, y + 3, z - 4);

        for (int i = 2; i < 18; i++) {
            worldObj.setBlockToAir(x - 2, y + 3, z - i);

            alternate *= -1;

            if (alternate > 0) {
                worldObj.setBlock(x - 2, y + 4, z - i, Blocks.torch);
            } else {
                worldObj.setBlockToAir(x - 2, y + 4, z - i);
            }
        }

        for (int i = 2; i < 20; i++) {
            worldObj.setBlockToAir(x - i, y + 3, z - 17);
            worldObj.setBlockToAir(x - i, y + 4, z - 17);
        }

        for (int i = 9; i < 24; i++) {
            alternate *= -1;

            if (alternate > 0) {
                worldObj.setBlock(x - 8, y + 8, z - i, Blocks.torch);
                worldObj.setBlock(x - 24, y + 8, z - i, Blocks.torch);
            }

            worldObj.setBlock(x - i, y + 8, z - 9, Blocks.torch);
            worldObj.setBlock(x - i, y + 8, z - 24, Blocks.torch);
        }

        int count = rand.nextInt(2) + 2;
        for (int i = 0; i < count; i++) {
            EntityEvilCreature evilCreature = new EntityEvilCreature(worldObj);
            evilCreature.setLocationAndAngles(x - 15, y + 8, z - 10 - i, rotationYaw, 0.0F);
            evilCreature.determineBaseTexture();
            evilCreature.setInitialHealth();
            evilCreature.func_110163_bv();
            worldObj.spawnEntityInWorld(evilCreature);
        }

        count = rand.nextInt(7) + 2;
        for (int i = 0; i < count; i++) {
            EntityMummy mummy = new EntityMummy(worldObj);
            mummy.setLocationAndAngles(x - 15, y + 8, z - 13 - i, rotationYaw, 0.0F);
            mummy.determineBaseTexture();
            mummy.setInitialHealth();
            mummy.func_110163_bv();
            worldObj.spawnEntityInWorld(mummy);
        }

        if (HostilesConfig.pyramidGlowstoneTomb) {
            worldObj.setBlock(x - 14, y + 3, z - 15, Blocks.glowstone);
            worldObj.setBlock(x - 16, y + 3, z - 15, Blocks.glowstone);
            return;
        }

        worldObj.setBlock(x - 14, y + 3, z - 15, Blocks.lit_pumpkin);
        worldObj.setBlock(x - 16, y + 3, z - 15, Blocks.lit_pumpkin);
        // Bed facing +Z (direction 0): foot at z - 15, head (flag 8) at z - 14.
        worldObj.setBlock(x - 15, y + 3, z - 15, Blocks.bed, 0, 3);
        worldObj.setBlock(x - 15, y + 3, z - 14, Blocks.bed, 8, 3);
    }

    @Override
    public void onLivingUpdate() {
        motionX = 0.0D;
        motionY = 0.0D;
        motionZ = 0.0D;

        super.onLivingUpdate();
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (!worldObj.isRemote) {
            playSound(CreepsSounds.pyramidCurseSound, getSoundVolume(), getSoundPitch());
        }
        return true;
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/pyramidguardian.png");
    }
}
