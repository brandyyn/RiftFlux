/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.WorldChunkManager
 *  net.minecraft.world.gen.structure.StructureBoundingBox
 *  net.minecraft.world.gen.structure.StructureComponent
 *  net.minecraft.world.gen.structure.StructureVillagePieces$Start
 */
package diversity.village;

import diversity.entity.EntityEgyptian;
import diversity.suppliers.EnumVillage;
import diversity.suppliers.EnumVillageBasicPiece;
import diversity.suppliers.EnumVillagePiece;
import diversity.suppliers.EnumVillager;
import diversity.village.VillageTools;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public class VillageEgyptian
extends VillageTools {
    private static VillageEgyptian instance;

    public VillageEgyptian(EnumVillage ENUM) {
        super(ENUM);
        instance = this;
    }

    @Override
    protected VillageTools.GlobalPath getPath(VillageTools.GlobalStart p_75080_0_, int p_75080_7_, Random p_75080_2_, StructureBoundingBox structureboundingbox, int p_75080_6_) {
        return new Path(p_75080_0_, p_75080_7_, p_75080_2_, structureboundingbox, p_75080_6_);
    }

    @Override
    public VillageTools.GlobalStart getStart(WorldChunkManager worldChunkManager, int i, Random rand, int j, int k, List list, int terrainType) {
        return new Start(worldChunkManager, i, rand, j, k, list, terrainType);
    }

    @Override
    protected VillageTools.GlobalTorch getTorch(VillageTools.GlobalStart villagePiece, int par2, Random rand, StructureBoundingBox boundingBox, int coordBaseMode) {
        return new Torch(villagePiece, par2, rand, boundingBox, coordBaseMode);
    }

    public static class Field2
    extends VillageTools.GlobalField {
        public Field2() {
        }

        public Field2(StructureVillagePieces.Start startPiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_FIELD2, startPiece, componentType, random, structureBoundingBox, coordBaseMode);
            this.setOffset(2);
        }

        public static Field2 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)9, (int)4, (int)10, (int)coordBaseMode);
            return Field2.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new Field2(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        protected Block getCropType(Random random) {
            return null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            for (int x = 0; x < 8; ++x) {
                for (int z = 0; z < 9; ++z) {
                    this.clearCurrentPositionBlocksUpwards(world, x, 0, z, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, x, -1, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 6, 4, 8, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 1, 0, 7, (Block)Blocks.sand, (Block)Blocks.sand, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 0, 1, 4, 0, 7, (Block)Blocks.sand, (Block)Blocks.sand, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 0, 1, 6, 0, 7, (Block)Blocks.sand, (Block)Blocks.sand, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 0, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 7, 0, 0, 7, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 6, 0, 0, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 8, 6, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 1, 2, 0, 7, Blocks.water, Blocks.water, false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 0, 1, 5, 0, 7, Blocks.water, Blocks.water, false);
            for (int z = 1; z <= 7; ++z) {
                this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 1, 1, z, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 3, 1, z, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 4, 1, z, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 6, 1, z, structureBoundingBox);
                if (random.nextBoolean()) {
                    this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 1, 2, z, structureBoundingBox);
                    if (random.nextBoolean()) {
                        this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 1, 3, z, structureBoundingBox);
                    }
                }
                if (random.nextBoolean()) {
                    this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 3, 2, z, structureBoundingBox);
                    if (random.nextBoolean()) {
                        this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 3, 3, z, structureBoundingBox);
                    }
                }
                if (random.nextBoolean()) {
                    this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 4, 2, z, structureBoundingBox);
                    if (random.nextBoolean()) {
                        this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 4, 3, z, structureBoundingBox);
                    }
                }
                if (!random.nextBoolean()) continue;
                this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 6, 2, z, structureBoundingBox);
                if (!random.nextBoolean()) continue;
                this.placeBlockAtCurrentPosition(world, Blocks.reeds, 0, 6, 3, z, structureBoundingBox);
            }
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_FARMER);
        }
    }

    public static class Palace
    extends VillageTools.GlobalVillage {
        public Palace() {
        }

        public Palace(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_PALACE, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(11);
        }

        public static Palace buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)21, (int)12, (int)21, (int)coordBaseMode);
            return Palace.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new Palace(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int z;
            int x;
            for (x = 0; x < 21; ++x) {
                for (z = 0; z < 21; ++z) {
                    this.clearCurrentPositionBlocksUpwards(world, x, -1, z, structureBoundingBox);
                }
            }
            for (int y = 1; y < 5; ++y) {
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 1, y, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 3, y, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 17, y, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 19, y, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 1, y, 20, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 3, y, 20, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 17, y, 20, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 19, y, 20, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 0, y, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 0, y, 3, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 0, y, 17, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 0, y, 19, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 20, y, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 20, y, 3, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 20, y, 17, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.wool, 1, 20, y, 19, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 1, 5, 1, 3, 5, 3, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 17, 5, 1, 19, 5, 3, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 5, 17, 3, 5, 19, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 17, 5, 17, 19, 5, 19, Blocks.fence, Blocks.fence, false);
            for (x = 0; x < 17; x += 16) {
                for (z = 0; z < 17; z += 16) {
                    for (int k = 0; k < 4; ++k) {
                        if (k % 2 == 0) {
                            this.func_151554_b(world, Blocks.sandstone, 2, k + x, 5, 0 + z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 2, 4 - k + x, 5, 4 + z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 2, 0 + x, 5, 4 - k + z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 2, 4 + x, 5, k + z, structureBoundingBox);
                        } else {
                            this.func_151554_b(world, Blocks.sandstone, 0, k + x, -1, 0 + z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 0, 4 - k + x, -1, 4 + z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 0, 0 + x, -1, 4 - k + z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 0, 4 + x, -1, k + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + x, 0, 0 + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 - k + x, 0, 4 + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0 + x, 0, 4 - k + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + x, 0, k + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + x, 5, 0 + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 - k + x, 5, 4 + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0 + x, 5, 4 - k + z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + x, 5, k + z, structureBoundingBox);
                        }
                        if (k == 0) continue;
                        this.func_151554_b(world, Blocks.sandstone, 0, x + k, -1, z + 1, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, x + k, -1, z + 2, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, x + k, -1, z + 3, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x + k, 5, z + 1, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x + k, 5, z + 2, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x + k, 5, z + 3, structureBoundingBox);
                    }
                }
            }
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, 0, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4, 1, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 4, 2, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 4, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, 4, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, 0, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4, 1, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 4, 2, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 4, 3, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, 4, 2, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 4, 4, 3, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 1, 4, 4, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 2, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 3, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 16, 0, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 16, 1, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 16, 2, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 16, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 16, 4, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 16, 0, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 16, 1, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 16, 2, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, 16, 3, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 16, 4, 2, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 16, 4, 3, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 19, 4, 4, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 18, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 17, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 17, 3, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 17, 4, 4, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 1, 4, 16, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 2, 4, 16, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, 2, 16, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 3, 16, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 4, 16, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 4, 4, 19, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 4, 4, 18, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 4, 4, 17, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 19, 4, 16, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 18, 4, 16, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 17, 2, 16, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 17, 3, 16, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 17, 4, 16, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 16, 4, 19, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 16, 4, 18, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 2, 16, 4, 17, structureBoundingBox);
            for (int k = 0; k < 13; ++k) {
                if (k != 0 && k != 12) {
                    if (k % 3 == 0) {
                        this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 5, 0, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 1, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4 + k, 3, 1, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 1, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 2, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 2, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 2, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 3, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 3, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 3, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 4, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4 + k, 3, 5, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 5, 20, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 19, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4 + k, 3, 19, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 19, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 18, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 17, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4 + k, 3, 17, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 17, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 17, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 16, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 16, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 16, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 0, 5, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 1, -1, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 3, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, 5, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 2, 9, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 3, -1, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 3, 3, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, 5, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, 9, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 4, 9, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 20, 5, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 19, -1, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 19, 3, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 19, 5, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 18, 9, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 0, 17, -1, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 17, 3, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 17, 5, 4 + k, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 17, 9, 4 + k, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, 16, 9, 4 + k, structureBoundingBox);
                        continue;
                    }
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 0, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 1, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4 + k, 5, 1, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 2, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4 + k, 5, 2, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 2, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 3, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4 + k, 5, 3, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4 + k, 9, 3, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 0, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4 + k, 1, 4, structureBoundingBox);
                    this.func_151554_b(world, Blocks.lapis_block, 0, 4 + k, 3, 4, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 1, 4 + k, 5, 4, structureBoundingBox);
                    this.func_151554_b(world, Blocks.fence, 0, 4 + k, 7, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4 + k, 8, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 4, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 20, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 20, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 19, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4 + k, 5, 19, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 0, 18, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4 + k, 1, 18, structureBoundingBox);
                    this.func_151554_b(world, Blocks.lapis_block, 0, 4 + k, 3, 18, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4 + k, 4, 18, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 18, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 18, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 17, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 5, 17, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4 + k, 9, 17, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4 + k, -1, 16, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4 + k, 5, 16, structureBoundingBox);
                    this.func_151554_b(world, Blocks.fence, 0, 4 + k, 7, 16, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4 + k, 8, 16, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 16, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 0, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, 5, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 1, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 5, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 2, 2, 0, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 2, 1, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.lapis_block, 0, 2, 3, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 2, 4, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 2, 5, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 2, 9, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 3, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, 5, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 9, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 4, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4, 5, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.lapis_block, 0, 4, 7, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 4, 8, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, 9, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 20, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 20, 5, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 19, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 19, 5, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 2, 18, 0, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 18, 1, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.lapis_block, 0, 18, 3, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 18, 4, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 18, 5, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 18, 9, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 17, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 17, 5, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 17, 9, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, 16, -1, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 16, 5, 4 + k, structureBoundingBox);
                    this.func_151554_b(world, Blocks.lapis_block, 0, 16, 7, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 1, 16, 8, 4 + k, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 16, 9, 4 + k, structureBoundingBox);
                    continue;
                }
                this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 2, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 3, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 4, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 18, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 9, 17, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 4 + k, 9, 16, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 2, 9, 4 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, 9, 4 + k, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 4, 9, 4 + k, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 18, 9, 4 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 17, 9, 4 + k, structureBoundingBox);
                this.func_151554_b(world, Blocks.sandstone, 2, 16, 9, 4 + k, structureBoundingBox);
            }
            for (x = 4; x < 17; ++x) {
                for (z = 4; z < 17; ++z) {
                    if (x == 4 || x == 16 || z == 4 || z == 16) {
                        this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 10, z, structureBoundingBox);
                        continue;
                    }
                    this.func_151554_b(world, Blocks.sandstone, 0, x, -1, z, structureBoundingBox);
                    if (x == 5 || x == 15 || z == 5 || z == 15) {
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 0, x, 10, z, structureBoundingBox);
                        continue;
                    }
                    if (x == 6 || x == 14 || z == 6 || z == 14) {
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 0, x, 10, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 11, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 12, z, structureBoundingBox);
                        continue;
                    }
                    if (x == 7 || x == 13 || z == 7 || z == 13) {
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 0, x, 12, z, structureBoundingBox);
                        continue;
                    }
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 12, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 8, 0, 4, 9, 4, 4, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 11, 0, 4, 12, 4, 4, Blocks.air, Blocks.air, false);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 8, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 9, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 11, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 12, 4, 4, structureBoundingBox);
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 3, 0, 4, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 3, 0, 16, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 17, 0, 4, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 17, 0, 16, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.spawnEntity(world, structureBoundingBox, 10, 1, 10, 0);
            this.spawnEntity(world, structureBoundingBox, 12, 1, 10, 1);
            this.spawnEntity(world, structureBoundingBox, 8, 1, 10, 1);
            this.spawnEntity(world, structureBoundingBox, 10, 1, 12, 1);
            this.spawnEntity(world, structureBoundingBox, 10, 1, 8, 1);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            switch (choice) {
                case 0: {
                    return new EntityEgyptian(world, EnumVillager.EGYPTIAN_PRIEST);
                }
                case 1: {
                    return new EntityEgyptian(world, EnumVillager.EGYPTIAN_GUARD);
                }
            }
            return null;
        }
    }

    public static class Temple
    extends VillageTools.GlobalVillage {
        public Temple() {
        }

        public Temple(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_TEMPLE, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(7);
        }

        public static Temple buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)17, (int)9, (int)17, (int)coordBaseMode);
            return Temple.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new Temple(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int x;
            for (x = 0; x < 17; ++x) {
                for (int z = 0; z < 17; ++z) {
                    this.clearCurrentPositionBlocksUpwards(world, x, 0, z, structureBoundingBox);
                    if (x > 4 && x < 12 && z > 4 && z < 12) {
                        this.func_151554_b(world, Blocks.sandstone, 0, x, 0, z, structureBoundingBox);
                        if (x == 5 || x == 11 || z == 5 || z == 11) {
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 0, x, 6, z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 7, z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 8, z, structureBoundingBox);
                            continue;
                        }
                        if (x == 6 || x == 10 || z == 6 || z == 10) {
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 0, x, 8, z, structureBoundingBox);
                            continue;
                        }
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 8, z, structureBoundingBox);
                        continue;
                    }
                    if (x % 4 == 0 && z % 4 == 0) {
                        this.func_151554_b(world, Blocks.sandstone, 2, x, 5, z, structureBoundingBox);
                        if (x <= 2 || x >= 14 || z <= 2 || z >= 14) continue;
                        this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 6, z, structureBoundingBox);
                        continue;
                    }
                    if (x % 4 == 0 || z % 4 == 0) {
                        this.func_151554_b(world, Blocks.sandstone, 0, x, 0, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, x, 5, z, structureBoundingBox);
                        if (x > 2 && x < 14 && z > 2 && z < 14) {
                            this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 6, z, structureBoundingBox);
                        }
                        if (x <= 3 || x >= 13 || z <= 3 || z >= 13) continue;
                        if (x % 2 == 0 && z % 2 == 0) {
                            this.func_151554_b(world, Blocks.sandstone, 2, x, 2, z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, x, 3, z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.lapis_block, 0, x, 4, z, structureBoundingBox);
                        } else {
                            this.func_151554_b(world, Blocks.sandstone, 1, x, 4, z, structureBoundingBox);
                        }
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, x, 1, z, structureBoundingBox);
                        continue;
                    }
                    this.func_151554_b(world, Blocks.sandstone, 0, x, 0, z, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 5, z, structureBoundingBox);
                }
            }
            for (x = 5; x < 12; ++x) {
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, x, 3, 4, structureBoundingBox);
            }
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 6, 1, 4, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 10, 1, 4, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4, 4, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 8, 4, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 12, 4, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4, 4, 15, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 8, 4, 15, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 12, 4, 15, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 4, 8, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 4, 12, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 15, 4, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 15, 4, 8, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 15, 4, 12, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 8, 4, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 8, 4, 11, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 5, 4, 8, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 11, 4, 8, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 8, 1, 8, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_PRIEST);
        }
    }

    public static class Field
    extends VillageTools.GlobalField {
        public Field() {
        }

        public Field(StructureVillagePieces.Start startPiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_FIELD, startPiece, componentType, random, structureBoundingBox, coordBaseMode);
            this.setOffset(0);
        }

        public static Field buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)16, (int)2, (int)15, (int)coordBaseMode);
            return Field.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new Field(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        protected Block getCropType(Random random) {
            return random.nextBoolean() ? Blocks.pumpkin_stem : Blocks.wheat;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int i;
            this.fillWithBlocks(world, structureBoundingBox, 0, 1, 0, 12, 4, 8, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 2, 0, 7, Blocks.farmland, Blocks.farmland, false);
            this.fillWithBlocks(world, structureBoundingBox, 4, 0, 1, 5, 0, 7, Blocks.farmland, Blocks.farmland, false);
            this.fillWithBlocks(world, structureBoundingBox, 7, 0, 1, 8, 0, 7, Blocks.farmland, Blocks.farmland, false);
            this.fillWithBlocks(world, structureBoundingBox, 10, 0, 1, 11, 0, 7, Blocks.farmland, Blocks.farmland, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 0, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 0, 0, 6, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 12, 0, 0, 12, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 0, 11, 0, 0, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 8, 11, 0, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 0, 1, 3, 0, 7, Blocks.water, Blocks.water, false);
            this.fillWithBlocks(world, structureBoundingBox, 9, 0, 1, 9, 0, 7, Blocks.water, Blocks.water, false);
            for (i = 1; i <= 7; ++i) {
                this.placeBlockAtCurrentPosition(world, this.cropTypeA, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 1, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeA, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 2, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeB, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 4, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeB, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 5, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeC, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 7, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeC, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 8, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeD, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 10, 1, i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, this.cropTypeD, MathHelper.getRandomIntegerInRange((Random)random, (int)2, (int)7), 11, 1, i, structureBoundingBox);
            }
            for (i = 0; i < 9; ++i) {
                for (int j = 0; j < 13; ++j) {
                    this.clearCurrentPositionBlocksUpwards(world, j, 4, i, structureBoundingBox);
                    this.func_151554_b(world, Blocks.sandstone, 0, j, -1, i, structureBoundingBox);
                }
            }
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_FARMER);
        }
    }

    public static class Tower
    extends VillageTools.GlobalVillage {
        public Tower() {
        }

        public Tower(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_TOWER, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(5);
        }

        public static Tower buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)4, (int)6, (int)4, (int)coordBaseMode);
            return Tower.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new Tower(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int k;
            for (int x = 0; x < 4; ++x) {
                for (int z = 0; z < 4; ++z) {
                    this.func_151554_b(world, Blocks.sandstone, 0, x, 5, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 6, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 2, 5, 2, Blocks.air, Blocks.air, false);
            for (k = 0; k < 7; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k, 3, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, k, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3, k, 3, structureBoundingBox);
            }
            this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, 1, 5, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, 2, 5, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, 1, 5, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 6, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 6, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 6, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 6, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 6, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 2, 6, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 6, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 2, 6, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 3, 1, structureBoundingBox);
            for (k = 0; k < 5; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.ladder, this.getMetadataWithOffset(Blocks.ladder, 4), 2, k, 2, structureBoundingBox);
            }
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 1, 0, 0, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 3, 2, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 1, 2, 1, 0);
            this.spawnEntity(world, structureBoundingBox, 1, 2, 1, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_GUARD);
        }
    }

    public static class House3
    extends VillageTools.GlobalVillage {
        public House3() {
        }

        public House3(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_HOUSE3, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(4);
        }

        public static House3 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)7, (int)5, (int)8, (int)coordBaseMode);
            return House3.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House3(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int z;
            int x;
            for (x = 0; x < 7; ++x) {
                for (z = 1; z < 8; ++z) {
                    this.func_151554_b(world, Blocks.sandstone, 0, x, 2, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 3, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 2, 5, 2, 6, Blocks.air, Blocks.air, false);
            for (int k = 0; k < 3; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 6, k, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k, 7, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 6, k, 7, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, 3, 1 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, 3, 4 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k, 3, 7, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 3 + k, 3, 7, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 6, 3, 2 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 6, 3, 5 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1 + k, 3, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4 + k, 3, 1, structureBoundingBox);
            }
            for (x = 1; x < 6; ++x) {
                for (z = 2; z < 7; ++z) {
                    if (x == 1 || x == 5 || z == 2 || z == 6) {
                        this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, x, 3, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 4, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 5, z, structureBoundingBox);
                        continue;
                    }
                    this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, x, 5, z, structureBoundingBox);
                }
            }
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 2, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 2, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 6, 2, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 6, 2, 5, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 3, -1, 0, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 4, -1, 0, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 5, -1, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 0), 3, 0, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 3), 4, 0, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 1), 5, 0, 0, structureBoundingBox);
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 4, 1, 1, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 3, 2, 6, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 3, 2, 4, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_PAINTER);
        }
    }

    public static class House2
    extends VillageTools.GlobalVillage {
        public House2() {
        }

        public House2(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_HOUSE2, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(6);
        }

        public static House2 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)12, (int)7, (int)9, (int)coordBaseMode);
            return House2.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House2(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int k;
            int z;
            int x;
            for (x = 1; x < 12; ++x) {
                for (z = 0; z < 9; ++z) {
                    this.func_151554_b(world, Blocks.sandstone, 0, x, 0, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 1, 2, 7, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 11, 1, 1, 11, 2, 7, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 0, 5, 1, 0, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 7, 1, 0, 11, 1, 0, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 8, 11, 2, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 4, 11, 2, 4, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 7, 4, 4, 11, 5, 8, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 8, 4, 5, 10, 5, 7, Blocks.air, Blocks.air, false);
            for (k = 0; k < 3; ++k) {
                if (k != 2) {
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, k, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, k + 2, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5, k, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5, k + 2, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k + 2, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 11, k, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 11, k + 2, 0, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, k + 3, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, k + 3, 8, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 8, 3, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 8, 3, 8, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 8, 6, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 8, 6, 8, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 10, 3, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 10, 3, 8, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 10, 6, 4, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 10, 6, 8, structureBoundingBox);
                }
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, k, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, k, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5, k, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5, k + 4, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k + 4, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5, k, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5, k + 4, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k + 4, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 2, 3, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 2, 3, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 5, 3, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, k + 5, 3, 8, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1, 3, k + 5, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, 6, k + 5, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 11, 3, k + 5, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 11, 6, k + 5, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 2, 2, 0, 4, 3, 0, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 8, 2, 0, 10, 3, 0, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 3, 1, 1, 3, 3, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 11, 3, 1, 11, 3, 3, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 5, 1, 4, 7, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 4, 4, 4, 4, 4, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 4, 8, 4, 4, 8, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 4, 4, 6, 6, 4, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 4, 8, 6, 6, 8, Blocks.fence, Blocks.fence, false);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 9, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 9, 5, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 2, 8, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 9, 2, 8, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 9, 5, 8, structureBoundingBox);
            for (x = 2; x < 11; ++x) {
                for (z = 5; z < 8; ++z) {
                    this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, x, 3, z, structureBoundingBox);
                }
            }
            for (x = 8; x < 11; ++x) {
                for (z = 5; z < 8; ++z) {
                    this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, x, 6, z, structureBoundingBox);
                    this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 1, x, 7, z, structureBoundingBox);
                }
            }
            for (k = 1; k < 5; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.ladder, this.getMetadataWithOffset(Blocks.ladder, 4), 10, k, 6, structureBoundingBox);
            }
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 3), 6, 0, 0, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 0, -1, 5, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 0, -1, 6, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 0, -1, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 3), 0, 0, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 0), 0, 0, 6, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 2), 0, 0, 7, structureBoundingBox);
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 6, 1, 4, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 1, 1, 6, this.getMetadataWithOffset(Blocks.wooden_door, 2));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 7, 4, 6, this.getMetadataWithOffset(Blocks.wooden_door, 2));
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 5, 2, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 7, 2, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4, 2, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 8, 2, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 10, 5, 6, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 6, 2, 6, 0);
            this.spawnEntity(world, structureBoundingBox, 6, 2, 6, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_SCRIBE);
        }
    }

    public static class House1
    extends VillageTools.GlobalVillage {
        public House1() {
        }

        public House1(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.EGYPTIAN_HOUSE1, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(5);
        }

        public static House1 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)8, (int)6, (int)6, (int)coordBaseMode);
            return House1.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House1(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int k;
            int z;
            int x;
            for (x = 0; x < 8; ++x) {
                for (z = 0; z < 5; ++z) {
                    if (x < 5 || x == 7 || z == 4) {
                        this.func_151554_b(world, Blocks.sandstone, 0, x, 0, z, structureBoundingBox);
                    }
                    this.func_151554_b(world, (Block)Blocks.sand, 0, x, -1, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 4, 2, 4, Blocks.sandstone, Blocks.sandstone, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 3, 2, 3, Blocks.air, Blocks.air, false);
            for (k = 0; k < 3; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k + 3, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1 + k, 3, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5 + k, 3, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, k, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, k + 3, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, 3, 1 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, 3, 1 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, 3, 1 + k, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 0, k + 3, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 1 + k, 3, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 5 + k, 3, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, k, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 4, k + 3, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, 7, k, 4, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 4, 1, 0, 4, 3, Blocks.sandstone, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 4, 4, 1, 4, 4, 3, Blocks.sandstone, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 7, 0, 1, 7, 2, 3, Blocks.sandstone, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 0, 4, 6, 2, 4, Blocks.sandstone, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 3, 0, 6, 3, 3, Blocks.fence, Blocks.air, false);
            for (k = 0; k < 2; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, k + 4, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, k + 4, 0, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, k + 4, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, k + 4, 4, structureBoundingBox);
            }
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 5, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 5, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4, 5, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4, 5, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 2, 2, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 0, 2, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 7, 2, 2, structureBoundingBox);
            for (x = 1; x < 4; ++x) {
                for (z = 1; z < 4; ++z) {
                    this.placeBlockAtCurrentPosition(world, (Block)Blocks.stone_slab, 9, x, 3, z, structureBoundingBox);
                }
            }
            this.func_151554_b(world, Blocks.sandstone, 0, 5, -1, 3, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 5, -1, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 1), 5, 0, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 3), 5, 0, 2, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 0, -1, 5, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 1, -1, 5, structureBoundingBox);
            this.func_151554_b(world, Blocks.sandstone, 0, 2, -1, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 0), 0, 0, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 2), 1, 0, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.sandstone_stairs, this.getMetadataWithOffset(Blocks.sandstone_stairs, 1), 2, 0, 5, structureBoundingBox);
            for (k = 1; k < 5; ++k) {
                this.placeBlockAtCurrentPosition(world, Blocks.ladder, this.getMetadataWithOffset(Blocks.ladder, 4), 3, k, 2, structureBoundingBox);
            }
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 4, 1, 3, this.getMetadataWithOffset(Blocks.wooden_door, 2));
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 1, 1, 4, this.getMetadataWithOffset(Blocks.wooden_door, 3));
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 3, 2, 1, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 2, 2, 3, 0);
            this.spawnEntity(world, structureBoundingBox, 2, 2, 3, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityEgyptian(world, EnumVillager.EGYPTIAN_SCULPTOR);
        }
    }

    public static class Torch
    extends VillageTools.GlobalTorch {
        public Torch() {
        }

        public Torch(StructureVillagePieces.Start startPiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillageBasicPiece.EGYPTIAN_TORCH, startPiece, componentType, random, structureBoundingBox, coordBaseMode);
            this.setOffset(2);
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 2, 3, 1, Blocks.air, Blocks.air, false);
            this.func_151554_b(world, Blocks.sandstone, 2, 1, 1, 0, structureBoundingBox);
            this.func_151554_b(world, Blocks.fence, 0, 0, 1, 0, structureBoundingBox);
            this.func_151554_b(world, Blocks.fence, 0, 2, 1, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 2, 0, structureBoundingBox);
            return true;
        }
    }

    public static class Path
    extends VillageTools.GlobalPath {
        public Path() {
        }

        public Path(VillageTools.GlobalStart p_i2105_1_, int p_i2105_2_, Random p_i2105_3_, StructureBoundingBox p_i2105_4_, int p_i2105_5_) {
            super(instance, p_i2105_1_, p_i2105_2_, p_i2105_3_, p_i2105_4_, p_i2105_5_);
        }

        @Override
        protected VillageTools.BlockData getPathBlock(Random random) {
            if (random.nextInt(3) == 0) {
                return new VillageTools.BlockData(Blocks.gravel, 0);
            }
            return new VillageTools.BlockData((Block)Blocks.sand, 0);
        }

        @Override
        protected VillageTools.BlockData getPathBridge(Random random) {
            return new VillageTools.BlockData((Block)Blocks.wooden_slab, 1);
        }

        @Override
        protected VillageTools.BlockData getUnderPathBlock(Random random) {
            return new VillageTools.BlockData(Blocks.dirt, 0);
        }
    }

    public static class Start
    extends VillageTools.GlobalStart {
        public Start() {
        }

        public Start(WorldChunkManager p_i2104_1_, int p_i2104_2_, Random p_i2104_3_, int p_i2104_4_, int p_i2104_5_, List p_i2104_6_, int p_i2104_7_) {
            super(instance, p_i2104_1_, p_i2104_2_, p_i2104_3_, p_i2104_4_, p_i2104_5_, p_i2104_6_, p_i2104_7_);
        }

        public boolean addComponentParts(World world, Random rand, StructureBoundingBox structureBoundingBox) {
            if (super.addComponentParts(world, rand, structureBoundingBox, 3)) {
                return true;
            }
            for (int x = 0; x < 6; ++x) {
                for (int z = 0; z < 6; ++z) {
                    this.clearCurrentPositionBlocksUpwards(world, x, 11, z, structureBoundingBox);
                    if (!(x != 1 && x != 4 || z != 1 && z != 4)) {
                        this.func_151554_b(world, Blocks.sandstone, 0, x, 10, z, structureBoundingBox);
                        this.func_151554_b(world, Blocks.sandstone, 2, x, 12, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 2, x, 13, z, structureBoundingBox);
                        continue;
                    }
                    if (x >= 1 && x <= 4 && z >= 1 && z <= 4) {
                        if (x == 1 || x == 4 || z == 1 || z == 4) {
                            this.clearCurrentPositionBlocksUpwards(world, x, 0, z, structureBoundingBox);
                            this.func_151554_b(world, Blocks.sandstone, 0, x, 10, z, structureBoundingBox);
                            this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 2, x, 13, z, structureBoundingBox);
                            continue;
                        }
                        this.clearCurrentPositionBlocksUpwards(world, x, 0, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.sandstone, 0, x, 0, z, structureBoundingBox);
                        this.func_151554_b(world, Blocks.water, 0, x, 10, z, structureBoundingBox);
                        this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 13, z, structureBoundingBox);
                        continue;
                    }
                    this.func_151554_b(world, Blocks.sandstone, 0, x, 10, z, structureBoundingBox);
                }
            }
            return true;
        }
    }
}

