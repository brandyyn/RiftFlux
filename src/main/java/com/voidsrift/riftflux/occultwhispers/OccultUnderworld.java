package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.spawning.ConfiguredMobSpawns;
import com.voidsrift.riftflux.util.RegistryIdGuard;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderGenerate;
import net.minecraft.world.gen.structure.MapGenNetherBridge;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.terraingen.TerrainGen;

public final class OccultUnderworld {
    private static final Item DIAMOND_ORE = Item.getItemFromBlock(Blocks.diamond_ore);
    private static final Item IRON_BLOCK = Item.getItemFromBlock(Blocks.iron_block);
    private static final int LANDING_HEIGHT = 64;
    private static BiomeGenBase hadesBiome;
    private static BiomeGenBase tartarusBiome;
    private static Item homewardBone;
    private static Block tartarusGate;
    private static Block hadesLand;
    private static Block hadesBrick;

    private OccultUnderworld() {}

    static void register() {
        int hades = OccultWhispersConfig.hadesDimensionId;
        int tartarus = OccultWhispersConfig.tartarusDimensionId;
        int hadesId = OccultWhispersConfig.hadesBiomeId;
        int tartarusId = OccultWhispersConfig.tartarusBiomeId;
        int hadesProvider = OccultWhispersConfig.hadesProviderId == 0 ? hades : OccultWhispersConfig.hadesProviderId;
        int tartarusProvider = OccultWhispersConfig.tartarusProviderId == 0 ? tartarus : OccultWhispersConfig.tartarusProviderId;
        if (hades == tartarus || DimensionManager.isDimensionRegistered(hades)
                || DimensionManager.isDimensionRegistered(tartarus)) {
            throw RegistryIdGuard.conflict("Occult Whispers needs two distinct, unused dimension IDs: "
                    + hades + " for Hades and " + tartarus + " for Tartarus.");
        }
        if (hadesId == tartarusId) {
            throw RegistryIdGuard.conflict("Occult Whispers needs two distinct biome IDs: "
                    + hadesId + " for Hades and " + tartarusId + " for Tartarus.");
        }
        RegistryIdGuard.requireFreeBiomeId(hadesId, "Meadows of Asphodel", "occultwhispers.HadesBiomeId");
        RegistryIdGuard.requireFreeBiomeId(tartarusId, "Tartarus", "occultwhispers.TartarusBiomeId");
        if (hadesProvider == tartarusProvider) {
            throw RegistryIdGuard.conflict("Occult Whispers needs distinct HadesProviderId and TartarusProviderId values.");
        }
        if (!DimensionManager.registerProviderType(hadesProvider, Hades.class, false)) {
            throw RegistryIdGuard.conflict("The Hades provider ID " + hadesProvider + " is in use (occultwhispers.HadesProviderId).");
        }
        if (!DimensionManager.registerProviderType(tartarusProvider, Tartarus.class, false)) {
            DimensionManager.unregisterProviderType(hadesProvider);
            throw RegistryIdGuard.conflict("The Tartarus provider ID " + tartarusProvider + " is in use (occultwhispers.TartarusProviderId).");
        }
        Block land = hadesLand = registerTerrain("hades_land", 1.5F);
        Block brick = hadesBrick = registerTerrain("hades_brick", 2.0F);
        GameRegistry.addRecipe(new ItemStack(brick, 4), "SS", "SS", 'S', land);
        homewardBone = new HomewardBone();
        GameRegistry.registerItem(homewardBone, "occultwhispers_homeward_bone");
        GameRegistry.addShapelessRecipe(new ItemStack(homewardBone), Items.bone, HadesRites.soulCharm);
        tartarusGate = new TartarusGate();
        GameRegistry.registerBlock(tartarusGate, "occultwhispers_tartarus_gate");
        hadesBiome = new RealmBiome(hadesId, false, land).setBiomeName("Meadows of Asphodel");
        tartarusBiome = new RealmBiome(tartarusId, true, land).setBiomeName("Tartarus");
        DimensionManager.registerDimension(hades, hadesProvider);
        DimensionManager.registerDimension(tartarus, tartarusProvider);
        ConfiguredMobSpawns.registerDedicatedSpawnBiome(hadesId, hades);
        ConfiguredMobSpawns.registerDedicatedSpawnBiome(tartarusId, tartarus);
        MinecraftForge.TERRAIN_GEN_BUS.register(new TartarusLakes());
    }

    public static final class TartarusLakes {
        @SubscribeEvent
        public void onPopulate(PopulateChunkEvent.Populate event) {
            if (event.type == PopulateChunkEvent.Populate.EventType.LAKE && event.world.provider instanceof Tartarus) {
                event.setResult(Event.Result.DENY);
            }
        }
    }

    static boolean contains(World world) {
        return world.provider instanceof RealmProvider;
    }

    static void enter(EntityPlayerMP player, BaphometStatue circles, int x, int y, int z) {
        World world = player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"hades".equals(data.cult) || data.faith < 500 || !data.hasMana(player, 20)
                || !player.inventory.hasItem(homewardBone) || !player.inventory.hasItem(HadesRites.soulCharm)
                || !player.inventory.hasItem(DIAMOND_ORE) || !player.inventory.hasItem(IRON_BLOCK)
                || !circles.hasMarks(world, x, y, z)) {
            CultStatue.tell(player, "underworld.requirements");
            return;
        }
        if (travel(player, OccultWhispersConfig.hadesDimensionId)) {
            data.spendMana(player, 20);
            data.faith -= 50;
            if (!player.capabilities.isCreativeMode) {
                player.inventory.consumeInventoryItem(HadesRites.soulCharm);
                player.inventory.consumeInventoryItem(DIAMOND_ORE);
                player.inventory.consumeInventoryItem(IRON_BLOCK);
            }
        }
    }

    private static boolean travel(EntityPlayerMP player, int dimension) {
        if (player.ridingEntity != null || player.riddenByEntity != null || player.playerNetServerHandler == null) {
            CultStatue.tell(player, "underworld.travel_blocked");
            return false;
        }
        WorldServer destination = player.mcServer.worldServerForDimension(dimension);
        ChunkCoordinates landing = destination == null ? null : findLanding(destination);
        if (landing == null) {
            CultStatue.tell(player, "underworld.no_landing");
            return false;
        }
        player.mcServer.getConfigurationManager().transferPlayerToDimension(player, dimension,
                new Teleporter(destination) {
                    @Override
                    public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {
                        entity.setLocationAndAngles(landing.posX + 0.5, landing.posY, landing.posZ + 0.5,
                                yaw, entity.rotationPitch);
                        entity.motionX = entity.motionY = entity.motionZ = 0;
                        entity.fallDistance = 0;
                    }
                });
        return player.worldObj == destination;
    }

    static ChunkCoordinates findLanding(WorldServer world) {
        boolean realm = contains(world);
        ChunkCoordinates spawn = world.getSpawnPoint();
        int x = realm ? 8 : spawn.posX;
        int z = realm ? 8 : spawn.posZ;
        // Explicit travel can load the target chunk. Keep the search inside that single chunk.
        world.theChunkProviderServer.loadChunk(x >> 4, z >> 4);
        int baseX = x & ~15;
        int baseZ = z & ~15;
        for (int radius = 0; radius <= 15; radius++) {
            int west = Math.max(baseX, x - radius), east = Math.min(baseX + 15, x + radius);
            int north = Math.max(baseZ, z - radius), south = Math.min(baseZ + 15, z + radius);
            for (int landingZ = north; landingZ <= south; landingZ++) {
                for (int landingX = west; landingX <= east; landingX++) {
                    if (Math.max(Math.abs(landingX - x), Math.abs(landingZ - z)) != radius) continue;
                    int y = world.getTopSolidOrLiquidBlock(landingX, landingZ);
                    if (safeLanding(world, landingX, y, landingZ)) {
                        return new ChunkCoordinates(landingX, y, landingZ);
                    }
                }
            }
        }
        // Generation creates a small landing at the realm origin, including over ocean terrain.
        return realm && safeLanding(world, 8, LANDING_HEIGHT, 8)
                ? new ChunkCoordinates(8, LANDING_HEIGHT, 8) : null;
    }

    private static boolean safeLanding(World world, int x, int y, int z) {
        if (y <= 0 || y >= world.getActualHeight() - 1) {
            return false;
        }
        Block floor = world.getBlock(x, y - 1, z);
        return floor.getMaterial().isSolid() && floor.isOpaqueCube() && floor != Blocks.cactus
                && passable(world, x, y, z) && passable(world, x, y + 1, z);
    }

    private static boolean passable(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return !block.getMaterial().isLiquid() && block != Blocks.fire && block != Blocks.web
                && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
    }

    private static Block registerTerrain(String name, float hardness) {
        Block block = new Block(Material.rock) {}
                .setBlockName("riftflux.occultwhispers." + name).setBlockTextureName("riftflux:occultwhispers/" + name)
                .setHardness(hardness).setStepSound(Block.soundTypeStone).setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(block, "occultwhispers_" + name);
        return block;
    }

    private static final class HomewardBone extends Item {
        HomewardBone() {
            setUnlocalizedName("riftflux.occultwhispers.homeward_bone");
            setTextureName("bone");
            setMaxStackSize(16);
            setCreativeTab(CreativeTabs.tabTools);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote && contains(world) && player instanceof EntityPlayerMP
                    && travel((EntityPlayerMP) player, 0) && !player.capabilities.isCreativeMode) {
                --stack.stackSize;
            }
            return stack;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.homeward_bone"));
        }
    }

    private static final class TartarusGate extends Block {
        TartarusGate() {
            super(Material.rock);
            setBlockName("riftflux.occultwhispers.tartarus_gate");
            setBlockTextureName("riftflux:occultwhispers/tartarus_gate");
            setBlockUnbreakable();
            setResistance(6000000.0F);
            setLightLevel(0.5F);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                int side, float hitX, float hitY, float hitZ) {
            if (!world.isRemote && world.provider instanceof Hades && player instanceof EntityPlayerMP) {
                if (!player.inventory.hasItem(homewardBone)) {
                    CultStatue.tell(player, "underworld.bone_required");
                } else {
                    travel((EntityPlayerMP) player, OccultWhispersConfig.tartarusDimensionId);
                }
            }
            return true;
        }
    }

    private static final class RealmBiome extends BiomeGenBase {
        RealmBiome(int id, boolean tartarus, Block land) {
            super(id);
            spawnableMonsterList.clear();
            spawnableCreatureList.clear();
            spawnableWaterCreatureList.clear();
            spawnableCaveCreatureList.clear();
            if (tartarus) {
                topBlock = land;
                fillerBlock = land;
                theBiomeDecorator.generateLakes = false;
                heightVariation = 1.0F;
                setTemperatureRainfall(2.0F, 0.0F);
                setDisableRain();
            } else {
                theBiomeDecorator.flowersPerChunk = 27;
                theBiomeDecorator.grassPerChunk = 48;
                theBiomeDecorator.reedsPerChunk = 1;
            }
        }
    }

    public static final class Hades extends RealmProvider {
        public Hades() {
            super(false);
        }
    }

    public static final class Tartarus extends RealmProvider {
        public Tartarus() {
            super(true);
        }
    }

    public abstract static class RealmProvider extends WorldProvider {
        private final boolean tartarus;

        RealmProvider(boolean tartarus) {
            this.tartarus = tartarus;
        }

        @Override
        protected void registerWorldChunkManager() {
            worldChunkMgr = new WorldChunkManagerHell(tartarus ? tartarusBiome : hadesBiome, tartarus ? 0 : 0.5F);
            isHellWorld = !tartarus;
            hasNoSky = true;
        }

        @Override
        public IChunkProvider createChunkGenerator() {
            return new UnderworldTerrain(worldObj, tartarus);
        }

        @Override
        public String getDimensionName() {
            return tartarus ? "Tartarus" : "Meadows of Asphodel";
        }

        @Override
        public boolean isSurfaceWorld() {
            return !tartarus;
        }

        @Override
        public boolean canCoordinateBeSpawn(int x, int z) {
            return false;
        }

        @Override
        public boolean canRespawnHere() {
            return false;
        }

        @Override
        public int getActualHeight() {
            return 256;
        }

        @Override
        public float calculateCelestialAngle(long worldTime, float partialTicks) {
            return tartarus ? 0.5F : 0.65F;
        }

        @Override
        protected void generateLightBrightnessTable() {
            for (int light = 0; light < lightBrightnessTable.length; light++) {
                float dark = 1.0F - light / 15.0F;
                lightBrightnessTable[light] = ((1.0F - dark) / (dark * 3.0F + 1.0F)) * 0.9F + 0.1F;
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public Vec3 getFogColor(float angle, float timer) {
            return Vec3.createVectorHelper(tartarus ? 0.01 : 0, 0.01, 0.01);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public boolean doesXZShowFog(int x, int z) {
            return true;
        }
    }

    private static final class UnderworldTerrain extends ChunkProviderGenerate {
        private final World world;
        private final MapGenNetherBridge fortress;
        private final boolean tartarus;
        private final java.util.Random structureRandom = new java.util.Random(0);

        UnderworldTerrain(World world, boolean tartarus) {
            super(world, world.getSeed(), !tartarus && world.getWorldInfo().isMapFeaturesEnabled());
            this.world = world;
            this.tartarus = tartarus;
            fortress = tartarus && OccultWhispersConfig.generateTartarusNetherFortresses
                    && world.getWorldInfo().isMapFeaturesEnabled() ? (MapGenNetherBridge)
                    TerrainGen.getModdedMapGen(new MapGenNetherBridge(), InitMapGenEvent.EventType.NETHER_BRIDGE) : null;
        }

        @Override
        public void func_147424_a(int x, int z, Block[] blocks) {
            super.func_147424_a(x, z, blocks);
            if (tartarus) {
                for (int i = 0; i < blocks.length; i++) {
                    if (blocks[i] == Blocks.water) {
                        blocks[i] = Blocks.lava;
                    }
                }
            }
            if (x == 0 && z == 0) {
                for (int dx = 6; dx <= 10; dx++) {
                    for (int dz = 6; dz <= 10; dz++) {
                        int column = (dx << 12) | (dz << 8);
                        Block floor = blocks[column + LANDING_HEIGHT - 1];
                        if ((floor == null || floor.getMaterial().isLiquid()) && blocks[column + LANDING_HEIGHT] == null
                                && blocks[column + LANDING_HEIGHT + 1] == null) {
                            blocks[column + LANDING_HEIGHT - 1] = Blocks.stonebrick;
                        }
                    }
                }
            }
            if (fortress != null) {
                fortress.func_151539_a(this, world, x, z, blocks);
            }
        }

        @Override
        public void populate(IChunkProvider provider, int x, int z) {
            super.populate(provider, x, z);
            if (fortress != null) {
                structureRandom.setSeed(world.getSeed() ^ (x * 341873128712L) ^ (z * 132897987541L));
                fortress.generateStructuresInChunk(world, structureRandom, x, z);
            }
            if (!world.getWorldInfo().isMapFeaturesEnabled() || !isStructureChunk(x, z)) {
                return;
            }
            if (tartarus) {
                int bx = (x << 4) + 8;
                int bz = (z << 4) + 8;
                if (((x >> 3) + (z >> 3)) % 3 == 0 && OccultSatanism.generateArena(world, bx, bz, hadesBrick)) return;
                if (!OccultHellHouse.place(world, hadesLand, hadesBrick, bx, bz)) {
                    OccultHellHouse.place(world, hadesLand, hadesBrick, bx - 4, bz - 4);
                }
            } else {
                placeTartarusGate(x, z);
            }
        }

        private boolean isStructureChunk(int chunkX, int chunkZ) {
            // One candidate per 8x8 region, chosen independently of other decorators.
            int regionX = chunkX >> 3;
            int regionZ = chunkZ >> 3;
            long salt = tartarus ? 0x2a630d30cL : 0L;
            structureRandom.setSeed(world.getSeed() ^ (regionX * 341873128712L) ^ (regionZ * 132897987541L) ^ salt);
            return (chunkX & 7) == structureRandom.nextInt(8) && (chunkZ & 7) == structureRandom.nextInt(8);
        }

        private void placeTartarusGate(int chunkX, int chunkZ) {
            int x = (chunkX << 4) + 8;
            int z = (chunkZ << 4) + 8;
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (y < 4 || y >= world.getActualHeight() - 3) {
                return;
            }
            // Keep the entire shrine in the candidate chunk and leave water and trees in place.
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (!safeLanding(world, x + dx, y, z + dz)) {
                        return;
                    }
                }
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean center = dx == 0 && dz == 0;
                    world.setBlock(x + dx, y - 1, z + dz, center ? tartarusGate : Blocks.stonebrick, 0, 2);
                    if (!center) {
                        world.setBlock(x + dx, y, z + dz, Blocks.stonebrick, 0, 2);
                    }
                }
            }
        }

        @Override
        public void recreateStructures(int x, int z) {
            super.recreateStructures(x, z);
            if (fortress != null) {
                fortress.func_151539_a(this, world, x, z, null);
            }
        }
    }
}
