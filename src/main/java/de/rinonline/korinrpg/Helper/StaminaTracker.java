package de.rinonline.korinrpg.Helper;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

/**
 * Lifecycle index of players whose stamina is changing (server thread only). Stamina only moves while a
 * player sprints, hover-glides, recovers or has just spent/restored stamina; those transitions call
 * {@link #activate}. One server-tick handler updates only these players and drops them once idle, so the
 * idle majority cost nothing per tick (previously every player was dispatched every tick on both sides).
 */
public final class StaminaTracker {
    private static final ReferenceLinkedOpenHashSet<EntityPlayer> ACTIVE = new ReferenceLinkedOpenHashSet<EntityPlayer>();
    private static EntityPlayer[] scratch = new EntityPlayer[4];
    private static boolean enabled;

    private StaminaTracker() {
    }

    /** Registers the tracker; until then {@link #activate} is a no-op, so nothing can accumulate. */
    public static void register() {
        if (!enabled) {
            enabled = true;
            Events handler = new Events();
            FMLCommonHandler.instance().bus().register(handler);
            MinecraftForge.EVENT_BUS.register(handler);
        }
    }

    /** Starts updating this player's stamina. Server side only; cheap enough for hot transition hooks. */
    public static void activate(EntityPlayer player) {
        if (enabled && player != null && player.worldObj != null && !player.worldObj.isRemote) {
            ACTIVE.add(player);
        }
    }

    static void tickActive() {
        int count = ACTIVE.size();
        if (count == 0) {
            return;
        }
        if (scratch.length < count) {
            scratch = new EntityPlayer[Math.max(count, scratch.length * 2)];
        }
        EntityPlayer[] players = scratch;
        int n = 0;
        for (EntityPlayer player : ACTIVE) {
            players[n++] = player;
        }
        for (int i = 0; i < n; i++) {
            EntityPlayer player = players[i];
            players[i] = null;
            RINPlayer2 props = RINPlayer2.get(player);
            if (props == null || player.isDead) {
                ACTIVE.remove(player);
                continue;
            }
            props.onUpdate();
            if (props.isIdle()) {
                ACTIVE.remove(player);
            }
        }
    }

    /** Public: FML's generated event invokers need access. */
    public static final class Events {
        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                tickActive();
            }
        }

        /** A saved mid-recovery state needs ticks to finish; idle players drop out on their first update. */
        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            activate(event.player);
        }

        @SubscribeEvent
        public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
            activate(event.player);
        }

        @SubscribeEvent
        public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            ACTIVE.remove(event.player);
        }

        @SubscribeEvent
        public void onClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
            ACTIVE.remove(event.original);
            activate(event.entityPlayer);
        }
    }
}
