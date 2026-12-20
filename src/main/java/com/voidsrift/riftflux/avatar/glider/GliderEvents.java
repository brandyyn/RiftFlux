package com.voidsrift.riftflux.avatar.glider;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.EtFuturumElytraCompat;
import com.voidsrift.riftflux.net.MsgGliderState;
import com.voidsrift.riftflux.net.RFNetwork;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMaps;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.LoadFromFile;
import net.minecraftforge.event.entity.player.PlayerEvent.SaveToFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

public class GliderEvents implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
    private static final String PERSISTED_GLIDER_TAG = "RiftFluxGliderActiveOnLogout";
    private static final String GLIDER_SAVE_SUFFIX = "riftflux-glider";
    // EntityPlayer already owns the UUID.  Keeping that object directly avoids
    // UUID.toString()/lowercase garbage during every player LivingUpdateEvent.
    // Synchronized FastUtil wrappers retain the old client/server visibility while
    // the saved-state map keeps its value primitive.
    private static final ObjectSet<UUID> PENDING_GLIDE_RESTORE = ObjectSets.synchronize(
            new ObjectOpenHashSet<UUID>()
    );
    private static final Object2ObjectMap<UUID, File> GLIDER_SAVE_FILES = Object2ObjectMaps.synchronize(
            new Object2ObjectOpenHashMap<UUID, File>()
    );
    private static final Object2BooleanMap<UUID> LAST_SAVED_GLIDE_STATE = Object2BooleanMaps.synchronize(
            new Object2BooleanOpenHashMap<UUID>()
    );

    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}). */
    @Override
    public void tickPlayer(EntityPlayer player) {
        UUID playerId = this.playerId(player);
        String playerName = player.getCommandSenderName();
        if (playerName == null) {
            return;
        }
        boolean serverSide = player.worldObj != null && !player.worldObj.isRemote;
        boolean currentlyGliding = GliderState.isPlayerGliding(playerName);
        if (serverSide) {
            if (currentlyGliding) {
                this.persistGliderStateIfChanged(player, playerId, true);
            } else if (!this.hasPendingRestore(playerId)) {
                this.persistGliderStateIfChanged(player, playerId, false);
            }
        }
        // Most players are neither gliding nor awaiting a login restore: every path below would
        // return without effect, so skip the held-item and Backhand offhand lookups.
        if (!currentlyGliding && !this.hasPendingRestore(playerId)) {
            return;
        }
        ItemStack gliderStack = GliderItemHelper.getGliderStack(player);
        boolean holdingGlider = gliderStack != null;
        if (this.tryRestorePendingGlide(player, playerName, holdingGlider, playerId)) {
            holdingGlider = true;
            currentlyGliding = true;
        }

        if (!holdingGlider) {
            if (currentlyGliding) {
                GliderState.removeGlidingPlayerName(playerName);
            }
            return;
        }

        if (!currentlyGliding) {
            return;
        }
        if (serverSide) {
            // Hover-gliding drains DSS stamina without sprinting; keep the player in its active index.
            de.rinonline.korinrpg.Helper.StaminaTracker.activate(player);
        }

        if (ModConfig.blockEtFuturumElytraWhileAvatarGliding && EtFuturumElytraCompat.isElytraFlying(player)) {
            EtFuturumElytraCompat.clearElytraFlight(player);
        }

        if (player.isInWater()) {
            GliderState.removeGlidingPlayerName(playerName);
            return;
        }
        if (player.onGround) {
            return;
        }

        boolean hovering = ModConfig.enableGliderHoldAltitude && GliderState.isPlayerHovering(playerName);
        boolean canHover = hovering;
        if (hovering && ModConfig.dssEnabled && !player.capabilities.isCreativeMode) {
            RINPlayer2 props = RINPlayer2.get(player);
            if (props != null && props.isOvercharged()) {
                canHover = false;
            }
        }

        if (canHover) {
            if (player.motionY < 0.0) {
                player.motionY = 0.0;
            }
        } else if (player.isSneaking()) {
            player.motionY = -0.2;
            player.motionX *= 1.05;
            player.motionZ *= 1.05;
        } else if (player.motionY < -0.07) {
            player.motionY = -0.07;
        }
        GliderThermals.applyFireUpdraft(player);

        if (Math.abs(player.motionX) + Math.abs(player.motionZ) < 2.0) {
            player.motionX *= 1.05;
            player.motionZ *= 1.05;
        }

        player.fallDistance = 0.0f;
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent evt) {
        if (evt.entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) evt.entityLiving;
            if (GliderItemHelper.isGliderEnabled(player)) {
                evt.distance = 1.1f;
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
        if (event == null || event.player == null) {
            return;
        }
        EntityPlayer player = event.player;
        String playerName = player.getCommandSenderName();
        if (playerName == null) {
            return;
        }
        boolean serverSide = player.worldObj != null && !player.worldObj.isRemote;
        UUID playerId = this.playerId(player);
        if (serverSide) {
            boolean restoreGliding = GliderState.isPlayerGliding(playerName)
                    || this.hasPendingRestore(playerId)
                    || this.peekPersistedGliding(player);
            this.setPersistedGliding(player, restoreGliding);
            if (restoreGliding) {
                this.markPendingRestore(playerId);
            } else {
                this.clearPendingRestore(playerId);
            }
            this.writeGliderSave(player, playerId, restoreGliding);
            this.rememberSavedGlideState(playerId, restoreGliding);
        }
        GliderState.removeGlidingPlayerName(playerName, !serverSide);
        ItemGlider.clearLastToggle(player);
        this.forgetGliderSaveFile(playerId);
    }

    @SubscribeEvent
    public void onPlayerSaveToFile(SaveToFile event) {
        if (event == null || event.entityPlayer == null) {
            return;
        }
        boolean restoreGliding = this.shouldRestoreGliding(event.entityPlayer);
        this.writeGliderSave(event.getPlayerFile(GLIDER_SAVE_SUFFIX), restoreGliding);
    }

    @SubscribeEvent
    public void onPlayerLoadFromFile(LoadFromFile event) {
        if (event == null || event.entityPlayer == null) {
            return;
        }
        UUID playerId = this.parsePlayerId(event.playerUUID);
        this.rememberGliderSaveFile(playerId, event.getPlayerFile(GLIDER_SAVE_SUFFIX));
        if (playerId != null) {
            LAST_SAVED_GLIDE_STATE.removeBoolean(playerId);
        }
        boolean restoreGliding = this.readGliderSave(event.getPlayerFile(GLIDER_SAVE_SUFFIX));
        this.setPersistedGliding(event.entityPlayer, restoreGliding);
        if (restoreGliding) {
            this.markPendingRestore(playerId);
        } else {
            this.clearPendingRestore(playerId);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        UUID playerId = this.playerId(player);
        String playerName = player.getCommandSenderName();
        if (playerName == null) {
            return;
        }

        if (this.peekPersistedGliding(player)) {
            this.markPendingRestore(playerId);
        }
        this.tryRestorePendingGlide(player, playerName, GliderItemHelper.isHoldingGlider(player), playerId);

        if (RFNetwork.CH == null) {
            return;
        }
        for (String glidingName : GliderState.getGlidingPlayerNamesSnapshot()) {
            if (glidingName == null || glidingName.isEmpty()) {
                continue;
            }
            RFNetwork.CH.sendTo(new MsgGliderState(true, glidingName), player);
        }
    }

    private void markPendingRestore(UUID playerId) {
        if (playerId != null) {
            PENDING_GLIDE_RESTORE.add(playerId);
        }
    }

    private boolean hasPendingRestore(EntityPlayer player) {
        return this.hasPendingRestore(this.playerId(player));
    }

    private boolean hasPendingRestore(UUID playerId) {
        return playerId != null && PENDING_GLIDE_RESTORE.contains(playerId);
    }

    private void clearPendingRestore(EntityPlayer player) {
        this.clearPendingRestore(this.playerId(player));
    }

    private void clearPendingRestore(UUID playerId) {
        if (playerId != null) {
            PENDING_GLIDE_RESTORE.remove(playerId);
        }
    }

    private UUID playerId(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        return player.getUniqueID();
    }

    private UUID parsePlayerId(String playerId) {
        if (playerId == null || playerId.length() == 0) {
            return null;
        }
        try {
            return UUID.fromString(playerId);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private boolean tryRestorePendingGlide(EntityPlayer player, String playerName, boolean holdingGlider,
            UUID playerId) {
        if (player == null || playerName == null || !this.hasPendingRestore(playerId)) {
            return false;
        }
        if (!holdingGlider || player.isInWater()) {
            return false;
        }
        if (!GliderState.isPlayerGliding(playerName)) {
            GliderState.addGlidingPlayerName(playerName);
        }
        this.clearPendingRestore(playerId);
        this.setPersistedGliding(player, false);
        return true;
    }

    private boolean shouldRestoreGliding(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        String playerName = player.getCommandSenderName();
        if (playerName != null && GliderState.isPlayerGliding(playerName)) {
            return true;
        }
        if (this.hasPendingRestore(player)) {
            return true;
        }
        return this.peekPersistedGliding(player);
    }

    private void rememberGliderSaveFile(UUID playerId, File file) {
        if (playerId != null && file != null) {
            GLIDER_SAVE_FILES.put(playerId, file);
        }
    }

    private void forgetGliderSaveFile(UUID playerId) {
        if (playerId != null) {
            GLIDER_SAVE_FILES.remove(playerId);
            LAST_SAVED_GLIDE_STATE.removeBoolean(playerId);
        }
    }

    private void persistGliderStateIfChanged(EntityPlayer player, UUID playerId, boolean gliding) {
        if (playerId == null) {
            return;
        }
        // Runs every tick for every player: read first so the common unchanged case never writes.
        if (LAST_SAVED_GLIDE_STATE.containsKey(playerId) && LAST_SAVED_GLIDE_STATE.getBoolean(playerId) == gliding) {
            return;
        }
        LAST_SAVED_GLIDE_STATE.put(playerId, gliding);
        this.setPersistedGliding(player, gliding);
        this.writeGliderSave(player, playerId, gliding);
    }

    private void rememberSavedGlideState(UUID playerId, boolean gliding) {
        if (playerId != null) {
            LAST_SAVED_GLIDE_STATE.put(playerId, gliding);
        }
    }

    private void writeGliderSave(EntityPlayer player, UUID playerId, boolean gliding) {
        if (playerId == null) {
            return;
        }
        File file = GLIDER_SAVE_FILES.get(playerId);
        if (file != null) {
            this.writeGliderSave(file, gliding);
        }
    }

    private void writeGliderSave(File file, boolean gliding) {
        if (file == null) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean(PERSISTED_GLIDER_TAG, gliding);
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(file);
            CompressedStreamTools.writeCompressed(tag, output);
        } catch (IOException ignored) {
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private boolean readGliderSave(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        FileInputStream input = null;
        try {
            input = new FileInputStream(file);
            NBTTagCompound tag = CompressedStreamTools.readCompressed(input);
            return tag != null && tag.getBoolean(PERSISTED_GLIDER_TAG);
        } catch (IOException ignored) {
            return false;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void setPersistedGliding(EntityPlayer player, boolean gliding) {
        if (player == null) {
            return;
        }
        NBTTagCompound entityData = player.getEntityData();
        NBTTagCompound persisted = entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)
                ? entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG)
                : new NBTTagCompound();
        if (gliding) {
            persisted.setBoolean(PERSISTED_GLIDER_TAG, true);
            entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
            return;
        }
        persisted.removeTag(PERSISTED_GLIDER_TAG);
        if (persisted.hasNoTags()) {
            entityData.removeTag(EntityPlayer.PERSISTED_NBT_TAG);
        } else {
            entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        }
    }

    private boolean peekPersistedGliding(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        NBTTagCompound entityData = player.getEntityData();
        if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            return false;
        }
        return entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getBoolean(PERSISTED_GLIDER_TAG);
    }
}
