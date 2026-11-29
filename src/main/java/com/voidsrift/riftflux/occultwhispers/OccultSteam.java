package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.WorldEvent;

public final class OccultSteam {
    private static final int MAX_CHARGER_CAPSULES = 8;
    private static final int ROUTE_LIMIT = 512;
    private static final int STEP_TICKS = 10;
    private static final int MAX_WORK_PER_TICK = 64;
    private static final int MAX_ROUTE_REBUILDS_PER_TICK = 4;
    private static final MachineTile[] EMPTY = new MachineTile[0];
    private static final ForgeDirection[] FACES = ForgeDirection.VALID_DIRECTIONS;
    private static final Map<WorldServer, SteamWork> WORK = new WeakHashMap<>();
    private static final Kind[] KINDS = Kind.values();
    private static Item wrench;
    static Item ironCapsule;
    static Item steamCapsule;

    private OccultSteam() {}

    static void register(Item plate) {
        wrench = registerPart("wrench", "wrench");
        ironCapsule = registerPart("iron_capsule", "ironcapsule").setMaxStackSize(8);
        steamCapsule = new Capsule();
        GameRegistry.registerItem(steamCapsule, "occultwhispers_steam_capsule");
        GameRegistry.addRecipe(new ItemStack(wrench), " PP", " PP", " P ", 'P', plate);
        GameRegistry.addRecipe(new ItemStack(ironCapsule, 6), " II", "LII", "LL ", 'I', Items.iron_ingot, 'L', Items.leather);
        GameRegistry.addRecipe(new ItemStack(steamCapsule, 3, 600), " P ", "ICI", "III",
                'I', plate, 'P', Items.glass_bottle, 'C', ironCapsule);

        SteamBlock generator = registerMachine(Kind.GENERATOR, "riftflux:occultwhispers/steamgenerator_side");
        SteamBlock pipe = registerMachine(Kind.PIPE, "riftflux:occultwhispers/pipe");
        SteamBlock tank = registerMachine(Kind.TANK, "riftflux:occultwhispers/steamcapacitor_side");
        SteamBlock charger = registerMachine(Kind.CHARGER, "riftflux:occultwhispers/steamcharger_side");
        Block stack = new Block(Material.iron) {
            @Override @SideOnly(Side.CLIENT)
            public void randomDisplayTick(World world, int x, int y, int z, java.util.Random random) {
                if (world.getBlock(x, y - 2, z) == generator && world.getBlockMetadata(x, y - 2, z) == 1) {
                    world.spawnParticle("largesmoke", x + 0.5, y + 1.05, z + 0.5, 0, 0.07, 0);
                }
            }
        }
                .setBlockName("riftflux.occultwhispers.smokestack").setHardness(4)
                .setBlockTextureName("riftflux:occultwhispers/smokestack_side").setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(stack, MachineItem.class, "occultwhispers_smokestack");
        GameRegistry.registerTileEntity(MachineTile.class, "riftflux.occultwhispers.steam_machine");
        GameRegistry.addRecipe(new ItemStack(generator), "IBI", "IFI", "IBI",
                'I', plate, 'B', Items.bucket, 'F', Blocks.furnace);
        GameRegistry.addRecipe(new ItemStack(stack, 4), " P ", "ICI", 'I', plate, 'P', Items.coal, 'C', Blocks.furnace);
        GameRegistry.addRecipe(new ItemStack(pipe, 16), "III", "   ", "III", 'I', plate);
        GameRegistry.addRecipe(new ItemStack(tank, 2), "III", "I I", "III", 'I', plate);
        GameRegistry.addRecipe(new ItemStack(charger), "ICI", "III", 'I', plate, 'C', Items.glass_bottle);
        SteamEvents events = new SteamEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    private static Item registerPart(String name, String icon) {
        Item part = new Item().setUnlocalizedName("riftflux.occultwhispers." + name)
                .setTextureName("riftflux:occultwhispers/" + icon).setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(part, "occultwhispers_" + name);
        return part;
    }

    private static SteamBlock registerMachine(Kind kind, String icon) {
        SteamBlock block = new SteamBlock(kind, icon);
        GameRegistry.registerBlock(block, MachineItem.class, "occultwhispers_" + kind.id);
        return block;
    }

    static void give(EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) {
            player.dropPlayerItemWithRandomChoice(stack, false);
        }
    }

    private enum Kind {
        GENERATOR("steam_generator", 180), PIPE("steam_pipe", 0),
        TANK("steam_tank", 2000), CHARGER("steam_charger", 180);

        final String id;
        final int capacity;

        Kind(String id, int capacity) {
            this.id = id;
            this.capacity = capacity;
        }
    }

    private static final class Capsule extends Item {
        Capsule() {
            setMaxDamage(600);
            setMaxStackSize(16);
            setNoRepair();
            setCreativeTab(CreativeTabs.tabMaterials);
            setUnlocalizedName("riftflux.occultwhispers.steam_capsule");
            setTextureName("riftflux:occultwhispers/steamcapsule");
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.steam_capsule",
                    Math.max(0, 600 - stack.getItemDamage())));
        }
    }

    public static final class MachineItem extends ItemBlock {
        private final String tooltip;

        public MachineItem(Block block) {
            super(block);
            tooltip = "tooltip.riftflux.occultwhispers." + (block instanceof SteamBlock
                    ? ((SteamBlock) block).kind.id : "smokestack");
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal(tooltip));
        }
    }

    private static final class SteamBlock extends BlockContainer {
        private final Kind kind;
        private final String topTexture;
        @SideOnly(Side.CLIENT)
        private IIcon topIcon;

        SteamBlock(Kind kind, String icon) {
            super(Material.iron);
            this.kind = kind;
            topTexture = icon.endsWith("_side") ? icon.substring(0, icon.length() - 5) + "_top" : icon;
            setBlockName("riftflux.occultwhispers." + kind.id);
            setBlockTextureName(icon);
            setHardness(4);
            setStepSound(soundTypeMetal);
            setHarvestLevel("pickaxe", 0);
            setCreativeTab(CreativeTabs.tabRedstone);
            if (kind == Kind.PIPE) setBlockBounds(0.3125F, 0.3125F, 0.3125F, 0.6875F, 0.6875F, 0.6875F);
        }

        @Override public int getRenderType() { return kind == Kind.PIPE ? OccultPropRenderId.id : 0; }
        @Override public boolean isOpaqueCube() { return kind != Kind.PIPE; }
        @Override public boolean renderAsNormalBlock() { return kind != Kind.PIPE; }

        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {
            super.registerBlockIcons(icons);
            topIcon = icons.registerIcon(topTexture);
        }

        @Override @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) {
            return side < 2 ? topIcon : blockIcon;
        }

        @Override
        public TileEntity createNewTileEntity(World world, int metadata) {
            MachineTile tile = new MachineTile();
            tile.kind = kind;
            return tile;
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                int side, float hitX, float hitY, float hitZ) {
            if (world.isRemote) return true;
            MachineTile tile = machine(world, x, y, z);
            if (tile == null) return false;
            ItemStack held = player.getHeldItem();
            Item item = held == null ? null : held.getItem();
            switch (kind) {
                case GENERATOR:
                    if (item == Items.coal && tile.fuel <= 3540) {
                        tile.fuel += 60;
                        tile.changed();
                        CultStatue.consume(player, held, 1);
                    } else if ((item == Items.water_bucket && tile.water <= 3540)
                            || (item == Items.potionitem && held.getItemDamage() == 0 && tile.water <= 3585)) {
                        tile.water += item == Items.water_bucket ? 60 : 15;
                        tile.changed();
                        if (!player.capabilities.isCreativeMode) {
                            CultStatue.consume(player, held, 1);
                            give(player, new ItemStack(item == Items.water_bucket ? Items.bucket : Items.glass_bottle));
                        }
                    } else {
                        CultStatue.tell(player, "steam.generator", tile.fuel, tile.water, tile.steam);
                    }
                    return true;
                case PIPE:
                    if (item == wrench && player.canPlayerEdit(x, y, z, side, held) && world.canMineBlock(player, x, y, z)) {
                        tile.release = !tile.release;
                        tile.markDirty();
                        if (tile.work != null) tile.work.topologyChanged();
                    }
                    CultStatue.tell(player, tile.release ? "steam.pipe_release" : "steam.pipe_fill");
                    return true;
                case TANK:
                    CultStatue.tell(player, "steam.tank", tile.steam, kind.capacity);
                    return true;
                case CHARGER:
                    if (item == steamCapsule && held.getItemDamage() == 600
                            && tile.waiting + tile.ready < MAX_CHARGER_CAPSULES) {
                        tile.waiting++;
                        tile.changed();
                        CultStatue.consume(player, held, 1);
                    } else if (item == null && player.isSneaking() && tile.ready > 0) {
                        tile.ready--;
                        tile.changed();
                        give(player, new ItemStack(steamCapsule));
                    }
                    CultStatue.tell(player, "steam.charger", tile.steam, tile.waiting, tile.ready);
                    return true;
                default: return false;
            }
        }

        @Override
        public void breakBlock(World world, int x, int y, int z, Block oldBlock, int metadata) {
            if (!world.isRemote && kind == Kind.CHARGER) {
                MachineTile tile = machine(world, x, y, z);
                if (tile != null) {
                    for (int i = 0; i < tile.waiting + tile.ready; i++) {
                        world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5,
                                new ItemStack(steamCapsule, 1, i < tile.ready ? 0 : 600)));
                    }
                }
            }
            super.breakBlock(world, x, y, z, oldBlock, metadata);
        }
    }

    public static boolean canConnectPipeTo(Block block) {
        return block instanceof SteamBlock;
    }

    private static MachineTile machine(World world, int x, int y, int z) {
        if (!world.blockExists(x, y, z)) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof MachineTile && !tile.isInvalid() ? (MachineTile) tile : null;
    }

    public static final class MachineTile extends TileEntity {
        private Kind kind;
        private SteamWork work;
        private boolean queued;
        private boolean release;
        private boolean showingSmoke;
        private int steam;
        private int water;
        private int fuel;
        private int waiting;
        private int ready;
        private long finishesAt;
        private long dueAt;
        private long routeVersion = -1;
        private MachineTile[] outlets = EMPTY;

        @Override public boolean canUpdate() { return false; }

        @Override
        public void validate() {
            super.validate();
            if (work == null && worldObj instanceof WorldServer && kind != null) {
                work = WORK.computeIfAbsent((WorldServer) worldObj, SteamWork::new);
                if (kind == Kind.TANK) work.tanks.add(this);
                work.topologyChanged();
                work.wake(this);
            }
        }

        @Override
        public void invalidate() {
            disconnect();
            super.invalidate();
        }

        @Override
        public void onChunkUnload() {
            disconnect();
            super.onChunkUnload();
        }

        private void disconnect() {
            if (work != null) {
                if (kind == Kind.TANK) work.tanks.remove(this);
                work.topologyChanged();
                work = null;
                outlets = EMPTY;
                routeVersion = -1;
            }
        }

        private void changed() {
            markDirty();
            if (work != null) work.wake(this);
        }

        private boolean step(long now) {
            if (kind == Kind.CHARGER) return charge(now);
            if (kind == Kind.GENERATOR) {
                int produced = Math.min(Math.min(STEP_TICKS, kind.capacity - steam), Math.min(water, fuel));
                int before = steam;
                water -= produced;
                fuel -= produced;
                steam += produced;
                distribute();
                if (steam > 0 && now % 20 < STEP_TICKS) steam--;
                if (steam != before || produced != 0) markDirty();
                boolean active = steam > 0 || water > 0 && fuel > 0;
                if (showingSmoke != active) {
                    showingSmoke = active;
                    worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, active ? 1 : 0, 2);
                }
                return active;
            }
            if (kind == Kind.TANK && steam > 0 && distribute()) {
                markDirty();
                return steam > 0;
            }
            return kind == Kind.TANK && steam > 0 && routeVersion != work.version;
        }

        private boolean charge(long now) {
            if (waiting == 0 || ready >= MAX_CHARGER_CAPSULES) return false;
            if (finishesAt != 0) {
                if (now < finishesAt) return true;
                finishesAt = 0;
                waiting--;
                ready++;
                markDirty();
                worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "random.anvil_use", 0.6F, 1);
            }
            if (waiting > 0 && steam >= 40) {
                steam -= 40;
                finishesAt = now + 600;
                markDirty();
                work.spaceAvailable();
            }
            return finishesAt != 0;
        }

        private boolean distribute() {
            if (steam <= 0) return false;
            if (routeVersion != work.version) {
                if (work.rebuildsLeft == 0) return false;
                work.rebuildsLeft--;
                outlets = work.outlets(this);
                routeVersion = work.version;
            }
            int remaining = Math.min(steam, STEP_TICKS);
            int sent = 0;
            for (MachineTile destination : outlets) {
                int transferred = Math.min(remaining, destination.kind.capacity - destination.steam);
                if (transferred <= 0) continue;
                destination.steam += transferred;
                destination.changed();
                remaining -= transferred;
                sent += transferred;
                if (remaining == 0) break;
            }
            steam -= sent;
            return sent > 0;
        }

        @Override
        public void writeToNBT(NBTTagCompound data) {
            super.writeToNBT(data);
            data.setInteger("Kind", kind.ordinal());
            data.setInteger("Steam", steam);
            data.setInteger("Water", water);
            data.setInteger("Fuel", fuel);
            data.setInteger("Waiting", waiting);
            data.setInteger("Ready", ready);
            data.setLong("FinishesAt", finishesAt);
            data.setBoolean("Release", release);
            data.setBoolean("ShowingSmoke", showingSmoke);
        }

        @Override
        public void readFromNBT(NBTTagCompound data) {
            super.readFromNBT(data);
            kind = KINDS[MathHelper.clamp_int(data.getInteger("Kind"), 0, KINDS.length - 1)];
            steam = MathHelper.clamp_int(data.getInteger("Steam"), 0, kind.capacity);
            fuel = MathHelper.clamp_int(data.getInteger("Fuel"), 0, 3600);
            water = MathHelper.clamp_int(data.getInteger("Water"), 0, 3600);
            waiting = MathHelper.clamp_int(data.getInteger("Waiting"), 0, MAX_CHARGER_CAPSULES);
            ready = MathHelper.clamp_int(data.getInteger("Ready"), 0, MAX_CHARGER_CAPSULES - waiting);
            finishesAt = Math.max(0, data.getLong("FinishesAt"));
            release = data.getBoolean("Release");
            showingSmoke = data.getBoolean("ShowingSmoke");
        }
    }

    private static final class SteamWork {
        final WorldServer world;
        final PriorityQueue<MachineTile> scheduled = new PriorityQueue<>(Comparator.comparingLong(tile -> tile.dueAt));
        final ObjectOpenHashSet<MachineTile> tanks = new ObjectOpenHashSet<>();
        final ArrayDeque<MachineTile> search = new ArrayDeque<>();
        final ObjectOpenHashSet<MachineTile> visited = new ObjectOpenHashSet<>();
        final ArrayList<MachineTile> chargers = new ArrayList<>();
        final ArrayList<MachineTile> storage = new ArrayList<>();
        long version;
        boolean wakeTanks;
        int rebuildsLeft;

        SteamWork(WorldServer world) {
            this.world = world;
        }

        void topologyChanged() {
            version++;
            wakeTanks = true;
        }

        void spaceAvailable() {
            wakeTanks = true;
        }

        void wake(MachineTile tile) {
            if (tile.queued || tile.kind == Kind.PIPE || tile.kind == Kind.TANK && tile.steam == 0) return;
            tile.queued = true;
            long now = world.getTotalWorldTime();
            int stagger = (tile.xCoord * 31 + tile.yCoord * 17 + tile.zCoord) & 7;
            schedule(tile, tile.kind == Kind.CHARGER && tile.finishesAt > now ? tile.finishesAt
                    : now + 1 + (stagger + STEP_TICKS - (now % STEP_TICKS)) % STEP_TICKS);
        }

        private void schedule(MachineTile tile, long dueAt) {
            tile.queued = true;
            tile.dueAt = dueAt;
            scheduled.add(tile);
        }

        void tick(long now) {
            if (wakeTanks) {
                wakeTanks = false;
                for (MachineTile tank : tanks) wake(tank);
            }
            rebuildsLeft = MAX_ROUTE_REBUILDS_PER_TICK;
            for (int i = 0; i < MAX_WORK_PER_TICK; i++) {
                MachineTile tile = scheduled.peek();
                if (tile == null || now < tile.dueAt) return;
                scheduled.poll();
                tile.queued = false;
                if (tile.work != this) continue;
                if (tile.step(now) && !tile.queued) {
                    schedule(tile, tile.kind == Kind.CHARGER ? tile.finishesAt : now + STEP_TICKS);
                }
            }
        }

        MachineTile[] outlets(MachineTile source) {
            boolean fromTank = source.kind == Kind.TANK;
            visited.add(source);
            for (ForgeDirection face : FACES) {
                MachineTile next = adjacent(source, face);
                if (next != null && next.kind == Kind.PIPE && (!fromTank || next.release) && visited.add(next)) {
                    search.addLast(next);
                }
            }
            while (!search.isEmpty() && visited.size() < ROUTE_LIMIT) {
                MachineTile pipe = search.removeFirst();
                for (ForgeDirection face : FACES) {
                    MachineTile next = adjacent(pipe, face);
                    if (next == null) continue;
                    if (next.kind == Kind.PIPE && visited.add(next)) search.addLast(next);
                    else if (next.kind == Kind.CHARGER && visited.add(next)) chargers.add(next);
                    else if (!fromTank && !pipe.release && next.kind == Kind.TANK && visited.add(next)) storage.add(next);
                }
            }
            // Prioritize machines over surplus storage; both preserve breadth-first order.
            chargers.addAll(storage);
            MachineTile[] result = chargers.isEmpty() ? EMPTY : chargers.toArray(new MachineTile[chargers.size()]);
            search.clear();
            visited.clear();
            chargers.clear();
            storage.clear();
            return result;
        }

        private MachineTile adjacent(MachineTile tile, ForgeDirection face) {
            return machine(world, tile.xCoord + face.offsetX, tile.yCoord + face.offsetY, tile.zCoord + face.offsetZ);
        }
    }

    public static final class SteamEvents {
        @SubscribeEvent
        public void tick(TickEvent.WorldTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
            SteamWork work = WORK.get(event.world);
            if (work != null) work.tick(event.world.getTotalWorldTime());
        }

        @SubscribeEvent
        public void unload(WorldEvent.Unload event) {
            if (!event.world.isRemote) WORK.remove(event.world);
        }
    }
}
