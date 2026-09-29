package com.voidsrift.riftflux.morecreeps.world;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.entity.EntityCastleKing;
import com.voidsrift.riftflux.morecreeps.network.MessagePlayBattleCastleSound;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * The Battle Castle, pasted from the {@code castle(noentities)} template (1.12.2 {@code WorldGenCastle}), built slice
 * by slice as the chunks under it populate ({@link SlicedStructure}), so it appears at the configured rarity without
 * ever generating or loading extra chunks.
 *
 * <p>The first population window under a castle fixes its height from the ground it can see (median of the sampled
 * surface columns) and cancels the site when much of that ground is water, as 1.2.5 and 1.12.2 refused water sites.
 * Every window then places its columns of the template, fills any gap under the castle floor down to the ground,
 * skirts the rim with the biome's ground blocks (1.12.2 {@code fillCorners}), fills its chests (each of the five gems
 * in exactly one chest, the rest with castle loot, all decided from the castle's seed) and, in the window holding the
 * centre, spawns the persistent Castle King.</p>
 */
public class WorldGenCastle extends SlicedStructure {
    private static final String STRUCTURE_NAME = "castle(noentities)";

    /** Deepest gap under the castle floor that is filled with ground. */
    private static final int MAX_FOUNDATION_DEPTH = 24;
    /** Depth of the rim skirt below the floor (1.12.2 filled 11 blocks). */
    private static final int SKIRT_DEPTH = 11;

    private final CreepsStructureTemplate structure;
    private final List<ChunkCoordinates> chests;

    private WorldGenCastle(CreepsStructureTemplate structure) {
        super("castle", 0x6361737465L, -1, -1, structure.sizeX, structure.sizeZ);
        this.structure = structure;
        this.chests = structure.getPositionsOf(Blocks.chest);
    }

    private static WorldGenCastle instance;
    private static boolean loaded;

    /** The castle generator, or {@code null} when the template is missing (logged once by the template loader). */
    public static synchronized WorldGenCastle get() {
        if (!loaded) {
            loaded = true;
            CreepsStructureTemplate structure = CreepsStructureTemplate.get(STRUCTURE_NAME);
            if (structure != null) {
                instance = new WorldGenCastle(structure);
            }
        }
        return instance;
    }

    @Override
    protected boolean isEnabled(World world) {
        return MoreCreepsConfig.castleGen && WorldGenStructures.Rules.CASTLE.isDimensionAllowed(world.provider.dimensionId);
    }

    @Override
    protected float getChancePerChunk() {
        return Math.max(0.0F, MoreCreepsConfig.castleRarityChance / 100.0F);
    }

    @Override
    protected boolean rollStart(World world, Random rand, int chunkX, int chunkZ, int[] out) {
        if (!super.rollStart(world, rand, chunkX, chunkZ, out)) {
            return false;
        }
        // Biome lookups of chunks that do not exist yet come from the biome generator, so this never loads chunks.
        BiomeGenBase biome = world.getBiomeGenForCoords(out[0] + structure.sizeX / 2, out[1] + structure.sizeZ / 2);
        if (!WorldGenStructures.Rules.CASTLE.isBiomeAllowed(biome)) {
            return false;
        }
        // Castles mostly stand in the preferred biomes (Extreme Hills by default).
        return WorldGenStructures.Rules.CASTLE_PREFERRED.isBiomeAllowed(biome)
                || rand.nextFloat() < MoreCreepsConfig.castleOtherBiomeChance;
    }

    @Override
    protected boolean createPlan(World world, Plan plan, Window window) {
        int minX = Math.max(window.minX, plan.originX);
        int maxX = Math.min(window.maxX, plan.originX + structure.sizeX - 1);
        int minZ = Math.max(window.minZ, plan.originZ);
        int maxZ = Math.min(window.maxZ, plan.originZ + structure.sizeZ - 1);
        if (minX > maxX || minZ > maxZ) {
            // Only the rim skirt reaches this window; sample the window edge nearest the castle instead.
            minX = maxX = clamp(plan.originX, window.minX, window.maxX);
            minZ = maxZ = clamp(plan.originZ, window.minZ, window.maxZ);
        }

        int[] heights = new int[((maxX - minX) / 2 + 1) * ((maxZ - minZ) / 2 + 1)];
        int samples = 0;
        int water = 0;
        for (int x = minX; x <= maxX; x += 2) {
            for (int z = minZ; z <= maxZ; z += 2) {
                int y = world.getHeightValue(x, z) - 1;
                while (y > 0 && isSkyBlock(world.getBlock(x, y, z))) {
                    y--;
                }
                if (world.getBlock(x, y, z).getMaterial().isLiquid()) {
                    water++;
                }
                heights[samples++] = y;
            }
        }

        // 1.2.5 and 1.12.2 gave up on sites whose foundation probes hit water.
        if (samples == 0 || water * 4 > samples) {
            return false;
        }

        Arrays.sort(heights, 0, samples);
        int ground = heights[samples / 2];
        if (ground < 5 || ground + structure.sizeY >= world.getHeight() - 1) {
            return false;
        }
        // The template's bottom layer (floor slabs) replaces the ground level, like 1.12.2 placed it.
        plan.originY = ground;
        return true;
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    /** Blocks the ground search passes through: air, plants, leaves, logs, snow layers. */
    private static boolean isSkyBlock(Block block) {
        Material material = block.getMaterial();
        return material == Material.air || material == Material.leaves || material == Material.wood
                || material == Material.plants || material == Material.vine || material == Material.snow
                || material.isReplaceable() && !material.isLiquid();
    }

    @Override
    protected void onPlanCreated(World world, Plan plan) {
        if (LootConfig.CASTLE_VOICE_LINE) {
            WorldGenStructures.notifyPlayers(world, plan.originX, plan.originY, plan.originZ, new MessagePlayBattleCastleSound());
        }
    }

    @Override
    protected void placeSlice(World world, Plan plan, Window window) {
        int ox = plan.originX;
        int oy = plan.originY;
        int oz = plan.originZ;
        int endX = ox + structure.sizeX - 1;
        int endZ = oz + structure.sizeZ - 1;

        // Ground under the castle floor where the terrain dips below it.
        for (int x = Math.max(window.minX, ox); x <= Math.min(window.maxX, endX); x++) {
            for (int z = Math.max(window.minZ, oz); z <= Math.min(window.maxZ, endZ); z++) {
                Block filler = groundBlock(world.getBiomeGenForCoords(x, z).fillerBlock);
                for (int y = oy - 1; y >= oy - MAX_FOUNDATION_DEPTH && y > 0; y--) {
                    if (world.getBlock(x, y, z).func_149730_j()) {
                        break;
                    }
                    world.setBlock(x, y, z, filler, 0, 2);
                }
            }
        }

        structure.addBlocksToWorldClipped(world, ox, oy, oz, window.minX, window.minZ, window.maxX, window.maxZ);

        // Rim skirt one block outside the template (1.12.2 fillCorners), top block at floor level.
        for (int x = Math.max(window.minX, ox - 1); x <= Math.min(window.maxX, endX + 1); x++) {
            for (int z = Math.max(window.minZ, oz - 1); z <= Math.min(window.maxZ, endZ + 1); z++) {
                if (x != ox - 1 && x != endX + 1 && z != oz - 1 && z != endZ + 1) {
                    continue;
                }
                BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
                Block filler = groundBlock(biome.fillerBlock);
                for (int y = oy - SKIRT_DEPTH; y < oy; y++) {
                    if (y > 0 && !world.getBlock(x, y, z).func_149730_j()) {
                        world.setBlock(x, y, z, filler, 0, 2);
                    }
                }
                if (!world.getBlock(x, oy, z).func_149730_j()) {
                    world.setBlock(x, oy, z, groundBlock(biome.topBlock), 0, 2);
                }
            }
        }

        fillChests(world, plan, window);

        int kingX = ox + structure.sizeX / 2;
        int kingZ = oz + structure.sizeZ / 2;
        if (window.contains(kingX, kingZ)) {
            EntityCastleKing king = new EntityCastleKing(world);
            king.setLocationAndAngles(kingX + 0.5D, oy + structure.sizeY, kingZ + 0.5D, 360.0F, 0.0F);
            king.determineBaseTexture();
            king.setInitialHealth();
            king.func_110163_bv();
            world.spawnEntityInWorld(king);
        }
    }

    /** Falling ground (sand, gravel) would drop out from under the castle; use its solid counterpart. */
    private static Block groundBlock(Block block) {
        if (block == Blocks.sand) {
            return Blocks.sandstone;
        }
        if (block instanceof BlockFalling || block == null || block == Blocks.air) {
            return Blocks.stone;
        }
        return block;
    }

    /**
     * 1.12.2 cleared the template chests and gave each a loot table: the five gem tables once each (shuffled over the
     * chests), castle loot for the rest. The assignment and every chest's roll come from the castle seed, so chests in
     * different slices agree.
     */
    private void fillChests(World world, Plan plan, Window window) {
        int count = chests.size();
        if (count == 0) {
            return;
        }

        CastleLoot.Table[] tables = new CastleLoot.Table[count];
        for (int i = 0; i < count; i++) {
            tables[i] = CastleLoot.CASTLE;
        }
        CastleLoot.Table[] gems = {CastleLoot.EARTH_GEM, CastleLoot.FIRE_GEM, CastleLoot.HEALING_GEM, CastleLoot.MINING_GEM, CastleLoot.SKY_GEM};
        for (int i = 0; i < gems.length && i < count; i++) {
            tables[i] = gems[i];
        }
        Random shuffle = new Random(plan.seed);
        for (int i = count - 1; i > 0; i--) {
            int j = shuffle.nextInt(i + 1);
            CastleLoot.Table swap = tables[i];
            tables[i] = tables[j];
            tables[j] = swap;
        }

        for (int i = 0; i < count; i++) {
            ChunkCoordinates offset = chests.get(i);
            int x = plan.originX + offset.posX;
            int z = plan.originZ + offset.posZ;
            if (!window.contains(x, z)) {
                continue;
            }
            TileEntity tileEntity = world.getTileEntity(x, plan.originY + offset.posY, z);
            if (!(tileEntity instanceof TileEntityChest)) {
                continue;
            }
            TileEntityChest chest = (TileEntityChest) tileEntity;
            for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
                chest.setInventorySlotContents(slot, null);
            }
            tables[i].fillInventory(chest, new Random(plan.seed * 31L + i));
        }
    }
}
