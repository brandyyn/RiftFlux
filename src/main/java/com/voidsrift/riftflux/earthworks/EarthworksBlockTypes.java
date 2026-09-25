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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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

    @SideOnly(Side.CLIENT)
    private static String vanillaLogTextureName(Block block, int metadata) {
        if (block == Blocks.log2) {
            // 1.7.10's vanilla resource name predates the later
            // "dark_oak" spelling; the log2 metadata-1 sprite is named
            // "big_oak".
            return "log_" + ((metadata & 3) == 0 ? "acacia" : "big_oak");
        }

        switch (metadata & 3) {
            case 1:
                return "log_spruce";
            case 2:
                return "log_birch";
            case 3:
                return "log_jungle";
            default:
                return "log_oak";
        }
    }

    /**
     * Return the sprite currently stitched for the vanilla log side. Looking
     * it up in the live block atlas is important here: a timber must use the
     * same resource-pack sprite as an ordinary log after every resource
     * reload, not a sprite object captured during block registration.
     */
    @SideOnly(Side.CLIENT)
    private static IIcon stitchedVanillaLogSideIcon(Block block, int metadata) {
        if (block == null) {
            return null;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft != null && minecraft.getTextureMapBlocks() != null) {
            // Resolve the canonical vanilla sprite name first. The block icon
            // object can belong to an earlier atlas stitch; the atlas lookup
            // is what makes resource-pack log replacements visible here.
            IIcon canonical = minecraft.getTextureMapBlocks().getAtlasSprite(
                    vanillaLogTextureName(block, metadata));
            if (isUsableIcon(canonical)) {
                return canonical;
            }
        }

        IIcon blockIcon = block.getIcon(2, metadata);
        IIcon stitchedBlockIcon = stitchedIcon(blockIcon);
        if (stitchedBlockIcon != null) {
            // Ask the active atlas for the name owned by the real vanilla log
            // block.  This preserves resource-pack, OptiFine, and Angelica
            // remapping instead of guessing a namespace or retaining a stale
            // sprite object from an earlier stitch.
            return stitchedBlockIcon;
        }
        if (isUsableIcon(blockIcon)) {
            return blockIcon;
        }

        minecraft = Minecraft.getMinecraft();
        if (minecraft != null && minecraft.getTextureMapBlocks() != null) {
            IIcon canonical = minecraft.getTextureMapBlocks().getAtlasSprite(
                    vanillaLogTextureName(block, metadata));
            if (isUsableIcon(canonical)) {
                return canonical;
            }
        }
        return blockIcon;
    }

    @SideOnly(Side.CLIENT)
    private static IIcon stitchedIcon(IIcon registered) {
        if (registered == null) {
            return null;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft != null && minecraft.getTextureMapBlocks() != null) {
            String iconName = registered.getIconName();
            if (iconName != null) {
                IIcon stitched = minecraft.getTextureMapBlocks().getAtlasSprite(iconName);
                if (isUsableIcon(stitched)) {
                    return stitched;
                }
            }
        }
        return isUsableIcon(registered) ? registered : null;
    }

    @SideOnly(Side.CLIENT)
    private static IIcon stitchedIconByName(String iconName) {
        if (iconName == null) {
            return null;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft != null && minecraft.getTextureMapBlocks() != null) {
            IIcon icon = minecraft.getTextureMapBlocks().getAtlasSprite(iconName);
            if (isUsableIcon(icon)) {
                return icon;
            }
        }
        return null;
    }

    @SideOnly(Side.CLIENT)
    private static boolean isUsableIcon(IIcon icon) {
        return icon != null && !"missingno".equals(icon.getIconName());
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

        @Override
        public boolean canPlaceTorchOnTop(World world, int x, int y, int z) {
            // Earthworks blocks are intended to accept standing torches even
            // when their model is deliberately non-cubic (for example mud).
            return true;
        }
    }

    public static class FacingBlock extends TexturedBlock {
        private static final ForgeDirection[] ROTATION_AXES = ForgeDirection.VALID_DIRECTIONS;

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
            // Side 0 means the player clicked the underside of a block while
            // placing from below. Keep that marker so the panel is inverted.
            // Every other placement is oriented by the placer in
            // onBlockPlacedBy, just like a log: clicking a neighboring block
            // must not rotate the new panel to that block's face.
            return side == 0 ? 0 : 1;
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
            // Use the player's horizontal facing for normal placement. This
            // keeps a row aligned when the player clicks different target
            // faces to place adjacent panels. Metadata 0 is reserved for the
            // deliberate underside placement and remains upside down.
            int metadata = world.getBlockMetadata(x, y, z);
            if (metadata != 0) {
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
            // Wrench implementations pass the face that was clicked, not
            // necessarily UP/DOWN. Treat every valid face as a request to
            // cycle the horizontal facing; DOWN reverses the cycle.
            if (axis == null) {
                return false;
            }

            int metadata = world.getBlockMetadata(x, y, z);
            if (metadata < 2 || metadata > 5) {
                metadata = 3;
            }

            int rotated;
            if (axis != ForgeDirection.DOWN) {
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
            // OpenBlocks and similar wrenches reject the use before calling
            // rotateBlock unless the clicked face is advertised here.
            return ROTATION_AXES;
        }
    }

    public static class RotatedBlock extends BlockRotatedPillar {
        // Rows of the original Earthworks interior sprite that are restored
        // over the live log-side base.  Dark timber-line pixels stay on the
        // live resource-pack log; the lighter original Earthworks pixels are
        // rendered as the overlay.  Keep these masks tied to the shipped
        // interior sprites instead of trying to read pixels from the atlas.
        private static final int[] TIMBER_OVERLAY_OAK = {
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE
        };
        private static final int[] TIMBER_OVERLAY_SPRUCE = {
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE
        };
        private static final int[] TIMBER_OVERLAY_BIRCH = {
                // Birch uses the same edge-only composite as the other
                // timbers.  Its resource-pack bark stripes must not leak
                // through the original Earthworks center panel.
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE
        };
        private static final int[] TIMBER_OVERLAY_JUNGLE = {
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE
        };
        private static final int[] TIMBER_OVERLAY_ACACIA = {
                0xFFFF, 0xFFFF, 0xFFFE, 0x7FFF,
                0xFFFE, 0xFFFE, 0x7FFE, 0xFFFE,
                0xFFFF, 0xFFFF, 0xFFFF, 0xFFFE,
                0x7FFE, 0x7FFE, 0xFFFE, 0xFFFF
        };
        private static final int[] TIMBER_OVERLAY_DARK_OAK = {
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE,
                0x7FFE, 0x7FFE, 0x7FFE, 0x7FFE
        };
        private static final int[] TIMBER_OVERLAY_DEFAULT = TIMBER_OVERLAY_OAK;

        private final String sideIconName;
        private final String topIconName;
        private final Block liveTextureBlock;
        private final int liveTextureMetadata;
        private final int[] timberOverlayMaskRows;
        private IIcon sideIcon;
        private IIcon topIcon;
        private IIcon liveSideIcon;
        private IIcon liveTopIcon;

        public RotatedBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String sideIconName,
                String topIconName
        ) {
            this(name, material, hardness, resistance, sound,
                    sideIconName, topIconName, null, -1, true);
        }

        /**
         * Construct a rotated block whose derived stair/slab forms can use
         * the live icons from another block without changing this block's
         * own icons.
         */
        public RotatedBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String sideIconName,
                String topIconName,
                Block liveTextureBlock,
                int liveTextureMetadata
        ) {
            this(name, material, hardness, resistance, sound,
                    sideIconName, topIconName, liveTextureBlock, liveTextureMetadata, true);
        }

        private RotatedBlock(
                String name,
                Material material,
                float hardness,
                float resistance,
                SoundType sound,
                String sideIconName,
                String topIconName,
                Block liveTextureBlock,
                int liveTextureMetadata,
                boolean constructorMarker
        ) {
            super(material);
            this.sideIconName = sideIconName;
            this.topIconName = topIconName;
            this.liveTextureBlock = liveTextureBlock;
            this.liveTextureMetadata = liveTextureMetadata;
            this.timberOverlayMaskRows = timberOverlayMaskRows(sideIconName);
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
            if (liveTextureBlock != null) {
                // Register the vanilla sprite by its resource path instead
                // of retaining an icon object borrowed from another block.
                // This keeps the sprite in the active atlas and lets resource
                // packs replace it exactly as they do ordinary logs.
                String liveTextureName = vanillaLogTextureName(liveTextureBlock, liveTextureMetadata);
                liveSideIcon = register.registerIcon(liveTextureName);
                liveTopIcon = register.registerIcon(liveTextureName + "_top");
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        protected IIcon getSideIcon(int metadata) {
            // Use live vanilla log side as complete base. Renderer restores
            // lighter original Earthworks pixels as transparent overlay.
            IIcon live = resolveLiveSideIcon();
            return live != null ? live : sideIcon;
        }

        @Override
        @SideOnly(Side.CLIENT)
        protected IIcon getTopIcon(int metadata) {
            // Timber uses log side on every face. This keeps resource-pack
            // edge texture visible on caps instead of forcing log top art.
            IIcon live = resolveLiveSideIcon();
            return live != null ? live : topIcon;
        }

        public float configuredHardness() {
            return blockHardness;
        }

        public float configuredResistance() {
            return blockResistance;
        }

        @SideOnly(Side.CLIENT)
        public boolean usesLiveTexture() {
            return liveTextureBlock != null;
        }

        @SideOnly(Side.CLIENT)
        public IIcon getLiveSideIcon() {
            return resolveLiveSideIcon();
        }

        @SideOnly(Side.CLIENT)
        public IIcon getLiveTopIcon() {
            if (liveTextureBlock != null) {
                IIcon live = liveTextureBlock.getIcon(1, liveTextureMetadata);
                if (live != null) {
                    return live;
                }
            }
            return liveTopIcon;
        }

        @SideOnly(Side.CLIENT)
        public IIcon getTimberOverlayIcon() {
            // Resolve original Earthworks sprite from active atlas after every
            // resource reload. This sprite supplies only lighter mask pixels.
            IIcon overlay = stitchedIconByName(sideIconName);
            if (overlay == null) {
                overlay = stitchedIcon(sideIcon);
            }
            return overlay != null ? overlay : sideIcon;
        }

        @SideOnly(Side.CLIENT)
        public int getTimberOverlayMaskRow(int v) {
            return timberOverlayMaskRows[v & 15];
        }

        private static int[] timberOverlayMaskRows(String iconName) {
            if (iconName != null) {
                if (iconName.endsWith("interior_spruce")) {
                    return TIMBER_OVERLAY_SPRUCE;
                }
                if (iconName.endsWith("interior_birch")) {
                    return TIMBER_OVERLAY_BIRCH;
                }
                if (iconName.endsWith("interior_jungle")) {
                    return TIMBER_OVERLAY_JUNGLE;
                }
                if (iconName.endsWith("interior_acacia")) {
                    return TIMBER_OVERLAY_ACACIA;
                }
                if (iconName.endsWith("interior_dark_oak")) {
                    return TIMBER_OVERLAY_DARK_OAK;
                }
            }
            return TIMBER_OVERLAY_DEFAULT;
        }

        @SideOnly(Side.CLIENT)
        private IIcon resolveLiveSideIcon() {
            IIcon live = stitchedVanillaLogSideIcon(liveTextureBlock, liveTextureMetadata);
            if (live != null) {
                return live;
            }
            return liveSideIcon;
        }

        /**
         * Match vanilla log placement: placing on the top or bottom keeps the
         * timber vertical, while placing on a horizontal face lays it along
         * that face's axis.
         */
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
            int variant = metadata & 3;
            switch (side) {
                case 2:
                case 3:
                    // Side-click direction follows the face normal: north /
                    // south uses the Z axis, matching the placed log.
                    return variant | 8;
                case 4:
                case 5:
                    return variant | 4;
                default:
                    return variant;
            }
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
            if (placer == null) {
                return;
            }

            int metadata = world.getBlockMetadata(x, y, z);
            // A top/bottom placement is the only placement that produces a
            // vertical timber in onBlockPlaced. Let the player's horizontal
            // facing choose its axis in that case. Side placements already
            // carry the axis selected by the clicked face, just like logs.
            if ((metadata & 12) == 0) {
                int variant = metadata & 3;
                int rotation = MathHelper.floor_double(
                        (double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
                int axis = (rotation & 1) == 0 ? 4 : 8;
                world.setBlockMetadataWithNotify(x, y, z, variant | axis, 2);
            }
        }

        @Override
        public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis) {
            if (world.isRemote || axis == null) {
                return false;
            }

            int metadata = world.getBlockMetadata(x, y, z);
            int variant = metadata & 3;
            ForgeDirection current = timberAxisFromMetadata(metadata);
            ForgeDirection rotated = current.getRotation(axis);
            if (rotated == ForgeDirection.UNKNOWN) {
                return false;
            }

            // Vanilla logs store one positive direction per axis.
            if (rotated.offsetX + rotated.offsetY + rotated.offsetZ < 0) {
                rotated = rotated.getOpposite();
            }
            world.setBlockMetadataWithNotify(
                    x, y, z, variant | timberMetadataFromAxis(rotated), 3);
            return true;
        }

        @Override
        public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
            return ForgeDirection.VALID_DIRECTIONS;
        }

        private static ForgeDirection timberAxisFromMetadata(int metadata) {
            switch (metadata & 12) {
                case 4:
                    return ForgeDirection.EAST;
                case 8:
                    return ForgeDirection.SOUTH;
                default:
                    return ForgeDirection.UP;
            }
        }

        private static int timberMetadataFromAxis(ForgeDirection axis) {
            switch (axis) {
                case EAST:
                case WEST:
                    return 4;
                case NORTH:
                case SOUTH:
                    return 8;
                default:
                    return 0;
            }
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
            if (side == 0) {
                // Bottom-face placement is the intentional upside-down form.
                return 0;
            }
            // All horizontal placement faces use the normal placement marker;
            // the final front/back choice comes from the adjacent panel in
            // onBlockPlacedBy. Never store synthetic metadata 6..9.
            return 1;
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
            int metadata = world.getBlockMetadata(x, y, z);
            if (metadata == 0) {
                return;
            }

            super.onBlockPlacedBy(world, x, y, z, placer, stack);

            int horizontalNeighbourFacing = findHorizontalNeighbourFacing(world, x, y, z);
            if (horizontalNeighbourFacing >= 2 && horizontalNeighbourFacing <= 5) {
                // A panel placed to the left or right of another panel is the
                // next half of the same wall. Flip front/back while keeping
                // the wall plane; do this even for top-face clicks on the
                // supporting block, since that is the normal way to place a
                // panel into the next ground cell.
                world.setBlockMetadataWithNotify(
                        x, y, z, oppositeFacing(horizontalNeighbourFacing), 2);
                return;
            }

            int verticalNeighbourFacing = facingOf(world, x, y - 1, z);
            if (verticalNeighbourFacing >= 2 && verticalNeighbourFacing <= 5) {
                // Stacking above a panel keeps the same front/back plane.
                world.setBlockMetadataWithNotify(x, y, z, verticalNeighbourFacing, 2);
            }
        }

        private static int oppositeFacing(int facing) {
            switch (facing) {
                case 2:
                    return 3;
                case 3:
                    return 2;
                case 4:
                    return 5;
                default:
                    return 4;
            }
        }

        private static int findHorizontalNeighbourFacing(World world, int x, int y, int z) {
            int north = facingOf(world, x, y, z - 1);
            int south = facingOf(world, x, y, z + 1);
            int west = facingOf(world, x - 1, y, z);
            int east = facingOf(world, x + 1, y, z);

            int best = -1;
            int bestCount = 0;
            int[] candidates = {north, south, west, east};
            for (int candidate : candidates) {
                if (candidate < 2 || candidate > 5) {
                    continue;
                }
                int count = 0;
                for (int other : candidates) {
                    if (other == candidate) {
                        count++;
                    }
                }
                if (count > bestCount) {
                    best = candidate;
                    bestCount = count;
                }
            }
            return best;
        }

        private static int facingOf(World world, int x, int y, int z) {
            return world.getBlock(x, y, z) instanceof PatternBlock
                    ? world.getBlockMetadata(x, y, z)
                    : -1;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (patternIcons == null) {
                return super.getIcon(side, metadata);
            }
            return patternIcons[getPatternModelSide(side, metadata)];
        }

        /**
         * Rotation used by the original blockstate model.  1.7.10's
         * RenderBlocks renderer has no model transform stage, so the mixin
         * applies this rotation to its UV fields while this block is drawn.
         */
        public int getModelRotation(int metadata) {
            switch (metadata) {
                case 0:
                    // Bottom-face placement is the upside-down counterpart
                    // of the normal top-face placement.
                    return 2;
                case 2:
                    return 2;
                case 4:
                    return 1;
                case 5:
                    return 3;
                default:
                    return 0;
            }
        }

        /**
         * Return UV rotation for a vertical world face after the blockstate
         * model's Y rotation.  Icon selection above chooses the source model
         * face; this keeps its horizontal texture axis aligned with that
         * source face instead of leaving each orientation visually arbitrary.
         */
        public int getTextureRotation(int side, int metadata) {
            switch (metadata) {
                case 0:
                    return 2;
                case 2:
                    return 2;
                case 4:
                    return side == 2 || side == 3 ? 2 : 0;
                case 5:
                    return side == 4 || side == 5 ? 2 : 0;
                default:
                    return 0;
            }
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
        private IIcon liveSideIcon;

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
            if (modelBlock instanceof RotatedBlock
                    && ((RotatedBlock) modelBlock).usesLiveTexture()) {
                RotatedBlock timber = (RotatedBlock) modelBlock;
                liveSideIcon = timber.getLiveSideIcon();
            } else {
                icon = register.registerIcon(iconName);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (liveSideIcon != null) {
                return liveSideIcon;
            }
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
        private IIcon liveSideIcon;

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
            if (slabBlock.liveSideIcon != null) {
                liveSideIcon = slabBlock.liveSideIcon;
            } else {
                icon = register.registerIcon(iconName);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (liveSideIcon != null) {
                return liveSideIcon;
            }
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
        private final Block modelBlock;
        private final String iconName;
        private IIcon icon;
        private IIcon liveSideIcon;

        public StairBlock(String name, Block modelBlock, String iconName) {
            super(modelBlock, 0);
            this.modelBlock = modelBlock;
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
            if (modelBlock instanceof RotatedBlock
                    && ((RotatedBlock) modelBlock).usesLiveTexture()) {
                RotatedBlock timber = (RotatedBlock) modelBlock;
                liveSideIcon = timber.getLiveSideIcon();
            } else {
                icon = register.registerIcon(iconName);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            if (liveSideIcon != null) {
                return liveSideIcon;
            }
            return icon;
        }

        @Override
        public boolean canPlaceTorchOnTop(World world, int x, int y, int z) {
            return true;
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

    public static class WallBlock extends BlockWall {
        private static final ThreadLocal<RenderPart> RENDER_PART = new ThreadLocal<RenderPart>();

        private final String registeredName;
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
        private Block timberLogBlock;
        private int timberLogMetadata = -1;
        private IIcon timberLogSideIcon;
        private IIcon timberLogTopIcon;
        private IIcon timberCapOverlayIcon;
        private String timberCapOverlayName;

        public WallBlock(String name, Block modelBlock) {
            super(modelBlock);
            this.registeredName = name;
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
            // Use the registration name rather than parsing the localized
            // block name.  The latter is not a stable identifier while the
            // client atlas is being rebuilt, and a missed match drops the
            // original wall cap overlay entirely.
            if (registeredName.equals("wall_timber")
                    || registeredName.startsWith("wall_timber_")) {
                String variant = registeredName.equals("wall_timber")
                        ? "oak"
                        : registeredName.substring("wall_timber_".length());
                this.timberLogBlock = timberLogBlock(variant);
                this.timberLogMetadata = timberLogMetadata(variant);
                // Register the vanilla log path directly. The texture atlas
                // then resolves the active resource-pack sprite normally.
                String liveTextureName = vanillaLogTextureName(timberLogBlock, timberLogMetadata);
                IIcon side = register.registerIcon(liveTextureName);
                this.timberLogSideIcon = side;
                this.timberLogTopIcon = register.registerIcon(liveTextureName + "_top");
                String textureVariant = "dark_oak".equals(variant) ? "big_oak" : variant;
                this.timberCapOverlayName = EarthworksContent.ORIGINAL_NAMESPACE
                        + ":wall_" + textureVariant;
                this.timberCapOverlayIcon = register.registerIcon(this.timberCapOverlayName);
                // The wall is also log-side texture underneath. Its original
                // light cap panel is rendered as a separate 6x6 overlay.
                setWorldIcons(side, side, side, side, side, side);
                setItemIcons(side, side, side);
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
            IIcon liveTimberSide = getTimberLogSideIcon();
            if (liveTimberSide != null) {
                return liveTimberSide;
            }

            RenderPart part = RENDER_PART.get();
            if (part == null) {
                part = RenderPart.ITEM;
            }

            IIcon icon;
            switch (part) {
                case POST:
                case ITEM_POST:
                    icon = side == 0 ? postBottomIcon : side == 1 ? postTopIcon : postSideIcon;
                    break;
                case SIDE:
                case ITEM_SIDE:
                    icon = side == 0 ? sideBottomIcon : side == 1 ? sideTopIcon : sideSideIcon;
                    break;
                default:
                    icon = side == 0 ? itemBottomIcon : side == 1 ? itemTopIcon : itemSideIcon;
                    break;
            }
            return icon != null ? icon : modelBlock.getIcon(side, metadata);
        }

        /**
         * Return the vanilla log metadata for this timber wall variant.
         * Wall orientation stays in the block metadata; wood variant belongs
         * to the registered wall block itself.
         */
        public int getTimberLogMetadata() {
            return timberLogMetadata;
        }

        public Block getTimberLogBlock() {
            return timberLogBlock;
        }

        @SideOnly(Side.CLIENT)
        public IIcon getTimberLogTopIcon() {
            return timberLogTopIcon;
        }

        @SideOnly(Side.CLIENT)
        public IIcon getTimberLogSideIcon() {
            IIcon live = stitchedVanillaLogSideIcon(timberLogBlock, timberLogMetadata);
            if (live != null) {
                return live;
            }
            return timberLogSideIcon;
        }

        @SideOnly(Side.CLIENT)
        public IIcon getTimberCapOverlayIcon() {
            // Re-resolve the original Earthworks sprite from the active block
            // atlas. This is the same sprite registration used by the normal
            // wall renderer, but remains valid after a resource reload.
            IIcon live = stitchedIconByName(timberCapOverlayName);
            return live != null ? live : timberCapOverlayIcon;
        }

        @SideOnly(Side.CLIENT)
        public boolean hasTimberLogTexture() {
            return getTimberLogSideIcon() != null;
        }

        public boolean isRenderingTimberSide() {
            RenderPart part = RENDER_PART.get();
            return part == RenderPart.SIDE || part == RenderPart.ITEM_SIDE;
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
        public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
            boolean west = canConnectWallTo(world, x - 1, y, z);
            boolean east = canConnectWallTo(world, x + 1, y, z);
            boolean north = canConnectWallTo(world, x, y, z - 1);
            boolean south = canConnectWallTo(world, x, y, z + 1);
            boolean straightNorthSouth = north && south && !west && !east;
            boolean straightEastWest = west && east && !north && !south;

            if ((straightNorthSouth || straightEastWest) && world.isAirBlock(x, y + 1, z)) {
                if (straightNorthSouth) {
                    setBlockBounds(0.3125F, 0.0F, 0.0F, 0.6875F, 0.875F, 1.0F);
                } else {
                    setBlockBounds(0.0F, 0.0F, 0.3125F, 1.0F, 0.875F, 0.6875F);
                }
                return;
            }

            float minX = 0.25F;
            float maxX = 0.75F;
            float minZ = 0.25F;
            float maxZ = 0.75F;
            if (west) {
                minX = 0.0F;
            }
            if (east) {
                maxX = 1.0F;
            }
            if (north) {
                minZ = 0.0F;
            }
            if (south) {
                maxZ = 1.0F;
            }
            setBlockBounds(minX, 0.0F, minZ, maxX, 1.0F, maxZ);
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            setBlockBoundsBasedOnState(world, x, y, z);
            // Match vanilla walls: the visible model is one block tall, but
            // the collision barrier is 1.5 blocks tall so players cannot
            // jump over it.
            maxY = 1.5D;
            return AxisAlignedBB.getBoundingBox(
                    x + minX, y + minY, z + minZ,
                    x + maxX, y + maxY, z + maxZ
            );
        }

        @Override
        public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
            setBlockBoundsBasedOnState(world, x, y, z);
            return super.getSelectedBoundingBoxFromPool(world, x, y, z);
        }

        @Override
        @SuppressWarnings("rawtypes")
        public void addCollisionBoxesToList(
                World world,
                int x,
                int y,
                int z,
                AxisAlignedBB mask,
                List list,
                Entity entity
        ) {
            boolean west = canConnectWallTo(world, x - 1, y, z);
            boolean east = canConnectWallTo(world, x + 1, y, z);
            boolean north = canConnectWallTo(world, x, y, z - 1);
            boolean south = canConnectWallTo(world, x, y, z + 1);
            boolean straightNorthSouth = north && south && !west && !east;
            boolean straightEastWest = west && east && !north && !south;

            if ((straightNorthSouth || straightEastWest) && world.isAirBlock(x, y + 1, z)) {
                if (straightNorthSouth) {
                    addCollisionBox(x, y, z, mask, list,
                            0.3125F, 0.0F, 0.0F, 0.6875F, 1.5F, 1.0F);
                } else {
                    addCollisionBox(x, y, z, mask, list,
                            0.0F, 0.0F, 0.3125F, 1.0F, 1.5F, 0.6875F);
                }
                setBlockBoundsBasedOnState(world, x, y, z);
                return;
            }

            addCollisionBox(x, y, z, mask, list,
                    0.25F, 0.0F, 0.25F, 0.75F, 1.5F, 0.75F);
            if (west) {
                addCollisionBox(x, y, z, mask, list,
                        0.0F, 0.0F, 0.3125F, 0.5F, 1.5F, 0.6875F);
            }
            if (east) {
                addCollisionBox(x, y, z, mask, list,
                        0.5F, 0.0F, 0.3125F, 1.0F, 1.5F, 0.6875F);
            }
            if (north) {
                addCollisionBox(x, y, z, mask, list,
                        0.3125F, 0.0F, 0.0F, 0.6875F, 1.5F, 0.5F);
            }
            if (south) {
                addCollisionBox(x, y, z, mask, list,
                        0.3125F, 0.0F, 0.5F, 0.6875F, 1.5F, 1.0F);
            }
            setBlockBoundsBasedOnState(world, x, y, z);
        }

        private static void addCollisionBox(
                int x,
                int y,
                int z,
                AxisAlignedBB mask,
                List list,
                float minX,
                float minY,
                float minZ,
                float maxX,
                float maxY,
                float maxZ
        ) {
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                    x + minX, y + minY, z + minZ,
                    x + maxX, y + maxY, z + maxZ
            );
            if (mask.intersectsWith(box)) {
                list.add(box);
            }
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

        public void beginItemPostRender() {
            RENDER_PART.set(RenderPart.ITEM_POST);
        }

        public void beginItemSideRender() {
            RENDER_PART.set(RenderPart.ITEM_SIDE);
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

        @SideOnly(Side.CLIENT)
        private static IIcon stitchedIconByName(String iconName) {
            if (iconName == null) {
                return null;
            }

            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft != null && minecraft.getTextureMapBlocks() != null) {
                IIcon icon = minecraft.getTextureMapBlocks().getAtlasSprite(iconName);
                if (isUsableIcon(icon)) {
                    return icon;
                }
            }
            return null;
        }

        private static int timberLogMetadata(String variant) {
            switch (variant) {
                case "spruce":
                    return 1;
                case "birch":
                    return 2;
                case "jungle":
                    return 3;
                case "acacia":
                    return 0;
                case "dark_oak":
                    return 1;
                default:
                    return 0;
            }
        }

        private static Block timberLogBlock(String variant) {
            return "acacia".equals(variant) || "dark_oak".equals(variant) ? Blocks.log2 : Blocks.log;
        }

        private enum RenderPart {
            POST,
            SIDE,
            ITEM,
            ITEM_POST,
            ITEM_SIDE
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

        @Override
        public boolean canPlaceTorchOnTop(World world, int x, int y, int z) {
            return true;
        }

        private static float configuredHardness(Block block) {
            return block instanceof TexturedBlock ? ((TexturedBlock) block).configuredHardness() : 2.0F;
        }

        private static float configuredResistance(Block block) {
            return block instanceof TexturedBlock ? ((TexturedBlock) block).configuredResistance() : 3.0F;
        }
    }
}
