package com.voidsrift.riftflux.server;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgPickup;
import com.voidsrift.riftflux.net.MsgPickupStar;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import makamys.satchels.EntityPropertiesSatchels;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

/**
 * Server side of the pickup notifier and pickup stars. Pickups are measured where they happen
 * (MixinEntityPlayer_PickupMeasure) or announced by collectors that transfer items themselves
 * ({@link CollectedStackEvent}); there is no per-player state, tick handler or inventory scan.
 */
public final class PickupStarServerEvents {

    /** Notification for items already transferred by a collector, never an insertion request. */
    public static final class CollectedStackEvent extends cpw.mods.fml.common.eventhandler.Event {
        public final EntityPlayer player;
        public final ItemStack stack;

        public CollectedStackEvent() {
            this(null, null);
        }

        public CollectedStackEvent(EntityPlayer player, ItemStack stack) {
            this.player = player;
            this.stack = stack;
        }
    }

    @SubscribeEvent
    public void onCollectedStack(CollectedStackEvent e) {
        if (ModConfig.enablePickupNotifier && e.player instanceof EntityPlayerMP
                && e.stack != null && e.stack.getItem() != null) {
            onPickedUp((EntityPlayerMP) e.player, e.stack, Math.max(1, e.stack.stackSize));
        }
    }

    /**
     * {@code count} items of {@code stack} (item, metadata and NBT; its own size is ignored) just reached the
     * player's storage.
     */
    public static void onPickedUp(EntityPlayerMP player, ItemStack stack, int count) {
        if (RFNetwork.CH == null || player.playerNetServerHandler == null) return;
        // The client HUD merges repeated pickups of the same item into one row, so no server-side window is needed.
        RFNetwork.CH.sendTo(new MsgPickup(stack, count), player);
    }

    /**
     * Pickup star hint, sent before the insertion (MixinEntityPlayer_PickupMeasure). The client stars a new stack of
     * this item that lands in satchel/pouch/rucksack storage in the next two seconds; main inventory slots are starred
     * from the inventory insert itself, so players without extra storage need no packet.
     */
    public static void sendStarHint(EntityPlayerMP player, ItemStack stack) {
        if (RFNetwork.CH != null && player.playerNetServerHandler != null && hasExtraStorage(player)) {
            RFNetwork.CH.sendTo(MsgPickupStar.pickedUp(stack), player);
        }
    }

    private static boolean hasExtraStorage(EntityPlayer player) {
        EntityPropertiesSatchels satchels = EntityPropertiesSatchels.fromPlayer(player);
        if (satchels != null && satchels.getEnabledSlots().length > 0) return true;
        ItemStack rucksack = ItemRucksack.getEquippedRucksack(player);
        return rucksack != null && rucksack.getItem() == ModItems.rucksack;
    }
}
