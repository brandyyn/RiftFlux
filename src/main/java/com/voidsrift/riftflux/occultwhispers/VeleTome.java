package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

final class VeleTome extends Item {
    private static final String NS = "riftflux.occultwhispers.";
    private static final int[] OFFSETS = {-4, 0, 0, -4, 4, 0, 0, 4, -3, -3, 3, 3, -3, 3, 3, -3};
    private static final int MAX_PLANTS = 4;
    private static final int RECHARGE = 40;
    private static Block wickerman;

    private VeleTome() {
        setUnlocalizedName(NS + "vele_tome");
        setTextureName("riftflux:occultwhispers/gaiabook");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
        setMaxDamage(800);
    }

    static void register() {
        Item book = new VeleTome();
        GameRegistry.registerItem(book, "occultwhispers_vele_tome");
        OccultWhispersContent.addLoot(ChestGenHooks.STRONGHOLD_LIBRARY, new ItemStack(book), 15);
        OccultWhispersContent.addLoot(ChestGenHooks.PYRAMID_DESERT_CHEST, new ItemStack(book), 25);
        OccultWhispersContent.addLoot(ChestGenHooks.PYRAMID_JUNGLE_CHEST, new ItemStack(book), 25);
        OccultWhispersContent.addLoot(ChestGenHooks.BONUS_CHEST, new ItemStack(book), 10);
        OccultWhispersContent.addLoot(ChestGenHooks.MINESHAFT_CORRIDOR, new ItemStack(book), 10);
        Item seferRaziel = new Item() {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip." + NS + "sefer_raziel"));
            }
        }.setUnlocalizedName(NS + "sefer_raziel").setTextureName("riftflux:occultwhispers/sefer_raziel")
                .setCreativeTab(CreativeTabs.tabMisc).setMaxStackSize(1);
        GameRegistry.registerItem(seferRaziel, "occultwhispers_sefer_raziel");
        wickerman = new Wickerman();
        GameRegistry.registerBlock(wickerman, null, "occultwhispers_wickerman");
        OccultEntityRegistry.registerModEntity(OccultGnatSwarm.class, "occultwhispers.gnat_swarm",
                riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(OccultFaePlant.class, "occultwhispers.fae_plant",
                riftflux.instance, 64, 20, false);
    }

    static void aimAtTarget(EntityPlayer player, ItemStack book, OccultWhispersPlayerData data) {
        if (!data.hasMana(player, 15)) return;
        World world = player.worldObj;
        EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 20);
        if (target == null || target instanceof OccultGnatSwarm || !OccultElementalField.eligible(player, target)) return;
        OccultGnatSwarm swarm = swarm(world, player, target.posX, target.posY + 0.5, target.posZ, target);
        if (swarm != null) {
            data.spendMana(player, 15);
            used(book, world, player, data);
        }
    }

    static OccultGnatSwarm swarm(World world, EntityPlayer player, double x, double y, double z, EntityLivingBase target) {
        OccultGnatSwarm swarm = new OccultGnatSwarm(world, player, 240);
        swarm.setPosition(x, y, z);
        swarm.setAttackTarget(target);
        return world.spawnEntityInWorld(swarm) ? swarm : null;
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || OccultWhispersPlayerData.get(player).knowledge >= 110) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
        if (player.worldObj.isRemote || elapsed % 20 != 0) return;
        World world = player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        long now = world.getTotalWorldTime();
        if (data.knowledge < 110 || !data.hasMana(player, 20) || charges(stack, now) == 0) return;
        int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY);
        int z = MathHelper.floor_double(player.posZ);
        int start = world.rand.nextInt(8);
        for (int i = 0; i < 8; i++) {
            int at = ((start + i) & 7) * 2;
            int bx = x + OFFSETS[at], bz = z + OFFSETS[at + 1];
            if (!world.blockExists(bx, y, bz) || !world.isAirBlock(bx, y, bz)
                    || !World.doesBlockHaveSolidTopSurface(world, bx, y - 1, bz)) continue;
            OccultFaePlant plant = new OccultFaePlant(world, player);
            plant.setPosition(bx + 0.5, y, bz + 0.5);
            if (world.spawnEntityInWorld(plant)) {
                if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
                NBTTagCompound tag = stack.getTagCompound();
                tag.setLong("PlantsFullAt", Math.max(now, tag.getLong("PlantsFullAt")) + RECHARGE);
                data.spendMana(player, 20);
                used(stack, world, player, data);
            }
            return;
        }
    }

    private static int charges(ItemStack book, long now) {
        NBTTagCompound tag = book.getTagCompound();
        long missing = tag == null ? 0 : Math.max(0, tag.getLong("PlantsFullAt") - now);
        if (missing >= MAX_PLANTS * RECHARGE) return 0;
        return MAX_PLANTS - (int) ((missing + RECHARGE - 1) / RECHARGE);
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote || world.getBlock(x, y, z) != Blocks.wool) return false;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (data.knowledge < 37 || !data.hasMana(player, 60)) return false;
        int dx = 1, dz = 0;
        if (!BaphometStatue.isLoadedBlock(world, x - 1, y, z, Blocks.fence)
                || !BaphometStatue.isLoadedBlock(world, x + 1, y, z, Blocks.fence)) {
            dx = 0;
            dz = 1;
        }
        if (!mayRemove(world, player, stack, x, y, z, Blocks.wool)
                || !mayRemove(world, player, stack, x, y - 1, z, Blocks.fence)
                || !mayRemove(world, player, stack, x, y + 1, z, Blocks.hay_block)
                || !mayRemove(world, player, stack, x - dx, y, z - dz, Blocks.fence)
                || !mayRemove(world, player, stack, x + dx, y, z + dz, Blocks.fence)) return false;
        if (!world.setBlock(x, y - 1, z, wickerman)) return false;
        world.setBlockToAir(x, y, z);
        world.setBlockToAir(x, y + 1, z);
        world.setBlockToAir(x - dx, y, z - dz);
        world.setBlockToAir(x + dx, y, z + dz);
        data.spendMana(player, 60);
        used(stack, world, player, data);
        return true;
    }

    private static boolean mayRemove(World world, EntityPlayer player, ItemStack held, int x, int y, int z, Block block) {
        return BaphometStatue.isLoadedBlock(world, x, y, z, block) && world.canMineBlock(player, x, y, z)
                && player.canPlayerEdit(x, y, z, 1, held)
                && !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, block,
                        world.getBlockMetadata(x, y, z), player)) && world.getBlock(x, y, z) == block;
    }

    private static void used(ItemStack book, World world, EntityPlayer player, OccultWhispersPlayerData data) {
        book.damageItem(1, player);
        if (world.rand.nextInt(16) == 0) data.changeSoulTaint(player, 1);
        world.playSoundAtEntity(player, "random.fizz", 0.65F, 1.05F);
    }

    @Override @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) { return true; }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip." + NS + "vele_tome"));
        lines.add(StatCollector.translateToLocal("tooltip." + NS + "vele_tome.wickerman"));
    }

    private static final class Wickerman extends OccultModelBlock {
        Wickerman() {
            super(Material.wood);
            setHardness(4);
            setBlockName(NS + "wickerman");
            setBlockTextureName("riftflux:occultwhispers/wickerman");
            setBlockBounds(0.18F, 0, 0.18F, 0.82F, 1, 0.82F);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int quantityDropped(Random random) { return 0; }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            if (!world.isRemote) world.scheduleBlockUpdate(x, y, z, this, 1 + Math.floorMod(x + z, 12));
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote) return;
            // Visit one column strip at a time; a full sweep retains the nine-second cycle.
            int bx = x + (int) Math.floorMod(world.getTotalWorldTime() / 12L + x + z, 15L) - 7;
            for (int bz = z - 7; bz <= z + 7; bz++) {
                if (!world.blockExists(bx, y, bz)) continue;
                for (int by = Math.max(1, y - 6); by <= Math.min(world.getActualHeight() - 1, y + 7); by++) {
                    Block block = world.getBlock(bx, by, bz);
                    if (block instanceof BlockCrops || block instanceof BlockSapling) block.updateTick(world, bx, by, bz, random);
                }
            }
            world.scheduleBlockUpdate(x, y, z, this, 12);
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
            if (!super.removedByPlayer(world, player, x, y, z, willHarvest)) return false;
            if (!world.isRemote) {
                List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                        AxisAlignedBB.getBoundingBox(x - 8, y - 8, z - 8, x + 9, y + 9, z + 9));
                for (EntityLivingBase target : targets) {
                    if (!OccultElementalField.eligible(player, target) || target.getDistanceSq(x + 0.5, y, z + 0.5) > 81) continue;
                    if (target.isWet()) target.addPotionEffect(new PotionEffect(Potion.wither.id, 220, 2));
                    else if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), 6)) {
                        target.addVelocity(0, 0.6, 0);
                    }
                }
                ((WorldServer) world).func_147487_a("largesmoke", x + 0.5, y + 0.55, z + 0.5, 40, 2, 0.8, 2, 0.05);
            }
            return true;
        }
    }
}
