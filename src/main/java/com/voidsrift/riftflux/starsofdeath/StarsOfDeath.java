package com.voidsrift.riftflux.starsofdeath;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/**
 * Server side of Stars of Death: records player deaths per dimension (at the gravestone when one is made), forgets a
 * star when its gravestone is broken, persists everything in {@link StarsOfDeathData} and sends each player their own
 * histories on login and whenever they change. Blacklisted dimensions are rejected before any other work.
 */
public final class StarsOfDeath {
    private static final String CHANNEL_NAME = "RFStarsOfDeath";
    private static SimpleNetworkWrapper channel;

    /*
     * Gravestone placed during the current death event. Gravestones are made by a HIGH priority LivingDeathEvent
     * handler, so the LOWEST priority handler below consumes this within the same event. Primitive identity (entity
     * id, dimension, tick) keeps no reference to the player; a stale value from a cancelled death can never match a
     * later death because the tick differs.
     */
    private static boolean pendingGrave;
    private static int pendingEntityId;
    private static int pendingDimension;
    private static long pendingTime;
    private static int pendingX;
    private static int pendingY;
    private static int pendingZ;

    private StarsOfDeath() {
    }

    public static void init() {
        if (!StarsOfDeathConfig.enableModule) {
            return;
        }
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        channel.registerMessage(MsgSyncDeathStars.Handler.class, MsgSyncDeathStars.class, 0, Side.CLIENT);
        Events events = new Events();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        if (FMLCommonHandler.instance().getSide().isClient()) {
            com.voidsrift.riftflux.starsofdeath.client.StarsOfDeathClientState.registerEvents();
        }
    }

    /** Called by the gravestone module right after it places a player's grave block. */
    public static void onPlayerGravePlaced(EntityPlayerMP player, int x, int y, int z) {
        if (!StarsOfDeathConfig.enableModule || !StarsOfDeathConfig.placeAboveGravestone) {
            return;
        }
        int dimension = player.worldObj.provider.dimensionId;
        if (!StarsOfDeathConfig.showsInDimension(dimension)) {
            return;
        }
        pendingGrave = true;
        pendingEntityId = player.getEntityId();
        pendingDimension = dimension;
        pendingTime = player.worldObj.getTotalWorldTime();
        pendingX = x;
        pendingY = y;
        pendingZ = z;
    }

    /**
     * Called by the gravestone block whenever a grave block is removed, by any means. Forgets the owner's star linked
     * to that grave and tells the owner if they are online.
     */
    public static void onGraveRemoved(World world, int x, int y, int z, String ownerUuid) {
        if (!StarsOfDeathConfig.enableModule || world.isRemote || ownerUuid == null || ownerUuid.isEmpty()) {
            return;
        }
        int dimension = world.provider.dimensionId;
        if (!StarsOfDeathConfig.showsInDimension(dimension)) {
            return;
        }
        UUID owner;
        try {
            owner = UUID.fromString(ownerUuid);
        } catch (IllegalArgumentException malformed) {
            // Owner strings come from saved tiles and grave items; one that is not a UUID owns no star.
            return;
        }
        StarsOfDeathData data = StarsOfDeathData.get();
        if (data.removeGrave(owner, dimension, x, y, z)) {
            EntityPlayerMP online = onlinePlayer(owner);
            if (online != null) {
                sync(online, data);
            }
        }
    }

    /** Remembers a death for the player in their current dimension and pushes the new histories to them. */
    public static void recordDeath(EntityPlayerMP player, DeathStar star) {
        StarsOfDeathData data = StarsOfDeathData.get();
        data.record(player.getUniqueID(), player.worldObj.provider.dimensionId, star);
        sync(player, data);
    }

    public static DeathStar starAtPlayer(EntityPlayerMP player) {
        return new DeathStar(player.posX, player.posY, player.posZ, player.worldObj.getTotalWorldTime());
    }

    /** Forgets every death of the player in every dimension; false when there was nothing to forget. */
    public static boolean clear(EntityPlayerMP player) {
        StarsOfDeathData data = StarsOfDeathData.get();
        if (!data.clear(player.getUniqueID())) {
            return false;
        }
        sync(player, data);
        return true;
    }

    private static void sync(EntityPlayerMP player, StarsOfDeathData data) {
        if (player.playerNetServerHandler != null) {
            channel.sendTo(new MsgSyncDeathStars(data.snapshot(player.getUniqueID())), player);
        }
    }

    /**
     * 1.7.10's player list has no UUID index. This runs only after a grave removal actually removed a star, so the
     * scan happens on rare world events, never per tick.
     */
    private static EntityPlayerMP onlinePlayer(UUID id) {
        for (Object entry : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            EntityPlayerMP player = (EntityPlayerMP) entry;
            if (id.equals(player.getUniqueID())) {
                return player;
            }
        }
        return null;
    }

    private static DeathStar consumeDeathStar(EntityPlayerMP player, int dimension) {
        long time = player.worldObj.getTotalWorldTime();
        boolean useGrave = pendingGrave
                && pendingEntityId == player.getEntityId()
                && pendingDimension == dimension
                && pendingTime == time;
        pendingGrave = false;
        if (useGrave) {
            return DeathStar.atGrave(pendingX, pendingY, pendingZ, time);
        }
        return starAtPlayer(player);
    }

    public static final class Events {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onLivingDeath(LivingDeathEvent event) {
            if (!(event.entityLiving instanceof EntityPlayerMP) || event.entityLiving instanceof FakePlayer) {
                return;
            }
            EntityPlayerMP player = (EntityPlayerMP) event.entityLiving;
            int dimension = player.worldObj.provider.dimensionId;
            if (!StarsOfDeathConfig.showsInDimension(dimension)) {
                return;
            }
            recordDeath(player, consumeDeathStar(player, dimension));
        }

        @SubscribeEvent
        public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            EntityPlayer player = event.player;
            if (player instanceof EntityPlayerMP && !(player instanceof FakePlayer)) {
                sync((EntityPlayerMP) player, StarsOfDeathData.get());
            }
        }
    }
}
