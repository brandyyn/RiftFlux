package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public final class BaphometStatue extends CultStatue {
    private static final int RITE_KNOWLEDGE = 157;
    private static final int RITE_TAINT = 111;
    private static final int RITE_COST = 35;
    private static final int[] ALTAR_OFFSETS = {-1, 0, 1, 0, 0, -1, 0, 1};
    static final int[] RING_OFFSETS = {
            -3, -1, -3, 0, -3, 1, -2, -2, -2, 2, -1, -3, -1, 3, 0, -3,
             0, 3, 1, -3, 1, 3, 2, -2, 2, 2, 3, -1, 3, 0, 3, 1
    };
    static final int[] BLOOD_RING_OFFSETS = {
            -2, -1, -2, 0, -2, 1, -1, -2, 0, -2, 1, -2,
            -1, 2, 0, 2, 1, 2, 2, -1, 2, 0, 2, 1
    };
    static final int[] MEDIUM_RING_OFFSETS = {
            -2, -5, -1, -5, 0, -5, 1, -5, 2, -5,
            3, -4, 4, -3, 5, -2, 5, -1, 5, 0, 5, 1, 5, 2,
            4, 3, 3, 4, 2, 5, 1, 5, 0, 5, -1, 5, -2, 5,
            -3, 4, -4, 3, -5, 2, -5, 1, -5, 0, -5, -1, -5, -2, -4, -3, -3, -4
    };
    static final int[] LARGE_RING_OFFSETS = makeLargeRing();

    private final ChthonicKnife knife;
    private final Block altar;
    private final Block chalk;
    private final Item hellBroth;
    private final BaphometGifts gifts;

    BaphometStatue() {
        super("baphomet", "nether_brick", 1);
        knife = new ChthonicKnife();
        GameRegistry.registerItem(knife, "occultwhispers_chthonic_knife");
        GameRegistry.addRecipe(new ItemStack(knife), "  I", "GEG", "IL ",
                'I', Items.iron_ingot, 'G', Items.gold_nugget, 'E', Items.ender_eye, 'L', Items.leather);
        altar = new OccultModelBlock(Material.rock)
                .setBlockName("riftflux.occultwhispers.ritual_altar")
                .setBlockTextureName("riftflux:occultwhispers/necroaltrune")
                .setCreativeTab(CreativeTabs.tabDecorations).setHardness(1.5F);
        altar.setBlockBounds(0, 0, 0, 1, 0.0625F, 1);
        GameRegistry.registerBlock(altar, "occultwhispers_ritual_altar");
        GameRegistry.addRecipe(new ItemStack(altar), "BSB", "SRS", "BSB",
                'B', Items.blaze_powder, 'S', Items.skull, 'R', Blocks.stonebrick);
        chalk = new ChalkMark();
        GameRegistry.registerBlock(chalk, ChalkItem.class, "occultwhispers_chalk_mark");
        GameRegistry.addShapelessRecipe(new ItemStack(chalk, 16), Items.clay_ball, Items.clay_ball,
                Items.clay_ball, Items.clay_ball, Items.clay_ball, Items.clay_ball);
        hellBroth = RitualFlask.register(false);
        gifts = new BaphometGifts();
        GameRegistry.registerTileEntity(Offerings.class, "riftflux.occultwhispers.baphomet_offerings");
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new Offerings();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        ItemStack held = player.getHeldItem();
        OccultStatueRewards rewards = OccultStatueRewards.forShrine(id);
        if (rewards != null) rewards.milestones(id, data.soulTaint(), player, data);
        if (held != null && held.getItem() == Items.nether_wart && data.faith > 0) {
            consume(player, held, 1);
            data.cult = "";
            data.faith = 0;
            data.cultShrine = null;
            tell(player, "renounced");
        } else if (held != null && held.getItem() == Items.gold_ingot) {
            offerGold(world, x, y, z, player, held, data, rewards);
        } else if (held != null && held.getItem() == OccultUrns.catBone) {
            long hour = world.getWorldTime() % 24000L;
            if (held.stackSize >= 2 && hour >= 16000 && hour <= 20000) {
                consume(player, held, 2);
                AbrahamicAltar.award(player, OccultUrns.nightAir);
            } else {
                tell(player, "baphomet.night_air");
            }
        } else if (held != null && held.getItem() == Items.potionitem) {
            if (data.soulTaint() < 50 || !player.inventory.hasItem(knife)
                    || !hasRing(world, x, y - 1, z, Blocks.redstone_wire, BLOOD_RING_OFFSETS)) {
                tell(player, "baphomet.broth_requirements");
            } else {
                consume(player, held, 1);
                data.changeSoulTaint(player, -2);
                AbrahamicAltar.award(player, hellBroth);
            }
        } else if (held != null && held.getItem() == knife && !ChthonicKnife.isMystic(held)) {
            if (!player.isSneaking()) {
                data.ritualStatue = new StatueSite(this, world, x, y, z);
                tell(player, "baphomet.attuned");
            } else if (data.knowledge < RITE_KNOWLEDGE || data.soulTaint() < RITE_TAINT) {
                tell(player, "baphomet.rite_requirements", RITE_KNOWLEDGE, RITE_TAINT);
            } else if (!hasRitualCircle(world, x, y - 1, z)) {
                tell(player, "baphomet.rite_circle");
            } else if (!player.inventory.hasItem(OccultWhispersContent.NETHER_STAR_FRAGMENT)) {
                tell(player, "baphomet.rite_fragment");
            } else {
                if (!player.capabilities.isCreativeMode) {
                    player.inventory.consumeInventoryItem(OccultWhispersContent.NETHER_STAR_FRAGMENT);
                }
                ChthonicKnife.setCharges(held, ChthonicKnife.MAX_CHARGES);
                data.changeSoulTaint(player, -RITE_COST);
                tell(player, "baphomet.rite_done");
            }
        } else if (rewards == null || !rewards.exchange(id, data.soulTaint(), player, held, data)) {
            tell(player, "baphomet_hint");
        }
        return true;
    }

    private void offerGold(World world, int x, int y, int z, EntityPlayer player,
            ItemStack held, OccultWhispersPlayerData data, OccultStatueRewards rewards) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof Offerings)) {
            return;
        }
        Offerings offerings = (Offerings) tile;
        consume(player, held, 1);
        if (rewards != null) rewards.offered(id, player, data);
        offerings.gold++;
        if (offerings.gold < 11) {
            offerings.markDirty();
            tell(player, "baphomet.gold_progress", offerings.gold);
            return;
        }
        offerings.gold = 0;
        offerings.markDirty();
        int roll = world.rand.nextInt(10);
        if (roll == 6) {
            player.addExperienceLevel(10);
            AbrahamicAltar.award(player, gifts.crozius);
        } else if (roll < 6) {
            player.addExperienceLevel(8);
            AbrahamicAltar.award(player, gifts.eye);
        } else {
            player.addExperienceLevel(7);
            ItemStack wart = new ItemStack(Items.nether_wart, 3);
            if (!player.inventory.addItemStackToInventory(wart)) {
                player.dropPlayerItemWithRandomChoice(wart, false);
            }
        }
        data.changeSoulTaint(player, roll == 6 ? 5 : 1);
        if (rewards != null) rewards.milestones(id, data.soulTaint(), player, data);
        world.playSoundAtEntity(player, "mob.wither.spawn", 1.0F, 1.0F);
        tell(player, "baphomet.gold_reward");
    }

    public static final class Offerings extends OccultModelBlock.Decoration {
        private int gold;

        @Override
        public boolean canUpdate() {
            return false;
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            gold = Math.max(0, Math.min(10, tag.getInteger("Gold")));
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setInteger("Gold", gold);
        }
    }

    private boolean hasRitualCircle(World world, int x, int y, int z) {
        for (int i = 0; i < ALTAR_OFFSETS.length; i += 2) {
            int altarX = x + ALTAR_OFFSETS[i];
            int altarZ = z + ALTAR_OFFSETS[i + 1];
            if (isLoadedBlock(world, altarX, y, altarZ, altar) && hasMarks(world, altarX, y, altarZ)) {
                return true;
            }
        }
        return false;
    }

    boolean hasMarks(World world, int x, int y, int z) {
        return hasRing(world, x, y, z, chalk, RING_OFFSETS);
    }

    boolean hasMediumMarks(World world, int x, int y, int z) {
        return hasRing(world, x, y, z, chalk, MEDIUM_RING_OFFSETS);
    }

    boolean hasTinyMarks(World world, int x, int y, int z) {
        return hasRing(world, x, y, z, chalk, BLOOD_RING_OFFSETS);
    }

    boolean hasLargeMarks(World world, int x, int y, int z) {
        return hasRing(world, x, y, z, chalk, LARGE_RING_OFFSETS);
    }

    private static int[] makeLargeRing() {
        it.unimi.dsi.fastutil.ints.IntArrayList offsets = new it.unimi.dsi.fastutil.ints.IntArrayList(80);
        for (int i = -3; i <= 3; i++) {
            offsets.add(i); offsets.add(-7);
            offsets.add(i); offsets.add(7);
            offsets.add(-7); offsets.add(i);
            offsets.add(7); offsets.add(i);
        }
        for (int dx = 4; dx <= 6; dx++) {
            int dz = 10 - dx;
            offsets.add(dx); offsets.add(dz);
            offsets.add(dx); offsets.add(-dz);
            offsets.add(-dx); offsets.add(dz);
            offsets.add(-dx); offsets.add(-dz);
        }
        return offsets.toIntArray();
    }

    boolean hasKnife(EntityPlayer player) {
        return player.inventory.hasItem(knife);
    }

    Block chalkMark() {
        return chalk;
    }

    private static boolean hasRing(World world, int x, int y, int z, Block block, int[] offsets) {
        for (int i = 0; i < offsets.length; i += 2) {
            if (!isLoadedBlock(world, x + offsets[i], y, z + offsets[i + 1], block)) {
                return false;
            }
        }
        return true;
    }

    static boolean isLoadedBlock(World world, int x, int y, int z, Block block) {
        return world.blockExists(x, y, z) && world.getBlock(x, y, z) == block;
    }

    private static final class ChalkMark extends Block {
        @SideOnly(Side.CLIENT) private IIcon[] patterns;

        ChalkMark() {
            super(Material.circuits);
            setBlockName("riftflux.occultwhispers.chalk_mark");
            setBlockTextureName("white_wool");
            setCreativeTab(CreativeTabs.tabDecorations);
            setBlockBounds(0.125F, 0, 0.125F, 0.875F, 0.02F, 0.875F);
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
        public net.minecraft.util.AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override public int damageDropped(int metadata) { return Math.min(metadata & 7, 6); }
        @Override public int getRenderBlockPass() { return 1; }

        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {
            patterns = new IIcon[7];
            for (int i = 0; i < patterns.length; i++) patterns[i] = icons.registerIcon("riftflux:occultwhispers/chalk_" + i);
        }

        @Override @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) { return patterns[Math.min(metadata & 7, 6)]; }
    }

    public static final class ChalkItem extends ItemBlock {
        public ChalkItem(Block block) { super(block); setHasSubtypes(true); }
        @Override public int getMetadata(int damage) { return Math.min(damage & 7, 6); }
    }
}
