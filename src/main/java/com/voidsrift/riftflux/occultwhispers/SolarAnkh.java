package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

final class SolarAnkh extends Item {
    private static final int[] AXES = {-1, 0, 1, 0, 0, -1, 0, 1};
    private final BaphometStatue circles;
    private final Item dullGem;

    private SolarAnkh(BaphometStatue circles, Item dullGem) {
        this.circles = circles;
        this.dullGem = dullGem;
        setUnlocalizedName("riftflux.occultwhispers.solar_ankh");
        setTextureName("riftflux:occultwhispers/raankh");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
        setFull3D();
    }

    static void register(BaphometStatue circles, Item gem) {
        Item ankh = new SolarAnkh(circles, gem);
        GameRegistry.registerItem(ankh, "occultwhispers_solar_ankh");
        GameRegistry.addRecipe(new ItemStack(ankh), " G ", "GEG", " G ", 'G', Items.gold_ingot, 'E', gem);
        OccultEntityRegistry.registerModEntity(OccultSolarDecoy.class, "occultwhispers.solar_decoy",
                riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultSolarLure.class, "occultwhispers.solar_lure",
                riftflux.instance, 64, 20, false);
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || "amun_ra".equals(OccultWhispersPlayerData.get(player).cult)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        if (world.isRemote || getMaxItemUseDuration(stack) - remaining < 5) return;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"amun_ra".equals(data.cult) || data.faith < 50 || !player.inventory.hasItem(Items.gold_ingot)) return;
        EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 2);
        if (!(target instanceof EntityVillager)) return;
        EntityVillager villager = (EntityVillager) target;
        if (villager.isChild() || villager.isTrading()) return;
        OccultSolarDecoy decoy = new OccultSolarDecoy(world, player, villager);
        decoy.setLocationAndAngles(villager.posX, villager.boundingBox.minY, villager.posZ, villager.rotationYaw, 0);
        if (world.spawnEntityInWorld(decoy)) {
            villager.setDead();
            spend(player, data, Items.gold_ingot, 4, 0);
            CultStatue.tell(player, "amun_ra.hired_decoy");
        }
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return false;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"amun_ra".equals(data.cult)) return false;
        Block focus = world.getBlock(x, y, z);
        if (focus instanceof AmunRaStatue) {
            return summonDecoys(stack, player, (WorldServer) world, data, x, y, z);
        }
        if (focus == OccultSatanism.blackCandle()) {
            return castFear(stack, player, (WorldServer) world, data, x, y, z, side);
        }
        if (side == 1 && focus.getMaterial() == Material.sand && player.inventory.hasItem(Items.rotten_flesh)) {
            if (data.faith >= 100 && data.hasMana(player, 5) && world.isAirBlock(x, y + 1, z)) {
                if (VeleTome.swarm(world, player, x + 0.5, y + 1, z + 0.5, null) != null) {
                    spend(player, data, Items.rotten_flesh, 2, 5);
                }
            }
            return true;
        }
        if (side == 1 && player.isSneaking() && player.inventory.hasItem(dullGem)) {
            if (data.faith >= 370 && data.hasMana(player, 10) && world.isAirBlock(x, y + 1, z)) {
                OccultSolarLure lure = new OccultSolarLure(world);
                lure.setPosition(x + 0.5, y + 1.2, z + 0.5);
                if (world.spawnEntityInWorld(lure)) spend(player, data, dullGem, 6, 10);
            }
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private boolean castFear(ItemStack stack, EntityPlayer player, WorldServer world, OccultWhispersPlayerData data,
            int x, int y, int z, int side) {
        if (data.faith < 240 || !data.hasMana(player, 15) || !player.inventory.hasItem(Items.fermented_spider_eye)) return true;
        int skullX = x, skullZ = z;
        for (int i = 0; i < AXES.length; i += 2) {
            int nx = x + AXES[i], nz = z + AXES[i + 1];
            if (BaphometStatue.isLoadedBlock(world, nx, y, nz, Blocks.skull)) {
                skullX = nx;
                skullZ = nz;
                break;
            }
        }
        if (skullX == x && skullZ == z || !mayBreak(world, player, x, y, z, OccultSatanism.blackCandle(), stack, side)
                || !mayBreak(world, player, skullX, y, skullZ, Blocks.skull, stack, side)) return true;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - 10, y - 4, z - 10, x + 11, y + 6, z + 11);
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, area);
        int duration = 100 + Math.min(160, data.faith / 10);
        for (EntityLivingBase target : targets) {
            if (!OccultElementalField.eligible(player, target) || target instanceof OccultDemon) continue;
            double dx = target.posX - x - 0.5, dz = target.posZ - z - 0.5;
            double square = dx * dx + dz * dz;
            if (square > 100) continue;
            double speed = 0.9 / Math.sqrt(Math.max(0.1, square));
            target.addVelocity(dx * speed, 0.23, dz * speed);
            target.addPotionEffect(new PotionEffect(Potion.weakness.id, duration, 1));
            if (target instanceof EntityPlayer) target.addPotionEffect(new PotionEffect(Potion.blindness.id, duration, 0));
        }
        world.setBlockToAir(x, y, z);
        world.setBlockToAir(skullX, y, skullZ);
        spend(player, data, Items.fermented_spider_eye, 3, 15);
        world.func_147487_a("largesmoke", x + 0.5, y + 0.5, z + 0.5, 32, 2, 0.4, 2, 0.04);
        return true;
    }

    private boolean summonDecoys(ItemStack stack, EntityPlayer player, WorldServer world, OccultWhispersPlayerData data,
            int x, int y, int z) {
        if (data.faith < 160 || !data.hasMana(player, 10) || !circles.hasKnife(player)) return true;
        for (int i = 0; i < AXES.length; i += 2) {
            if (!BaphometStatue.isLoadedBlock(world, x + AXES[i], y, z + AXES[i + 1], OccultSatanism.blackCandle())) return true;
        }
        WorldServer destination = world;
        int bx = x, by = y + 1, bz = z;
        if (BaphometStatue.isLoadedBlock(world, x + 2, y, z, Blocks.chest)
                && BaphometStatue.isLoadedBlock(world, x - 2, y, z, OccultMunich.redCandle)
                && circles.hasMarks(world, x, y, z)) {
            TileEntity tile = world.getTileEntity(x + 2, y, z);
            ItemStack link = tile instanceof TileEntityChest ? ((TileEntityChest) tile).getStackInSlot(13) : null;
            NBTTagCompound bound = link != null && link.getItem() instanceof WaystoneParchment ? link.getTagCompound() : null;
            if (bound == null || !bound.hasKey("PosD", 3) || !bound.hasKey("PosX", 3)
                    || !bound.hasKey("PosY", 3) || !bound.hasKey("PosZ", 3)) return true;
            destination = DimensionManager.getWorld(bound.getInteger("PosD"));
            bx = bound.getInteger("PosX");
            by = bound.getInteger("PosY") + 1;
            bz = bound.getInteger("PosZ");
        }
        if (destination == null || !clear(destination, bx, by, bz) || !clear(destination, bx, by, bz + 1)) return true;
        OccultSolarDecoy first = new OccultSolarDecoy(destination, player, null);
        OccultSolarDecoy second = new OccultSolarDecoy(destination, player, null);
        first.setPosition(bx + 0.5, by, bz + 0.5);
        second.setPosition(bx + 0.5, by, bz + 1.5);
        if (destination.spawnEntityInWorld(first) && destination.spawnEntityInWorld(second)) {
            CultStatue.consume(player, stack, 1);
            spend(player, data, null, 6, 10);
            destination.playSoundAtEntity(first, "mob.wither.spawn", 0.7F, 0.8F);
        } else {
            first.setDead();
            second.setDead();
        }
        return true;
    }

    private static boolean clear(World world, int x, int y, int z) {
        return world.blockExists(x, y, z) && world.isAirBlock(x, y, z) && world.isAirBlock(x, y + 1, z);
    }

    private static boolean mayBreak(World world, EntityPlayer player, int x, int y, int z, Block expected, ItemStack held, int side) {
        return world.canMineBlock(player, x, y, z) && player.canPlayerEdit(x, y, z, side, held)
                && !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, expected,
                        world.getBlockMetadata(x, y, z), player)) && world.getBlock(x, y, z) == expected;
    }

    private static void spend(EntityPlayer player, OccultWhispersPlayerData data, Item offering, int faith, int mana) {
        if (offering != null && !player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(offering);
        if (mana > 0) data.spendMana(player, mana);
        data.faith -= faith;
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.solar_ankh"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.solar_ankh.decoys"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.solar_ankh.fear"));
    }
}
