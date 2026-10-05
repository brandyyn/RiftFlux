package com.voidsrift.riftflux.terraarts;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

/**
 * RiftFlux egg and daily cave visits for TerraArts' profession-8 villager (the Workshop / Goblin Tinkerer).
 *
 * <p>The tinkerer is not part of any natural spawn list. Once per Minecraft day per player, during daytime, a
 * tinkerer may be placed in a cave in a random loaded chunk within that player's view distance. Once a player's visit
 * is settled for the day (placed, or the roll failed), that player is not checked again until the next day. He leaves at sunset unless someone has traded
 * with him (GoblinTinkererStaysAfterTrade). Everything runs from one check every two minutes; server thread only.
 */
public final class TerraArtsGoblinTinkererContent {
    public static final int PROFESSION_ID = 8;
    /** Marks tinkerers placed by the egg or a daily visit, so they keep their profession anywhere. */
    private static final String EGG_MARKER = "RiftFluxTerraArtsGoblinTinkererEgg";
    /** Tinkerer data: Minecraft day of a daily visit; he leaves at that day's sunset unless traded with. */
    private static final String VISIT_DAY = "RiftFluxGoblinTinkererVisitDay";
    private static final String TRADED = "RiftFluxGoblinTinkererTraded";
    /** Player data: last Minecraft day a visit was settled for this player. */
    private static final String LAST_VISIT_DAY = "RiftFluxGoblinTinkererDay";
    private static final int CHECK_INTERVAL_TICKS = 2400;
    private static final long SUNSET_TICK = 12000L;
    /** Loaded chunks tried per check; a failed check retries on the next one, if it is still daytime. */
    private static final int CHUNK_ATTEMPTS = 8;
    /** Columns tried inside each chosen chunk. */
    private static final int COLUMN_ATTEMPTS = 4;

    /** Daily visitors currently loaded, checked for sunset; weak so unloaded tinkerers are dropped. */
    private static final Set<EntityVillager> VISITORS =
            Collections.newSetFromMap(new WeakHashMap<EntityVillager, Boolean>());

    public static Item spawnEgg;

    private static boolean preInitialized;
    private static boolean initialized;

    private TerraArtsGoblinTinkererContent() {
    }

    public static void preInit() {
        if (preInitialized || !TerraArtsContent.isEnabled()) {
            return;
        }
        preInitialized = true;
        spawnEgg = new ItemTerraArtsGoblinTinkererSpawnEgg()
                .setTextureName("minecraft:spawn_egg")
                .setUnlocalizedName("goblin_tinkerer_spawn_egg");
        GameRegistry.registerItem(spawnEgg, "goblin_tinkerer_spawn_egg", "riftflux");
    }

    public static void init() {
        if (initialized || !TerraArtsContent.isEnabled()) {
            return;
        }
        initialized = true;
        TerraArtsGoblinTinkererContent handler = new TerraArtsGoblinTinkererContent();
        MinecraftForge.EVENT_BUS.register(handler);
        if (ModConfig.terraArtsGoblinTinkererUndergroundSpawning) {
            FMLCommonHandler.instance().bus().register(handler);
        }
    }

    /** Called when a villager trades; a visiting tinkerer who has traded may stay past sunset. */
    public static void onTrade(EntityVillager villager) {
        if (villager.getProfession() == PROFESSION_ID && !villager.worldObj.isRemote) {
            NBTTagCompound data = villager.getEntityData();
            if (data.hasKey(VISIT_DAY) && !data.getBoolean(TRADED)) {
                data.setBoolean(TRADED, true);
                if (ModConfig.terraArtsGoblinTinkererStaysAfterTrade) {
                    VISITORS.remove(villager);
                }
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = MinecraftServer.getServer();
        if (event.phase != TickEvent.Phase.END || server == null
                || server.getTickCounter() % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        WorldServer overworld = server.worldServerForDimension(0);
        if (overworld == null) {
            return;
        }
        long worldTime = overworld.getWorldTime();
        long day = Math.floorDiv(worldTime, 24000L);
        boolean daytime = Math.floorMod(worldTime, 24000L) < SUNSET_TICK;
        sendVisitorsHome(day, daytime);
        if (!daytime || overworld.playerEntities.isEmpty()) {
            return;
        }
        List<EntityPlayer> players = overworld.playerEntities;
        for (int i = 0; i < players.size(); i++) {
            NBTTagCompound data = players.get(i).getEntityData();
            if (data.hasKey(LAST_VISIT_DAY) && data.getLong(LAST_VISIT_DAY) >= day) {
                continue;
            }
            if (overworld.rand.nextInt(100) >= ModConfig.terraArtsGoblinTinkererDailySpawnChance
                    || visitCave(overworld, players.get(i), day, server.getConfigurationManager().getViewDistance())) {
                // Settled for today: lost the roll or a tinkerer was placed. Otherwise retry on the next check.
                data.setLong(LAST_VISIT_DAY, day);
            }
        }
    }

    /** Removes visiting tinkerers once their visit day's sunset has passed, unless they have traded and may stay. */
    private static void sendVisitorsHome(long day, boolean daytime) {
        if (VISITORS.isEmpty()) {
            return;
        }
        Iterator<EntityVillager> iterator = VISITORS.iterator();
        while (iterator.hasNext()) {
            EntityVillager villager = iterator.next();
            if (villager.isDead) {
                iterator.remove();
            } else if (isVisitOver(villager, day, daytime)) {
                iterator.remove();
                villager.setDead();
            }
        }
    }

    private static boolean isVisitOver(EntityVillager villager, long day, boolean daytime) {
        NBTTagCompound data = villager.getEntityData();
        if (ModConfig.terraArtsGoblinTinkererStaysAfterTrade && data.getBoolean(TRADED)) {
            return false;
        }
        long visitDay = data.getLong(VISIT_DAY);
        return visitDay < day || visitDay == day && !daytime;
    }

    /**
     * Tries random chunks within the server view distance of the player for an enclosed, floored, two-high air gap
     * within the Y range. Only chunks that are already loaded are used, so nothing is generated or loaded.
     */
    private static boolean visitCave(WorldServer world, EntityPlayer player, long day, int viewDistance) {
        int playerChunkX = MathHelper.floor_double(player.posX) >> 4;
        int playerChunkZ = MathHelper.floor_double(player.posZ) >> 4;
        int span = viewDistance * 2 + 1;
        Random random = world.rand;
        int minY = Math.max(1, ModConfig.terraArtsGoblinTinkererCaveSpawnMinY);
        int maxY = Math.min(254, ModConfig.terraArtsGoblinTinkererCaveSpawnMaxY);
        for (int attempt = 0; attempt < CHUNK_ATTEMPTS; attempt++) {
            int chunkX = playerChunkX - viewDistance + random.nextInt(span);
            int chunkZ = playerChunkZ - viewDistance + random.nextInt(span);
            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                continue;
            }
            for (int column = 0; column < COLUMN_ATTEMPTS; column++) {
                int x = (chunkX << 4) + random.nextInt(16);
                int z = (chunkZ << 4) + random.nextInt(16);
                for (int y = maxY; y >= minY; y--) {
                    if (isCaveSpot(world, x, y, z)) {
                        EntityVillager tinkerer = new EntityVillager(world, PROFESSION_ID);
                        tinkerer.setLocationAndAngles(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
                        NBTTagCompound data = tinkerer.getEntityData();
                        data.setBoolean(EGG_MARKER, true);
                        data.setLong(VISIT_DAY, day);
                        world.spawnEntityInWorld(tinkerer);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isCaveSpot(WorldServer world, int x, int y, int z) {
        Block floor = world.getBlock(x, y - 1, z);
        return floor.isSideSolid(world, x, y - 1, z, ForgeDirection.UP)
                && world.isAirBlock(x, y, z)
                && world.isAirBlock(x, y + 1, z)
                && !world.canBlockSeeTheSky(x, y, z);
    }

    /**
     * Tracks visiting tinkerers as they load. Profession-8 villagers from anywhere else (for example village
     * generation) are turned back into farmers; unmarked tinkerers already in a cave are kept, since older versions
     * placed them without the marker.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onVillagerJoinWorld(EntityJoinWorldEvent event) {
        if (event.world == null
                || event.world.isRemote
                || !(event.entity instanceof EntityVillager)) {
            return;
        }
        EntityVillager villager = (EntityVillager) event.entity;
        if (villager.getProfession() != PROFESSION_ID) {
            return;
        }
        NBTTagCompound data = villager.getEntityData();
        if (data.hasKey(VISIT_DAY)) {
            VISITORS.add(villager);
        } else if (!data.getBoolean(EGG_MARKER) && !isOverworldCave(villager)) {
            villager.setProfession(0);
        }
    }

    private static boolean isOverworldCave(EntityVillager villager) {
        int x = MathHelper.floor_double(villager.posX);
        int y = MathHelper.floor_double(villager.boundingBox.minY);
        int z = MathHelper.floor_double(villager.posZ);
        return villager.worldObj.provider != null
                && villager.worldObj.provider.dimensionId == 0
                && y >= ModConfig.terraArtsGoblinTinkererCaveSpawnMinY
                && y <= ModConfig.terraArtsGoblinTinkererCaveSpawnMaxY
                && !villager.worldObj.canBlockSeeTheSky(x, y, z);
    }

    static String eggMarker() {
        return EGG_MARKER;
    }
}
