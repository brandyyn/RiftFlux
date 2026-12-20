package com.voidsrift.riftflux.tweaks.ladder.client;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.leaves.LeafPassageConfig;
import com.voidsrift.riftflux.tweaks.ladder.HangingLadderShape;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockVine;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Local player climbing, applied once per tick after movement and gravity:
 * <ul>
 * <li>ladder and vine faces report contact from their block collision callbacks;</li>
 * <li>log trunks are found here (TrunkClimbing), since a full log never overlaps the player;</li>
 * <li>whole-block ladders that vanilla handles (modded ladders, custom isLadder rules) get the jump, forward and
 * pitch-speed options on top of vanilla's ladder movement (moddedLadderClimbing).</li>
 * </ul>
 * Each kind uses its own settings.
 */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class HangingLadderMovement {
    /** Reach past the player's box for trunk contact: the ThinTrunks inset (1/32) plus a small margin. */
    private static final double TRUNK_REACH = 0.04D;
    private static final double CLIMB_SPEED = 0.2D;
    private static final double PITCH_BONUS = 0.14D;
    private static final double MAX_DESCENT = -0.15D;

    /** A climbable surface type and the settings it uses. */
    private enum Kind {
        LADDER, VINE, TRUNK;

        boolean jumpClimb() {
            return this == LADDER ? ModConfig.ladderJumpClimb
                    : this == VINE ? ModConfig.vineJumpClimb : LeafPassageConfig.trunkJumpClimb;
        }

        boolean forwardClimb() {
            return this == LADDER ? ModConfig.enableForwardLadderClimb
                    : this == VINE ? ModConfig.enableForwardVineClimb : LeafPassageConfig.trunkForwardClimb;
        }

        boolean sneakHold() {
            return this == LADDER ? ModConfig.ladderSneakHold
                    : this == VINE ? ModConfig.vineSneakHold : LeafPassageConfig.trunkSneakHold;
        }

        boolean faster() {
            return this == LADDER ? ModConfig.enableFasterLadders
                    : this == VINE ? ModConfig.enableFasterVines : LeafPassageConfig.trunkFasterClimb;
        }

        boolean clampDescent() {
            return this == LADDER ? ModConfig.clampLadderDescent
                    : this == VINE ? ModConfig.clampVineDescent : LeafPassageConfig.trunkClampDescent;
        }
    }

    private static boolean pendingContact;
    private static int contactTick;
    private static int contactX;
    private static int contactY;
    private static int contactZ;
    private static HangingLadderShape contactShape;
    private static Block contactBlock;
    private static Kind contactKind;
    private static boolean wantsUp;

    private HangingLadderMovement() {
    }

    @EventBusSubscriber.Condition
    public static boolean shouldRegister() {
        return (ModConfig.enableHangingLadders && ModConfig.ladderContactClimbing)
                || (ModConfig.enableHangingVines && ModConfig.vineContactClimbing)
                || ModConfig.moddedLadderClimbing
                || LeafPassageConfig.trunkClimbing;
    }

    public static void onContact(EntityPlayer player, Block block, int x, int y, int z, int metadata) {
        contactFromBlock(player, block, Kind.LADDER, x, y, z, metadata);
    }

    public static void onVineContact(EntityPlayer player, Block block, int x, int y, int z, int ladderMeta) {
        contactFromBlock(player, block, Kind.VINE, x, y, z, ladderMeta);
    }

    private static void contactFromBlock(EntityPlayer player, Block block, Kind kind, int x, int y, int z,
            int metadata) {
        Minecraft mc = Minecraft.getMinecraft();
        if (player != mc.thePlayer) return;
        HangingLadderShape shape = HangingLadderShape.forMetadata(metadata);
        boolean climb = kind.jumpClimb() && mc.gameSettings.keyBindJump.getIsKeyPressed();
        if (!climb && kind.forwardClimb()) {
            climb = shape.inputIntoFace(player.boundingBox, x, z, inputX(player), inputZ(player));
        }
        record(player, block, kind, shape, x, y, z, climb);
    }

    private static void record(EntityPlayer player, Block block, Kind kind, HangingLadderShape shape,
            int x, int y, int z, boolean climb) {
        // Adjacent blocks or several vine faces may all report contact. Keep an ascent
        // contact when present, and apply velocity only once at the matching tick boundary.
        if (pendingContact && contactTick == player.ticksExisted && wantsUp && !climb) return;
        pendingContact = true;
        contactTick = player.ticksExisted;
        contactX = x;
        contactY = y;
        contactZ = z;
        contactShape = shape;
        contactBlock = block;
        contactKind = kind;
        wantsUp = climb;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.CLIENT) return;
        EntityPlayer player = event.player;
        Minecraft mc = Minecraft.getMinecraft();
        if (player != mc.thePlayer) return;
        if (player.ridingEntity != null || player.noClip || player.capabilities.isFlying || player.isDead) {
            pendingContact = false;
            return;
        }
        boolean current = pendingContact && contactTick == player.ticksExisted;
        if (!current && LeafPassageConfig.trunkClimbing) {
            current = findTrunk(player, mc);
        }
        if (!current) {
            pendingContact = false;
            if (ModConfig.moddedLadderClimbing) boostWholeBlockLadder(player, mc);
            return;
        }
        pendingContact = false;
        if (!contactShape.touches(player.boundingBox, contactX, contactY, contactZ)
                || player.worldObj.getBlock(contactX, contactY, contactZ) != contactBlock) return;

        Kind kind = contactKind;
        // Gravity runs every movement tick, so a real contact must resolve vertical
        // velocity every tick too. No proximity polling or horizontal damping is needed.
        if (kind.sneakHold() && player.isSneaking()) {
            player.motionY = 0.0D;
        } else if (wantsUp) {
            player.motionY = Math.max(player.motionY, climbSpeed(kind, player));
        } else {
            player.motionY = Math.min(player.motionY, 0.0D);
            if (kind.clampDescent()) player.motionY = Math.max(player.motionY, MAX_DESCENT);
        }
    }

    /**
     * Trunk contact for the local player. Only runs with climbing input (movement, jump if TrunkJumpClimb, or sneak if
     * TrunkSneakHold), and only counts a trunk the player is actually acting on, so walking or jumping beside trees
     * is unaffected. At most two rows of the few columns the player touches are read.
     */
    private static boolean findTrunk(EntityPlayer player, Minecraft mc) {
        boolean jump = LeafPassageConfig.trunkJumpClimb && mc.gameSettings.keyBindJump.getIsKeyPressed();
        boolean hold = LeafPassageConfig.trunkSneakHold && player.isSneaking();
        // Movement only counts once it is blocked by something (a trunk is solid), so ordinary walking reads no blocks.
        boolean pushing = player.isCollidedHorizontally
                && (player.moveForward != 0.0F || player.moveStrafing != 0.0F);
        if (!pushing && !jump && !hold) return false;
        double inputX = pushing ? inputX(player) : 0.0D;
        double inputZ = pushing ? inputZ(player) : 0.0D;
        boolean moving = pushing;

        AxisAlignedBB box = player.boundingBox;
        World world = player.worldObj;
        int minX = MathHelper.floor_double(box.minX - TRUNK_REACH);
        int maxX = MathHelper.floor_double(box.maxX + TRUNK_REACH);
        int minZ = MathHelper.floor_double(box.minZ - TRUNK_REACH);
        int maxZ = MathHelper.floor_double(box.maxZ + TRUNK_REACH);
        int feetY = MathHelper.floor_double(box.minY);
        boolean found = false;
        for (int y = feetY; y <= feetY + 1; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    // The full face bounds every trunk shape, so it rejects cells before any block read.
                    if (!HangingLadderShape.FULL_TRUNK.touches(box, x, y, z)) continue;
                    Block block = world.getBlock(x, y, z);
                    if (!block.isWood(world, x, y, z)) continue;
                    // ThinTrunks only insets logs extending BlockLog (MixinBlockLog_ThinTrunks); others, including
                    // BlockLog subclasses with their own collision, stay full. The face must match the real box so
                    // inputIntoFace reads the correct side.
                    HangingLadderShape shape = LeafPassageConfig.thinTrunks && block instanceof BlockLog
                            && HangingLadderShape.THIN_TRUNK.touches(box, x, y, z)
                            ? HangingLadderShape.THIN_TRUNK : HangingLadderShape.FULL_TRUNK;
                    boolean into = moving && shape.inputIntoFace(box, x, z, inputX, inputZ);
                    if (!into && !jump && !hold) continue;
                    boolean climb = jump || (into && LeafPassageConfig.trunkForwardClimb);
                    record(player, block, Kind.TRUNK, shape, x, y, z, climb);
                    found = true;
                    if (climb) return true;
                }
            }
        }
        if (found) player.fallDistance = 0.0F;
        return found;
    }

    /**
     * Whole-block ladders that vanilla moves the player on (modded ladders and custom isLadder rules): add jump and
     * forward climbing and the pitch speed bonus. Vanilla still applies its clamp and sneak hold. Vines are left to the
     * vine settings.
     */
    private static void boostWholeBlockLadder(EntityPlayer player, Minecraft mc) {
        boolean jump = ModConfig.ladderJumpClimb && mc.gameSettings.keyBindJump.getIsKeyPressed();
        boolean forward = ModConfig.enableForwardLadderClimb
                && (player.moveForward != 0.0F || player.moveStrafing != 0.0F);
        if (!jump && !forward) return;
        World world = player.worldObj;
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.boundingBox.minY);
        int z = MathHelper.floor_double(player.posZ);
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockVine || !block.isLadder(world, x, y, z, player)) return;
        player.motionY = Math.max(player.motionY, climbSpeed(Kind.LADDER, player));
    }

    private static double climbSpeed(Kind kind, EntityPlayer player) {
        double speed = CLIMB_SPEED;
        if (kind.faster() && player.rotationPitch < 0.0F) {
            speed += Math.min(1.0D, -player.rotationPitch / 90.0D) * PITCH_BONUS;
        }
        return speed;
    }

    /** World-space movement input from the player's yaw and strafe/forward keys. */
    private static double inputX(EntityPlayer player) {
        float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
        return player.moveStrafing * MathHelper.cos(yaw) - player.moveForward * MathHelper.sin(yaw);
    }

    private static double inputZ(EntityPlayer player) {
        float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
        return player.moveForward * MathHelper.cos(yaw) + player.moveStrafing * MathHelper.sin(yaw);
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) {
            pendingContact = false;
            contactShape = null;
            contactBlock = null;
            contactKind = null;
        }
    }
}
