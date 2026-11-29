package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

final class OccultLegacyBlocks {
    private static final String NS = "riftflux.occultwhispers.";
    private static final int TOXIC = 0, DEBILITATE = 1, PIT = 2, WALL = 3, TREE = 4;

    private OccultLegacyBlocks() {}

    static void register() {
        decor("poseidon_idol", "posidol");
        decor("greater_grave", "grave");
        register(new PumpkinBomb().setCreativeTab(null), "pumpkin_bomb", null, true);
        runic("poison_rune", "poisrune", TOXIC);
        runic("debilitation_rune", "debilrune", DEBILITATE);
        runic("pit_rune", "pitrune", PIT);
        runic("wall_rune", "wallrune", WALL);
        runic("tree_rune", "treerune", TREE);
        register(new MagicPlant(false).setCreativeTab(CreativeTabs.tabDecorations), "gaia_rose", "gaiarose", true);
        register(new MagicPlant(true).setCreativeTab(CreativeTabs.tabDecorations), "healing_mushroom", "healmush", true);
        register(new Temporary(Blocks.water, false), "water_phantom", null, false);
        register(new Temporary(Blocks.lava, false), "lava_phantom", null, false);
        register(new Temporary(Blocks.air, true).setBlockTextureName("ice"), "everlasting_ice", null, false);
        register(new Block(Material.cactus) {}.setBlockTextureName("cactus_side"), "fake_cactus", null, true);
        register(new Block(Material.carpet) {
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
            @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) { return null; }
        }.setBlockTextureName("stone"), "illusion", null, true);
        register(new Block(Material.iron) {}.setBlockTextureName("nether_brick").setBlockUnbreakable(),
                "tartarus_marker", null, false);
        register(new Block(Material.iron) {}.setBlockTextureName("obsidian").setBlockUnbreakable(),
                "satan_marker", null, false);
        register(new Volcano(), "volcano", "volcano", true);
    }

    private static void decor(String id, String icon) {
        Block block = new OccultModelBlock(Material.rock).setHardness(1.5F).setCreativeTab(CreativeTabs.tabDecorations);
        register(block, id, icon, true);
    }

    private static void runic(String id, String icon, int kind) {
        register(new Rune(kind), id, icon, true);
    }

    private static void register(Block block, String id, String icon, boolean item) {
        block.setBlockName(NS + id);
        if (icon != null) block.setBlockTextureName("riftflux:occultwhispers/" + icon);
        if (item) GameRegistry.registerBlock(block, DetailItem.class, "occultwhispers_" + id);
        else GameRegistry.registerBlock(block, null, "occultwhispers_" + id);
    }

    public static final class DetailItem extends ItemBlock {
        private final String tooltip;

        public DetailItem(Block block) {
            super(block);
            tooltip = "tooltip." + block.getUnlocalizedName().substring("tile.".length());
        }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            if (StatCollector.canTranslate(tooltip)) lines.add(StatCollector.translateToLocal(tooltip));
        }
    }

    private static final class PumpkinBomb extends BlockTNT {
        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {
            // The vanilla pumpkin already registers these sprites on the block atlas.
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            // TNT metadata is independent of pumpkin orientation.
            return Blocks.pumpkin.getIcon(side, 0);
        }
    }

    private static final class MagicPlant extends BlockFlower {
        private final boolean heal;

        MagicPlant(boolean healing) { super(0); this.heal = healing; }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (world.isRemote || !(entity instanceof EntityLivingBase)) return;
            EntityLivingBase living = (EntityLivingBase) entity;
            if (heal) {
                if (!living.isPotionActive(Potion.regeneration) && living.getHealth() < living.getMaxHealth()) {
                    living.addPotionEffect(new PotionEffect(Potion.regeneration.id, 35, 2));
                }
            } else if (!living.isPotionActive(Potion.poison)) {
                if (living instanceof EntityPlayer && "gaia".equals(OccultWhispersPlayerData.get((EntityPlayer) living).cult)) {
                    if (!living.isPotionActive(Potion.resistance)) living.addPotionEffect(new PotionEffect(Potion.resistance.id, 30, 0));
                } else living.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
            }
        }

        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
            blockIcon = icons.registerIcon(getTextureName());
        }

        @Override @SideOnly(Side.CLIENT)
        public net.minecraft.util.IIcon getIcon(int side, int metadata) { return blockIcon; }
    }

    private static final class Rune extends Block {
        private final int kind;

        Rune(int kind) {
            super(Material.circuits);
            this.kind = kind;
            setBlockBounds(0, 0, 0, 1, 0.03125F, 1);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) { return null; }
        @Override public int getRenderBlockPass() { return 1; }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
            return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && super.canPlaceBlockAt(world, x, y, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            if (!world.isRemote && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
                dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
                world.setBlockToAir(x, y, z);
            }
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (world.isRemote || !(entity instanceof EntityLivingBase) || entity.isSneaking() || entity.boundingBox.minY > y + 0.3
                    || world.getBlock(x, y, z) != this) return;
            EntityLivingBase target = (EntityLivingBase) entity;
            if (target instanceof EntityPlayer && kind <= DEBILITATE
                    && "gaia".equals(OccultWhispersPlayerData.get((EntityPlayer) target).cult)) return;
            if (kind >= PIT && !(target instanceof EntityPlayer)) return;
            if (!world.setBlockToAir(x, y, z)) return;
            if (kind == TOXIC) {
                target.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 0));
            } else if (kind == DEBILITATE) {
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, 5));
                target.addPotionEffect(new PotionEffect(Potion.weakness.id, 200, 5));
            } else {
                EntityPlayer player = (EntityPlayer) target;
                if (kind == PIT) {
                    for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = 1; dy <= 3 && y - dy > 0; dy++) {
                            if (!world.blockExists(x + dx, y - dy, z + dz)) continue;
                            Block block = world.getBlock(x + dx, y - dy, z + dz);
                            if (block == Blocks.dirt || block == Blocks.grass || block == Blocks.stone) {
                                change(world, player, x + dx, y - dy, z + dz, block, Blocks.air);
                            }
                        }
                    }
                } else if (kind == WALL) {
                    for (int dy = 0; dy <= 2; dy++) for (int d = -2; d <= 2; d++) {
                        change(world, player, x + d, y + dy, z - 2, Blocks.air, Blocks.stone);
                        change(world, player, x + d, y + dy, z + 2, Blocks.air, Blocks.stone);
                        if (d > -2 && d < 2) {
                            change(world, player, x - 2, y + dy, z + d, Blocks.air, Blocks.stone);
                            change(world, player, x + 2, y + dy, z + d, Blocks.air, Blocks.stone);
                        }
                    }
                } else if (kind == TREE) {
                    change(world, player, x, y, z, Blocks.air, Blocks.coal_block);
                }
            }
            ((WorldServer) world).func_147487_a("witchMagic", x + 0.5, y + 0.3, z + 0.5, 12, 0.4, 0.3, 0.4, 0.06);
        }
    }

    private static boolean change(World world, EntityPlayer player, int x, int y, int z, Block existing, Block result) {
        if (!world.blockExists(x, y, z) || world.getBlock(x, y, z) != existing || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, 1, player.getHeldItem())) return false;
        if (result == Blocks.air) {
            return !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(
                    x, y, z, world, existing, world.getBlockMetadata(x, y, z), player)) && world.getBlock(x, y, z) == existing
                    && world.setBlockToAir(x, y, z);
        }
        BlockSnapshot old = BlockSnapshot.getBlockSnapshot(world, x, y, z, 2);
        if (!world.setBlock(x, y, z, result, 0, 2)) return false;
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(old, existing, player))) {
            old.restore(true, false);
            return false;
        }
        world.notifyBlocksOfNeighborChange(x, y, z, existing);
        return true;
    }

    private static final class Temporary extends Block {
        private final Block returns;
        private final boolean ice;

        Temporary(Block returns, boolean ice) {
            super(ice ? Material.ice : Material.air);
            this.returns = returns;
            this.ice = ice;
            setHardness(0.5F);
            setLightOpacity(0);
        }

        @Override public int getRenderType() { return ice ? 0 : -1; }
        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getRenderBlockPass() { return ice ? 1 : 0; }
        @Override public int quantityDropped(Random random) { return 0; }
        @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return ice ? super.getCollisionBoundingBoxFromPool(world, x, y, z) : null;
        }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            if (!world.isRemote) world.scheduleBlockUpdate(x, y, z, this, ice ? 600 : 80);
        }
        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (!world.isRemote) world.setBlock(x, y, z, returns, 0, 3);
        }
    }

    private static final class Volcano extends Block {
        Volcano() { super(Material.rock); setHardness(2); }
        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            if (!world.isRemote) world.scheduleBlockUpdate(x, y, z, this, 60);
        }
        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote) return;
            ((WorldServer) world).func_147487_a("lava", x + 0.5, y + 1.1, z + 0.5, 12, 0.4, 0.35, 0.4, 0.04);
            world.playSoundEffect(x + 0.5, y + 1, z + 0.5, "liquid.lavapop", 0.7F, 0.85F);
            world.scheduleBlockUpdate(x, y, z, this, 60 + random.nextInt(100));
        }
    }
}
