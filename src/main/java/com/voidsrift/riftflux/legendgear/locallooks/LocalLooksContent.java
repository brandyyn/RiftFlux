package com.voidsrift.riftflux.legendgear.locallooks;

import com.voidsrift.riftflux.ModConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.voidsrift.riftflux.net.MsgLocalLooksTrophy;
import com.voidsrift.riftflux.net.MsgSyncPlayerData;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ChatComponentTranslation;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.net.sync.PlayerSyncHelper;
import cpw.mods.fml.common.FMLCommonHandler;
import net.nmccoy.legendgear.legacy.items.MagicMirror;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

import javax.imageio.ImageIO;

/** Common/server half of the LocalLooks backport. */
public final class LocalLooksContent {
    public static final int MAX_SKIN_BYTES = 512 * 1024;
    private static boolean bootstrapped;

    private LocalLooksContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableLocalLooksModule;
    }

    /** Supported Minecraft skin atlas dimensions for modern and 1.7.10 skins. */
    public static boolean isSupportedSkinSize(int width, int height) {
        return width > 0 && height > 0
                && (width == height || (width == 64 && height == 32));
    }

    public static void preInit() {
        if (bootstrapped || !isEnabled()) {
            return;
        }
        bootstrapped = true;
        LocalLooksEvents events = new LocalLooksEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        if (ModConfig.localLooksKillTrophies) {
            MinecraftForge.EVENT_BUS.register(new LocalLooksTrophyEvents());
        }
    }

    public static LocalLooksPlayerData get(EntityPlayer player) {
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        if (data == null && player != null) {
            LocalLooksPlayerData.register(player);
            data = LocalLooksPlayerData.get(player);
        }
        return data;
    }

    public static void openMirrorGui(EntityPlayer player, boolean offhand) {
        if (player != null && com.voidsrift.riftflux.riftflux.proxy != null) {
            com.voidsrift.riftflux.riftflux.proxy.openMagicMirrorLocalLooksGui(player, offhand);
        }
    }

    public static void applyServerRequest(EntityPlayerMP player, boolean offhand, boolean customSkin,
            boolean slimArms, String requestedUrl, byte[] requestedSkinBytes) {
        if (!isEnabled() || player == null || !MagicMirror.isLocalLooksStackActive(player, offhand)) {
            return;
        }

        LocalLooksPlayerData data = get(player);
        if (data == null) {
            return;
        }

        if (!customSkin) {
            data.setState(false, "", slimArms, null);
            saveWorldState(player, data);
            syncToEveryone(player, data);
            return;
        }

        byte[] skinBytes = validateSkinBytes(requestedSkinBytes) ? requestedSkinBytes : null;
        String skinUrl = sanitizeUrl(requestedUrl);
        if (skinBytes == null && skinUrl == null) {
            return;
        }

        data.setState(true, skinUrl == null ? "" : skinUrl, slimArms, skinBytes);
        saveWorldState(player, data);
        syncToEveryone(player, data);
    }

    /** Applies the saved choice for this server world after a player is recreated. */
    public static LocalLooksPlayerData restoreWorldState(EntityPlayer player) {
        if (!isEnabled() || player == null || player.worldObj == null || player.worldObj.isRemote) {
            return null;
        }

        LocalLooksPlayerData playerData = get(player);
        LocalLooksWorldData worldData = LocalLooksWorldData.get(player.worldObj);
        if (playerData == null || worldData == null) {
            return playerData;
        }

        LocalLooksWorldData.SkinState state = worldData.get(player.getUniqueID());
        if (state == null) {
            // The extended player property is loaded from playerdata before
            // the login event. Preserve it when an older world has no
            // LocalLooksWorldData record, then seed the world record so later
            // reconnects have an explicit server-world value.
            saveWorldState(player, playerData);
        } else {
            playerData.setState(
                    state.hasCustomSkin(),
                    state.getSkinUrl(),
                    state.hasSlimArms(),
                    state.getSkinBytes()
            );
        }
        return playerData;
    }

    static void saveWorldState(EntityPlayer player, LocalLooksPlayerData data) {
        if (player == null || data == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        LocalLooksWorldData worldData = LocalLooksWorldData.get(player.worldObj);
        if (worldData != null) {
            worldData.set(
                    player.getUniqueID(),
                    data.hasCustomSkin(),
                    data.getSkinUrl(),
                    data.hasSlimArms(),
                    data.getSkinBytes()
            );
        }
    }

    /**
     * Adds the victim's current skin to the killer's server-world collection.
     * A LocalLooks custom skin wins; otherwise the victim's Mojang skin URL is
     * taken from their signed login profile. Offline-mode players without
     * either have no skin to collect.
     */
    static void onPlayerKilled(EntityPlayerMP killer, EntityPlayerMP victim) {
        if (killer == victim) {
            return;
        }
        LocalLooksWorldData worldData = LocalLooksWorldData.get(killer.worldObj);
        if (worldData == null) {
            return;
        }
        if (ModConfig.localLooksKillTrophyLostOnDeath
                && worldData.removeTrophy(victim.getUniqueID(), killer.getUniqueID())) {
            victim.addChatMessage(new ChatComponentTranslation(
                    "chat.locallooks.trophy_lost", killer.getCommandSenderName()));
        }
        collectTrophy(worldData, killer, victim);
    }

    private static void collectTrophy(LocalLooksWorldData worldData, EntityPlayerMP killer, EntityPlayerMP victim) {
        LocalLooksPlayerData data = LocalLooksPlayerData.get(victim);
        String skinUrl;
        boolean slimArms;
        byte[] skinBytes;
        if (data != null && data.hasCustomSkin()) {
            skinUrl = data.getSkinUrl();
            slimArms = data.hasSlimArms();
            skinBytes = data.getSkinBytes();
        } else {
            JsonObject skin = readProfileSkin(victim.getGameProfile());
            if (skin == null || !skin.has("url")) {
                return;
            }
            skinUrl = sanitizeUrl(skin.get("url").getAsString());
            if (skinUrl == null) {
                return;
            }
            JsonObject metadata = skin.has("metadata") ? skin.getAsJsonObject("metadata") : null;
            slimArms = metadata != null && metadata.has("model")
                    && "slim".equals(metadata.get("model").getAsString());
            skinBytes = null;
        }

        worldData.addTrophy(
                killer.getUniqueID(),
                victim.getUniqueID(),
                victim.getCommandSenderName(),
                skinUrl,
                slimArms,
                skinBytes,
                ModConfig.localLooksKillTrophyLimit
        );
        killer.addChatMessage(new ChatComponentTranslation(
                "chat.locallooks.trophy_collected", victim.getCommandSenderName()));
    }

    /** Returns the SKIN object of a profile's Mojang textures property, or null. */
    private static JsonObject readProfileSkin(GameProfile profile) {
        if (profile == null) {
            return null;
        }
        for (Property property : profile.getProperties().get("textures")) {
            try {
                String json = new String(Base64.getDecoder().decode(property.getValue()), StandardCharsets.UTF_8);
                JsonObject textures = new JsonParser().parse(json).getAsJsonObject().getAsJsonObject("textures");
                if (textures != null && textures.has("SKIN")) {
                    return textures.getAsJsonObject("SKIN");
                }
            } catch (RuntimeException ignored) {
                // Malformed client-independent profile data; nothing to collect.
            }
        }
        return null;
    }

    /** Sends the player's trophy collection to them, one skin per packet. */
    public static void sendTrophiesTo(EntityPlayerMP player, boolean offhand) {
        if (!isEnabled() || player == null || RFNetwork.CH == null
                || !MagicMirror.isLocalLooksStackActive(player, offhand)) {
            return;
        }
        LocalLooksWorldData worldData = LocalLooksWorldData.get(player.worldObj);
        ObjectArrayList<LocalLooksWorldData.Trophy> trophies =
                worldData == null ? null : worldData.getTrophies(player.getUniqueID());
        int count = trophies == null ? 0 : trophies.size();
        // Newest first. Each skin can be up to MAX_SKIN_BYTES, so they are not
        // batched into a single payload.
        RFNetwork.CH.sendTo(new MsgLocalLooksTrophy(count), player);
        for (int i = count - 1; i >= 0; i--) {
            LocalLooksWorldData.Trophy trophy = trophies.get(i);
            LocalLooksWorldData.SkinState skin = trophy.getSkin();
            RFNetwork.CH.sendTo(new MsgLocalLooksTrophy(
                    trophy.getVictimName(), skin.getSkinUrl(), skin.hasSlimArms(), skin.getSkinBytes()), player);
        }
    }

    private static String sanitizeUrl(String requestedUrl) {
        if (requestedUrl == null) {
            return null;
        }
        String url = requestedUrl.trim();
        if (url.length() == 0 || url.length() > 512 || url.indexOf('\n') >= 0 || url.indexOf('\r') >= 0
                || url.indexOf('\t') >= 0 || url.indexOf(' ') >= 0) {
            return null;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return null;
        }
        try {
            URI uri = new URI(url);
            return uri.getHost() == null ? null : url;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean validateSkinBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_SKIN_BYTES) {
            return false;
        }
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            return image != null && isSupportedSkinSize(image.getWidth(), image.getHeight());
        } catch (IOException ignored) {
            return false;
        }
    }

    static void syncToEveryone(EntityPlayerMP player, LocalLooksPlayerData data) {
        if (RFNetwork.CH == null) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        data.rf$writeSyncData(tag);
        RFNetwork.CH.sendToAll(new MsgSyncPlayerData(player.getEntityId(), data.rf$getSyncKey(), tag));
    }

    static void syncWorldStateTo(EntityPlayerMP target) {
        if (target == null || RFNetwork.CH == null) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) {
            return;
        }
        for (Object entry : server.getConfigurationManager().playerEntityList) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            LocalLooksPlayerData data = get(player);
            if (data != null) {
                PlayerSyncHelper.syncTo(player, data, target);
            }
        }
    }
}
