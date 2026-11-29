/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.Event$Result
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockFalling
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.EntityList
 *  net.minecraft.entity.EntityList$EntityEggInfo
 *  net.minecraft.entity.monster.EntitySpider
 *  net.minecraft.entity.monster.EntityWitch
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.gen.feature.WorldGenerator
 *  net.minecraftforge.event.entity.living.LivingSpawnEvent$CheckSpawn
 *  net.minecraftforge.event.entity.player.FillBucketEvent
 *  net.minecraftforge.event.terraingen.DecorateBiomeEvent$Decorate
 *  net.minecraftforge.event.terraingen.DecorateBiomeEvent$Decorate$EventType
 *  net.minecraftforge.event.terraingen.DecorateBiomeEvent$Post
 *  net.minecraftforge.event.terraingen.InitMapGenEvent
 *  net.minecraftforge.event.terraingen.InitMapGenEvent$EventType
 *  net.minecraftforge.event.world.WorldEvent$Load
 *  net.minecraftforge.event.world.WorldEvent$Unload
 */
package diversity.proxy;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import diversity.MapGenCaveDiversity;
import diversity.MapGenStructureDiversity;
import diversity.MapGenVillageDiversity;
import diversity.configurations.AConfigTool;
import diversity.configurations.ConfigVillager;
import diversity.entity.EntityWorshipper;
import diversity.suppliers.EnumBlock;
import diversity.suppliers.EnumCave;
import diversity.suppliers.EnumItem;
import diversity.suppliers.EnumStructure;
import diversity.suppliers.EnumVillage;
import diversity.utils.VillageData;
import diversity.utils.CaveVoxelCache;
import diversity.world.WorldGenBlueMushroom;
import diversity.world.WorldGenBlueVine;
import diversity.world.WorldGenFungus;
import diversity.world.WorldGenPhosMushroom;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.world.WorldEvent;

public class ServerHandler {
    private static final int MAX_PENDING_MUSHROOM_CHUNKS_PER_WORLD = 4096;
    private final WorldGenerator blueMushroom = new WorldGenBlueMushroom();
    private final WorldGenerator phosMushroom = new WorldGenPhosMushroom();
    private final WorldGenerator vineMushroom = new WorldGenBlueVine();
    private final WorldGenerator fungusGen = new WorldGenFungus(1, 1);
    private static final Map<World, HashSet2D> pendingMushroomChunks = new WeakHashMap<World, HashSet2D>();
    private static final Map<Block, Item> buckets = new it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<Block, Item>();

    @SubscribeEvent
    public void OnInitMapGen(InitMapGenEvent event) {
        if (InitMapGenEvent.EventType.VILLAGE == event.type && event.newGen instanceof MapGenVillage) {
            event.newGen = new MapGenVillageDiversity((MapGenVillage)event.newGen);
        } else if (InitMapGenEvent.EventType.SCATTERED_FEATURE == event.type
                && event.newGen instanceof MapGenScatteredFeature) {
            event.newGen = new MapGenStructureDiversity((MapGenScatteredFeature)event.newGen);
        }
    }

    @SubscribeEvent
    public void OnWorldUnload(WorldEvent.Unload event) {
        synchronized (pendingMushroomChunks) {
            pendingMushroomChunks.remove(event.world);
        }
        VillageData.clear();
        CaveVoxelCache.clear();
    }

    @SubscribeEvent
    public void OnWorldLoad(WorldEvent.Load event) {
        EnumStructure.load();
        EnumCave.load();
        EnumVillage.load();
        if ("true".equalsIgnoreCase(ConfigVillager.REMOVE_VANILLA_SPAWN_EGG.getStringConfig())) {
            if (EntityList.entityEggs.containsKey(120)) {
                EntityList.entityEggs.remove(120);
            }
        } else if (!EntityList.entityEggs.containsKey(120)) {
            EntityList.entityEggs.put(120, new EntityList.EntityEggInfo(120, 5651507, 12422002));
        }
    }

    @SubscribeEvent
    public void OnSpawnEntity(LivingSpawnEvent.CheckSpawn event) {
        // Runs for every spawn attempt: Diversity caves, dens and worshippers only exist in enabled dimensions.
        if (!com.voidsrift.riftflux.diversity.DiversityConfig.isStructureDimensionAllowed(event.world.provider.dimensionId)) {
            return;
        }
        int x = net.minecraft.util.MathHelper.floor_double(event.x);
        int y = net.minecraft.util.MathHelper.floor_double(event.y);
        int z = net.minecraft.util.MathHelper.floor_double(event.z);
        Block floorBlock = Blocks.air;
        // Spawn positions sit on their floor; a short scan finds it without walking air columns to bedrock.
        int lowestY = Math.max(0, y - 4);
        for (int tempY = Math.min(255, y); tempY >= lowestY; --tempY) {
            Block candidate = event.world.getBlock(x, tempY, z);
            if (candidate == Blocks.air || candidate instanceof BlockFalling) {
                continue;
            }
            floorBlock = candidate;
            break;
        }
        boolean diversityFloor = floorBlock == EnumBlock.fungal.block
                || floorBlock == EnumBlock.blue_mushroom_cap.block
                || floorBlock == EnumBlock.phos_mushroom_cap.block
                || floorBlock == EnumBlock.phos_water.block
                || floorBlock == EnumBlock.blue_mushroom.block
                || floorBlock == EnumBlock.phos_mushroom.block
                || floorBlock == EnumBlock.blue_vine.block;
        if (diversityFloor) {
            if (event.entity instanceof EntityWitch || event.entity instanceof EntityWorshipper) {
                event.setResult(Event.Result.ALLOW);
            } else {
                event.setResult(Event.Result.DENY);
            }
        } else if (event.entity instanceof EntityWorshipper) {
            event.setResult(Event.Result.DENY);
        }
        if (event.entity instanceof EntitySpider
                && event.world.getBlock(x, y, z) == Blocks.web) {
            event.setResult(Event.Result.ALLOW);
        }
    }

    @SubscribeEvent
    public void OnDecorate(DecorateBiomeEvent.Decorate event) {
        if ((event.type == DecorateBiomeEvent.Decorate.EventType.BIG_SHROOM
                || event.type == DecorateBiomeEvent.Decorate.EventType.SHROOM
                || event.type == DecorateBiomeEvent.Decorate.EventType.GRASS)
                && isMushroomChunk(event.world, event.chunkX, event.chunkZ)) {
                int y;
                int z;
                int x;
                int j;
                if (event.type == DecorateBiomeEvent.Decorate.EventType.BIG_SHROOM) {
                    block1: for (j = 0; j < 3; ++j) {
                        x = event.chunkX + event.rand.nextInt(16) + 8;
                        z = event.chunkZ + event.rand.nextInt(16) + 8;
                        for (y = 20; y < 50; ++y) {
                            if (!event.world.getBlock(x, y, z).equals(EnumBlock.fungal.block)) continue;
                            if (event.rand.nextInt(8) == 0) {
                                this.phosMushroom.generate(event.world, event.rand, x, y + 1, z);
                                continue block1;
                            }
                            this.blueMushroom.generate(event.world, event.rand, x, y + 1, z);
                            continue block1;
                        }
                    }
                    return;
                } else if (event.type == DecorateBiomeEvent.Decorate.EventType.SHROOM) {
                    for (j = 0; j < 10; ++j) {
                        x = event.chunkX + event.rand.nextInt(16) + 8;
                        z = event.chunkZ + event.rand.nextInt(16) + 8;
                        for (y = 20; y < 50; ++y) {
                            if (!event.world.getBlock(x, y, z).equals(EnumBlock.fungal.block) || !event.world.getBlock(x, y + 1, z).equals(Blocks.air)) continue;
                            if (event.rand.nextInt(8) == 0) {
                                event.world.setBlock(x, y + 1, z, EnumBlock.phos_mushroom.block);
                                continue;
                            }
                            event.world.setBlock(x, y + 1, z, EnumBlock.blue_mushroom.block);
                        }
                    }
                    if (diversity.world.GlowshroomGeneration.cavesActive()) {
                        diversity.world.GlowshroomGeneration.decorateCave(event.world, event.rand, event.chunkX, event.chunkZ);
                    }
                    return;
                }
                // ~7.7k positions x up to 7 reads per mushroom-biome chunk: read through the current chunk.
                com.voidsrift.riftflux.util.ChunkBlockReader reader = new com.voidsrift.riftflux.util.ChunkBlockReader(event.world);
                for (int tempX = 8; tempX < 24; ++tempX) {
                    for (int tempZ = 8; tempZ < 24; ++tempZ) {
                        int tempY;
                        int x2 = event.chunkX + tempX;
                        int z2 = event.chunkZ + tempZ;
                        for (tempY = 30; tempY < 60; ++tempY) {
                            if (!reader.get(x2, tempY, z2).getMaterial().equals(Material.air) || !reader.get(x2, tempY - 1, z2).getMaterial().equals(Material.air) || !reader.get(x2, tempY + 1, z2).getMaterial().equals(Material.air) || !reader.get(x2 + 1, tempY, z2).equals(Blocks.stone) && !reader.get(x2 - 1, tempY, z2).equals(Blocks.stone) && !reader.get(x2, tempY, z2 + 1).equals(Blocks.stone) && !reader.get(x2, tempY, z2 - 1).equals(Blocks.stone) || event.rand.nextInt(40) != 0) continue;
                            int startDirection = event.rand.nextInt(4);
                            for (int directionOffset = 0; directionOffset < 4; ++directionOffset) {
                                int direction = (startDirection + directionOffset) & 3;
                                int targetX = x2 + (direction == 0 ? -1 : direction == 1 ? 1 : 0);
                                int targetZ = z2 + (direction == 2 ? -1 : direction == 3 ? 1 : 0);
                                if (targetX < event.chunkX + 8 || targetX >= event.chunkX + 24
                                        || targetZ < event.chunkZ + 8 || targetZ >= event.chunkZ + 24
                                        || reader.get(targetX, tempY, targetZ).getMaterial() != Material.rock) {
                                    continue;
                                }
                                this.fungusGen.generate(event.world, event.rand, targetX, tempY, targetZ);
                                break;
                            }
                        }
                        if (event.rand.nextInt(5) != 0) continue;
                        for (tempY = 30; tempY < 60; ++tempY) {
                            if (!reader.get(x2, tempY, z2).equals(Blocks.air) || !reader.get(x2, tempY + 1, z2).getMaterial().equals(Material.rock)) continue;
                            this.vineMushroom.generate(event.world, event.rand, x2, tempY, z2);
                        }
                    }
                }
        }
    }

    @SubscribeEvent
    public void OnPostDecorate(DecorateBiomeEvent.Post event) {
        synchronized (pendingMushroomChunks) {
            HashSet2D chunks = pendingMushroomChunks.get(event.world);
            if (chunks == null) {
                return;
            }
            chunks.remove(event.chunkX, event.chunkZ);
            if (chunks.isEmpty()) {
                pendingMushroomChunks.remove(event.world);
            }
        }
    }

    public static void markMushroomChunk(World world, int chunkBlockX, int chunkBlockZ) {
        if (world == null) {
            return;
        }
        synchronized (pendingMushroomChunks) {
            HashSet2D chunks = pendingMushroomChunks.get(world);
            if (chunks == null) {
                chunks = new HashSet2D();
                pendingMushroomChunks.put(world, chunks);
            }
            if (chunks.size() >= MAX_PENDING_MUSHROOM_CHUNKS_PER_WORLD) {
                chunks.clear();
            }
            chunks.add(chunkBlockX, chunkBlockZ);
        }
    }

    private static boolean isMushroomChunk(World world, int chunkBlockX, int chunkBlockZ) {
        synchronized (pendingMushroomChunks) {
            HashSet2D chunks = pendingMushroomChunks.get(world);
            return chunks != null && chunks.contains(chunkBlockX, chunkBlockZ);
        }
    }

    @SubscribeEvent
    public void onBucketFill(FillBucketEvent event) {
        Block block = event.world.getBlock(event.target.blockX, event.target.blockY, event.target.blockZ);
        if (event.world.getBlockMetadata(event.target.blockX, event.target.blockY, event.target.blockZ) == 0) {
            for (Block bukketBlock : buckets.keySet()) {
                ItemStack result;
                if (!block.equals(bukketBlock)) continue;
                event.world.setBlockToAir(event.target.blockX, event.target.blockY, event.target.blockZ);
                event.result = result = new ItemStack(buckets.get(bukketBlock));
                event.setResult(Event.Result.ALLOW);
                return;
            }
        }
    }

    static {
        buckets.put(EnumBlock.phos_water.block, EnumItem.phos_water_bucket.item);
        buckets.put(EnumBlock.poison_water.block, EnumItem.poison_water_bucket.item);
    }
}
