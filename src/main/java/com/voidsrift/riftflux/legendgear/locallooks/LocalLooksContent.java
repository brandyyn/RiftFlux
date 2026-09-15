package com.voidsrift.riftflux.legendgear.locallooks;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgSyncPlayerData;
import com.voidsrift.riftflux.net.RFNetwork;
import net.nmccoy.legendgear.legacy.items.MagicMirror;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.MinecraftForge;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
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

    public static void preInit() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(new LocalLooksEvents());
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
            syncToEveryone(player, data);
            return;
        }

        byte[] skinBytes = validateSkinBytes(requestedSkinBytes) ? requestedSkinBytes : null;
        String skinUrl = sanitizeUrl(requestedUrl);
        if (skinBytes == null && skinUrl == null) {
            return;
        }

        data.setState(true, skinUrl == null ? "" : skinUrl, slimArms, skinBytes);
        syncToEveryone(player, data);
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
            return image != null && image.getWidth() > 0 && image.getWidth() == image.getHeight();
        } catch (IOException ignored) {
            return false;
        }
    }

    private static void syncToEveryone(EntityPlayerMP player, LocalLooksPlayerData data) {
        if (RFNetwork.CH == null) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        data.rf$writeSyncData(tag);
        RFNetwork.CH.sendToAll(new MsgSyncPlayerData(player.getEntityId(), data.rf$getSyncKey(), tag));
    }
}
