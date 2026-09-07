package com.voidsrift.riftflux.earthworks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** 1.7.10 block implementations used by the Earthworks module. */
public final class EarthworksBlockTypes {
    private EarthworksBlockTypes() {
    }

    public static class TexturedBlock extends Block {
        private final String[] iconNames;
        protected IIcon[] icons;

        public TexturedBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String... iconNames
        ) {
            super(material);
            this.iconNames = iconNames;
            setBlockName("earthworks." + name);
            setHardness(hardness);
            setResistance(resistance);
            setStepSound(sound);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            icons = new IIcon[iconNames.length];
            for (int i = 0; i < iconNames.length; i++) {
                icons[i] = register.registerIcon(iconNames[i]);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (icons == null || icons.length == 0) {
                return null;
            }
            int index = metadata;
            if (index < 0 || index >= icons.length) {
                index = 0;
            }
            return icons[index];
        }

        protected IIcon iconForSide(int side, int metadata) {
            return getIcon(side, metadata);
        }

        public float configuredHardness() {
            return blockHardness;
        }

        public float configuredResistance() {
            return blockResistance;
        }
    }

    public static class FacingBlock extends TexturedBlock {
        private static final ForgeDirection[] HORIZONTAL_ROTATION_AXES = {
                ForgeDirection.UP, ForgeDirection.DOWN
        };

        public FacingBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String... iconNames
        ) {
            super(name, material, hardness, resistance, sound, iconNames);
        }

        @Override
        public int onBlockPlaced(
                World world,
                int x,
                int y,
                int z,
                int side,
                float hitX,
                float hitY,
                float hitZ,
                int metadata
        ) {
            // A horizontal click identifies the face toward which the block
            // is placed. Top/bottom clicks have no horizontal facing; return
            // the neutral value so onBlockPlacedBy can derive all four
            // horizontal directions from the placer instead of inheriting a
            // stale item metadata value.
            return side >= 2 && side <= 5 ? side : 0;
        }

        @Override
        public void onBlockPlacedBy(
                World world,
                int x,
                int y,
                int z,
                EntityLivingBase placer,
                ItemStack stack
        ) {
            // Top/bottom placement has no horizontal clicked face, so use the
            // player's horizontal direction only for that fallback case.
            int metadata = world.getBlockMetadata(x, y, z);
            if (metadata < 2 || metadata > 5) {
                setFacingFromPlacer(world, x, y, z, placer);
            }
        }

        protected void setFacingFromPlacer(
                World world,
                int x,
                int y,
                int z,
                EntityLivingBase placer
        ) {
            int rotation = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
            int metadata;
            switch (rotation) {
                case 0:
                    metadata = 2;
                    break;
                case 1:
                    metadata = 5;
                    break;
                case 2:
                    metadata = 3;
                    break;
                default:
                    metadata = 4;
                    break;
            }
            world.setBlockMetadataWithNotify(x, y, z, metadata, 2);
        }

        @Override
        public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis) {
            if (world.isRemote || (axis != ForgeDirection.UP && axis != ForgeDirection.DOWN)) {
                return false;
            }

            int metadata = world.getBlockMetadata(x, y, z);
            if (metadata < 2 || metadata > 5) {
                metadata = 3;
            }

            int rotated;
            if (axis == ForgeDirection.UP) {
                switch (metadata) {
                    case 2:
                        rotated = 5;
                        break;
                    case 5:
                        rotated = 3;
                        break;
                    case 3:
                        rotated = 4;
                        break;
                    default:
                        rotated = 2;
                        break;
                }
            } else {
                switch (metadata) {
                    case 2:
                        rotated = 4;
                        break;
                    case 4:
                        rotated = 3;
                        break;
                    case 3:
                        rotated = 5;
                        break;
                    default:
                        rotated = 2;
                        break;
                }
            }
            world.setBlockMetadataWithNotify(x, y, z, rotated, 3);
            return true;
        }

        @Override
        public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
            return HORIZONTAL_ROTATION_AXES;
        }
    }

    public static class RotatedBlock extends BlockRotatedPillar {
        private final String sideIconName;
        private final String topIconName;
        private IIcon sideIcon;
        private IIcon topIcon;

        public RotatedBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String sideIconName,
                String topIconName
        ) {
            super(material);
            this.sideIconName = sideIconName;
            this.topIconName = topIconName;
            setBlockName("earthworks." + name);
            setHardness(hardness);
            setResistance(resistance);
            setStepSound(sound);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            sideIcon = register.registerIcon(sideIconName);
            topIcon = register.registerIcon(topIconName);
        }

        @Override
        @SideOnly(Side.CLIENT)
        protected IIcon getSideIcon(int metadata) {
            return sideIcon;
        }

        @Override
        @SideOnly(Side.CLIENT)
        protected IIcon getTopIcon(int metadata) {
            return topIcon;
        }

        public float configuredHardness() {
            return blockHardness;
        }

        public float configuredResistance() {
            return blockResistance;
        }
    }

    public static class MetadataTextureBlock extends TexturedBlock {
        private final int variantCount;

        public MetadataTextureBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String... iconNames
        ) {
            super(name, material, hardness, resistance, sound, iconNames);
            this.variantCount = iconNames.length;
        }

        @Override
        @SuppressWarnings("rawtypes")
        public void getSubBlocks(Item item, net.minecraft.creativetab.CreativeTabs tab, List list) {
            for (int i = 0; i < variantCount; i++) {
                list.add(new ItemStack(item, 1, i));
            }
        }

        @Override
        public int damageDropped(int metadata) {
            return metadata < variantCount ? metadata : 0;
        }
    }

    public static class ChalkBlock extends TexturedBlock {
        public ChalkBlock(String name, String iconName) {
            super(name, Material.rock, 1.0F, 2.5F, Block.soundTypeStone, iconName);
        }

        @Override
        public Item getItemDropped(int metadata, Random random, int fortune) {
            return EarthworksContent.getItem("item_chalk");
        }

        @Override
        public int quantityDropped(Random random) {
            return 3 + random.nextInt(2);
        }

        @Override
        public int quantityDroppedWithBonus(int fortune, Random random) {
            return quantityDropped(random) + random.nextInt(fortune + 1);
        }
    }

    public static class MudBlock extends TexturedBlock {
        private static final AxisAlignedBB BOUNDS = AxisAlignedBB.getBoundingBox(0.0D, 0.0D, 0.0D, 1.0D, 0.897D, 1.0D);

        public MudBlock(String name, String iconName) {
            super(name, Material.clay, 0.6F, 1.0F, Block.soundTypeSnow, iconName);
        }

        @Override
        public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
            setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.897F, 1.0F);
        }

        @Override
        public boolean isOpaqueCube() {
            return false;
        }

        @Override
        public boolean renderAsNormalBlock() {
            return false;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            setBlockBoundsBasedOnState(world, x, y, z);
            return BOUNDS;
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            super.onBlockAdded(world, x, y, z);
            convertIfLiquidAbove(world, x, y, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            super.onNeighborBlockChange(world, x, y, z, neighbor);
            convertIfLiquidAbove(world, x, y, z);
        }

        private void convertIfLiquidAbove(World world, int x, int y, int z) {
            if (world.getBlock(x, y + 1, z).getMaterial().isLiquid()) {
                world.setBlock(x, y, z, EarthworksContent.getBlock("block_mud_bottom"), 0, 3);
            }
        }
    }

    public static class MudBottomBlock extends TexturedBlock {
        public MudBottomBlock(String name, String iconName) {
            super(name, Material.clay, 0.6F, 1.0F, Block.soundTypeSnow, iconName);
            setCreativeTab(null);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            super.onNeighborBlockChange(world, x, y, z, neighbor);
            if (!world.getBlock(x, y + 1, z).getMaterial().isLiquid()) {
                world.setBlock(x, y, z, EarthworksContent.getBlock("block_mud"), 0, 3);
            }
        }

        @Override
        public Item getItemDropped(int metadata, Random random, int fortune) {
            return Item.getItemFromBlock(EarthworksContent.getBlock("block_mud"));
        }
    }

    public static class GabionBlock extends TexturedBlock {
        private final int id;
        private Block fallingBlock;

        public GabionBlock(String name, int id, String sideIcon, String topIcon) {
            super(name, Material.rock, 2.0F, 12.0F, Block.soundTypeGravel, sideIcon, topIcon);
            this.id = id;
        }

        public void setFallingBlock(Block fallingBlock) {
            this.fallingBlock = fallingBlock;
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            super.onBlockAdded(world, x, y, z);
            if (EarthworksContent.isGabion(world.getBlock(x, y - 1, z))) {
                switchToFalling(world, x, y, z);
            }
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            super.onNeighborBlockChange(world, x, y, z, neighbor);
            if (world.isBlockIndirectlyGettingPowered(x, y, z)
                    || world.isBlockIndirectlyGettingPowered(x, y + 1, z)) {
                world.scheduleBlockUpdate(x, y, z, this, 2);
            }
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            switchToFalling(world, x, y, z);
        }

        @Override
        public boolean onBlockActivated(
                World world,
                int x,
                int y,
                int z,
                EntityPlayer player,
                int side,
                float hitX,
                float hitY,
                float hitZ
        ) {
            if (player.isSneaking()
                    && world.getBlock(x, y - 1, z).getMaterial().isReplaceable()) {
                switchToFalling(world, x, y, z);
                return true;
            }
            return false;
        }

        private void switchToFalling(World world, int x, int y, int z) {
            if (fallingBlock != null) {
                world.setBlock(x, y, z, fallingBlock, 0, 3);
            }
        }

        public int getId() {
            return id;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (icons == null || icons.length == 0) {
                return null;
            }
            return side == 1 && icons.length > 1 ? icons[1] : icons[0];
        }
    }

    public static class GabionFallingBlock extends TexturedBlock {
        private final Block settledBlock;

        public GabionFallingBlock(String name, Block settledBlock, String sideIcon, String topIcon) {
            super(name, Material.rock, 2.0F, 12.0F, Block.soundTypeGravel, sideIcon, topIcon);
            this.settledBlock = settledBlock;
            setCreativeTab(null);
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            super.onBlockAdded(world, x, y, z);
            world.scheduleBlockUpdate(x, y, z, this, 2);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            super.onNeighborBlockChange(world, x, y, z, neighbor);
            world.scheduleBlockUpdate(x, y, z, this, 2);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            boolean belowAir = world.isAirBlock(x, y - 1, z);
            if (belowAir && world.getTileEntity(x, y, z) == null) {
                world.setBlockToAir(x, y, z);
                EntityFallingBlock falling = new EntityFallingBlock(
                        world,
                        x + 0.5D,
                        y + 0.5D,
                        z + 0.5D,
                        this,
                        0
                );
                world.spawnEntityInWorld(falling);
            } else if (!belowAir) {
                world.setBlock(x, y, z, settledBlock, 0, 3);
            }
        }
    }

    public static class PatternBlock extends FacingBlock {
        private final boolean daub;
        private final int id;
        private final String tooltip;
        private final String[] patternIconNames;
        private IIcon[] patternIcons;

        public PatternBlock(
                String name,
                boolean daub,
                int id,
                String tooltip,
                float hardness,
                float resistance,
                String iconName
        ) {
            super(name, Material.rock, hardness, resistance, Block.soundTypeWood, iconName);
            this.daub = daub;
            this.id = id;
            this.tooltip = tooltip;
            this.patternIconNames = new String[6];
            for (int face = 0; face < patternIconNames.length; face++) {
                patternIconNames[face] = EarthworksContent.patternIcon(daub, id, face);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            patternIcons = new IIcon[patternIconNames.length];
            for (int i = 0; i < patternIconNames.length; i++) {
                patternIcons[i] = register.registerIcon(patternIconNames[i]);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (patternIcons == null) {
                return super.getIcon(side, metadata);
            }
            return patternIcons[getPatternModelSide(side, metadata)];
        }

        private static int getPatternModelSide(int side, int metadata) {
            switch (metadata) {
                case 2: // north, model rotated 180 degrees
                    switch (side) {
                        case 2:
                            return 3;
                        case 3:
                            return 2;
                        case 4:
                            return 5;
                        case 5:
                            return 4;
                        default:
                            return side;
                    }
                case 4: // west, model rotated 90 degrees
                    switch (side) {
                        case 2:
                            return 4;
                        case 3:
                            return 5;
                        case 4:
                            return 3;
                        case 5:
                            return 2;
                        default:
                            return side;
                    }
                case 5: // east, model rotated 270 degrees
                    switch (side) {
                        case 2:
                            return 5;
                        case 3:
                            return 4;
                        case 4:
                            return 2;
                        case 5:
                            return 3;
                        default:
                            return side;
                    }
                default: // south and inventory metadata 0 use the unrotated model
                    return side;
            }
        }

        public int getPatternId() {
            return id;
        }

        public String getTooltip() {
            return tooltip;
        }
    }

    public static class SlabBlock extends BlockSlab {
        private final String name;
        private final Block modelBlock;
        private final String iconName;
        private final String itemName;
        private IIcon icon;

        public SlabBlock(String name, Block modelBlock, String iconName) {
            super(false, modelBlock.getMaterial());
            this.name = name;
            this.modelBlock = modelBlock;
            this.iconName = iconName;
            this.itemName = "item" + name;
            setBlockName("earthworks." + name);
            setHardness(configuredHardness(modelBlock));
            setResistance(configuredResistance(modelBlock));
            setStepSound(modelBlock.stepSound);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
            useNeighborBrightness = true;
        }

        @Override
        public String func_150002_b(int metadata) {
            return name;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            icon = register.registerIcon(iconName);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            return icon == null ? modelBlock.getIcon(side, metadata) : icon;
        }

        @Override
        public int damageDropped(int metadata) {
            return 0;
        }

        @Override
        public Item getItemDropped(int metadata, Random random, int fortune) {
            return EarthworksContent.getItem(itemName);
        }

        @Override
        public Item getItem(World world, int x, int y, int z) {
            return EarthworksContent.getItem(itemName);
        }

        public float getConfiguredHardness() {
            return configuredHardness(modelBlock);
        }

        public float getConfiguredResistance() {
            return configuredResistance(modelBlock);
        }

        private static float configuredHardness(Block block) {
            if (block instanceof TexturedBlock) {
                return ((TexturedBlock) block).configuredHardness();
            }
            return block instanceof RotatedBlock ? ((RotatedBlock) block).configuredHardness() : 2.0F;
        }

        private static float configuredResistance(Block block) {
            if (block instanceof TexturedBlock) {
                return ((TexturedBlock) block).configuredResistance();
            }
            return block instanceof RotatedBlock ? ((RotatedBlock) block).configuredResistance() : 3.0F;
        }
    }

    public static class DoubleSlabBlock extends BlockSlab {
        private final String name;
        private final SlabBlock slabBlock;
        private final String iconName;
        private IIcon icon;

        public DoubleSlabBlock(String name, SlabBlock slabBlock, String iconName) {
            super(true, slabBlock.getMaterial());
            this.name = name;
            this.slabBlock = slabBlock;
            this.iconName = iconName;
            setBlockName("earthworks." + name);
            setHardness(slabBlock.getConfiguredHardness());
            setResistance(slabBlock.getConfiguredResistance());
            setStepSound(slabBlock.stepSound);
        }

        @Override
        public String func_150002_b(int metadata) {
            return name;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            icon = register.registerIcon(iconName);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            return icon == null ? slabBlock.getIcon(side, metadata) : icon;
        }

        @Override
        public int quantityDropped(Random random) {
            return 2;
        }

        @Override
        public Item getItemDropped(int metadata, Random random, int fortune) {
            return EarthworksContent.getItem("item" + slabBlock.name);
        }

        @Override
        public Item getItem(World world, int x, int y, int z) {
            return EarthworksContent.getItem("item" + slabBlock.name);
        }
    }

    public static class StairBlock extends BlockStairs {
        private final String iconName;
        private IIcon icon;

        public StairBlock(String name, Block modelBlock, String iconName) {
            super(modelBlock, 0);
            this.iconName = iconName;
            setBlockName("earthworks." + name);
            setHardness(configuredHardness(modelBlock));
            setResistance(configuredResistance(modelBlock));
            setStepSound(modelBlock.stepSound);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        public boolean isOpaqueCube() {
            return false;
        }

        @Override
        public boolean renderAsNormalBlock() {
            return false;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            icon = register.registerIcon(iconName);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            return icon;
        }

        private static float configuredHardness(Block block) {
            if (block instanceof TexturedBlock) {
                return ((TexturedBlock) block).configuredHardness();
            }
            return block instanceof RotatedBlock ? ((RotatedBlock) block).configuredHardness() : 2.0F;
        }

        private static float configuredResistance(Block block) {
            if (block instanceof TexturedBlock) {
                return ((TexturedBlock) block).configuredResistance();
            }
            return block instanceof RotatedBlock ? ((RotatedBlock) block).configuredResistance() : 3.0F;
        }

        @Override
        public boolean canPlaceTorchOnTop(World world, int x, int y, int z) {
            return true;
        }
    }

    public static class WallBlock extends BlockWall {
        private static final ThreadLocal<RenderPart> RENDER_PART = new ThreadLocal<RenderPart>();

        private final Block modelBlock;
        private IIcon postSideIcon;
        private IIcon postTopIcon;
        private IIcon postBottomIcon;
        private IIcon sideSideIcon;
        private IIcon sideTopIcon;
        private IIcon sideBottomIcon;
        private IIcon itemSideIcon;
        private IIcon itemTopIcon;
        private IIcon itemBottomIcon;

        public WallBlock(String name, Block modelBlock) {
            super(modelBlock);
            this.modelBlock = modelBlock;
            setBlockName("earthworks." + name);
            setHardness(configuredHardness(modelBlock));
            setResistance(configuredResistance(modelBlock));
            setStepSound(modelBlock.stepSound);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            if (this.getUnlocalizedName().endsWith("wall_timber")
                    || this.getUnlocalizedName().contains(".wall_timber_")) {
                String name = this.getUnlocalizedName();
                String variant = name.endsWith("wall_timber")
                        ? "oak"
                        : name.substring(name.lastIndexOf("wall_timber_") + "wall_timber_".length());
                String textureVariant = "dark_oak".equals(variant) ? "big_oak" : variant;
                IIcon top = registerEarthworksIcon(register, "wall_" + textureVariant);
                IIcon post = registerEarthworksIcon(register, "post_" + textureVariant);
                // The connector must use the same live, pack-resolved side icon
                // as the timber block that this wall wraps. Looking up
                // Blocks.log here hardwires vanilla log_oak/log_* and bypasses
                // packs that replace Earthworks' timber texture.
                IIcon side = modelBlock.getIcon(2, 0);
                setWorldIcons(post, top, top, side, top, top);
                setItemIcons(side, top, top);
                return;
            }

            if (this.getUnlocalizedName().contains(".wall_gabion_")) {
                String name = this.getUnlocalizedName();
                String variant = name.substring(name.lastIndexOf("wall_gabion_") + "wall_gabion_".length());
                IIcon top = registerEarthworksIcon(register, "wall_gabion_" + variant);
                IIcon bottom = registerEarthworksIcon(register, "gabion_bottom");
                IIcon post = registerEarthworksIcon(register, "post_gabion");
                IIcon side = registerEarthworksIcon(register, "block_wicker");
                setWorldIcons(post, top, bottom, side, top, bottom);
                setItemIcons(side, top, top);
                return;
            }

            if (this.getUnlocalizedName().contains(".wall_wood_shingle_")) {
                String name = this.getUnlocalizedName();
                String variant = name.substring(name.lastIndexOf("wall_wood_shingle_")
                        + "wall_wood_shingle_".length());
                IIcon icon = registerEarthworksIcon(register, "shingle_" + variant);
                setWorldIcons(icon, icon, icon, icon, icon, icon);
                setItemIcons(icon, icon, icon);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            RenderPart part = RENDER_PART.get();
            if (part == null) {
                part = RenderPart.ITEM;
            }

            IIcon icon;
            switch (part) {
                case POST:
                    icon = side == 0 ? postBottomIcon : side == 1 ? postTopIcon : postSideIcon;
                    break;
                case SIDE:
                    icon = side == 0 ? sideBottomIcon : side == 1 ? sideTopIcon : sideSideIcon;
                    break;
                default:
                    icon = side == 0 ? itemBottomIcon : side == 1 ? itemTopIcon : itemSideIcon;
                    break;
            }
            return icon != null ? icon : modelBlock.getIcon(side, metadata);
        }

        @Override
        public boolean canConnectWallTo(IBlockAccess world, int x, int y, int z) {
            Block block = world.getBlock(x, y, z);
            return block instanceof BlockWall
                    || block instanceof BlockFenceGate
                    || (block.getMaterial().isOpaque()
                    && block.renderAsNormalBlock()
                    && block.getMaterial() != Material.gourd);
        }

        @Override
        public boolean canPlaceTorchOnTop(World world, int x, int y, int z) {
            return true;
        }

        @Override
        @SuppressWarnings("rawtypes")
        public void getSubBlocks(Item item, CreativeTabs tab, List list) {
            // Earthworks walls are single-variant blocks. BlockWall's default
            // implementation also exposes the vanilla mossy metadata entry.
            list.add(new ItemStack(item, 1, 0));
        }

        @Override
        public int damageDropped(int metadata) {
            return 0;
        }

        public void beginPostRender() {
            RENDER_PART.set(RenderPart.POST);
        }

        public void beginSideRender() {
            RENDER_PART.set(RenderPart.SIDE);
        }

        public void beginItemRender() {
            RENDER_PART.set(RenderPart.ITEM);
        }

        public void endRender() {
            RENDER_PART.remove();
        }

        private void setWorldIcons(IIcon postSide, IIcon postTop, IIcon postBottom,
                                   IIcon sideSide, IIcon sideTop, IIcon sideBottom) {
            this.postSideIcon = postSide;
            this.postTopIcon = postTop;
            this.postBottomIcon = postBottom;
            this.sideSideIcon = sideSide;
            this.sideTopIcon = sideTop;
            this.sideBottomIcon = sideBottom;
        }

        private void setItemIcons(IIcon side, IIcon top, IIcon bottom) {
            this.itemSideIcon = side;
            this.itemTopIcon = top;
            this.itemBottomIcon = bottom;
        }

        @SideOnly(Side.CLIENT)
        private static IIcon registerEarthworksIcon(IIconRegister register, String path) {
            return register.registerIcon(EarthworksContent.ORIGINAL_NAMESPACE + ":" + path);
        }

        private enum RenderPart {
            POST,
            SIDE,
            ITEM
        }

        private static float configuredHardness(Block block) {
            if (block instanceof TexturedBlock) {
                return ((TexturedBlock) block).configuredHardness();
            }
            return block instanceof RotatedBlock ? ((RotatedBlock) block).configuredHardness() : 2.0F;
        }

        private static float configuredResistance(Block block) {
            if (block instanceof TexturedBlock) {
                return ((TexturedBlock) block).configuredResistance();
            }
            return block instanceof RotatedBlock ? ((RotatedBlock) block).configuredResistance() : 3.0F;
        }
    }

    public static class FenceBlock extends BlockFence {
        private final String iconName;
        private IIcon icon;

        public FenceBlock(String name, String iconName) {
            super(iconName, Material.wood);
            this.iconName = iconName;
            setBlockName("earthworks." + name);
            setHardness(2.0F);
            setResistance(3.0F);
            setStepSound(Block.soundTypeWood);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister register) {
            icon = register.registerIcon(iconName);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            return icon;
        }

        private static float configuredHardness(Block block) {
            return block instanceof TexturedBlock ? ((TexturedBlock) block).configuredHardness() : 2.0F;
        }

        private static float configuredResistance(Block block) {
            return block instanceof TexturedBlock ? ((TexturedBlock) block).configuredResistance() : 3.0F;
        }
    }
}
