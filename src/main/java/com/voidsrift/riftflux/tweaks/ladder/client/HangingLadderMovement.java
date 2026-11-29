package com.voidsrift.riftflux.tweaks.ladder.client;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.ladder.HangingLadderShape;
import com.voidsrift.riftflux.tweaks.ladder.RiftFluxLadderContent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Consumes ladder and vine collision contacts once, after the local player's movement
 * and gravity. Ladders and vines share the movement and use their own settings.
 */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class HangingLadderMovement {
    private static boolean pendingContact;
    private static int contactTick;
    private static int contactX;
    private static int contactY;
    private static int contactZ;
    private static HangingLadderShape contactShape;
    private static Block contactBlock;
    private static boolean contactVine;
    private static boolean wantsUp;

    private HangingLadderMovement() {
    }

    @EventBusSubscriber.Condition
    public static boolean shouldRegister() {
        return (ModConfig.enableHangingLadders && ModConfig.ladderContactClimbing)
                || (ModConfig.enableHangingVines && ModConfig.vineContactClimbing);
    }

    public static void onContact(EntityPlayer player, int x, int y, int z, int metadata) {
        record(player, RiftFluxLadderContent.extensionBlock(), false, x, y, z, metadata,
                ModConfig.ladderJumpClimb, ModConfig.enableForwardLadderClimb);
    }

    public static void onVineContact(EntityPlayer player, Block block, int x, int y, int z, int ladderMeta) {
        record(player, block, true, x, y, z, ladderMeta, ModConfig.vineJumpClimb, ModConfig.enableForwardVineClimb);
    }

    private static void record(EntityPlayer player, Block block, boolean vine, int x, int y, int z, int metadata,
            boolean jumpClimb, boolean forwardClimb) {
        Minecraft mc = Minecraft.getMinecraft();
        if (player != mc.thePlayer) return;
        HangingLadderShape shape = HangingLadderShape.forMetadata(metadata);
        boolean climb = jumpClimb && mc.gameSettings.keyBindJump.getIsKeyPressed();
        if (!climb && forwardClimb) {
            float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
            double sin = MathHelper.sin(yaw);
            double cos = MathHelper.cos(yaw);
            climb = shape.inputIntoFace(player.boundingBox, x, z,
                    player.moveStrafing * cos - player.moveForward * sin,
                    player.moveForward * cos + player.moveStrafing * sin);
        }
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
        contactVine = vine;
        wantsUp = climb;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!pendingContact || event.phase != TickEvent.Phase.END || event.side != Side.CLIENT) return;
        EntityPlayer player = event.player;
        if (player != Minecraft.getMinecraft().thePlayer) return;
        pendingContact = false;
        if (contactTick != player.ticksExisted
                || player.ridingEntity != null || player.noClip || player.capabilities.isFlying || player.isDead
                || !contactShape.touches(player.boundingBox, contactX, contactY, contactZ)
                || player.worldObj.getBlock(contactX, contactY, contactZ) != contactBlock) return;

        boolean sneakHold = contactVine ? ModConfig.vineSneakHold : ModConfig.ladderSneakHold;
        boolean faster = contactVine ? ModConfig.enableFasterVines : ModConfig.enableFasterLadders;
        boolean clampDescent = contactVine ? ModConfig.clampVineDescent : ModConfig.clampLadderDescent;

        // Gravity runs every movement tick, so a real contact must resolve vertical
        // velocity every tick too. No proximity polling or horizontal damping is needed.
        if (sneakHold && player.isSneaking()) {
            player.motionY = 0.0D;
        } else if (wantsUp) {
            double speed = 0.2D;
            if (faster && player.rotationPitch < 0.0F) {
                speed += Math.min(1.0D, -player.rotationPitch / 90.0D) * 0.14D;
            }
            player.motionY = Math.max(player.motionY, speed);
        } else {
            player.motionY = Math.min(player.motionY, 0.0D);
            if (clampDescent) player.motionY = Math.max(player.motionY, -0.15D);
        }
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) {
            pendingContact = false;
            contactShape = null;
            contactBlock = null;
        }
    }
}
