package com.voidsrift.riftflux.earthworks;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public final class EarthworksItems {
    private EarthworksItems() {
    }

    public static class SimpleItem extends Item {
        public SimpleItem(String name, String iconName) {
            setUnlocalizedName("earthworks." + name);
            setTextureName(iconName);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }
    }

    public static class ToolItem extends Item {
        public ToolItem(String name, String iconName, int durability) {
            setUnlocalizedName("earthworks.tool_" + name);
            setTextureName(iconName);
            setMaxDamage(durability);
            setMaxStackSize(1);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        public boolean onItemUse(
                ItemStack stack,
                EntityPlayer player,
                World world,
                int x,
                int y,
                int z,
                int side,
                float hitX,
                float hitY,
                float hitZ
        ) {
            if (!player.isSneaking()) {
                return false;
            }
            Block block = world.getBlock(x, y, z);
            if (!(block instanceof EarthworksBlockTypes.PatternBlock)) {
                return false;
            }
            EarthworksBlockTypes.PatternBlock pattern = (EarthworksBlockTypes.PatternBlock) block;
            if (!player.canPlayerEdit(x, y, z, side, stack)) {
                return false;
            }
            Block target = pattern.getToolRotationTarget();
            world.setBlock(x, y, z, target, 2, 3);
            stack.damageItem(1, player);
            return true;
        }
    }

    public static class MetadataBlockItem extends ItemBlock {
        private static final String[] VARIANTS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};

        public MetadataBlockItem(Block block) {
            super(block);
            setMaxDamage(0);
            setHasSubtypes(true);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        public int getMetadata(int metadata) {
            return metadata;
        }

        @Override
        public String getUnlocalizedName(ItemStack stack) {
            int metadata = stack.getItemDamage();
            if (metadata < 0 || metadata >= VARIANTS.length) {
                metadata = 0;
            }
            return super.getUnlocalizedName() + "." + VARIANTS[metadata];
        }

        @Override
        public IIcon getIconFromDamage(int metadata) {
            return field_150939_a.getIcon(1, metadata);
        }
    }

    public static class PatternItemBlock extends ItemBlock {
        public PatternItemBlock(Block block) {
            super(block);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
            if (field_150939_a instanceof EarthworksBlockTypes.PatternBlock) {
                list.add(((EarthworksBlockTypes.PatternBlock) field_150939_a).getTooltip());
            }
        }
    }

    public static class SlabItem extends ItemBlock {
        private final Block doubleSlab;

        public SlabItem(Block slab, Block doubleSlab) {
            super(slab);
            this.doubleSlab = doubleSlab;
            setUnlocalizedName(slab.getUnlocalizedName().substring("tile.".length()));
            setMaxDamage(0);
            setCreativeTab(EarthworksContent.CREATIVE_TAB);
        }

        @Override
        public int getMetadata(int metadata) {
            return metadata;
        }

        @Override
        public IIcon getIconFromDamage(int metadata) {
            return field_150939_a.getIcon(1, metadata);
        }

        @Override
        public boolean onItemUse(
                ItemStack stack,
                EntityPlayer player,
                World world,
                int x,
                int y,
                int z,
                int side,
                float hitX,
                float hitY,
                float hitZ
        ) {
            if (stack.stackSize <= 0) {
                return false;
            }
            Block clicked = world.getBlock(x, y, z);
            if (clicked == field_150939_a) {
                int metadata = world.getBlockMetadata(x, y, z);
                boolean canCombine = (side == 1 && (metadata & 8) == 0)
                        || (side == 0 && (metadata & 8) != 0);
                if (canCombine && (metadata & 7) == stack.getItemDamage()
                        && player.canPlayerEdit(x, y, z, side, stack)) {
                    AxisAlignedBB bounds = doubleSlab.getCollisionBoundingBoxFromPool(world, x, y, z);
                    if (world.checkNoEntityCollision(bounds)
                            && world.setBlock(x, y, z, doubleSlab, metadata & 7, 3)) {
                        world.playSoundEffect(
                                x + 0.5D,
                                y + 0.5D,
                                z + 0.5D,
                                doubleSlab.stepSound.getStepResourcePath(),
                                (doubleSlab.stepSound.getVolume() + 1.0F) / 2.0F,
                                doubleSlab.stepSound.getPitch() * 0.8F
                        );
                        stack.stackSize--;
                    }
                    return true;
                }
            }
            return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
        }
    }
}
