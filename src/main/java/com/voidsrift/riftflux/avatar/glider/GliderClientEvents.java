package com.voidsrift.riftflux.avatar.glider;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.EtFuturumElytraCompat;
import com.voidsrift.riftflux.net.MsgGliderHover;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;

public class GliderClientEvents {
    private boolean lastHovering;
    private boolean lastGliding;
    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Pre evt) {
        if (!evt.isCancelable() || evt.entityLiving == null) {
            return;
        }

        // Runs for every rendered player each frame. With nobody gliding there is no glider to
        // attach, and only an existing glider rider still needs detaching.
        if (!GliderState.anyGliding() && !(evt.entityPlayer.riddenByEntity instanceof EntityGlider)) {
            return;
        }
        EntityPlayer player = evt.entityPlayer;
        ItemStack gliderStack = GliderItemHelper.getGliderStack(player);
        boolean holdingGlider = gliderStack != null;
        boolean isLocal = player == Minecraft.getMinecraft().thePlayer;
        String playerName = player.getCommandSenderName();
        if (playerName == null) {
            return;
        }

        if (holdingGlider
                && GliderState.isPlayerGliding(playerName)
                && ModConfig.blockEtFuturumElytraWhileAvatarGliding
                && isLocal
                && EtFuturumElytraCompat.isElytraFlying(player)) {
            EtFuturumElytraCompat.clearElytraFlight(player);
        }

        if (holdingGlider) {
            boolean shouldRenderGlider = GliderState.isPlayerGliding(playerName) && !player.isInWater();
            if (shouldRenderGlider) {
                ensureGlider(player, gliderStack);
                return;
            }

            if (player.riddenByEntity instanceof EntityGlider) {
                detachGlider(player);
            }
            return;
        }

        if (player.riddenByEntity instanceof EntityGlider) {
            detachGlider(player);
        }
        if (isLocal && GliderState.isPlayerGliding(playerName)) {
            GliderState.removeGlidingPlayerName(playerName);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        EntityPlayer player = mc.thePlayer;
        ItemStack gliderStack = GliderItemHelper.getGliderStack(player);
        boolean holdingGlider = gliderStack != null;
        String playerName = player.getCommandSenderName();
        if (playerName == null) {
            return;
        }
        if (holdingGlider
                && GliderState.isPlayerGliding(playerName)
                && ModConfig.blockEtFuturumElytraWhileAvatarGliding
                && EtFuturumElytraCompat.isElytraFlying(player)) {
            EtFuturumElytraCompat.clearElytraFlight(player);
        }
        boolean shouldRenderGlider = holdingGlider && !player.isInWater()
                && GliderState.isPlayerGliding(playerName);

        if (shouldRenderGlider) {
            ensureGlider(player, gliderStack);
        } else if (player.riddenByEntity instanceof EntityGlider) {
            detachGlider(player);
        }

        boolean hovering = shouldRenderGlider
                && ModConfig.enableGliderHoldAltitude
                && mc.gameSettings.keyBindJump.getIsKeyPressed();
        if (!shouldRenderGlider) {
            hovering = false;
        }
        if (hovering != lastHovering || shouldRenderGlider != lastGliding) {
            if (RFNetwork.CH != null) {
                RFNetwork.CH.sendToServer(new MsgGliderHover(hovering));
            }
            lastHovering = hovering;
            lastGliding = shouldRenderGlider;
        }
    }

    @SubscribeEvent
    public void onClientConnected(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        lastHovering = false;
        lastGliding = false;
        GliderState.clearAll();
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null && mc.thePlayer.riddenByEntity instanceof EntityGlider) {
            detachGlider(mc.thePlayer);
        }
        lastHovering = false;
        lastGliding = false;
        GliderState.clearAll();
    }

    private void ensureGlider(EntityPlayer player, ItemStack held) {
        if (held == null || !(held.getItem() instanceof ItemGlider)) {
            return;
        }
        int desiredColor = ((ItemGlider) held.getItem()).getColor();
        if (player.riddenByEntity instanceof EntityGlider) {
            EntityGlider existing = (EntityGlider) player.riddenByEntity;
            if (existing.getColor() != desiredColor) {
                existing.setColor(desiredColor);
            }
            return;
        }
        EntityGlider entity = new EntityGlider(player.worldObj, desiredColor);
        entity.setLocationAndAngles(player.posX, player.posY, player.posZ, 0.0f, 0.0f);
        entity.prevPosX = entity.posX;
        entity.prevPosY = entity.posY;
        entity.prevPosZ = entity.posZ;
        entity.lastTickPosX = entity.posX;
        entity.lastTickPosY = entity.posY;
        entity.lastTickPosZ = entity.posZ;
        entity.ridingEntity = player;
        entity.initOnSpawn();
        entity.prevRotationYAW = player.rotationYaw;
        entity.rotationYAW = player.rotationYaw;
        entity.rotationRoll = 0.01;
        entity.prevRotationRoll = 0.01;
        player.riddenByEntity = entity;
        player.worldObj.spawnEntityInWorld(entity);
    }

    private void detachGlider(EntityPlayer player) {
        Entity rider = player.riddenByEntity;
        if (rider != null) {
            rider.ridingEntity = null;
            rider.setDead();
        }
        player.riddenByEntity = null;
    }
}
