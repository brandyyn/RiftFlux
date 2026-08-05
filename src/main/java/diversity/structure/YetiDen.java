/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.init.Blocks
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.tileentity.TileEntitySkull
 *  net.minecraft.world.World
 *  net.minecraft.world.gen.structure.StructureBoundingBox
 */
package diversity.structure;

import diversity.cavegen.ICaveGenerator;
import diversity.cavegen.YetiDenGenerator;
import diversity.entity.EntityYeti;
import diversity.structure.GlobalFeature;
import diversity.utils.EnumCubeType;
import diversity.utils.CaveVoxelCache;
import diversity.utils.Point;
import diversity.utils.Table3d;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class YetiDen
extends GlobalFeature {
    public Table3d blocks = new Table3d();
    public Point startPoint;
    private Integer caveH = -100;
    private long caveSeed;
    public ICaveGenerator caveGen;
    public List<Point> sphereCenter = new ArrayList<Point>();

    public YetiDen() {
    }

    public YetiDen(Random random, int coordX, int coordZ) {
        super(random, coordX, coordZ, 7, 5, 9);
        this.caveSeed = random.nextLong();
        Random caveRandom = new Random(this.caveSeed);
        this.caveGen = new YetiDenGenerator(3, 6, 4);
        this.sphereCenter = this.caveGen.getControlPoints(caveRandom, coordX, 55, coordZ);
        this.blocks = this.caveGen.getCavePoints(this.sphereCenter, caveRandom);
        this.caveGen.generateBlockType(caveRandom, this.blocks, 0);
        this.blocks.mutateTable();
        this.startPoint = this.sphereCenter.get(0);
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
    protected void func_143012_a(NBTTagCompound p_143012_1_) {
        super.func_143012_a(p_143012_1_);
        p_143012_1_.setInteger("caveH", this.caveH.intValue());
        p_143012_1_.setInteger("startX", this.startPoint.x);
        p_143012_1_.setInteger("startY", this.startPoint.y);
        p_143012_1_.setInteger("startZ", this.startPoint.z);
        p_143012_1_.setLong("caveSeed", this.caveSeed);
    }

    @Override
    protected void func_143011_b(NBTTagCompound p_143011_1_) {
        super.func_143011_b(p_143011_1_);
        this.caveH = p_143011_1_.getInteger("caveH");
        this.startPoint = new Point();
        this.startPoint.x = p_143011_1_.getInteger("startX");
        this.startPoint.y = p_143011_1_.getInteger("startY");
        this.startPoint.z = p_143011_1_.getInteger("startZ");
        this.caveSeed = p_143011_1_.hasKey("caveSeed")
                ? p_143011_1_.getLong("caveSeed")
                : stableLegacySeed(this.startPoint.x, this.startPoint.z, 0x59455449L);
        this.caveGen = new YetiDenGenerator(3, 6, 4);
        this.sphereCenter.clear();
        this.blocks.clear();
    }

    private static long stableLegacySeed(int x, int z, long salt) {
        return (long)x * 341873128712L ^ (long)z * 132897987541L ^ salt;
    }

    @Override
    protected boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
        if (!this.func_74935_a(world, structureBoundingBox, 0)) {
            return false;
        }
        this.loadCave();
        if (this.caveH == -100) {
            for (int index = 0; index < this.sphereCenter.size(); ++index) {
                Point center = this.sphereCenter.get(index);
                if (!structureBoundingBox.intersectsWith(center.x, center.z, center.x, center.z)) continue;
                this.caveH = world.getTopSolidOrLiquidBlock(center.x, center.z) - center.y - (this.sphereCenter.size() - 1 - index) * 2;
                break;
            }
        }
        if (this.caveH != -100) {
            this.generateCaveBlocks(world, random, structureBoundingBox);
            if (structureBoundingBox.intersectsWith(this.startPoint.x, this.startPoint.z, this.startPoint.x, this.startPoint.z)) {
                EntityLiving entity = this.getNewEntity(world, 0);
                entity.setLocationAndAngles((double)this.startPoint.x + 0.5, (double)this.startPoint.y + (double)this.caveH.intValue(), (double)this.startPoint.z + 0.5, 0.0f, 0.0f);
                world.spawnEntityInWorld((Entity)entity);
            }
        }
        this.blocks = new Table3d();
        return true;
    }

    @Override
    protected EntityLiving getNewEntity(World world, int choice) {
        return new EntityYeti(world);
    }

    private void generateCaveBlocks(World world, Random random, StructureBoundingBox structureBoundingBox) {
        for (Integer x : this.blocks.mutation.rowKeySet()) {
            for (Integer z : this.blocks.mutation.row(x).keySet()) {
                if (!structureBoundingBox.isVecInside(x.intValue(), 20, z.intValue())) continue;
                for (Integer y : this.blocks.mutation.get(x, z).keySet()) {
                    if (!this.blocks.containsKey(x, y, z) || world.getTopSolidOrLiquidBlock(x.intValue(), z.intValue()) < y + this.caveH || !this.blocks.get(x, y, z).equals((Object)EnumCubeType.AIR)) continue;
                    if (this.blocks.containsKey(x, y - 1, z) && this.blocks.get(x, y - 1, z).equals((Object)EnumCubeType.GROUND) && world.getTopSolidOrLiquidBlock(x.intValue(), z.intValue()) - (y + this.caveH) > 15 && random.nextInt(6) == 0) {
                        world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.skull, 1, 0);
                        TileEntitySkull tileEntity = (TileEntitySkull)Blocks.skull.createTileEntity(world, 0);
                        tileEntity.func_145903_a(random.nextInt(8));
                        world.setTileEntity(x.intValue(), y + this.caveH, z.intValue(), (TileEntity)tileEntity);
                        continue;
                    }
                    world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.air, 0, 1);
                }
            }
        }
        for (Integer x : this.blocks.mutation.rowKeySet()) {
            for (Integer z : this.blocks.mutation.row(x).keySet()) {
                if (!structureBoundingBox.isVecInside(x.intValue(), 20, z.intValue())) continue;
                for (Integer y : this.blocks.mutation.get(x, z).keySet()) {
                    if (!this.blocks.containsKey(x, y, z)) continue;
                    if (world.getTopSolidOrLiquidBlock(x.intValue(), z.intValue()) > y + this.caveH) {
                        if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.ROOF)) {
                            if (world.getTopSolidOrLiquidBlock(x.intValue(), z.intValue()) - (y + this.caveH) > 1) {
                                world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.packed_ice);
                            } else {
                                world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.snow);
                            }
                        } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.WALL)) {
                            if (world.getTopSolidOrLiquidBlock(x.intValue(), z.intValue()) - (y + this.caveH) > 3) {
                                world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.packed_ice);
                            } else {
                                world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.snow);
                            }
                        } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.GROUND)) {
                            world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.snow);
                        } else if (this.blocks.get(x, y, z).equals((Object)EnumCubeType.UNDERGROUND)) {
                            if (world.getTopSolidOrLiquidBlock(x.intValue(), z.intValue()) - (y + this.caveH) > 1) {
                                world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.packed_ice);
                            } else {
                                world.setBlock(x.intValue(), y + this.caveH, z.intValue(), Blocks.snow);
                            }
                        }
                    }
                    this.blocks.remove(x, y, z);
                }
            }
        }
        this.blocks.compactMutation();
    }

    private void rebuildCave() {
        Random caveRandom = new Random(this.caveSeed);
        this.caveGen = new YetiDenGenerator(3, 6, 4);
        this.sphereCenter = this.caveGen.getControlPoints(caveRandom, this.startPoint.x, 55, this.startPoint.z);
        this.blocks = this.caveGen.getCavePoints(this.sphereCenter, caveRandom);
        this.caveGen.generateBlockType(caveRandom, this.blocks, 0);
        this.blocks.mutateTable();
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
}
