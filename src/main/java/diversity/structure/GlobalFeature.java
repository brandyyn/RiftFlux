/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.init.Blocks
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.tileentity.TileEntityChest
 *  net.minecraft.util.WeightedRandomChestContent
 *  net.minecraft.world.World
 *  net.minecraft.world.gen.structure.StructureBoundingBox
 *  net.minecraft.world.gen.structure.StructureComponent
 */
package diversity.structure;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

public abstract class GlobalFeature
extends StructureComponent {
    protected int scatteredFeatureSizeX;
    protected int scatteredFeatureSizeY;
    protected int scatteredFeatureSizeZ;
    protected int field_74936_d = -1;
    /** Populate passes still expected for this cave; -1 until the first pass. Not persisted: a reload only delays release. */
    private int pendingCaveBuilds = -1;

    public GlobalFeature() {
    }

    public GlobalFeature(Random random, int coordX, int coordZ, int sizeX, int sizeY, int sizeZ) {
        super(0);
        this.scatteredFeatureSizeX = sizeX;
        this.scatteredFeatureSizeY = sizeY;
        this.scatteredFeatureSizeZ = sizeZ;
        this.coordBaseMode = random.nextInt(4);
        switch (this.coordBaseMode) {
            case 0: 
            case 2: {
                this.boundingBox = new StructureBoundingBox(coordX, 64, coordZ, coordX + sizeX - 1, 64 + sizeY - 1, coordZ + sizeZ - 1);
                break;
            }
            default: {
                this.boundingBox = new StructureBoundingBox(coordX, 64, coordZ, coordX + sizeZ - 1, 64 + sizeY - 1, coordZ + sizeX - 1);
            }
        }
    }

    protected void func_143012_a(NBTTagCompound p_143012_1_) {
        p_143012_1_.setInteger("Width", this.scatteredFeatureSizeX);
        p_143012_1_.setInteger("Height", this.scatteredFeatureSizeY);
        p_143012_1_.setInteger("Depth", this.scatteredFeatureSizeZ);
        p_143012_1_.setInteger("HPos", this.field_74936_d);
    }

    protected void func_143011_b(NBTTagCompound p_143011_1_) {
        this.scatteredFeatureSizeX = p_143011_1_.getInteger("Width");
        this.scatteredFeatureSizeY = p_143011_1_.getInteger("Height");
        this.scatteredFeatureSizeZ = p_143011_1_.getInteger("Depth");
        this.field_74936_d = p_143011_1_.getInteger("HPos");
    }

    protected boolean func_74935_a(World p_74935_1_, StructureBoundingBox p_74935_2_, int p_74935_3_) {
        if (this.field_74936_d >= 0) {
            return true;
        }
        int j = 0;
        int k = 0;
        for (int l = this.boundingBox.minZ; l <= this.boundingBox.maxZ; ++l) {
            for (int i1 = this.boundingBox.minX; i1 <= this.boundingBox.maxX; ++i1) {
                if (!p_74935_2_.isVecInside(i1, 64, l)) continue;
                j += Math.max(p_74935_1_.getTopSolidOrLiquidBlock(i1, l), p_74935_1_.provider.getAverageGroundLevel());
                ++k;
            }
        }
        if (k == 0) {
            return false;
        }
        this.field_74936_d = j / k;
        this.boundingBox.offset(0, this.field_74936_d - this.boundingBox.minY + p_74935_3_, 0);
        return true;
    }

    public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
        this.build(world, random, structureBoundingBox);
        return true;
    }

    /**
     * Counts one populate pass and reports whether it was the last one covering this component.
     * Populate areas are 16x16 cells offset by 8 blocks, so the pass count is the number of
     * such cells the bounding box overlaps. Caves keep their voxel model until then, instead of
     * regenerating the full model for every chunk they span.
     */
    protected final boolean finishCaveChunk() {
        if (this.pendingCaveBuilds < 0) {
            int cellsX = ((this.boundingBox.maxX - 8) >> 4) - ((this.boundingBox.minX - 8) >> 4) + 1;
            int cellsZ = ((this.boundingBox.maxZ - 8) >> 4) - ((this.boundingBox.minZ - 8) >> 4) + 1;
            this.pendingCaveBuilds = cellsX * cellsZ;
        }
        return --this.pendingCaveBuilds <= 0;
    }

    protected abstract boolean build(World var1, Random var2, StructureBoundingBox var3);

    protected void spawnEntity(World world, StructureBoundingBox structureBoundingBox, int spawnX, int spawnY, int spawnZ, int choice) {
        int z;
        int y;
        int x = this.getXWithOffset(spawnX, spawnZ);
        if (!structureBoundingBox.isVecInside(x, y = this.getYWithOffset(spawnY), z = this.getZWithOffset(spawnX, spawnZ))) {
            return;
        }
        EntityLiving entity = this.getNewEntity(world, choice);
        entity.setLocationAndAngles((double)x + 0.5, (double)y, (double)z + 0.5, 0.0f, 0.0f);
        world.spawnEntityInWorld((Entity)entity);
    }

    protected abstract EntityLiving getNewEntity(World var1, int var2);

    protected int getAverageGroundLevel(World p_74889_1_, StructureBoundingBox p_74889_2_) {
        int i = 0;
        int j = 0;
        for (int k = this.boundingBox.minZ; k <= this.boundingBox.maxZ; ++k) {
            for (int l = this.boundingBox.minX; l <= this.boundingBox.maxX; ++l) {
                if (!p_74889_2_.isVecInside(l, 64, k)) continue;
                i += Math.max(p_74889_1_.getTopSolidOrLiquidBlock(l, k), p_74889_1_.provider.getAverageGroundLevel());
                ++j;
            }
        }
        if (j == 0) {
            return -1;
        }
        return i / j;
    }

    protected boolean generateStructureTrappedChestContents(World p_74879_1_, StructureBoundingBox p_74879_2_, Random p_74879_3_, int p_74879_4_, int p_74879_5_, int p_74879_6_, WeightedRandomChestContent[] p_74879_7_, int p_74879_8_) {
        int k1;
        int j1;
        int i1 = this.getXWithOffset(p_74879_4_, p_74879_6_);
        if (p_74879_2_.isVecInside(i1, j1 = this.getYWithOffset(p_74879_5_), k1 = this.getZWithOffset(p_74879_4_, p_74879_6_)) && p_74879_1_.getBlock(i1, j1, k1) != Blocks.trapped_chest) {
            p_74879_1_.setBlock(i1, j1, k1, Blocks.trapped_chest, 0, 2);
            TileEntityChest tileentitychest = (TileEntityChest)p_74879_1_.getTileEntity(i1, j1, k1);
            if (tileentitychest != null) {
                WeightedRandomChestContent.generateChestContents((Random)p_74879_3_, (WeightedRandomChestContent[])p_74879_7_, (IInventory)tileentitychest, (int)p_74879_8_);
            }
            return true;
        }
        return false;
    }
}

