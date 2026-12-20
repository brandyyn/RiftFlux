package com.voidsrift.riftflux.morecreeps.world;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Minimal 1.7.10 reader and placer for the 1.12.2 structure-block templates ({@code assets/morecreeps/structures/*.nbt})
 * that the revival pasted with {@code net.minecraft.world.gen.structure.template.Template}.
 *
 * <p>The 1.12.2 callers always used default placement settings (no rotation, no mirror, no integrity), so only
 * straight placement is supported. Block states are mapped through an explicit table of the states that appear in the
 * shipped templates; anything else is logged once and skipped rather than guessed. Tile entity data (chests, spawners)
 * and entity data are rewritten to their 1.7.10 forms while the template is loaded.</p>
 */
public final class CreepsStructureTemplate {
    private static final Logger LOGGER = LogManager.getLogger("RiftFlux|MoreCreeps");
    private static final String RESOURCE_ROOT = "/assets/" + MoreCreeps.MODID + "/structures/";

    /**
     * Soft references: a parsed castle is a couple of megabytes and structures generate rarely, so the JVM may drop
     * a template under memory pressure; it is read again on its next use.
     */
    private static final Map<String, SoftReference<CreepsStructureTemplate>> CACHE =
            new Object2ObjectOpenHashMap<String, SoftReference<CreepsStructureTemplate>>();
    private static final Set<String> FAILED = new ObjectOpenHashSet<String>();
    private static final Set<String> WARNED = new ObjectOpenHashSet<String>();

    /** 1.12.2-only attribute names; 1.7.10 would log "Ignoring unknown attribute" for each of them per entity. */
    private static final Set<String> DROPPED_ATTRIBUTES = new ObjectOpenHashSet<String>();

    static {
        DROPPED_ATTRIBUTES.add("generic.armor");
        DROPPED_ATTRIBUTES.add("generic.armorToughness");
        DROPPED_ATTRIBUTES.add("generic.attackSpeed");
        DROPPED_ATTRIBUTES.add("generic.luck");
        DROPPED_ATTRIBUTES.add("generic.flyingSpeed");
        DROPPED_ATTRIBUTES.add("forge.swimSpeed");
    }

    private static final int NBT_INT = 3;
    private static final int NBT_FLOAT = 5;
    private static final int NBT_DOUBLE = 6;
    private static final int NBT_STRING = 8;
    private static final int NBT_COMPOUND = 10;

    public final String name;
    public final int sizeX;
    public final int sizeY;
    public final int sizeZ;

    /** Per palette entry; a {@code null} block marks an unmapped state whose blocks are skipped. */
    private final Block[] paletteBlocks;
    private final int[] paletteMeta;

    private final int[] blockX;
    private final int[] blockY;
    private final int[] blockZ;
    private final int[] blockState;
    /** 1.7.10 tile entity NBT without coordinates, or {@code null}. */
    private final NBTTagCompound[] blockTileData;

    private final double[] entityX;
    private final double[] entityY;
    private final double[] entityZ;
    /** 1.7.10 entity NBT without position and UUID. */
    private final NBTTagCompound[] entityData;

    private CreepsStructureTemplate(String name, NBTTagCompound root) {
        this.name = name;

        int[] size = readIntList(root.getTagList("size", NBT_INT), 3);
        sizeX = size[0];
        sizeY = size[1];
        sizeZ = size[2];

        NBTTagList palette = root.getTagList("palette", NBT_COMPOUND);
        paletteBlocks = new Block[palette.tagCount()];
        paletteMeta = new int[palette.tagCount()];
        for (int i = 0; i < palette.tagCount(); i++) {
            NBTTagCompound entry = palette.getCompoundTagAt(i);
            mapState(entry.getString("Name"), entry.getCompoundTag("Properties"), i);
        }

        NBTTagList blocks = root.getTagList("blocks", NBT_COMPOUND);
        int count = blocks.tagCount();
        blockX = new int[count];
        blockY = new int[count];
        blockZ = new int[count];
        blockState = new int[count];
        blockTileData = new NBTTagCompound[count];
        for (int i = 0; i < count; i++) {
            NBTTagCompound entry = blocks.getCompoundTagAt(i);
            int[] pos = readIntList(entry.getTagList("pos", NBT_INT), 3);
            blockX[i] = pos[0];
            blockY[i] = pos[1];
            blockZ[i] = pos[2];
            int state = entry.getInteger("state");
            if (state < 0 || state >= paletteBlocks.length) {
                throw new IllegalStateException("Structure " + name + " references palette entry " + state
                        + " but its palette has " + paletteBlocks.length + " entries");
            }
            blockState[i] = state;
            if (entry.hasKey("nbt", NBT_COMPOUND) && paletteBlocks[state] != null) {
                blockTileData[i] = translateTileEntity(entry.getCompoundTag("nbt"));
            }
        }

        NBTTagList entities = root.getTagList("entities", NBT_COMPOUND);
        List<NBTTagCompound> data = new ArrayList<NBTTagCompound>();
        List<double[]> positions = new ArrayList<double[]>();
        for (int i = 0; i < entities.tagCount(); i++) {
            NBTTagCompound entry = entities.getCompoundTagAt(i);
            NBTTagCompound translated = translateEntity(entry.getCompoundTag("nbt"));
            if (translated == null) {
                continue;
            }
            NBTTagList pos = entry.getTagList("pos", NBT_DOUBLE);
            positions.add(new double[]{pos.func_150309_d(0), pos.func_150309_d(1), pos.func_150309_d(2)});
            data.add(translated);
        }
        entityX = new double[data.size()];
        entityY = new double[data.size()];
        entityZ = new double[data.size()];
        entityData = data.toArray(new NBTTagCompound[data.size()]);
        for (int i = 0; i < entityData.length; i++) {
            double[] pos = positions.get(i);
            entityX[i] = pos[0];
            entityY[i] = pos[1];
            entityZ[i] = pos[2];
        }
    }

    /**
     * Returns the cached template {@code assets/morecreeps/structures/<name>.nbt}, loading it on first use, or
     * {@code null} if it is missing or unreadable (logged once).
     */
    public static synchronized CreepsStructureTemplate get(String name) {
        SoftReference<CreepsStructureTemplate> cached = CACHE.get(name);
        CreepsStructureTemplate template = cached == null ? null : cached.get();
        if (template != null || FAILED.contains(name)) {
            return template;
        }

        String path = RESOURCE_ROOT + name + ".nbt";
        InputStream stream = CreepsStructureTemplate.class.getResourceAsStream(path);
        if (stream == null) {
            LOGGER.error("More Creeps structure template {} is missing", path);
            FAILED.add(name);
            return null;
        }

        try {
            // readCompressed closes the stream.
            template = new CreepsStructureTemplate(name, CompressedStreamTools.readCompressed(stream));
        } catch (IOException e) {
            LOGGER.error("Could not read More Creeps structure template " + path, e);
            FAILED.add(name);
            return null;
        }

        CACHE.put(name, new SoftReference<CreepsStructureTemplate>(template));
        return template;
    }

    /** True when every chunk under the template placed at the origin, grown by {@code margin} blocks, is loaded. */
    public boolean isAreaLoaded(World world, int originX, int originY, int originZ, int margin) {
        return world.checkChunksExist(originX - margin, originY - margin, originZ - margin,
                originX + sizeX - 1 + margin, originY + sizeY - 1 + margin, originZ + sizeZ - 1 + margin);
    }

    /**
     * Places the template like 1.12.2 {@code Template.addBlocksToWorld} with default settings: every block (air
     * included) with flag 2 in file order (full blocks, then tile entity blocks, then attached blocks), tile entity
     * data, then a neighbour update for every placed block, then the entities. Neighbour updates touch blocks one step
     * outside the template, so callers must make sure that margin is loaded ({@link #isAreaLoaded} with margin 1).
     */
    public void addBlocksToWorld(World world, int originX, int originY, int originZ, boolean includeEntities) {
        int count = blockState.length;
        boolean[] placed = new boolean[count];

        for (int i = 0; i < count; i++) {
            int state = blockState[i];
            Block block = paletteBlocks[state];
            if (block == null) {
                continue;
            }
            int x = originX + blockX[i];
            int y = originY + blockY[i];
            int z = originZ + blockZ[i];
            if (!world.setBlock(x, y, z, block, paletteMeta[state], 2)) {
                continue;
            }
            placed[i] = true;
            if (blockTileData[i] != null) {
                applyTileEntity(world, x, y, z, blockTileData[i]);
            }
        }

        for (int i = 0; i < count; i++) {
            if (placed[i]) {
                world.notifyBlocksOfNeighborChange(originX + blockX[i], originY + blockY[i], originZ + blockZ[i],
                        paletteBlocks[blockState[i]]);
            }
        }

        if (includeEntities) {
            addEntitiesToWorld(world, originX, originY, originZ);
        }
    }

    /**
     * Places only the template columns inside world X {@code minX..maxX}, Z {@code minZ..maxZ} (one population window
     * of a {@link SlicedStructure}), with flag 2 and no neighbour updates, so nothing outside the window is touched
     * and blocks of neighbouring slices that are not built yet are not disturbed. A torch belongs to the slice that
     * holds the block it hangs on (at most one block outside the window), so it is never placed before its support.
     * Entities are not placed.
     */
    public void addBlocksToWorldClipped(World world, int originX, int originY, int originZ,
                                        int minX, int minZ, int maxX, int maxZ) {
        int count = blockState.length;
        for (int i = 0; i < count; i++) {
            int state = blockState[i];
            Block block = paletteBlocks[state];
            if (block == null) {
                continue;
            }
            int x = originX + blockX[i];
            int z = originZ + blockZ[i];
            int ownerX = x;
            int ownerZ = z;
            if (block == Blocks.torch) {
                switch (paletteMeta[state]) {
                    case 1:
                        ownerX = x - 1;
                        break;
                    case 2:
                        ownerX = x + 1;
                        break;
                    case 3:
                        ownerZ = z - 1;
                        break;
                    case 4:
                        ownerZ = z + 1;
                        break;
                    default:
                        break;
                }
            }
            if (ownerX < minX || ownerX > maxX || ownerZ < minZ || ownerZ > maxZ) {
                continue;
            }
            int y = originY + blockY[i];
            if (world.setBlock(x, y, z, block, paletteMeta[state], 2) && blockTileData[i] != null) {
                applyTileEntity(world, x, y, z, blockTileData[i]);
            }
        }
    }

    /** Template-relative positions of every block of the given type, in file order. */
    public List<ChunkCoordinates> getPositionsOf(Block block) {
        List<ChunkCoordinates> result = new ArrayList<ChunkCoordinates>();
        for (int i = 0; i < blockState.length; i++) {
            if (paletteBlocks[blockState[i]] == block) {
                result.add(new ChunkCoordinates(blockX[i], blockY[i], blockZ[i]));
            }
        }
        return result;
    }

    private void addEntitiesToWorld(World world, int originX, int originY, int originZ) {
        for (int i = 0; i < entityData.length; i++) {
            double x = originX + entityX[i];
            double y = originY + entityY[i];
            double z = originZ + entityZ[i];

            NBTTagCompound tag = (NBTTagCompound) entityData[i].copy();
            NBTTagList pos = new NBTTagList();
            pos.appendTag(new NBTTagDouble(x));
            pos.appendTag(new NBTTagDouble(y));
            pos.appendTag(new NBTTagDouble(z));
            tag.setTag("Pos", pos);
            UUID uuid = UUID.randomUUID();
            tag.setLong("UUIDMost", uuid.getMostSignificantBits());
            tag.setLong("UUIDLeast", uuid.getLeastSignificantBits());
            tag.setInteger("Dimension", world.provider.dimensionId);

            Entity entity = EntityList.createEntityFromNBT(tag, world);
            if (entity == null) {
                warnOnce("entity-create:" + tag.getString("id"),
                        "Structure {} entity {} could not be created; skipped", name, tag.getString("id"));
                continue;
            }
            entity.setLocationAndAngles(x, y, z, entity.rotationYaw, entity.rotationPitch);
            if (entity instanceof EntityCreepBase) {
                // Templates saved some creeps with an empty BaseTexture; pick one the way a fresh spawn does.
                ((EntityCreepBase) entity).determineBaseTexture();
            }
            world.spawnEntityInWorld(entity);
        }
    }

    private void applyTileEntity(World world, int x, int y, int z, NBTTagCompound data) {
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        String id = data.getString("id");
        boolean matches = ("Chest".equals(id) && tileEntity instanceof TileEntityChest)
                || ("MobSpawner".equals(id) && tileEntity instanceof TileEntityMobSpawner);
        if (!matches) {
            warnOnce("te-mismatch:" + id, "Structure {} tile entity {} does not match the placed block at {} {} {}; data skipped",
                    name, id, x, y, z);
            return;
        }
        NBTTagCompound tag = (NBTTagCompound) data.copy();
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        tileEntity.readFromNBT(tag);
        tileEntity.markDirty();
    }

    // ------------------------------------------------------------------------------------------------
    // Block states
    // ------------------------------------------------------------------------------------------------

    private void mapState(String blockName, NBTTagCompound props, int index) {
        Block block = null;
        int meta = 0;

        if ("minecraft:air".equals(blockName)) {
            block = Blocks.air;
        } else if ("minecraft:stone".equals(blockName)) {
            // Only plain stone exists in 1.7.10; granite/diorite/andesite have no equivalent.
            if ("stone".equals(props.getString("variant"))) {
                block = Blocks.stone;
            }
        } else if ("minecraft:planks".equals(blockName)) {
            meta = woodMeta(props.getString("variant"));
            if (meta >= 0) {
                block = Blocks.planks;
            }
        } else if ("minecraft:cobblestone".equals(blockName)) {
            block = Blocks.cobblestone;
        } else if ("minecraft:mossy_cobblestone".equals(blockName)) {
            block = Blocks.mossy_cobblestone;
        } else if ("minecraft:gravel".equals(blockName)) {
            block = Blocks.gravel;
        } else if ("minecraft:clay".equals(blockName)) {
            block = Blocks.clay;
        } else if ("minecraft:brick_block".equals(blockName)) {
            block = Blocks.brick_block;
        } else if ("minecraft:glass".equals(blockName)) {
            block = Blocks.glass;
        } else if ("minecraft:web".equals(blockName)) {
            block = Blocks.web;
        } else if ("minecraft:mob_spawner".equals(blockName)) {
            block = Blocks.mob_spawner;
        } else if ("minecraft:iron_bars".equals(blockName)) {
            // Connections are computed from neighbours in 1.7.10; the 1.12.2 north/south/east/west flags are derived.
            block = Blocks.iron_bars;
        } else if ("minecraft:double_stone_slab".equals(blockName)) {
            meta = stoneSlabMeta(props.getString("variant"));
            if (meta >= 0) {
                if ("true".equals(props.getString("seamless"))) {
                    meta |= 8;
                }
                block = Blocks.double_stone_slab;
            }
        } else if ("minecraft:stone_slab".equals(blockName)) {
            meta = stoneSlabMeta(props.getString("variant"));
            int half = halfBit(props.getString("half"), 8);
            if (meta >= 0 && half >= 0) {
                meta |= half;
                block = Blocks.stone_slab;
            }
        } else if ("minecraft:stone_stairs".equals(blockName)) {
            // 1.7.10 stair meta: 0 east, 1 west, 2 south, 3 north (the 1.12.2 facing), +4 upside down.
            // The 1.12.2 "shape" property is derived from neighbours and has no metadata.
            meta = stairFacingMeta(props.getString("facing"));
            int half = halfBit(props.getString("half"), 4);
            if (meta >= 0 && half >= 0) {
                meta |= half;
                block = Blocks.stone_stairs;
            }
        } else if ("minecraft:torch".equals(blockName)) {
            // 1.7.10 torch meta: 1 facing east (on the west block), 2 west, 3 south, 4 north, 5 standing.
            meta = torchMeta(props.getString("facing"));
            if (meta >= 0) {
                block = Blocks.torch;
            }
        } else if ("minecraft:chest".equals(blockName)) {
            // 1.7.10 chest meta is the facing side: 2 north, 3 south, 4 west, 5 east.
            meta = horizontalSide(props.getString("facing"));
            if (meta >= 0) {
                block = Blocks.chest;
            }
        } else if ("minecraft:water".equals(blockName)) {
            meta = liquidLevel(props.getString("level"));
            if (meta >= 0) {
                block = Blocks.water;
            }
        } else if ("minecraft:wooden_door".equals(blockName) || "minecraft:iron_door".equals(blockName)) {
            meta = doorMeta(props);
            if (meta >= 0) {
                block = "minecraft:iron_door".equals(blockName) ? Blocks.iron_door : Blocks.wooden_door;
            }
        } else {
            warnOnce("block:" + blockName, "Structure {} uses block {} which has no 1.7.10 mapping; those blocks are skipped",
                    name, blockName);
            return;
        }

        if (block == null) {
            warnOnce("state:" + blockName + props, "Structure {} uses unsupported state {} {}; those blocks are skipped",
                    name, blockName, props);
            return;
        }
        paletteBlocks[index] = block;
        paletteMeta[index] = meta;
    }

    private static int woodMeta(String variant) {
        if ("oak".equals(variant)) {
            return 0;
        }
        if ("spruce".equals(variant)) {
            return 1;
        }
        if ("birch".equals(variant)) {
            return 2;
        }
        if ("jungle".equals(variant)) {
            return 3;
        }
        if ("acacia".equals(variant)) {
            return 4;
        }
        if ("dark_oak".equals(variant)) {
            return 5;
        }
        return -1;
    }

    private static int stoneSlabMeta(String variant) {
        if ("stone".equals(variant)) {
            return 0;
        }
        if ("sandstone".equals(variant)) {
            return 1;
        }
        if ("wood_old".equals(variant)) {
            return 2;
        }
        if ("cobblestone".equals(variant)) {
            return 3;
        }
        if ("brick".equals(variant)) {
            return 4;
        }
        if ("stone_brick".equals(variant)) {
            return 5;
        }
        if ("nether_brick".equals(variant)) {
            return 6;
        }
        if ("quartz".equals(variant)) {
            return 7;
        }
        return -1;
    }

    /** "bottom" → 0, "top" → {@code topBit}, anything else → -1. */
    private static int halfBit(String half, int topBit) {
        if ("bottom".equals(half)) {
            return 0;
        }
        if ("top".equals(half)) {
            return topBit;
        }
        return -1;
    }

    private static int stairFacingMeta(String facing) {
        if ("east".equals(facing)) {
            return 0;
        }
        if ("west".equals(facing)) {
            return 1;
        }
        if ("south".equals(facing)) {
            return 2;
        }
        if ("north".equals(facing)) {
            return 3;
        }
        return -1;
    }

    private static int torchMeta(String facing) {
        if ("east".equals(facing)) {
            return 1;
        }
        if ("west".equals(facing)) {
            return 2;
        }
        if ("south".equals(facing)) {
            return 3;
        }
        if ("north".equals(facing)) {
            return 4;
        }
        if ("up".equals(facing)) {
            return 5;
        }
        return -1;
    }

    private static int horizontalSide(String facing) {
        if ("north".equals(facing)) {
            return 2;
        }
        if ("south".equals(facing)) {
            return 3;
        }
        if ("west".equals(facing)) {
            return 4;
        }
        if ("east".equals(facing)) {
            return 5;
        }
        return -1;
    }

    private static int liquidLevel(String level) {
        for (int i = 0; i < 16; i++) {
            if (Integer.toString(i).equals(level)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 1.7.10 door meta, identical to the 1.12.2 {@code BlockDoor.getMetaFromState}: the lower half stores the facing
     * rotated clockwise as a horizontal index (0 east, 1 south, 2 west, 3 north facing) plus 4 when open; the upper
     * half stores 8, plus 1 for a right hinge and 2 when powered.
     */
    private static int doorMeta(NBTTagCompound props) {
        String half = props.getString("half");
        if ("upper".equals(half)) {
            String hinge = props.getString("hinge");
            if (!"left".equals(hinge) && !"right".equals(hinge)) {
                return -1;
            }
            int meta = 8;
            if ("right".equals(hinge)) {
                meta |= 1;
            }
            if ("true".equals(props.getString("powered"))) {
                meta |= 2;
            }
            return meta;
        }
        if ("lower".equals(half)) {
            String facing = props.getString("facing");
            int meta;
            if ("east".equals(facing)) {
                meta = 0;
            } else if ("south".equals(facing)) {
                meta = 1;
            } else if ("west".equals(facing)) {
                meta = 2;
            } else if ("north".equals(facing)) {
                meta = 3;
            } else {
                return -1;
            }
            if ("true".equals(props.getString("open"))) {
                meta |= 4;
            }
            return meta;
        }
        return -1;
    }

    // ------------------------------------------------------------------------------------------------
    // Tile entities
    // ------------------------------------------------------------------------------------------------

    private NBTTagCompound translateTileEntity(NBTTagCompound source) {
        String id = source.getString("id");
        if ("minecraft:chest".equals(id)) {
            NBTTagCompound out = new NBTTagCompound();
            out.setString("id", "Chest");
            NBTTagList items = new NBTTagList();
            NBTTagList sourceItems = source.getTagList("Items", NBT_COMPOUND);
            for (int i = 0; i < sourceItems.tagCount(); i++) {
                NBTTagCompound sourceItem = sourceItems.getCompoundTagAt(i);
                NBTTagCompound item = translateItemStack(sourceItem);
                if (item != null) {
                    item.setByte("Slot", sourceItem.getByte("Slot"));
                    items.appendTag(item);
                }
            }
            out.setTag("Items", items);
            if (source.hasKey("CustomName", NBT_STRING)) {
                out.setString("CustomName", source.getString("CustomName"));
            }
            return out;
        }

        if ("minecraft:mob_spawner".equals(id)) {
            String entity = mapEntityId(source.getCompoundTag("SpawnData").getString("id"));
            if (entity == null) {
                return null;
            }
            NBTTagCompound out = new NBTTagCompound();
            out.setString("id", "MobSpawner");
            out.setString("EntityId", entity);
            copyShort(source, out, "Delay");
            copyShort(source, out, "MinSpawnDelay");
            copyShort(source, out, "MaxSpawnDelay");
            copyShort(source, out, "SpawnCount");
            copyShort(source, out, "MaxNearbyEntities");
            copyShort(source, out, "RequiredPlayerRange");
            copyShort(source, out, "SpawnRange");

            NBTTagList potentials = source.getTagList("SpawnPotentials", NBT_COMPOUND);
            if (potentials.tagCount() > 0) {
                NBTTagList outPotentials = new NBTTagList();
                for (int i = 0; i < potentials.tagCount(); i++) {
                    NBTTagCompound potential = potentials.getCompoundTagAt(i);
                    String type = mapEntityId(potential.getCompoundTag("Entity").getString("id"));
                    if (type == null) {
                        continue;
                    }
                    NBTTagCompound outPotential = new NBTTagCompound();
                    outPotential.setString("Type", type);
                    outPotential.setInteger("Weight", potential.getInteger("Weight"));
                    outPotential.setTag("Properties", new NBTTagCompound());
                    outPotentials.appendTag(outPotential);
                }
                // Only a spawner that really mixes mob types needs SpawnPotentials. With it, the vanilla spawner
                // renderer builds its preview mob by loading it from NBT without a world, which other mods' entity
                // data hooks (Ars Magica 2) crash on every frame, flooding the log; EntityId alone spawns the same mob.
                if (hasSeveralTypes(outPotentials)) {
                    out.setTag("SpawnPotentials", outPotentials);
                }
            }
            return out;
        }

        warnOnce("te:" + id, "Structure {} has unsupported tile entity {}; its data is skipped", name, id);
        return null;
    }

    private static boolean hasSeveralTypes(NBTTagList potentials) {
        for (int i = 1; i < potentials.tagCount(); i++) {
            if (!potentials.getCompoundTagAt(i).getString("Type").equals(potentials.getCompoundTagAt(0).getString("Type"))) {
                return true;
            }
        }
        return false;
    }

    private static void copyShort(NBTTagCompound source, NBTTagCompound out, String key) {
        if (source.hasKey(key, 99)) {
            out.setShort(key, source.getShort(key));
        }
    }

    /** 1.12.2 string-id stack → 1.7.10 numeric-id stack; {@code null} for empty or unknown stacks. */
    private NBTTagCompound translateItemStack(NBTTagCompound source) {
        if (!source.hasKey("id", NBT_STRING)) {
            return null;
        }
        String itemName = source.getString("id");
        Item item = findItem(itemName);
        if (item == null) {
            warnOnce("item:" + itemName, "Structure {} contains item {} which has no 1.7.10 mapping; skipped", name, itemName);
            return null;
        }
        NBTTagCompound out = new NBTTagCompound();
        out.setShort("id", (short) Item.getIdFromItem(item));
        out.setByte("Count", source.getByte("Count"));
        out.setShort("Damage", source.getShort("Damage"));
        if (source.hasKey("tag", NBT_COMPOUND)) {
            out.setTag("tag", source.getCompoundTag("tag").copy());
        }
        return out;
    }

    /**
     * Vanilla item names used by the templates are unchanged between 1.12.2 and 1.7.10. More Creeps items keep their
     * 1.12.2 paths but are registered under the RiftFlux domain, which is read from a registered item.
     */
    private static Item findItem(String itemName) {
        if (itemName.startsWith("minecraft:")) {
            return (Item) Item.itemRegistry.getObject(itemName);
        }
        String prefix = MoreCreeps.MODID + ":";
        if (itemName.startsWith(prefix)) {
            String registered = Item.itemRegistry.getNameForObject(CreepsItems.money);
            String domain = registered.substring(0, registered.indexOf(':') + 1);
            return (Item) Item.itemRegistry.getObject(domain + itemName.substring(prefix.length()));
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------
    // Entities
    // ------------------------------------------------------------------------------------------------

    /** 1.12.2 registry id → 1.7.10 EntityList name, or {@code null} (logged once) when there is none. */
    private String mapEntityId(String id) {
        String mapped = null;
        String creepsPrefix = MoreCreeps.MODID + ":";
        if (id.startsWith(creepsPrefix)) {
            mapped = "riftflux." + MoreCreeps.MODID + "." + id.substring(creepsPrefix.length());
        } else if ("minecraft:skeleton".equals(id)) {
            mapped = "Skeleton";
        } else if ("minecraft:spider".equals(id)) {
            mapped = "Spider";
        } else if ("minecraft:creeper".equals(id)) {
            mapped = "Creeper";
        } else if ("minecraft:zombie".equals(id)) {
            mapped = "Zombie";
        } else if ("minecraft:cave_spider".equals(id)) {
            mapped = "CaveSpider";
        }

        if (mapped == null || !EntityList.stringToClassMapping.containsKey(mapped)) {
            warnOnce("entity:" + id, "Structure {} references entity {} which has no 1.7.10 mapping; skipped", name, id);
            return null;
        }
        return mapped;
    }

    private NBTTagCompound translateEntity(NBTTagCompound source) {
        String id = mapEntityId(source.getString("id"));
        if (id == null) {
            return null;
        }

        NBTTagCompound out = (NBTTagCompound) source.copy();
        out.setString("id", id);
        out.removeTag("Pos");
        out.removeTag("UUIDMost");
        out.removeTag("UUIDLeast");

        if (source.hasKey("Attributes")) {
            NBTTagList attributes = source.getTagList("Attributes", NBT_COMPOUND);
            NBTTagList kept = new NBTTagList();
            for (int i = 0; i < attributes.tagCount(); i++) {
                NBTTagCompound attribute = attributes.getCompoundTagAt(i);
                if (!DROPPED_ATTRIBUTES.contains(attribute.getString("Name"))) {
                    kept.appendTag(attribute.copy());
                }
            }
            out.setTag("Attributes", kept);
        }

        // 1.12.2 HandItems [main, off] + ArmorItems [feet, legs, chest, head] → 1.7.10 Equipment [held, feet, legs, chest, head].
        if (source.hasKey("HandItems") || source.hasKey("ArmorItems")) {
            NBTTagList hands = source.getTagList("HandItems", NBT_COMPOUND);
            NBTTagList armor = source.getTagList("ArmorItems", NBT_COMPOUND);
            NBTTagList equipment = new NBTTagList();
            equipment.appendTag(translateEquipment(hands, 0));
            for (int i = 0; i < 4; i++) {
                equipment.appendTag(translateEquipment(armor, i));
            }
            out.setTag("Equipment", equipment);

            NBTTagList handChances = source.getTagList("HandDropChances", NBT_FLOAT);
            NBTTagList armorChances = source.getTagList("ArmorDropChances", NBT_FLOAT);
            if (handChances.tagCount() > 0 && armorChances.tagCount() >= 4) {
                NBTTagList chances = new NBTTagList();
                chances.appendTag(new NBTTagFloat(handChances.func_150308_e(0)));
                for (int i = 0; i < 4; i++) {
                    chances.appendTag(new NBTTagFloat(armorChances.func_150308_e(i)));
                }
                out.setTag("DropChances", chances);
            }
        }
        out.removeTag("HandItems");
        out.removeTag("ArmorItems");
        out.removeTag("HandDropChances");
        out.removeTag("ArmorDropChances");
        return out;
    }

    private NBTTagCompound translateEquipment(NBTTagList list, int index) {
        if (index < list.tagCount()) {
            NBTTagCompound stack = translateItemStack(list.getCompoundTagAt(index));
            if (stack != null) {
                return stack;
            }
        }
        return new NBTTagCompound();
    }

    // ------------------------------------------------------------------------------------------------

    /** Reads a list of TAG_Int; 1.7.10 NBTTagList has no int getter, so the (freshly parsed) list is drained. */
    private int[] readIntList(NBTTagList list, int expected) {
        if (list.tagCount() != expected) {
            throw new IllegalStateException("Structure " + name + " has a malformed int list of length " + list.tagCount());
        }
        int[] values = new int[expected];
        for (int i = 0; i < expected; i++) {
            values[i] = ((NBTBase.NBTPrimitive) list.removeTag(0)).func_150287_d();
        }
        return values;
    }

    private static void warnOnce(String key, String message, Object... args) {
        synchronized (WARNED) {
            if (!WARNED.add(key)) {
                return;
            }
        }
        LOGGER.warn(message, args);
    }
}
