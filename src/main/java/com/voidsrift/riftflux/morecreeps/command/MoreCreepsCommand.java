package com.voidsrift.riftflux.morecreeps.command;

import com.voidsrift.riftflux.morecreeps.MoreCreepsContent;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.world.SlicedStructure;
import com.voidsrift.riftflux.morecreeps.world.WorldGenCastle;
import com.voidsrift.riftflux.morecreeps.world.WorldGenPyramid;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * {@code /riftflux morecreeps ...} (alias root {@code /rf}). Ports the 1.12.2 client command
 * {@code /levelupcreature} as the server subcommand {@code levelup}: the server traces the creature the
 * player looks at instead of trusting the client's crosshair target.
 */
public final class MoreCreepsCommand {
    public static final String USAGE = "commands.riftflux.mocreeps.usage";
    private static final String[] SUBCOMMANDS = new String[]{"levelup", "summonpyramid", "summoncastle"};
    /** How far in front of the player a summoned structure starts, in blocks. */
    private static final int SUMMON_DISTANCE = 6;
    private static final double REACH = 6.0D;

    private MoreCreepsCommand() {
    }

    public static boolean isSubCommand(String value) {
        return "mocreeps".equalsIgnoreCase(value) || "morecreeps".equalsIgnoreCase(value) || "creeps".equalsIgnoreCase(value);
    }

    @SuppressWarnings("rawtypes")
    public static List complete(String[] args, int offset) {
        if (args.length - offset == 1) {
            return CommandBase.getListOfStringsMatchingLastWord(args, SUBCOMMANDS);
        }
        return null;
    }

    public static void process(ICommandSender sender, String[] args) {
        if (!MoreCreepsContent.isEnabled()) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.more_creeps_is_disabled_in_the_riftflux_config"));
            return;
        }
        if (args == null || args.length != 1) {
            throw new WrongUsageException(USAGE);
        }
        if ("levelup".equalsIgnoreCase(args[0])) {
            processLevelUp(sender);
        } else if ("summonpyramid".equalsIgnoreCase(args[0])) {
            processSummon(sender, WorldGenPyramid.get(), true, "pyramid");
        } else if ("summoncastle".equalsIgnoreCase(args[0])) {
            processSummon(sender, WorldGenCastle.get(), false, "castle");
        } else {
            throw new WrongUsageException(USAGE);
        }
    }

    /**
     * Builds a structure a few blocks in front of the player for testing, ignoring rarity and biome rules. The pyramid
     * is forced even without sand under it; a castle still needs dry ground to measure its height from.
     */
    private static void processSummon(ICommandSender sender, SlicedStructure structure, boolean force, String name) {
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
        if (!(sender instanceof EntityPlayer)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.only_players_can_summon_a_s", name));
            return;
        }
        EntityPlayer player = (EntityPlayer) sender;
        if (player.worldObj.isRemote) {
            return;
        }

        double yaw = Math.toRadians(player.rotationYaw);
        int x = MathHelper.floor_double(player.posX - Math.sin(yaw) * SUMMON_DISTANCE);
        int z = MathHelper.floor_double(player.posZ + Math.cos(yaw) * SUMMON_DISTANCE);
        if (structure.generateNow(player.worldObj, x, z, player.worldObj.rand.nextLong(), force)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.summoned_a_s_at_s_s", name, x, z));
        } else {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.no_s_here_the_ground_in_front_of_you_is_unsuitab", name));
        }
    }

    private static void processLevelUp(ICommandSender sender) {
        // 1.12.2 LevelUpTamedCreature.getRequiredPermissionLevel() == 2.
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
        if (!(sender instanceof EntityPlayer)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.only_players_can_level_up_a_creature"));
            return;
        }

        EntityPlayer player = (EntityPlayer) sender;
        if (player.worldObj.isRemote) {
            return;
        }

        Entity target = findLookedAtEntity(player, REACH);
        if (!(target instanceof EntityCreepBaseOwnable)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.look_at_a_tamed_more_creeps_creature_within_s_bl", (int) REACH));
            return;
        }

        EntityCreepBaseOwnable creep = (EntityCreepBaseOwnable) target;
        if (!creep.isTamed() || !creep.isPlayerOwner(player)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.you_can_only_level_up_a_creature_you_have_tamed"));
            return;
        }
        if (creep.getLevel() >= creep.getMaxLevel()) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.s_is_already_at_the_maximum_level", creep.getCommandSenderName()));
            return;
        }

        levelUpToMax(creep);
    }

    /** Levels {@code creep} to its maximum exactly as 1.12.2 {@code MessageLevelUpTamedEntity} did. */
    public static void levelUpToMax(EntityCreepBaseOwnable creep) {
        // Each call reaches the level threshold (the amount alone equals it), so the loop ends at max level.
        while (creep.getLevel() < creep.getMaxLevel()) {
            creep.addTotalDamage(creep.getLevelDamage());
        }
    }

    /** Server-side equivalent of the client's crosshair entity pick, limited by blocks in the way. */
    private static Entity findLookedAtEntity(EntityPlayer player, double reach) {
        World world = player.worldObj;
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.boundingBox.minY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1.0F);
        Vec3 end = eye.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);

        double maxDistance = reach;
        // rayTraceBlocks moves the start vector it is given, so it gets copies.
        MovingObjectPosition blockHit = world.rayTraceBlocks(
                Vec3.createVectorHelper(eye.xCoord, eye.yCoord, eye.zCoord),
                Vec3.createVectorHelper(end.xCoord, end.yCoord, end.zCoord));
        if (blockHit != null && blockHit.hitVec != null) {
            maxDistance = blockHit.hitVec.distanceTo(eye);
        }

        AxisAlignedBB search = player.boundingBox
                .addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach)
                .expand(1.0D, 1.0D, 1.0D);
        List<?> candidates = world.getEntitiesWithinAABBExcludingEntity(player, search);

        Entity closest = null;
        double closestDistance = maxDistance;
        for (Object object : candidates) {
            Entity entity = (Entity) object;
            if (!entity.canBeCollidedWith()) {
                continue;
            }
            float border = entity.getCollisionBorderSize();
            AxisAlignedBB box = entity.boundingBox.expand(border, border, border);
            if (box.isVecInside(eye)) {
                if (closestDistance >= 0.0D) {
                    closest = entity;
                    closestDistance = 0.0D;
                }
                continue;
            }
            MovingObjectPosition intercept = box.calculateIntercept(eye, end);
            if (intercept != null) {
                double distance = eye.distanceTo(intercept.hitVec);
                if (distance < closestDistance) {
                    closest = entity;
                    closestDistance = distance;
                }
            }
        }
        return closest;
    }
}
