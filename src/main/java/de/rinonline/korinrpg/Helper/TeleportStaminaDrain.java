package de.rinonline.korinrpg.Helper;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

/**
 * Drains DSS stamina when a player teleports.
 *
 * <ul>
 * <li>Ender-style teleports (EnderTeleportEvent: ender pearls and items that fire it) use
 * {@code EnderTeleportStaminaDrainPercent}.</li>
 * <li>Dimension changes (portals, rifts, cross-dimension waystones) and the End exit use
 * {@code TeleportStaminaDrainPercent}.</li>
 * <li>Every other server-side relocation goes through {@code NetHandlerPlayServer.setPlayerLocation}; one of at
 * least {@code TeleportStaminaMinDistance} blocks also uses {@code TeleportStaminaDrainPercent}. Vanilla calls
 * that method for login, respawn, bed wake, mounting, dismounting and movement corrections too, but always with
 * the player's own or last accepted position, so the distance filter excludes them.</li>
 * </ul>
 *
 * A teleport reaches several of these hooks in one server tick (the pearl event then its relocation; a dimension
 * change then its position set), so the first hook claims that tick and the rest skip it.
 */
public final class TeleportStaminaDrain {
    private static double teleportFraction;
    private static double enderFraction;
    private static double minDistanceSq;

    private TeleportStaminaDrain() {
    }

    /** True when any teleport drain is configured; nothing is registered otherwise. */
    public static boolean enabled() {
        return ModConfig.dssTeleportStaminaDrainPercent > 0.0 || ModConfig.dssEnderTeleportStaminaDrainPercent > 0.0;
    }

    /** True when the generic relocation hook (setPlayerLocation mixin) is needed. */
    public static boolean relocationHookEnabled() {
        return ModConfig.dssTeleportStaminaDrainPercent > 0.0;
    }

    public static void register() {
        teleportFraction = ModConfig.dssTeleportStaminaDrainPercent / 100.0;
        enderFraction = ModConfig.dssEnderTeleportStaminaDrainPercent / 100.0;
        minDistanceSq = ModConfig.dssTeleportStaminaMinDistance * ModConfig.dssTeleportStaminaMinDistance;
        if (!enabled()) {
            return;
        }
        Events handler = new Events();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance().bus().register(handler);
    }

    /** Mixin entry: the server is about to move {@code player} to (x, y, z) in its current world. */
    public static void onRelocate(EntityPlayerMP player, double x, double y, double z) {
        // During respawnPlayer (death or End exit) the handler still points at the replaced, already removed
        // entity, so the move to spawn would look like a long teleport. The End exit is handled by the clone.
        if (teleportFraction <= 0.0 || player.isDead || player.capabilities.isCreativeMode) {
            return;
        }
        double dx = x - player.posX;
        double dy = y - player.posY;
        double dz = z - player.posZ;
        if (dx * dx + dy * dy + dz * dz < minDistanceSq) {
            return;
        }
        drain(player, teleportFraction);
    }

    /** A portal-style transfer: dimension change or the End exit. */
    public static void onPortalTravel(EntityPlayerMP player) {
        if (teleportFraction > 0.0) {
            drain(player, teleportFraction);
        }
    }

    /** Claims the tick even for a zero fraction so an ender teleport never falls through to the generic drain. */
    private static void drain(EntityPlayerMP player, double fraction) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        RINPlayer2 props = RINPlayer2.get(player);
        if (props == null || !props.claimTeleportDrain(MinecraftServer.getServer().getTickCounter())) {
            return;
        }
        props.drainStaminaFraction(fraction);
    }

    /** Public: FML's generated event invokers need access. */
    public static final class Events {
        /** Lowest priority and not cancelled: only teleports that will actually happen. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onEnderTeleport(EnderTeleportEvent event) {
            if (event.entityLiving instanceof EntityPlayerMP) {
                drain((EntityPlayerMP) event.entityLiving, enderFraction);
            }
        }

        @SubscribeEvent
        public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            if (event.player instanceof EntityPlayerMP) {
                onPortalTravel((EntityPlayerMP) event.player);
            }
        }
    }
}
