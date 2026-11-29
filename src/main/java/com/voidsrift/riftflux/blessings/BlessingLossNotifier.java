package com.voidsrift.riftflux.blessings;

import cpw.mods.fml.common.Loader;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;


public final class BlessingLossNotifier {
    public static final int OFFLINE_BREAK_DELAY_TICKS = 20 * 60 * 5;

    private static final String TAG_PENDING = "BlessingLossPending";
    private static final String TAG_DELAY = "BlessingLossDelay";
    private static final String[] LOSS_SOUNDS = new String[]{
            "riftflux:craftstart",
            "riftflux:hhon",
            "riftflux:shock1",
            "riftflux:heartbeat"
    };

    /**
     * Scheduled notices as the server tick each is due (deadline, server thread only). The persisted
     * TAG_PENDING/TAG_DELAY pair keeps a notice across relogs: logout saves the remaining delay,
     * login reschedules it. Nothing counts down per tick.
     */
    private static final Reference2IntOpenHashMap<EntityPlayer> DUE = new Reference2IntOpenHashMap<EntityPlayer>();

    private BlessingLossNotifier() {
    }

    public static void queue(EntityPlayer player, int delayTicks) {
        NBTTagCompound tag = getPersisted(player, true);
        if (tag == null) {
            return;
        }
        int clampedDelay = Math.max(0, delayTicks);
        int due = now() + clampedDelay;
        if (DUE.containsKey(player) && DUE.getInt(player) <= due) {
            return;
        }
        tag.setBoolean(TAG_PENDING, true);
        tag.setInteger(TAG_DELAY, clampedDelay);
        DUE.put(player, due);
    }

    public static void clear(EntityPlayer player) {
        DUE.removeInt(player);
        NBTTagCompound tag = getPersisted(player, false);
        if (tag == null) {
            return;
        }
        tag.removeTag(TAG_PENDING);
        tag.removeTag(TAG_DELAY);
    }

    static boolean hasScheduled() {
        return !DUE.isEmpty();
    }

    static void runDue(int now) {
        if (DUE.isEmpty()) {
            return;
        }
        ObjectIterator<Reference2IntMap.Entry<EntityPlayer>> iterator = DUE.reference2IntEntrySet().fastIterator();
        while (iterator.hasNext()) {
            Reference2IntMap.Entry<EntityPlayer> entry = iterator.next();
            if (entry.getIntValue() > now) {
                continue;
            }
            EntityPlayer player = entry.getKey();
            iterator.remove();
            sendNow(player);
            clear(player);
        }
    }

    /** Reschedules a notice persisted by an earlier session. */
    static void onLogin(EntityPlayer player) {
        NBTTagCompound tag = getPersisted(player, false);
        if (tag != null && tag.getBoolean(TAG_PENDING)) {
            DUE.put(player, now() + Math.max(0, tag.getInteger(TAG_DELAY)));
        }
    }

    /** Saves the remaining delay so the notice resumes on the next login. */
    static void onLogout(EntityPlayer player) {
        if (!DUE.containsKey(player)) {
            return;
        }
        int remaining = Math.max(0, DUE.removeInt(player) - now());
        NBTTagCompound tag = getPersisted(player, false);
        if (tag != null) {
            tag.setInteger(TAG_DELAY, remaining);
        }
    }

    /** Respawn/clone replaces the entity; the persisted tags already copied over with it. */
    static void transfer(EntityPlayer original, EntityPlayer replacement) {
        if (DUE.containsKey(original)) {
            DUE.put(replacement, DUE.removeInt(original));
        }
    }

    private static int now() {
        return MinecraftServer.getServer().getTickCounter();
    }

    public static void sendNow(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }

        ChatComponentTranslation lineOne = new ChatComponentTranslation("blessing.riftflux.pillar_destroyed.line1");
        lineOne.getChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE);
        player.addChatComponentMessage(lineOne);

        ChatComponentTranslation lineTwo = new ChatComponentTranslation("blessing.riftflux.pillar_destroyed.line2");
        lineTwo.getChatStyle().setColor(EnumChatFormatting.RED);
        player.addChatComponentMessage(lineTwo);

        for (String sound : LOSS_SOUNDS) {
            player.worldObj.playSoundAtEntity(player, sound, 1.0F, 1.0F);
        }

        playThaumcraftBurst(player);
    }

    private static NBTTagCompound getPersisted(EntityPlayer player, boolean create) {
        if (player == null) {
            return null;
        }

        NBTTagCompound data = create ? player.getEntityData() : ((com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data == null) return null;
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            if (!create) {
                return null;
            }
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    private static void playThaumcraftBurst(EntityPlayer player) {
        if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Thaumcraft")) {
            ThaumcraftBurst.play(player);
        }
    }

    private static final class ThaumcraftBurst {
        static void play(EntityPlayer player) {
            thaumcraft.common.Thaumcraft.proxy.burst(player.worldObj, player.posX,
                    player.posY + (double) player.getEyeHeight(), player.posZ, 0.5F);
        }
    }
}