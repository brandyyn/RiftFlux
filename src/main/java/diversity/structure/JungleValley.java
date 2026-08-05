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
    private long caveSeed;
    private int caveOriginX;
    private int caveOriginZ;

    public JungleValley() {
    }

    public JungleValley(Random random, int coordX, int coordZ) {
        super(random, coordX, coordZ, 7, 5, 9);
        this.caveSeed = random.nextLong();
        this.caveOriginX = coordX;
        this.caveOriginZ = coordZ;
        Random caveRandom = new Random(this.caveSeed);
        JungleValleyGenerator caveGen = new JungleValleyGenerator(7, 18, 4);
        List<Point> sphereCenter = caveGen.getControlPoints(caveRandom, coordX, 68, coordZ);
        this.blocks = caveGen.getCavePoints(sphereCenter, caveRandom);
        caveGen.generateBlockType(caveRandom, this.blocks, 40);
        this.blocks.mutateTable();
        this.startPoint = sphereCenter.get(0);
        int maxX = this.startPoint.x;
        int minX = this.startPoint.x;
        int maxY = this.startPoint.y;
        int minY = this.startPoint.y;
        int maxZ = this.startPoint.z;
        int minZ = this.startPoint.z;
        for (Integer y : this.blocks.descendingKeySet()) {
            for (Integer x : this.blocks.rowKeySet(y)) {
                for (Integer z : this.blocks.columnKeySet(y)) {
                    if (x < minX) {
                        minX = x;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                    if (z < minZ) {
                        minZ = z;
                    }
                    if (z <= maxZ) continue;
                    maxZ = z;
                }
            }
        }
        this.boundingBox = new StructureBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
        CaveVoxelCache.put(this, this.blocks);
        this.blocks = new Table3d();
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        super.func_143012_a(tag);
        tag.setLong("caveSeed", this.caveSeed);
        tag.setInteger("caveOriginX", this.caveOriginX);
        tag.setInteger("caveOriginZ", this.caveOriginZ);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        super.func_143011_b(tag);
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
        this.blocks = new Table3d();
        return true;
    }

    @Override
    protected EntityLiving getNewEntity(World world, int choice) {
        return new EntityWitch(world);
    }

    private void generateCaveBlocks(World world, Random random, StructureBoundingBox structureBoundingBox) {
        for (Integer x : this.blocks.mutation.rowKeySet()) {
            for (Integer z : this.blocks.mutation.row(x).keySet()) {
                if (!structureBoundingBox.isVecInside(x.intValue(), 20, z.intValue())) continue;
                for (Integer y : this.blocks.mutation.get(x, z).keySet()) {
                    if (!this.blocks.containsKey(x, y, z)) continue;
                    if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.AIR)) {
                        world.setBlock(x.intValue(), y.intValue(), z.intValue(), Blocks.air);
                        continue;
                    }
                    if (!this.blocks.get(x, y, z).equals((Object)EnumCubeType.WATER)) continue;
                    world.setBlock(x.intValue(), y.intValue(), z.intValue(), EnumBlock.poison_water.block);
                }
            }
        }
        for (Integer x : this.blocks.mutation.rowKeySet()) {
            for (Integer z : this.blocks.mutation.row(x).keySet()) {
                if (!structureBoundingBox.isVecInside(x.intValue(), 20, z.intValue())) continue;
                for (Integer y : this.blocks.mutation.get(x, z).keySet()) {
                    if (!this.blocks.containsKey(x, y, z)) continue;
                    if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.ROOF)) {
                        this.generateRoof(world, random, x, y, z);
                    } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.WALL)) {
                        this.generateWall(world, random, x, y, z);
                    } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.GROUND)) {
                        world.setBlock(x.intValue(), y.intValue(), z.intValue(), (Block)Blocks.grass);
                    } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.UNDERGROUND)) {
                        this.generateUnderGround(world, random, x, y, z);
                    }
                    this.blocks.remove(x, y, z);
                }
            }
        }
        this.blocks.compactMutation();
    }

    private void rebuildCave() {
        Random caveRandom = new Random(this.caveSeed);
        JungleValleyGenerator caveGen = new JungleValleyGenerator(7, 18, 4);
        List<Point> sphereCenter = caveGen.getControlPoints(caveRandom, this.caveOriginX, 68, this.caveOriginZ);
        this.blocks = caveGen.getCavePoints(sphereCenter, caveRandom);
        caveGen.generateBlockType(caveRandom, this.blocks, 40);
        this.blocks.mutateTable();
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
