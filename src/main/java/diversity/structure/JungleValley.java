/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.monster.EntityWitch
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.World
 *  net.minecraft.world.gen.structure.StructureBoundingBox
 */
package diversity.structure;


import com.voidsrift.riftflux.diversity.CavernLiquids;
import diversity.cavegen.JungleValleyGenerator;
import diversity.structure.GlobalFeature;
import diversity.suppliers.EnumBlock;
import diversity.utils.EnumCubeType;
import diversity.utils.CaveVoxelCache;
import diversity.utils.Point;
import diversity.utils.Table3d;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class JungleValley
extends GlobalFeature {
    public Table3d blocks = new Table3d();
    public Point startPoint;
    private Block lakeLiquid;
    private long caveSeed;
    private int caveOriginX;
    private int caveOriginZ;

    public JungleValley() {
    }

    public JungleValley(Random random, int coordX, int coordZ) {
        super(random, coordX, coordZ, 7, 5, 9);
        this.caveSeed = random.nextLong();
        this.lakeLiquid = CavernLiquids.choose(new Random(this.caveSeed ^ 0x4C414B45L));
        this.caveOriginX = coordX;
        this.caveOriginZ = coordZ;
        Random caveRandom = new Random(this.caveSeed);
        JungleValleyGenerator caveGen = new JungleValleyGenerator(7, 18, 4);
        List<Point> sphereCenter = caveGen.getControlPoints(caveRandom, coordX, 68, coordZ);
        this.blocks = caveGen.getCavePoints(sphereCenter, caveRandom);
        caveGen.generateBlockType(caveRandom, this.blocks, 40);
        this.startPoint = sphereCenter.get(0);
        int maxX = this.startPoint.x;
        int minX = this.startPoint.x;
        int maxY = this.startPoint.y;
        int minY = this.startPoint.y;
        int maxZ = this.startPoint.z;
        int minZ = this.startPoint.z;
        minX = Math.min(minX, this.blocks.minX());
        maxX = Math.max(maxX, this.blocks.maxX());
        minY = Math.min(minY, this.blocks.minY());
        maxY = Math.max(maxY, this.blocks.maxY());
        minZ = Math.min(minZ, this.blocks.minZ());
        maxZ = Math.max(maxZ, this.blocks.maxZ());
        this.boundingBox = new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        CaveVoxelCache.put(this, this.blocks);
        this.blocks = new Table3d();
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        super.func_143012_a(tag);
        tag.setString("LakeLiquid", Block.blockRegistry.getNameForObject(this.lakeLiquid));
        tag.setLong("caveSeed", this.caveSeed);
        tag.setInteger("caveOriginX", this.caveOriginX);
        tag.setInteger("caveOriginZ", this.caveOriginZ);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        super.func_143011_b(tag);
        this.lakeLiquid = tag.hasKey("LakeLiquid", 8)
                ? CavernLiquids.resolveSaved(tag.getString("LakeLiquid")) : EnumBlock.poison_water.block;
        this.caveOriginX = tag.hasKey("caveOriginX") ? tag.getInteger("caveOriginX") : this.boundingBox.minX;
        this.caveOriginZ = tag.hasKey("caveOriginZ") ? tag.getInteger("caveOriginZ") : this.boundingBox.minZ;
        this.caveSeed = tag.hasKey("caveSeed")
                ? tag.getLong("caveSeed")
                : stableLegacySeed(this.caveOriginX, this.caveOriginZ, 0x4A554E47L);
    }

    @Override
    protected boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
        if (!this.func_74935_a(world, structureBoundingBox, 0)) {
            return false;
        }
        this.loadCave();
        this.generateCaveBlocks(world, random, structureBoundingBox);
        if (this.finishCaveChunk()) {
            CaveVoxelCache.remove(this);
        }
        this.blocks = new Table3d();
        return true;
    }

    @Override
    protected EntityLiving getNewEntity(World world, int choice) {
        return new EntityWitch(world);
    }

    private void generateCaveBlocks(World world, Random random, StructureBoundingBox structureBoundingBox) {
        for (int x = Math.max(structureBoundingBox.minX, this.blocks.minX()); x <= Math.min(structureBoundingBox.maxX, this.blocks.maxX()); ++x) {
            for (int z = Math.max(structureBoundingBox.minZ, this.blocks.minZ()); z <= Math.min(structureBoundingBox.maxZ, this.blocks.maxZ()); ++z) {
                for (int y = this.blocks.minY(); y <= this.blocks.maxY(); ++y) {
                    if (!this.blocks.containsKey(x, y, z)) continue;
                    if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.AIR)) {
                        world.setBlock(x, y, z, Blocks.air);
                        continue;
                    }
                    if (!this.blocks.get(x, y, z).equals((Object)EnumCubeType.WATER)) continue;
                    world.setBlock(x, y, z, this.lakeLiquid);
                }
            }
        }
        for (int x = Math.max(structureBoundingBox.minX, this.blocks.minX()); x <= Math.min(structureBoundingBox.maxX, this.blocks.maxX()); ++x) {
            for (int z = Math.max(structureBoundingBox.minZ, this.blocks.minZ()); z <= Math.min(structureBoundingBox.maxZ, this.blocks.maxZ()); ++z) {
                for (int y = this.blocks.minY(); y <= this.blocks.maxY(); ++y) {
                    if (!this.blocks.containsKey(x, y, z)) continue;
                    if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.ROOF)) {
                        this.generateRoof(world, random, x, y, z);
                    } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.WALL)) {
                        this.generateWall(world, random, x, y, z);
                    } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.GROUND)) {
                        world.setBlock(x, y, z, (Block)Blocks.grass);
                    } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.UNDERGROUND)) {
                        this.generateUnderGround(world, random, x, y, z);
                    }
                }
            }
        }
    }

    private void rebuildCave() {
        Random caveRandom = new Random(this.caveSeed);
        JungleValleyGenerator caveGen = new JungleValleyGenerator(7, 18, 4);
        List<Point> sphereCenter = caveGen.getControlPoints(caveRandom, this.caveOriginX, 68, this.caveOriginZ);
        this.blocks = caveGen.getCavePoints(sphereCenter, caveRandom);
        caveGen.generateBlockType(caveRandom, this.blocks, 40);
        this.startPoint = sphereCenter.get(0);
    }

    private void loadCave() {
        Table3d cached = CaveVoxelCache.get(this);
        if (cached == null) {
            this.rebuildCave();
            CaveVoxelCache.put(this, this.blocks);
        } else {
            this.blocks = cached;
        }
    }

    private static long stableLegacySeed(int x, int z, long salt) {
        return (long)x * 341873128712L ^ (long)z * 132897987541L ^ salt;
    }

    private void generateRoof(World world, Random random, int x, int y, int z) {
        if (y > 60 && !world.getBlock(x, y + 2, z).getMaterial().equals(Material.water) && world.isAirBlock(x, y + 4, z)) {
            boolean canContinue = false;
            for (int tempY = y; tempY < y + 10; ++tempY) {
                world.setBlockToAir(x, tempY, z);
            }
            if (random.nextInt(5) == 0) {
                // empty if block
            }
        }
    }

    private void generateWall(World world, Random random, int x, int y, int z) {
        if (random.nextInt(10) == 0 && y < 60) {
            world.setBlock(x, y, z, Blocks.vine);
            while (random.nextBoolean() || random.nextBoolean()) {
                if (this.blocks.containsKey(x, --y, z) && this.blocks.get(x, y, z).equals((Object)EnumCubeType.AIR)) {
                    world.setBlock(x, y, z, Blocks.vine);
                    continue;
                }
                return;
            }
        } else {
            world.setBlockToAir(x, y, z);
        }
    }

    private void generateUnderGround(World world, Random random, int x, int y, int z) {
        if (this.blocks.get(x, y + 1, z).equals((Object)EnumCubeType.WATER)) {
            if (random.nextInt(30) == 0) {
                world.setBlock(x, y, z, Blocks.gold_ore);
            } else {
                world.setBlock(x, y, z, Blocks.stone);
            }
        } else {
            world.setBlock(x, y, z, Blocks.dirt);
        }
    }
}
