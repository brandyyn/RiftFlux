package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.stats.Achievement;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/** Interaction, skill, mount and spawn code shared by the More Creeps pets (duplicated per class in 1.12.2 and 1.2.5). */
final class CreepsPetHelper {
    /** 1.2.5 ground movement factor ({@code landMovementFactor}) used by every old-AI creature and ridden mount. */
    private static final double LEGACY_LAND_MOVEMENT = 0.1D;

    private CreepsPetHelper() {
    }

    /** Armor tier given by an armor piece: 1 leather, 2 gold, 3 iron, 4 diamond, 0 for anything else. */
    static int getArmorLevelForItem(Item item) {
        if (item == Items.leather_boots || item == Items.leather_chestplate || item == Items.leather_helmet || item == Items.leather_leggings) {
            return 1;
        }
        if (item == Items.golden_boots || item == Items.golden_chestplate || item == Items.golden_helmet || item == Items.golden_leggings) {
            return 2;
        }
        if (item == Items.iron_boots || item == Items.iron_chestplate || item == Items.iron_helmet || item == Items.iron_leggings) {
            return 3;
        }
        if (item == Items.diamond_boots || item == Items.diamond_chestplate || item == Items.diamond_helmet || item == Items.diamond_leggings) {
            return 4;
        }
        return 0;
    }

    /** The helmet 1.2.5 handed back when the same armor tier was used again to take the armor off. */
    static Item getReturnedArmorItem(int armorLevel) {
        switch (armorLevel) {
            case 1:
                return Items.leather_helmet;
            case 2:
                return Items.golden_helmet;
            case 3:
                return Items.iron_helmet;
            case 4:
                return Items.diamond_helmet;
            default:
                return null;
        }
    }

    /**
     * 1.2.5 armor handling shared by the Guinea Pig and the Hotdog. Server side. Using the tier the pet already wears
     * takes the armor off and drops that tier's helmet (the item is kept); any other tier is put on for one item and
     * heals the pet fully. Returns true when the item must be consumed.
     */
    static boolean applyArmorItem(EntityCreepBaseOwnable pet, int armorLevel) {
        Random rand = pet.getRNG();
        if (pet.getArmor() == armorLevel) {
            pet.setArmor(0);
            if (pet.getHealth() > pet.getMaxHealth()) {
                pet.setHealth(pet.getMaxHealth());
            }
            Item returned = getReturnedArmorItem(armorLevel);
            if (returned != null) {
                pet.dropItem(returned, 1);
            }
            pet.playSound("random.pop", 1.0F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            return false;
        }

        pet.setArmor(armorLevel);
        pet.setHealth(pet.getMaxHealth());
        pet.playSound(CreepsSounds.guineaPigArmorSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        return true;
    }

    /** Option ChanceTaming: rolls whether this food tames the creature (server side). */
    static boolean rollTaming(EntityLivingBase creature) {
        return creature.getRNG().nextInt(PetsConfig.TAMING_CHANCE) == 0;
    }

    /** Option ChanceTaming: the hint shown for an empty hand, e.g. "Rocket Giraffe likes Cookies" (server side). */
    static void sendLikesHint(EntityPlayer player, Entity creature, Item food) {
        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.likes", creature.getCommandSenderName(),
                new ChatComponentTranslation(food.getUnlocalizedName() + ".name")));
    }

    /** Taming feedback both sides see: hearts on success, smoke otherwise (like wolves). Server side. */
    static void showTamingResult(EntityLivingBase creature, boolean tamed) {
        creature.worldObj.setEntityState(creature, tamed ? (byte) 7 : (byte) 6);
    }

    /** Server side: advances the wander state 0 -> 1 -> 2 -> 0 and tells the owner. */
    static void cycleWanderState(EntityCreepBase creep, EntityPlayer player) {
        switch (creep.getWanderState()) {
            case 0:
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.wanderstate.1", creep.getCommandSenderName()));
                creep.setWanderState(1);
                break;
            case 1:
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.wanderstate.2", creep.getCommandSenderName()));
                creep.setWanderState(2);
                break;
            case 2:
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.wanderstate.0", creep.getCommandSenderName()));
                creep.setWanderState(0);
                break;
            default:
                break;
        }
    }

    /**
     * The egg "launch": the creature flies along the player's look vector trailing smoke, then explodes. Movement runs
     * on both sides; smoke only on the client; the explosion and death on the server. 1.2.5 left a tombstone for a
     * tamed pet (1.12.2 called {@code setDead} and lost the pet), so the server runs the regular death, which buries a
     * tamed pet and lets the pet roster forget it, and then removes the body at once.
     */
    static void launchAndExplode(EntityCreepBase creep, EntityPlayer player) {
        World world = creep.worldObj;
        Random rand = creep.getRNG();

        creep.playSound("game.tnt.primed", 1.0F, 0.5F);

        creep.setLocationAndAngles(player.posX, player.posY + (double) player.getEyeHeight(), player.posZ,
                player.rotationYaw, player.rotationPitch);

        creep.motionX = -MathHelper.sin((creep.rotationYaw / 180F) * (float) Math.PI) * MathHelper.cos((creep.rotationPitch / 180F) * (float) Math.PI);
        creep.motionZ = MathHelper.cos((creep.rotationYaw / 180F) * (float) Math.PI) * MathHelper.cos((creep.rotationPitch / 180F) * (float) Math.PI);

        double dx = creep.motionX / 100.0D;
        double dz = creep.motionZ / 100.0D;

        for (int i = 0; i < 2000; i++) {
            creep.moveEntity(dx, 0.0D, dz);

            if (world.isRemote) {
                world.spawnParticle("explode",
                        (creep.posX + (double) (rand.nextFloat() * creep.width * 2.0F)) - (double) creep.width,
                        creep.posY + (double) (rand.nextFloat() * creep.height),
                        (creep.posZ + (double) (rand.nextFloat() * creep.width * 2.0F)) - (double) creep.width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            }
        }

        if (!world.isRemote) {
            world.createExplosion(null, creep.posX, creep.posY, creep.posZ, 1.1F, true);
            if (creep.isEntityAlive()) {
                creep.setHealth(0.0F);
                creep.onDeath(DamageSource.generic);
            }
            creep.setDead();
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Skills (1.2.5 CREEPSEntityHotdog / CREEPSEntityPony, shared by every pet that trains them)
    // ------------------------------------------------------------------------------------------------

    /**
     * 1.2.5 DEFENSE skill: a {@code skill * 10}% chance to shrug off one point of damage (two at skill 5) with a
     * "whoosh". Damage never drops below one point.
     */
    static float applyDefenseSkill(EntityCreepBaseOwnable pet, float amount) {
        int skill = pet.getSkillDefend();
        if (skill > 0 && pet.getRNG().nextInt(100) < skill * 10) {
            amount -= skill >= 5 ? 2.0F : 1.0F;
            pet.worldObj.playSoundAtEntity(pet, "morecreeps:hotdogwhoosh", 1.0F, 1.0F);
        }
        return Math.max(1.0F, amount);
    }

    /**
     * Movement attribute equivalent of a 1.2.5 old-AI {@code moveSpeed}. 1.2.5 accelerated such creatures by
     * {@code 0.1 * moveSpeed} per tick; 1.7.10 AI movement accelerates by {@code attribute²}, so the attribute is
     * {@code sqrt(0.1 * moveSpeed)}.
     */
    static double legacyMoveSpeed(double legacySpeed) {
        return legacySpeed <= 0.0D ? 0.0D : Math.sqrt(LEGACY_LAND_MOVEMENT * legacySpeed);
    }

    /**
     * 1.2.5 pet speed: base speed + 0.025 per level above one + 0.05 per SPEED skill level + 0.5 while a sugar cane
     * speed boost lasts, converted with {@link #legacyMoveSpeed(double)}.
     */
    static double petMoveSpeed(double legacyBase, int level, int skillSpeed, boolean boosted) {
        double legacy = legacyBase + 0.025D * Math.max(0, level - 1) + 0.05D * skillSpeed + (boosted ? 0.5D : 0.0D);
        return legacyMoveSpeed(legacy);
    }

    /** 1.2.5 ATTACK training: +2 attack for skill levels 1-3, +4 for levels 4 and 5. */
    static int attackSkillBonus(int skillAttack) {
        int bonus = 0;
        for (int i = 1; i <= skillAttack; i++) {
            bonus += i < 4 ? 2 : 4;
        }
        return bonus;
    }

    /** 1.2.5 SPEED skill in the water: swimming pets push harder, {@code max(1, skill / 2.5)} times. */
    static void applySwimSpeedSkill(EntityCreepBaseOwnable pet) {
        double boost = pet.getSkillSpeed() / 2.5D;
        if (boost > 1.0D) {
            pet.motionX *= boost;
            pet.motionZ *= boost;
        }
    }

    /**
     * 1.2.5 healing retreat: a pet with the HEALING skill whose health drops below {@code 10% * skill} of its max health
     * stops fighting and runs back to its owner. Server side; returns true while retreating.
     */
    static boolean updateHealingRetreat(EntityCreepBaseOwnable pet) {
        int skill = pet.getSkillHealing();
        if (skill <= 0 || !pet.isTamed() || pet.isRiding() || pet.getHealth() >= pet.getMaxHealth() * (0.1F * skill)) {
            return false;
        }
        EntityPlayer owner = pet.getOwnerPlayer();
        if (owner == null || owner.worldObj != pet.worldObj) {
            return false;
        }
        pet.setAttackTarget(null);
        if (pet.getDistanceSqToEntity(owner) > 9.0D && pet.ticksExisted % 10 == 0) {
            pet.getNavigator().tryMoveToEntityLiving(owner, 1.2D);
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------
    // Achievements
    // ------------------------------------------------------------------------------------------------

    /** Grants {@code achievement} to the pet's owner when it is online (server side). */
    static void grantOwner(EntityCreepBaseOwnable pet, Achievement achievement) {
        if (pet.worldObj.isRemote) {
            return;
        }
        EntityPlayer owner = pet.getOwnerPlayer();
        if (owner != null) {
            MoreCreepsAchievements.grant(owner, achievement);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Mounts
    // ------------------------------------------------------------------------------------------------

    /**
     * Step height of a mount: a full block while a player rides it (like vanilla horses), otherwise the living
     * default. 1.2.5 mounts climbed single blocks through their constant gallop hops; with 1.7.10's collision the
     * hops alone no longer clear a block.
     */
    static void updateMountStepHeight(EntityLivingBase mount) {
        boolean ridden = mount.riddenByEntity instanceof EntityPlayer;
        mount.stepHeight = ridden ? 1.0F : 0.5F;
        if (!ridden) {
            mount.jumpMovementFactor = 0.02F;
        }
    }

    /** Per-mount riding state (1.2.5 {@code galloptime}, rider jump flag and the rider bob {@code floatcycle}). */
    static final class MountGait {
        private final double floatMaxCycle;
        int gallopTime;
        boolean jumping;
        double floatCycle;
        private int floatDir = 1;

        MountGait(double floatMaxCycle) {
            this.floatMaxCycle = floatMaxCycle;
        }

        /**
         * Advances the 1.2.5 rider bob while the mount moves. Runs on both sides from the mount's own movement so the
         * client places the rider like the server does.
         */
        void updateFloat(Entity mount) {
            if (floatMaxCycle <= 0.0D || (mount.posX == mount.prevPosX && mount.posZ == mount.prevPosZ)) {
                return;
            }
            if (floatDir > 0) {
                floatCycle += 0.036D;
                if (floatCycle > floatMaxCycle) {
                    floatDir = -1;
                }
            } else {
                floatCycle -= 0.018D;
                if (floatCycle < -floatMaxCycle) {
                    floatDir = 1;
                }
            }
        }
    }

    /**
     * Turns a ridden mount with its rider (both sides), as 1.2.5 and vanilla horses do.
     */
    static void faceRider(EntityLivingBase mount, EntityLivingBase rider) {
        mount.prevRotationYaw = mount.rotationYaw = rider.rotationYaw;
        mount.prevRotationPitch = mount.rotationPitch = 0.0F;
        mount.rotationYawHead = mount.renderYawOffset = mount.rotationYaw;
    }

    /**
     * Server side 1.2.5 gallop of a ridden mount before its {@code moveEntityWithHeading}: a small hop every grounded
     * tick while the rider steers, gallop/splash sounds, and on the rider's jump key a {@code jump} boost with the
     * horizontal speed first capped at 0.13 and then multiplied by {@code leap}. Sets the ground speed: the 1.2.5 walk
     * speed, or the mount's own movement speed with {@link PetsConfig#FAST_MOUNT_RIDING}.
     */
    static void driveMount(EntityLivingBase mount, EntityLivingBase rider, MountGait gait,
                           double hop, double jump, double leap, float soundPitch) {
        boolean steering = rider.moveForward != 0.0F || rider.moveStrafing != 0.0F;

        if (mount.onGround && steering) {
            mount.motionY += hop;
        }

        if (!steering) {
            gait.jumping = false;
            gait.gallopTime = 0;
        }

        if (rider.moveForward != 0.0F && gait.gallopTime++ > 10) {
            gait.gallopTime = 0;
            mount.playSound(mount.handleWaterMovement() ? CreepsSounds.giraffeSplashSound : CreepsSounds.giraffeGallopSound,
                    1.0F, soundPitch);
        }

        if (mount.onGround && !gait.jumping && rider instanceof EntityPlayer
                && com.voidsrift.riftflux.morecreeps.CreepsSide.isJumpKeyDown((EntityPlayer) rider)) {
            gait.jumping = true;
            mount.motionY += jump;
        }

        if (mount.onGround && gait.jumping) {
            double speed = Math.sqrt(mount.motionX * mount.motionX + mount.motionZ * mount.motionZ);
            if (speed > 0.13D) {
                double scale = 0.13D / speed;
                mount.motionX *= scale;
                mount.motionZ *= scale;
            }
            mount.motionX *= leap;
            mount.motionZ *= leap;
        }

        float groundSpeed = PetsConfig.FAST_MOUNT_RIDING
                ? (float) mount.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.movementSpeed).getAttributeValue()
                : (float) LEGACY_LAND_MOVEMENT;
        mount.setAIMoveSpeed(groundSpeed);
        mount.jumpMovementFactor = PetsConfig.FAST_MOUNT_RIDING ? groundSpeed * 0.2F : 0.02F;
    }

    /**
     * Server side drive of a mount that gallops while the rider holds sprint and jumps on the jump key (option
     * RocketGiraffeSprintGallop). The steering hop, gallop speed ({@code leap}, as {@link #driveMount} applied it to the
     * jump-key gallop) and sounds are the 1.2.5 ones; each press of the jump key on the ground jumps
     * {@code jumpHeight} blocks, or {@code gallopJumpHeight} while galloping.
     */
    static void driveSprintGallopMount(EntityLivingBase mount, EntityLivingBase rider, MountGait gait, double hop,
                                       double leap, float jumpHeight, float gallopJumpHeight, float walkSpeed,
                                       float soundPitch) {
        boolean steering = rider.moveForward != 0.0F || rider.moveStrafing != 0.0F;
        boolean galloping = steering && rider.moveForward > 0.0F && rider instanceof EntityPlayer
                && com.voidsrift.riftflux.morecreeps.CreepsSide.isSprintKeyDown((EntityPlayer) rider);
        boolean jumpKey = rider instanceof EntityPlayer
                && com.voidsrift.riftflux.morecreeps.CreepsSide.isJumpKeyDown((EntityPlayer) rider);

        if (mount.onGround && jumpKey && !gait.jumping) {
            mount.motionY = jumpVelocity(galloping ? gallopJumpHeight : jumpHeight);
            gait.jumping = true;
        } else if (mount.onGround && steering) {
            mount.motionY += hop;
        }
        if (!jumpKey && mount.onGround) {
            gait.jumping = false;
        }

        if (!steering) {
            gait.gallopTime = 0;
        }
        if (rider.moveForward != 0.0F && gait.gallopTime++ > 10) {
            gait.gallopTime = 0;
            mount.playSound(mount.handleWaterMovement() ? CreepsSounds.giraffeSplashSound : CreepsSounds.giraffeGallopSound,
                    1.0F, soundPitch);
        }

        if (mount.onGround && galloping) {
            double speed = Math.sqrt(mount.motionX * mount.motionX + mount.motionZ * mount.motionZ);
            if (speed > 0.13D) {
                double scale = 0.13D / speed;
                mount.motionX *= scale;
                mount.motionZ *= scale;
            }
            mount.motionX *= leap;
            mount.motionZ *= leap;
        }

        mount.setAIMoveSpeed(walkSpeed);
        mount.jumpMovementFactor = walkSpeed * 0.2F;
    }

    /** Upward speed that lifts a living entity {@code height} blocks under 1.7.10 gravity (0.08) and drag (0.98). */
    static double jumpVelocity(float height) {
        if (height <= 0.0F) {
            return 0.0D;
        }
        double low = 0.0D;
        double high = 3.0D;
        for (int i = 0; i < 30; i++) {
            double mid = (low + high) * 0.5D;
            if (jumpHeight(mid) < height) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return high;
    }

    private static double jumpHeight(double velocity) {
        double y = 0.0D;
        double v = velocity;
        while (v > 0.0D) {
            y += v;
            v = (v - 0.08D) * 0.98D;
        }
        return y;
    }

    /**
     * Rider input for {@code moveEntityWithHeading}. 1.2.5 scaled the rider's input far above one, so the mount always
     * moved at its full ground speed in the steered direction; the vanilla movement code normalises it the same way.
     */
    static float riddenInput(float riderInput) {
        return riderInput * 20.0F;
    }

    /** Limb animation for a ridden mount on the client, which does not run the mount's movement itself. */
    static void updateRiddenLimbSwing(EntityLivingBase mount) {
        mount.prevLimbSwingAmount = mount.limbSwingAmount;
        double dx = mount.posX - mount.prevPosX;
        double dz = mount.posZ - mount.prevPosZ;
        float movement = MathHelper.sqrt_double(dx * dx + dz * dz) * 4.0F;
        if (movement > 1.0F) {
            movement = 1.0F;
        }
        mount.limbSwingAmount += (movement - mount.limbSwingAmount) * 0.4F;
        mount.limbSwing += mount.limbSwingAmount;
    }

    /** 1.2.5 taming dirt burst the Rocket Giraffe chewed out at head height. */
    static void spawnChewDirt(Entity entity, double headHeight) {
        double xHeading = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);
        double zHeading = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);
        CreepsEffects.spawn(entity.worldObj, CreepsEffects.Effect.DIRT,
                entity.posX + xHeading * 0.4D, entity.boundingBox.minY + headHeight, entity.posZ + zHeading * 0.4D,
                0.0D, 0.0D, 0.0D, 12, 1.0F, 35, 0.2F, 0.08F);
    }

    // ------------------------------------------------------------------------------------------------
    // Spawning
    // ------------------------------------------------------------------------------------------------

    /**
     * The 1.2.5 surface spawn test: the block below is not player-made (cobblestone, log, slabs, planks, wool) and,
     * when {@code allowedBelow} is given, is one of those blocks; the hitbox is clear of blocks and entities; the spot
     * sees the sky; and its full light value is above {@code minLight}.
     */
    static boolean canSpawnOnSurface(EntityLiving entity, int minLight, Block... allowedBelow) {
        World world = entity.worldObj;
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.boundingBox.minY);
        int z = MathHelper.floor_double(entity.posZ);

        Block below = world.getBlock(x, y - 1, z);
        if (below == Blocks.cobblestone || below == Blocks.log || below == Blocks.double_stone_slab
                || below == Blocks.stone_slab || below == Blocks.planks || below == Blocks.wool) {
            return false;
        }
        if (allowedBelow.length > 0) {
            boolean allowed = false;
            for (Block block : allowedBelow) {
                if (below == block) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                return false;
            }
        }

        return world.getCollidingBoundingBoxes(entity, entity.boundingBox).isEmpty()
                && world.checkNoEntityCollision(entity.boundingBox)
                && world.canBlockSeeTheSky(x, y, z)
                && world.getFullBlockLightValue(x, y, z) > minLight;
    }

    /** Places a chest and returns its inventory (1.7.10 creates the tile entity with the block). */
    static IInventory placeChest(World world, int x, int y, int z) {
        world.setBlock(x, y, z, Blocks.chest);
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        return tileEntity instanceof IInventory ? (IInventory) tileEntity : null;
    }
}
