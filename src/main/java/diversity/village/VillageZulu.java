/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.passive.EntityCow
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.WorldChunkManager
 *  net.minecraft.world.gen.structure.StructureBoundingBox
 *  net.minecraft.world.gen.structure.StructureComponent
 *  net.minecraft.world.gen.structure.StructureVillagePieces$Start
 */
package diversity.village;

import diversity.entity.EntityZulu;
import diversity.suppliers.EnumVillage;
import diversity.suppliers.EnumVillageBasicPiece;
import diversity.suppliers.EnumVillagePiece;
import diversity.suppliers.EnumVillager;
import diversity.village.VillageTools;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public final class VillageZulu
extends VillageTools {
    private static VillageZulu instance;

    public VillageZulu(EnumVillage ENUM) {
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

    public static class Torch
    extends VillageTools.GlobalTorch {
        public Torch() {
        }

        public Torch(StructureVillagePieces.Start startPiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillageBasicPiece.ZOULOU_TORCH, startPiece, componentType, random, structureBoundingBox, coordBaseMode);
            this.setOffset(3);
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 2, 3, 1, Blocks.air, Blocks.air, false);
            this.placeBlockAtCurrentPosition(world, Blocks.log2, 0, 1, 0, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 1, 0, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 1, 2, 0, structureBoundingBox);
            return true;
        }
    }

    public static class Livestock
    extends VillageTools.GlobalVillage {
        public Livestock() {
        }

        public Livestock(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.ZULU_LIVESTOCK, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(3);
        }

        public static Livestock buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)10, (int)4, (int)10, (int)coordBaseMode);
            return Livestock.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new Livestock(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            this.fillWithBlocks(world, structureBoundingBox, 0, -3, 0, 9, 0, 9, (Block)Blocks.grass, (Block)Blocks.grass, false);
            for (int x = 0; x < 10; ++x) {
                for (int z = 0; z < 10; ++z) {
                    this.func_151554_b(world, Blocks.dirt, 0, x, -1, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 9, 0, 9, Blocks.fence, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 1, 8, 0, 8, Blocks.air, Blocks.air, false);
            this.placeBlockAtCurrentPosition(world, Blocks.fence_gate, this.getMetadataWithOffset(Blocks.fence_gate, 0), 3, 0, 0, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 1);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 1);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 1);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 1);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            switch (choice) {
                case 0: {
                    return new EntityZulu(world, EnumVillager.ZULU_BREEDER);
                }
                case 1: {
                    return new EntityCow(world);
                }
            }
            return null;
        }
    }

    public static class House4
    extends VillageTools.GlobalVillage {
        public House4() {
        }

        public House4(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.ZULU_HOUSE4, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(3);
        }

        public static House4 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)8, (int)5, (int)8, (int)coordBaseMode);
            return House4.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House4(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int x;
            for (x = 1; x < 6; ++x) {
                for (int z = 2; z < 5; ++z) {
                    this.func_151554_b(world, Blocks.dirt, 0, x, -1, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            for (x = 2; x < 5; ++x) {
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 1, structureBoundingBox);
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 5, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 1, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 5, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, 2, 0, 3, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 2, 1, 4, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 2, 1, 3, 4, this.func_151558_b(Blocks.stained_hardened_clay, 7), Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 3, 2, 6, 3, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 4, 2, 5, 4, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 0, 2, 5, 3, 4, this.func_151558_b(Blocks.stained_hardened_clay, 7), Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 3, 0, 4, 3, 0, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 4, 1, 4, 4, 1, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 1, 4, 3, 1, this.func_151558_b(Blocks.stained_hardened_clay, 7), Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 3, 6, 4, 3, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 4, 5, 4, 4, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 5, 4, 3, 5, this.func_151558_b(Blocks.stained_hardened_clay, 7), Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 4, 2, 4, 5, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 5, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 5, 3, 5, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 2, 4, 0, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 3, 1, 1, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 2, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 5, 2, 3, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 3, 2, 4, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 3, 2, 3, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityZulu(world, EnumVillager.ZULU_GURU);
        }
    }

    public static class House3
    extends VillageTools.GlobalVillage {
        public House3() {
        }

        public House3(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.ZULU_HOUSE3, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(5);
        }

        public static House3 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)11, (int)7, (int)7, (int)coordBaseMode);
            return House3.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House3(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int x;
            for (x = 1; x < 10; ++x) {
                for (int z = 2; z < 5; ++z) {
                    this.func_151554_b(world, Blocks.dirt, 0, x, -1, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            for (x = 2; x < 9; ++x) {
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 1, structureBoundingBox);
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 5, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 1, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 5, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, 0, 10, 3, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 1, 9, 4, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 5, 2, 8, 5, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 1, 8, 3, 1, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 5, 8, 3, 5, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 2, 1, 3, 4, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 9, 0, 2, 9, 3, 4, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, 0, 1, 4, 1, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, 5, 1, 4, 6, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 9, 3, 0, 10, 4, 1, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 9, 3, 5, 10, 4, 6, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 1, 2, 8, 3, 4, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 2, 8, 0, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 9, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 9, 3, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 2, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 7, 2, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 2, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 7, 2, 5, structureBoundingBox);
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 5, 1, 1, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 5, 2, 4, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, 3, 1, 0, 7, 2, 0, Blocks.air, Blocks.air, false);
            this.spawnEntity(world, structureBoundingBox, 5, 2, 3, 0);
            this.spawnEntity(world, structureBoundingBox, 5, 2, 3, 1);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            switch (choice) {
                case 0: {
                    return new EntityZulu(world, EnumVillager.ZULU_CHIEF);
                }
                case 1: {
                    return new EntityZulu(world, EnumVillager.ZULU_WARRIOR);
                }
            }
            return null;
        }
    }

    public static class House2
    extends VillageTools.GlobalVillage {
        public House2() {
        }

        public House2(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.ZULU_HOUSE2, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(5);
        }

        public static House2 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)9, (int)7, (int)9, (int)coordBaseMode);
            return House2.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House2(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int x;
            for (x = 1; x < 8; ++x) {
                for (int z = 3; z < 6; ++z) {
                    this.func_151554_b(world, Blocks.dirt, 0, x, -1, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            for (x = 2; x < 7; ++x) {
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 2, structureBoundingBox);
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 6, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 2, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 6, structureBoundingBox);
            }
            for (x = 3; x < 6; ++x) {
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 1, structureBoundingBox);
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 7, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 1, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 7, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, 3, 8, 3, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 3, 0, 5, 3, 8, Blocks.hay_block, Blocks.hay_block, false);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 2, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 6, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 2, 3, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 6, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 7, 3, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 6, 3, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 7, 3, 6, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 3, 7, 3, 5, Blocks.stained_hardened_clay, Blocks.stained_hardened_clay, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 0, 1, 5, 3, 7, Blocks.stained_hardened_clay, Blocks.stained_hardened_clay, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 2, 2, 3, 2, Blocks.stained_hardened_clay, Blocks.stained_hardened_clay, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 6, 2, 3, 6, Blocks.stained_hardened_clay, Blocks.stained_hardened_clay, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 0, 2, 6, 3, 2, Blocks.stained_hardened_clay, Blocks.stained_hardened_clay, false);
            this.fillWithBlocks(world, structureBoundingBox, 6, 0, 6, 6, 3, 6, Blocks.stained_hardened_clay, Blocks.stained_hardened_clay, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 1, 3, 6, 3, 5, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 1, 2, 5, 3, 6, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 3, 6, 0, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 0, 2, 5, 0, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 3, 7, 4, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 4, 1, 5, 4, 7, Blocks.hay_block, Blocks.hay_block, false);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 2, 4, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 2, 4, 6, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 6, 4, 2, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 6, 4, 6, structureBoundingBox);
            this.fillWithBlocks(world, structureBoundingBox, 2, 5, 3, 6, 5, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 5, 2, 5, 5, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 6, 3, 5, 6, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 7, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4, 2, 7, structureBoundingBox);
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 4, 1, 1, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.fillWithBlocks(world, structureBoundingBox, 3, 1, 0, 5, 2, 0, Blocks.air, Blocks.air, false);
            for (int i = 0; i < 3; ++i) {
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, 3 + i, 3, 2, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, 3 + i, 3, 6, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, 2, 3, 3 + i, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, 6, 3, 3 + i, structureBoundingBox);
            }
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 6, 1, 5, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 6, 2, 5, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityZulu(world, EnumVillager.ZULU_WARRIOR);
        }
    }

    public static class House1
    extends VillageTools.GlobalVillage {
        public House1() {
        }

        public House1(StructureVillagePieces.Start villagePiece, int componentType, Random random, StructureBoundingBox structureBoundingBox, int coordBaseMode) {
            super(EnumVillagePiece.ZULU_HOUSE1, villagePiece, componentType, structureBoundingBox, coordBaseMode);
            this.setOffset(4);
        }

        public static House1 buildComponent(StructureVillagePieces.Start villagePiece, List pieces, Random random, int x, int y, int z, int coordBaseMode, int p5) {
            StructureBoundingBox structureboundingbox = StructureBoundingBox.getComponentToAddBoundingBox((int)x, (int)y, (int)z, (int)0, (int)0, (int)0, (int)9, (int)6, (int)9, (int)coordBaseMode);
            return House1.canVillageGoDeeper((StructureBoundingBox)structureboundingbox) && StructureComponent.findIntersecting((List)pieces, (StructureBoundingBox)structureboundingbox) == null ? new House1(villagePiece, p5, random, structureboundingbox, coordBaseMode) : null;
        }

        @Override
        public boolean build(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int x;
            for (x = 1; x < 8; ++x) {
                for (int z = 2; z < 7; ++z) {
                    this.func_151554_b(world, Blocks.dirt, 0, x, -1, z, structureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(world, x, 1, z, structureBoundingBox);
                }
            }
            for (x = 2; x < 7; ++x) {
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 1, structureBoundingBox);
                this.func_151554_b(world, Blocks.dirt, 0, x, -1, 7, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 1, structureBoundingBox);
                this.clearCurrentPositionBlocksUpwards(world, x, 1, 7, structureBoundingBox);
            }
            this.fillWithBlocks(world, structureBoundingBox, 2, 3, 0, 6, 3, 8, Blocks.hay_block, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 3, 2, 8, 3, 6, Blocks.hay_block, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 1, 6, 3, 1, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 7, 6, 3, 7, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 0, 2, 1, 3, 6, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 7, 0, 2, 7, 3, 6, Blocks.stained_hardened_clay, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 0, 2, 6, 0, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 3, 5, 2, 5, 5, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 5, 3, 6, 5, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 4, 1, 6, 4, 7, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 2, 7, 4, 6, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 3, 1, 7, 3, 7, Blocks.stained_hardened_clay, Blocks.air, false);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 1, 3, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 7, 3, 1, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.hay_block, 0, 7, 3, 7, structureBoundingBox);
            for (x = 2; x <= 6; ++x) {
                for (int y = 2; y <= 6; ++y) {
                    this.placeBlockAtCurrentPosition(world, Blocks.air, 0, x, 3, y, structureBoundingBox);
                }
            }
            for (x = 2; x < 6; ++x) {
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, x, 3, 2, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, x + 1, 3, 6, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, 2, 3, x + 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, (Block)Blocks.wooden_slab, 4, 6, 3, x, structureBoundingBox);
            }
            this.placeDoorAtCurrentPosition(world, structureBoundingBox, random, 4, 1, 1, this.getMetadataWithOffset(Blocks.wooden_door, 1));
            this.fillWithBlocks(world, structureBoundingBox, 2, 1, 0, 6, 2, 0, Blocks.air, Blocks.air, false);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 2, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 5, 2, 7, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 7, 2, 4, structureBoundingBox);
            this.placeBlockAtCurrentPosition(world, Blocks.torch, 0, 4, 2, 6, structureBoundingBox);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            this.spawnEntity(world, structureBoundingBox, 4, 2, 4, 0);
            return true;
        }

        @Override
        protected EntityLiving getNewEntity(World world, int choice) {
            return new EntityZulu(world, EnumVillager.ZULU_FARMER);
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
            return new VillageTools.BlockData(Blocks.gravel, 0);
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
            int i;
            if (super.addComponentParts(world, rand, structureBoundingBox, 3)) {
                return true;
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 5, 9, 5, Blocks.dirt, Blocks.dirt, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 10, 0, 5, 10, 5, Blocks.gravel, Blocks.gravel, false);
            for (i = 0; i < 6; ++i) {
                for (int j = 0; j < 6; ++j) {
                    this.clearCurrentPositionBlocksUpwards(world, j, 11, i, structureBoundingBox);
                }
            }
            this.fillWithBlocks(world, structureBoundingBox, 1, 13, 0, 4, 13, 5, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 13, 1, 5, 13, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 13, 1, 4, 13, 4, Blocks.fence, Blocks.fence, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 13, 2, 3, 13, 3, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 14, 1, 4, 14, 4, Blocks.hay_block, Blocks.hay_block, false);
            this.fillWithBlocks(world, structureBoundingBox, 2, 15, 2, 3, 15, 3, Blocks.hay_block, Blocks.hay_block, false);
            for (i = 1; i <= 3; ++i) {
                this.placeBlockAtCurrentPosition(world, Blocks.stained_hardened_clay, 7, 1, 10 + i, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.stained_hardened_clay, 7, 1, 10 + i, 4, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.stained_hardened_clay, 7, 4, 10 + i, 1, structureBoundingBox);
                this.placeBlockAtCurrentPosition(world, Blocks.stained_hardened_clay, 7, 4, 10 + i, 4, structureBoundingBox);
            }
            return true;
        }
    }
}

