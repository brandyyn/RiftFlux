package com.voidsrift.riftflux.server;

import com.voidsrift.riftflux.util.CaseInsensitiveString;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgPickup;
import com.voidsrift.riftflux.net.MsgPickupStar;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;

import java.util.*;

public final class PickupStarServerEvents {

    private static final String TAG_SYNTHETIC_PICKUP = "riftflux_synthetic_pickup";
    private static final int MAX_PER_TICK_KEYS = 8;
    private static final int MAX_IDLE_TICKS = 8; // how long we wait for merges

    private static final class Key {
        final Item item;
        final int  meta;
        Key(Item i, int m){ item = i; meta = m; }

        @Override public boolean equals(Object o){
            if (this == o) return true;
            if (!(o instanceof Key)) return false;
            Key k = (Key)o;
            return item == k.item && meta == k.meta;
        }
        @Override public int hashCode(){
            return (System.identityHashCode(item) * 31) ^ meta;
        }
        ItemStack toStack(int count){ return new ItemStack(item, Math.max(1, count), meta); }

        static Key of(ItemStack s){
            return new Key(s.getItem(), s.isItemStackDamageable() ? 0 : s.getItemDamage());
        }
    }

    private static final class State {
        Object2IntOpenHashMap<Key> baseTotals;
        Object2IntOpenHashMap<Key> currentTotals;
        final Set<Key> pickupKeys = new HashSet<Key>();
        boolean pending;
        int idleTicks;
    }

    private final Map<UUID, State> states = new HashMap<UUID, State>();
    @SubscribeEvent
    public void onPickup(EntityItemPickupEvent e) {
        if (e.entityPlayer == null || e.entityPlayer.worldObj.isRemote) return;
        if (!ModConfig.enablePickupNotifier && !ModConfig.enableItemPickupStar) return;

        final EntityPlayer player = e.entityPlayer;
        final ItemStack pickedStack = (e.item == null) ? null : e.item.getEntityItem();
        final boolean syntheticPickup = e.item != null
                && e.item.getEntityData() != null
                && e.item.getEntityData().getBoolean(TAG_SYNTHETIC_PICKUP);

        if (ModConfig.enablePickupNotifier) {
            State st = states.computeIfAbsent(player.getUniqueID(), k -> new State());

            if (pickedStack != null && pickedStack.getItem() != null) {
                st.pickupKeys.add(Key.of(pickedStack));
            }

            if (syntheticPickup && pickedStack != null && pickedStack.getItem() != null) {
                // Synthetic pickup events (boomerang-return payload, etc.) happen after inventory mutation.
                // Use current totals minus the announced stack so unrelated changes (like boomerang return)
                // do not get reported as "picked up".
                Object2IntOpenHashMap<Key> syntheticBaseline = buildSyntheticBaseline(player, pickedStack);
                if (st.baseTotals == null) {
                    st.baseTotals = syntheticBaseline;
                } else {
                    mergeSyntheticBaseline(st.baseTotals, pickedStack);
                }
            } else if (!st.pending || st.baseTotals == null) {
                // Forge posts EntityItemPickupEvent before the inventory mutation.
                // Capture the pre-pickup state only when a new merge window starts;
                // later pickups in the same window accumulate against that baseline.
                st.baseTotals = totalsNow(player.openContainer, player);
            }

            st.pending = true;
            st.idleTicks = MAX_IDLE_TICKS;
        }

        if (ModConfig.enableItemPickupStar && pickedStack != null && pickedStack.getItem() != null
                && player instanceof EntityPlayerMP && RFNetwork.CH != null) {
            // The client stars a new stack of this item that lands in the player's storage in the next two seconds
            // (Satchels pickups); main inventory slots are starred from the inventory insert itself.
            RFNetwork.CH.sendTo(MsgPickupStar.pickedUp(pickedStack), (EntityPlayerMP) player);
        }
    }

    private static Object2IntOpenHashMap<Key> buildSyntheticBaseline(EntityPlayer player, ItemStack pickedStack) {
        Object2IntOpenHashMap<Key> baseline = totalsNow(player.openContainer, player);
        Key key = Key.of(pickedStack);
        int current = baseline.getInt(key);
        int adjusted = current - Math.max(1, pickedStack.stackSize);
        if (adjusted > 0) {
            baseline.put(key, adjusted);
        } else {
            baseline.remove(key);
        }
        return baseline;
    }

    private static void mergeSyntheticBaseline(Object2IntOpenHashMap<Key> baseline, ItemStack pickedStack) {
        if (baseline == null || pickedStack == null || pickedStack.getItem() == null) {
            return;
        }
        Key key = Key.of(pickedStack);
        int current = baseline.getInt(key);
        int adjusted = current - Math.max(1, pickedStack.stackSize);
        if (adjusted > 0) {
            baseline.put(key, adjusted);
        } else {
            baseline.remove(key);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (e.player.worldObj.isRemote) return;

        final EntityPlayer player = e.player;
        final UUID id = player.getUniqueID();

        // Only the pickup notifier works per tick; pickup stars are event driven (MixinInventoryPlayer_PickupStar).
        if (!ModConfig.enablePickupNotifier) {
            clearPlayer(id);
            return;
        }

        if (ModConfig.enablePickupNotifier) {
            State st = states.get(id);
            if (st != null && st.pending) {
                Object2IntOpenHashMap<Key> cur = st.currentTotals;
                if (cur == null) {
                    cur = new Object2IntOpenHashMap<Key>();
                    st.currentTotals = cur;
                }
                totalsNowInto(cur, player.openContainer, player);
                if (st.baseTotals != null) {
                    int sent = 0;
                    boolean changed = false;

                    for (Object2IntMap.Entry<Key> ent : cur.object2IntEntrySet()) {
                        if (sent >= MAX_PER_TICK_KEYS) break;

                        final Key k = ent.getKey();
                        if (!st.pickupKeys.contains(k)) continue;
                        final int now = ent.getIntValue();
                        final int before = st.baseTotals.getInt(k);
                        final int delta = now - before;

                        if (delta > 0) {
                            changed = true;
                            RFNetwork.CH.sendTo(new MsgPickup(k.toStack(delta), delta), (EntityPlayerMP) player);
                            sent++;
                        }
                    }

                    if (changed) {
                        st.baseTotals = copyTotalsInto(st.baseTotals, cur); // reset baseline
                        st.idleTicks = MAX_IDLE_TICKS;
                    } else {
                        st.idleTicks--;
                    }

                    if (st.idleTicks <= 0) {
                        st.pending = false;
                        st.baseTotals = null;
                        st.pickupKeys.clear();
                        states.remove(id);
                    }
                }
            } else if (st != null) {
                states.remove(id);
            }
        } else {
            states.remove(id);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event == null || event.player == null || event.player.worldObj == null || event.player.worldObj.isRemote) {
            return;
        }
        clearPlayer(event.player.getUniqueID());
    }

    private void clearPlayer(UUID id) {
        if (id == null) {
            return;
        }
        states.remove(id);
    }

    // ---- inventory aggregation ----

    private static Object2IntOpenHashMap<Key> totalsNow(Container cur, EntityPlayer p){
        final Object2IntOpenHashMap<Key> m = new Object2IntOpenHashMap<Key>();
        totalsNowInto(m, cur, p);
        return m;
    }

    private static void totalsNowInto(Object2IntOpenHashMap<Key> m, Container cur, EntityPlayer p){
        m.clear();
        addTotals(m, p.inventory.mainInventory);

        if (cur != null && cur.inventorySlots != null) {
            @SuppressWarnings("rawtypes")
            final List slots = cur.inventorySlots;
            for (int i = 0; i < slots.size(); i++) {
                final Slot s = (Slot) slots.get(i);
                if (s.inventory == p.inventory) continue;
                final ItemStack st = s.getStack();
                if (st == null || st.getItem() == null || st.stackSize <= 0) continue;
                addOne(m, st);
            }
        }
    }

    private static Object2IntOpenHashMap<Key> copyTotalsInto(Object2IntOpenHashMap<Key> dest,
                                                              Object2IntOpenHashMap<Key> source) {
        if (source == null) {
            return null;
        }
        if (dest == null || dest == source) {
            dest = new Object2IntOpenHashMap<Key>(source.size());
        } else {
            dest.clear();
        }
        dest.putAll(source);
        return dest;
    }

    private static void addTotals(Object2IntOpenHashMap<Key> m, ItemStack[] arr){
        if (arr == null) return;
        for (ItemStack st : arr) {
            if (st == null || st.getItem() == null || st.stackSize <= 0) continue;
            addOne(m, st);
        }
    }

    private static void addOne(Object2IntOpenHashMap<Key> m, ItemStack st){
        final Key k = Key.of(st);
        m.addTo(k, st.stackSize);
    }


}
