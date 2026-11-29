package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

public final class OccultRoboForge extends BlockContainer {
    private static final String NS = "riftflux.occultwhispers.";
    private static final int PLATE = 0, CAPSULE = 1, WIRE = 2, SOUL = 3, DIODE = 4, STRING = 5;
    private static final int POWDER = 6, COAL = 7, ICE = 8, VENOM = 9;
    private static final int[] SPIDER = {12, 8, 7, 1, 0, 0};
    private static final int[] GUARDIAN = {23, 6, 14, 1, 4, 7};
    private static final int MAX_STORED = 64;
    private static final int STRIKES = 16;
    private static Item tome;
    private static Item[] components;
    @SideOnly(Side.CLIENT) private IIcon top;
    @SideOnly(Side.CLIENT) private IIcon front;

    private OccultRoboForge() {
        super(Material.iron);
        setBlockName(NS + "robo_forge");
        setBlockTextureName("riftflux:occultwhispers/roboforge_side");
        setHardness(4);
        setResistance(2000);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(CreativeTabs.tabDecorations);
    }

    static void register(Item plate) {
        components = new Item[] {plate, OccultSteam.ironCapsule, Items.redstone, Item.getItemFromBlock(Blocks.redstone_block),
                Items.comparator, Items.string, Items.gunpowder, Items.coal, Items.snowball, Items.spider_eye};
        tome = new Item() {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip." + NS + "mechanicum_tome"));
            }
        }.setUnlocalizedName(NS + "mechanicum_tome").setTextureName("riftflux:occultwhispers/mechanicumtome")
                .setCreativeTab(CreativeTabs.tabTools).setMaxStackSize(1);
        GameRegistry.registerItem(tome, "occultwhispers_mechanicum_tome");
        Block forge = new OccultRoboForge();
        GameRegistry.registerBlock(forge, ForgeItem.class, "occultwhispers_robo_forge");
        GameRegistry.registerTileEntity(ForgeTile.class, "riftflux.occultwhispers.robo_forge");
        String[] loot = {ChestGenHooks.VILLAGE_BLACKSMITH, ChestGenHooks.STRONGHOLD_LIBRARY,
                ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.MINESHAFT_CORRIDOR};
        int[] weights = {3, 15, 2, 2};
        for (int i = 0; i < loot.length; i++) {
            OccultWhispersContent.addLoot(loot[i], new ItemStack(tome), weights[i]);
            OccultWhispersContent.addLoot(loot[i], new ItemStack(forge), weights[i] * 2);
        }
        OccultEntityRegistry.registerModEntity(OccultAutomaton.Spider.class, "occultwhispers.steam_spider",
                riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(OccultAutomaton.Guardian.class, "occultwhispers.steam_guardian",
                riftflux.instance, 64, 3, true);
    }

    static Item plate() { return components[PLATE]; }

    @Override public TileEntity createNewTileEntity(World world, int meta) { return new ForgeTile(); }

    @Override @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icons) {
        super.registerBlockIcons(icons);
        top = icons.registerIcon("riftflux:occultwhispers/roboforge_top");
        front = icons.registerIcon("furnace_front_on");
    }

    @Override @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side < 2 ? top : side == (meta == 0 ? 3 : meta) ? front : blockIcon;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        final int facing = net.minecraft.util.MathHelper.floor_float(placer.rotationYaw * 4F / 360F + 0.5F) & 3;
        world.setBlockMetadataWithNotify(x, y, z, facing == 0 ? 2 : facing == 1 ? 5 : facing == 2 ? 3 : 4, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && (held.getItemDamage() != 0 || held.hasTagCompound())) return false;
        int slot = held == null ? -1 : component(held.getItem());
        if (held != null && slot < 0) return false;
        if (world.isRemote) return true;
        TileEntity raw = world.getTileEntity(x, y, z);
        if (!(raw instanceof ForgeTile) || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, side, held)) return true;
        ForgeTile forge = (ForgeTile) raw;
        if (held == null) {
            if (player.isSneaking()) {
                for (int i = 0; i < components.length; i++) {
                    int count = forge.parts[i];
                    if (count == 0) continue;
                    forge.parts[i] = 0;
                    giveParts(player, components[i], count);
                }
                forge.markDirty();
            } else {
                player.addChatComponentMessage(new ChatComponentTranslation("chat." + NS + "robo_forge.parts",
                        forge.parts[PLATE], forge.parts[CAPSULE], forge.parts[WIRE], forge.parts[SOUL], forge.parts[DIODE],
                        forge.parts[STRING], forge.parts[POWDER], forge.parts[COAL], forge.parts[ICE], forge.parts[VENOM]));
            }
        } else {
            int add = Math.min(player.isSneaking() ? held.stackSize : 1,
                    (slot == SOUL ? 1 : MAX_STORED) - forge.parts[slot]);
            if (add > 0) {
                forge.parts[slot] += add;
                if (!player.capabilities.isCreativeMode) player.inventory.decrStackSize(player.inventory.currentItem, add);
                forge.markDirty();
            }
        }
        return true;
    }

    @Override
    public void onBlockClicked(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        if (world.isRemote || held == null || !(held.getItem() instanceof ForgeHammer)
                || !world.canMineBlock(player, x, y, z) || !player.canPlayerEdit(x, y, z, 1, held)) return;
        TileEntity raw = world.getTileEntity(x, y, z);
        if (!(raw instanceof ForgeTile)) return;
        ForgeTile forge = (ForgeTile) raw;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        boolean guardian = player.isSneaking();
        if (!"hephaestus".equals(data.cult) || data.faith < (guardian ? 340 : 300) || !player.inventory.hasItem(tome)) {
            if (forge.strikes == 0) CultStatue.tell(player, "robo_forge.locked");
            return;
        }
        int[] cost = guardian ? GUARDIAN : SPIDER;
        for (int i = 0; i < cost.length; i++) {
            if (forge.parts[i] < cost[i]) {
                if (forge.strikes == 0) CultStatue.tell(player, "robo_forge.missing");
                return;
            }
        }
        if (forge.strikes < STRIKES) {
            forge.strikes++;
            forge.markDirty();
            world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.anvil_use", 0.6F, 1);
        }
        if (forge.strikes < STRIKES || y >= world.getHeight() - 3
                || !world.isAirBlock(x, y + 1, z) || (guardian && !world.isAirBlock(x, y + 2, z))) return;

        boolean shock = !guardian && forge.parts[DIODE] >= 3;
        boolean blast = guardian && forge.parts[POWDER] >= 8;
        int element = guardian ? (forge.parts[VENOM] >= 6 ? 3 : forge.parts[ICE] >= 24 ? 2 : forge.parts[COAL] >= 12 ? 1 : 0) : 0;
        OccultAutomaton machine = guardian ? new OccultAutomaton.Guardian(world) : new OccultAutomaton.Spider(world);
        machine.bind(player, shock, blast, element);
        machine.setLocationAndAngles(x + 0.5, y + 1, z + 0.5, player.rotationYaw, 0);
        if (!world.checkNoEntityCollision(machine.boundingBox) || !world.spawnEntityInWorld(machine)) return;
        for (int i = 0; i < cost.length; i++) forge.parts[i] -= cost[i];
        if (shock) forge.parts[DIODE] -= 3;
        if (blast) forge.parts[POWDER] -= 8;
        if (element == 1) forge.parts[COAL] -= 12;
        if (element == 2) forge.parts[ICE] -= 24;
        if (element == 3) forge.parts[VENOM] -= 6;
        forge.strikes = 0;
        forge.markDirty();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity raw = world.getTileEntity(x, y, z);
        if (!world.isRemote && raw instanceof ForgeTile) {
            ForgeTile forge = (ForgeTile) raw;
            for (int i = 0; i < components.length; i++) {
                int left = forge.parts[i];
                forge.parts[i] = 0;
                while (left > 0) {
                    int count = Math.min(left, components[i].getItemStackLimit());
                    world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5,
                            new ItemStack(components[i], count)));
                    left -= count;
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    private static int component(Item item) {
        for (int i = 0; i < components.length; i++) if (item == components[i]) return i;
        return -1;
    }

    private static void giveParts(EntityPlayer player, Item part, int total) {
        while (total > 0) {
            int count = Math.min(total, part.getItemStackLimit());
            OccultSteam.give(player, new ItemStack(part, count));
            total -= count;
        }
    }

    public static final class ForgeTile extends TileEntity {
        private final int[] parts = new int[10];
        private int strikes;

        @Override public boolean canUpdate() { return false; }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            int[] saved = tag.getIntArray("Parts");
            for (int i = 0; i < parts.length; i++) {
                parts[i] = i < saved.length ? Math.max(0, Math.min(i == SOUL ? 1 : MAX_STORED, saved[i])) : 0;
            }
            strikes = Math.max(0, Math.min(STRIKES, tag.getInteger("Strikes")));
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setIntArray("Parts", parts.clone());
            tag.setInteger("Strikes", strikes);
        }
    }

    public static final class ForgeItem extends ItemBlock {
        public ForgeItem(Block block) { super(block); }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "robo_forge"));
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "robo_forge.spider"));
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "robo_forge.guardian"));
            lines.add(StatCollector.translateToLocal("tooltip." + NS + "robo_forge.upgrades"));
        }
    }
}
