package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

public final class OccultMunich {
    private static final String[] FIRST_NAMES = {"Abigor", "Acleror", "Churibal", "Uvall"};
    private static final String[] SECOND_NAMES = {"Berith", "Orvich", "Amduscias", "Naphula"};
    private static final String[] DIR_LOOT = {ChestGenHooks.VILLAGE_BLACKSMITH, ChestGenHooks.STRONGHOLD_LIBRARY,
            ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.PYRAMID_DESERT_CHEST, ChestGenHooks.PYRAMID_JUNGLE_CHEST,
            ChestGenHooks.MINESHAFT_CORRIDOR};
    static Block manual;
    static Block restoredBook;
    static Block redCandle;
    static Item graveDirt;
    static Item restored;

    private OccultMunich() {}

    static void register(Block whiteCandle, Item wax) {
        redCandle = OccultModelBlock.candle("red");
        GameRegistry.registerBlock(redCandle, "occultwhispers_red_candle");
        GameRegistry.addShapelessRecipe(new ItemStack(redCandle, 2), Items.string, wax, Items.redstone);

        manual = new BookBlock(false);
        restoredBook = new BookBlock(true);
        GameRegistry.registerBlock(manual, ManualItem.class, "occultwhispers_munich_manual");
        GameRegistry.registerBlock(restoredBook, null, "occultwhispers_munich_restored_book");
        GameRegistry.registerTileEntity(BookTile.class, "riftflux.occultwhispers.munich_book");
        restored = new RestoredManual();
        GameRegistry.registerItem(restored, "occultwhispers_munich_restored");
        graveDirt = new GraveDirt(whiteCandle);
        GameRegistry.registerItem(graveDirt, "occultwhispers_grave_dirt");
        for (int i = 0; i < DIR_LOOT.length; i++) {
            ChestGenHooks.addItem(DIR_LOOT[i], new net.minecraft.util.WeightedRandomChestContent(
                    new ItemStack(graveDirt), 1, i < 2 ? 2 : (i == 5 ? 4 : 3), i < 2 || i == 5 ? 80 : 87));
        }
        OccultEntityRegistry.registerModEntity(OccultHellDuke.class, "occultwhispers.hell_duke",
                riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultShadowOrb.class, "occultwhispers.shadow_orb",
                riftflux.instance, 64, 5, true);
    }

    @SideOnly(Side.CLIENT)
    static void registerClient() {
        cpw.mods.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(BookTile.class,
                new com.voidsrift.riftflux.occultwhispers.client.RenderMunichBook(restoredBook));
    }

    public static final class BookTile extends TileEntity {
        @Override public boolean canUpdate() { return false; }
    }

    private static final class BookBlock extends BlockContainer {
        private final boolean opened;

        BookBlock(boolean opened) {
            super(Material.wood);
            this.opened = opened;
            setBlockName("riftflux.occultwhispers." + (opened ? "munich_restored" : "munich_manual"));
            setBlockTextureName("bookshelf");
            setBlockBounds(0.0625F, 0, 0.0625F, 0.9375F, 0.5F, 0.9375F);
            setHardness(0.5F);
            setStepSound(soundTypeWood);
            if (!opened) setCreativeTab(CreativeTabs.tabDecorations);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getRenderType() { return -1; }
        @Override public TileEntity createNewTileEntity(World world, int metadata) { return new BookTile(); }

        @Override @SideOnly(Side.CLIENT)
        public String getItemIconName() {
            return opened ? "riftflux:occultwhispers/munich_restored" : "riftflux:occultwhispers/munich_manual";
        }

        @Override
        public Item getItemDropped(int meta, java.util.Random random, int fortune) {
            return opened ? restored : Item.getItemFromBlock(this);
        }

        @Override
        public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
            world.setBlockMetadataWithNotify(x, y, z, MathHelper.floor_double(placer.rotationYaw / 90.0F + 0.5F) & 3, 2);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                int side, float hitX, float hitY, float hitZ) {
            ItemStack held = player.getHeldItem();
            if (opened && OccultSatanism.offerFragment(world, player, held, x, y, z)) return true;
            if (opened && OccultMunichMagic.offer(world, player, held, x, y, z)) return true;
            if (held != null && held.getItem() == graveDirt) {
                return false;
            }
            if (world.isRemote) {
                openManual(opened);
            }
            return true;
        }
    }

    @SideOnly(Side.CLIENT)
    private static void openManual(boolean restored) {
        net.minecraft.client.Minecraft.getMinecraft().displayGuiScreen(
                new com.voidsrift.riftflux.occultwhispers.client.GuiMunichBook(restored));
    }

    public static final class ManualItem extends ItemBlock {
        public ManualItem(Block block) {
            super(block);
            setMaxStackSize(1);
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.munich_manual"));
        }
    }

    private static final class GraveDirt extends Item {
        private final Block candle;

        GraveDirt(Block candle) {
            this.candle = candle;
            setUnlocalizedName("riftflux.occultwhispers.grave_dirt");
            setTextureName("riftflux:occultwhispers/gravedirt");
            setCreativeTab(CreativeTabs.tabMaterials);
        }

        @Override
        public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                int side, float hitX, float hitY, float hitZ) {
            return !world.isRemote && OccultSamhain.tryStart(world, x, y, z, side, player, stack);
        }

        @Override
        public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                int side, float hitX, float hitY, float hitZ) {
            if (world.getBlock(x, y, z) != manual) return false;
            if (world.isRemote) return true;
            int[] candles = OccultSatanism.CANDLES;
            for (int i = 0; i < candles.length; i += 2) {
                if (!BaphometStatue.isLoadedBlock(world, x + candles[i], y, z + candles[i + 1], candle)) {
                    CultStatue.tell(player, "munich.candles");
                    return true;
                }
            }
            if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
                CultStatue.tell(player, "munich.peaceful");
                return true;
            }
            if (!player.canPlayerEdit(x, y, z, side, stack) || !world.canMineBlock(player, x, y, z)
                    || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, manual,
                            world.getBlockMetadata(x, y, z), player)) || world.getBlock(x, y, z) != manual) {
                return true;
            }
            int dx = 4, dz = 0;
            if (!hasRoom(world, x + dx, y, z) || !hasRoom(world, x - dx, y, z)) {
                dx = 0;
                dz = 4;
                if (!hasRoom(world, x, y, z + dz) || !hasRoom(world, x, y, z - dz)) {
                    CultStatue.tell(player, "munich.no_room");
                    return true;
                }
            }
            OccultHellDuke first = summon(world, x + dx, y, z + dz, FIRST_NAMES);
            OccultHellDuke second = summon(world, x - dx, y, z - dz, SECOND_NAMES);
            if (world.rand.nextBoolean()) first.carriesBook = true;
            else second.carriesBook = true;
            if (!world.spawnEntityInWorld(first) || !world.spawnEntityInWorld(second)
                    || !world.setBlockToAir(x, y, z)) {
                first.setDead();
                second.setDead();
                CultStatue.tell(player, "munich.no_room");
                return true;
            }
            CultStatue.consume(player, stack, 1);
            CultStatue.tell(player, "munich.summoned", first.getCustomNameTag(), second.getCustomNameTag());
            world.playSoundAtEntity(first, "mob.wither.spawn", 1.0F, 0.6F);
            return true;
        }

        private static boolean hasRoom(World world, int x, int y, int z) {
            if (!world.checkChunksExist(x - 1, y - 1, z - 1, x + 1, y + 4, z + 1)
                    || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
                return false;
            }
            for (int dy = 0; dy < 4; dy++) {
                if (!world.isAirBlock(x, y + dy, z)) return false;
            }
            return true;
        }

        private static OccultHellDuke summon(World world, int x, int y, int z, String[] names) {
            OccultHellDuke duke = new OccultHellDuke(world);
            duke.setLocationAndAngles(x + 0.5, y, z + 0.5, 90.0F, 0.0F);
            duke.setCustomNameTag(names[world.rand.nextInt(names.length)]);
            return duke;
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.grave_dirt"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.grave_dirt.candles"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.grave_dirt.samhain"));
        }
    }

    private static final class RestoredManual extends Item {
        RestoredManual() {
            setUnlocalizedName("riftflux.occultwhispers.munich_restored");
            setTextureName("riftflux:occultwhispers/munich_restored");
            setMaxStackSize(1);
            setCreativeTab(CreativeTabs.tabTools);
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            int requiredTaint = player.isSneaking() ? 100 : 120;
            if (world.isRemote || OccultWhispersPlayerData.get(player).soulTaint() >= requiredTaint) {
                player.setItemInUse(stack, getMaxItemUseDuration(stack));
            } else {
                CultStatue.tell(player, "munich.taint", requiredTaint);
            }
            return stack;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            if (!(player instanceof EntityPlayerMP)) return;
            boolean aura = player.isSneaking();
            int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
            // A pulse every ten ticks matches vanilla hurt resistance, with the same Mana rate as 3.6.
            if (elapsed % (aura ? 10 : 40) != 0) return;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            int taint = data.soulTaint();
            int manaUnits = aura ? 40 : 120;
            if (taint < (aura ? 100 : 120) || !data.hasManaUnits(player, manaUnits)) {
                player.stopUsingItem();
                return;
            }
            WorldServer world = (WorldServer) player.worldObj;
            if (aura) {
                double range = Math.min(16, 7.0 + taint * 0.005);
                pulse(world, player, player, player.posX, player.boundingBox.minY, player.posZ,
                        range, Math.min(10, taint * 0.005F));
                data.spendManaUnits(player, manaUnits);
            } else {
                OccultShadowOrb orb = new OccultShadowOrb(world, (EntityPlayerMP) player, Math.min(20, taint * 0.01F));
                if (world.spawnEntityInWorld(orb)) data.spendManaUnits(player, manaUnits);
            }
        }

        @Override
        public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                int side, float hitX, float hitY, float hitZ) {
            if (!player.isSneaking() || side != 1 || !world.isAirBlock(x, y + 1, z)
                    || !World.doesBlockHaveSolidTopSurface(world, x, y, z)) return false;
            if (!world.isRemote && player.canPlayerEdit(x, y + 1, z, side, stack)
                    && world.canMineBlock(player, x, y + 1, z)) {
                BlockSnapshot snapshot = new BlockSnapshot(world, x, y + 1, z, Blocks.air, 0);
                if (!MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(snapshot, world.getBlock(x, y, z), player))
                        && world.isAirBlock(x, y + 1, z) && world.setBlock(x, y + 1, z, restoredBook)) {
                    restoredBook.onBlockPlacedBy(world, x, y + 1, z, player, stack);
                    CultStatue.consume(player, stack, 1);
                }
            }
            return true;
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.munich_restored"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.munich_restored.aura"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.munich_restored.place"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.munich_restored.study"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.munich_restored.challenge"));
        }
    }

    @SuppressWarnings("unchecked")
    static void pulse(WorldServer world, Entity source, EntityPlayer owner, double x, double y, double z,
            double radius, float damage) {
        AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius,
                x + radius, y + radius, z + radius);
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, bounds);
        DamageSource shadow = null;
        double radiusSquared = radius * radius;
        for (EntityLivingBase target : targets) {
            if (target == owner || target instanceof OccultDemon || !target.isEntityAlive()
                    || target.getDistanceSq(x, y, z) > radiusSquared) continue;
            if (shadow == null) shadow = DamageSource.causeIndirectMagicDamage(source, owner);
            float amount = target instanceof EntityPlayer && "lord".equals(
                    OccultWhispersPlayerData.get((EntityPlayer) target).cult) ? damage * 1.5F : damage;
            if (target.attackEntityFrom(shadow, amount) && world.rand.nextInt(8) == 4) {
                target.setFire(Math.max(1, (int) (damage * 5.0F)));
            }
        }
        world.func_147487_a("largesmoke", x, y + 1, z, 10, radius * 0.2, 0.5, radius * 0.2, 0.025);
    }
}
