package com.voidsrift.riftflux.avatar.glider;

import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;

public class GliderPlayerRenderHandler {
    // RenderPlayerEvent.Pre/Post and the cleanup events all run on the client thread.
    // Keep identity semantics, but avoid taking a monitor on every rendered player.
    private final Reference2ObjectOpenHashMap<EntityPlayer, LimbSwingState> limbSwingBackup =
            new Reference2ObjectOpenHashMap<EntityPlayer, LimbSwingState>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        // A later cancellation would skip RenderPlayerEvent.Post and strand
        // the matrix pushed below. Run last and decline already-cancelled
        // renders so the push/pop pair remains one render transaction.
        if (event.isCanceled()) {
            return;
        }
        if (!GliderState.anyGliding()) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        boolean holdingGlider = GliderItemHelper.isHoldingGlider(player);
        if (!holdingGlider) {
            return;
        }
        String playerName = player.getCommandSenderName();
        boolean shouldGlide = !player.onGround && !player.isInWater()
                && GliderState.isPlayerGliding(playerName);
        if (!shouldGlide) {
            return;
        }
        LimbSwingState backup = limbSwingBackup.get(player);
        if (backup != null && backup.active) {
            return;
        }
        if (backup == null) {
            backup = new LimbSwingState();
            limbSwingBackup.put(player, backup);
        }
        backup.limbSwing = player.limbSwing;
        backup.prevLimbSwingAmount = player.prevLimbSwingAmount;
        backup.limbSwingAmount = player.limbSwingAmount;
        backup.active = true;
        player.limbSwing = 0.0f;
        player.prevLimbSwingAmount = 0.0f;
        player.limbSwingAmount = 0.0f;
        float yaw = player.prevRenderYawOffset
                + (player.renderYawOffset - player.prevRenderYawOffset) * event.partialRenderTick
                + 90.0f;
        double yawRad = Math.toRadians(yaw);
        float axisX = (float) Math.sin(yawRad);
        float axisZ = (float) -Math.cos(yawRad);
        GL11.glPushMatrix();
        GL11.glRotatef(75.0f, axisX, 0.0f, axisZ);
    }

    @SubscribeEvent
    public void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        LimbSwingState backup = limbSwingBackup.get(event.entityPlayer);
        if (backup == null || !backup.active) {
            return;
        }
        event.entityPlayer.limbSwing = backup.limbSwing;
        event.entityPlayer.prevLimbSwingAmount = backup.prevLimbSwingAmount;
        event.entityPlayer.limbSwingAmount = backup.limbSwingAmount;
        backup.active = false;
        GL11.glPopMatrix();
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event == null || event.world == null || !event.world.isRemote) {
            return;
        }
        limbSwingBackup.clear();
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        limbSwingBackup.clear();
    }

    private static final class LimbSwingState {
        private float limbSwing;
        private float prevLimbSwingAmount;
        private float limbSwingAmount;
        private boolean active;
    }
}
