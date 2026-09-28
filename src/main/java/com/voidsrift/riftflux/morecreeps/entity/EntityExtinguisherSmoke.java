package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.CreepsSide;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Fire extinguisher foam. Movement, knockback and extinguishing run on both sides as in 1.12.2 (so the local
 * player is pushed immediately); block conversion, damage and sounds are server-side, and the foam particles
 * are drawn on the client through {@link CreepsSide#foam(EntityExtinguisherSmoke)}.
 */
public class EntityExtinguisherSmoke extends EntityThrowable {
    public int DECAY;
    protected double initialVelocity;
    private int xTile;
    private int yTile;
    private int zTile;
    private Entity user;
    private int groundTicks;
    private double damage;

    public EntityExtinguisherSmoke(World world) {
        super(world);
        initialVelocity = 0.5D;
        xTile = -1;
        yTile = -1;
        zTile = -1;
        damage = 5.0D;
    }

    public EntityExtinguisherSmoke(World world, Entity entity) {
        this(world);
        DECAY = 35;
        setSize(0.25F, 0.25F);
        user = entity;
        isImmuneToFire = true;
        setRotation(entity.rotationYaw, 0.0F);
        double d = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180F);
        double d1 = (-MathHelper.sin(entity.rotationPitch * (float) Math.PI) / 90F);
        double d2 = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180F);
        motionX = 0.49999999999999996D * d * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        motionY = -0.60000000000000004D * (double) MathHelper.sin((entity.rotationPitch / 180F) * (float) Math.PI);
        motionZ = 0.49999999999999996D * d2 * (double) MathHelper.cos((entity.rotationPitch / 180F) * (float) Math.PI);
        setPosition(entity.posX + d * 0.40000000000000004D, entity.posY + 1.5D + d1 * 0.40000000000000004D, entity.posZ + d2 * 0.40000000000000004D);
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        rotationYaw = entity.rotationYaw;
        rotationPitch = entity.rotationPitch;
    }

    private void extinguishEntities(List<Entity> entities) {
        for (Entity entity : entities) {
            entity.extinguish();
        }
    }

    private void playBlockSound(String sound, float volume, float pitch) {
        worldObj.playSoundEffect(posX, posY, posZ, sound, volume, pitch);
    }

    /**
     * Puts out fire and cools lava/water within {@code radius}. Server side. 1.12.2 compared localized block
     * names every tick; block identity and material give the same matches (both still and flowing liquids).
     */
    private void extinguishBlocks(int xtile, int ytile, int ztile, int radius) {
        int killChance = rand.nextInt(101);

        for (int cX = xtile - radius; cX <= xtile + radius; cX++) {
            for (int cY = ytile - radius; cY <= ytile + radius; cY++) {
                for (int cZ = ztile - radius; cZ <= ztile + radius; cZ++) {
                    int obsidianChance = rand.nextInt(6901);
                    int iceChance = rand.nextInt(4201);

                    Block block = worldObj.getBlock(cX, cY, cZ);

                    if (block == Blocks.fire) {
                        worldObj.setBlockToAir(cX, cY, cZ);
                        if (killChance < 50) {
                            killChance++;
                        } else {
                            playBlockSound("random.fizz", 0.5F, (0.05F + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.02F) * 0.5F);
                            setDead();
                            return;
                        }
                    }

                    // Cooling lava and freezing water are 1.12.2 extras; 1.2.5 foam only put out fire.
                    if (!ItemsConfig.EXTINGUISHER_EXTRAS) {
                        continue;
                    }

                    Material material = block.getMaterial();

                    if (material == Material.lava) {
                        Block cooled = null;
                        float pitchBase = 0.0F;
                        float volume = 0.5F;

                        if (125 <= obsidianChance && 420 >= obsidianChance) {
                            cooled = Blocks.obsidian;
                            pitchBase = 0.5F;
                            volume = 0.75F;
                        } else if (10 > obsidianChance || 6490 < obsidianChance) {
                            cooled = Blocks.cobblestone;
                            pitchBase = 2.0F;
                        } else if (20 > obsidianChance || 6380 < obsidianChance) {
                            cooled = Blocks.stone;
                            pitchBase = 3.0F;
                        }

                        if (cooled != null) {
                            worldObj.setBlock(cX, cY, cZ, cooled);
                            playBlockSound("random.fizz", volume, (pitchBase + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.2F) * 0.7F);
                            setDead();
                            return;
                        }
                    }

                    if (material == Material.water && iceChance == 69) {
                        worldObj.setBlock(cX, cY, cZ, Blocks.ice);
                        playBlockSound(Block.soundTypeGlass.func_150496_b(), 1.0F, (10.0F + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.2F) * 0.7F);
                        setDead();
                        return;
                    }
                }
            }
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        xTile = MathHelper.floor_double(posX);
        yTile = MathHelper.floor_double(posY);
        zTile = MathHelper.floor_double(posZ);
        // 1.12.2 stored posX / 1.5 here, which is meaningless as a previous position.
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        moveEntity(motionX, motionY, motionZ);

        CreepsSide.foam(this);

        Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
        Vec3 end = Vec3.createVectorHelper(posX + 10, posY + 10, posZ + 10);
        List<Entity> foundEntities = findEntitiesOnPath(start, end);
        MovingObjectPosition blockHit = worldObj.func_147447_a(Vec3.createVectorHelper(posX, posY, posZ),
                Vec3.createVectorHelper(posX + 10, posY + 10, posZ + 10), false, true, false);
        extinguishEntities(foundEntities);

        if (onGround) {
            if (groundTicks > DECAY) {
                setDead();
                if (!worldObj.isRemote) {
                    playBlockSound(Block.soundTypeSnow.func_150496_b(), 0.5F, (0.025F + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.02F) * 0.01F);
                }
            }
            groundTicks++;
            motionX /= 2.0D;
            motionZ /= 2.0D;
        }

        if (blockHit != null) {
            end = Vec3.createVectorHelper(blockHit.hitVec.xCoord, blockHit.hitVec.yCoord, blockHit.hitVec.zCoord);
        }

        for (Entity entityInPath : findEntitiesOnPath(start, end)) {
            if (entityInPath != user) {
                onHit(entityInPath);
            }
        }

        if (!worldObj.isRemote && !isDead) {
            extinguishBlocks(xTile, yTile, zTile, 2);
        }
    }

    protected List<Entity> findEntitiesOnPath(Vec3 start, Vec3 end) {
        List<Entity> entities = new ArrayList<Entity>();
        if (onGround) {
            return entities;
        }

        @SuppressWarnings("unchecked")
        List<EntityLivingBase> candidates = worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                boundingBox.addCoord(motionX * 10, motionY * 10, motionZ * 10).expand(1.0D, 1.0D, 1.0D));
        for (EntityLivingBase candidate : candidates) {
            if (!candidate.isEntityAlive() || !candidate.canBeCollidedWith()) {
                continue;
            }
            AxisAlignedBB box = candidate.boundingBox.expand(0.60000001192092896D, 0.60000001192092896D, 0.60000001192092896D);
            if (box.calculateIntercept(start, end) != null) {
                entities.add(candidate);
            }
        }
        return entities;
    }

    protected void onHit(Entity entity) {
        float speed = MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ);
        float horizontalSpeed = MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ);
        int amount = MathHelper.ceiling_double_int((double) speed * damage);

        if (entity instanceof EntityLivingBase) {
            entity.addVelocity(motionX * 0.3D * 0.6000000238418579D / (double) horizontalSpeed, 0.15D,
                    motionZ * 0.3D * 0.6000000238418579D / (double) horizontalSpeed);
        }
        entity.extinguish();

        // Hurting fire-immune creatures is a 1.12.2 extra; 1.2.5 foam dealt no damage.
        if (worldObj.isRemote || !ItemsConfig.EXTINGUISHER_EXTRAS || !entity.isImmuneToFire()) {
            return;
        }

        DamageSource damageSource = DamageSource.causeThrownDamage(this, user);
        if (entity.attackEntityFrom(damageSource, (float) amount) && entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;
            if (entity.isBurning() || living.handleLavaMovement()) {
                int armorFactor = living.getTotalArmorValue();
                damage = (armorFactor / 2.0D) + (damage * 2.0D);
                playBlockSound("game.hostile.swim.splash", 1.75F, (0.001F + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.02F) * 0.002F);
            }
            if (living.isInWater()) {
                damage = (living.getMaxHealth() / 4.0D) + (damage * 2.5D);
                playBlockSound("random.splash", 1.75F, (0.001F + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.02F) * 0.002F);
            } else {
                playBlockSound("random.fizz", 1.75F, (0.001F + (worldObj.rand.nextFloat() - worldObj.rand.nextFloat()) * 0.02F) * 0.002F);
            }

            if (user != null && living != user && living instanceof EntityPlayer && user instanceof EntityPlayerMP) {
                ((EntityPlayerMP) user).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
            }
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition result) {
    }
}
