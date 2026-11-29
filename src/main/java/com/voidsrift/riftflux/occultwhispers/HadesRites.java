package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

public final class HadesRites {
    static final int[] CROSS = {-1, 0, 1, 0, 0, -1, 0, 1};
    static final int[] OUTER_SKULLS = {-2, 0, 2, 0, 0, -2, 0, 2, -1, -1, -1, 1, 1, -1, 1, 1};
    static Item soulCharm;
    private static Block bonePile;

    private HadesRites() {}

    static void register() {
        soulCharm = new Item() {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.voodoo_soul_charm"));
            }
        }.setUnlocalizedName("riftflux.occultwhispers.voodoo_soul_charm")
                .setTextureName("riftflux:occultwhispers/voodoo_soul_charm").setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(soulCharm, "occultwhispers_voodoo_soul_charm");
        GameRegistry.addShapelessRecipe(new ItemStack(soulCharm), Items.milk_bucket, Items.potionitem, Items.wheat);
        bonePile = new BonePile();
        GameRegistry.registerBlock(bonePile, null, "occultwhispers_bone_pile");
        GameRegistry.registerTileEntity(Core.class, "riftflux.occultwhispers.bone_pile_core");
        OccultEntityRegistry.registerModEntity(OccultGhost.class, "occultwhispers.vengeful_ghost",
                riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultGhostGate.class, "occultwhispers.ghost_gate",
                riftflux.instance, 64, 20, false);
    }

    static boolean useOn(World world, EntityPlayerMP player, BaphometStatue circles, int x, int y, int z, int side) {
        Block clicked = world.getBlock(x, y, z);
        if (clicked != Blocks.skull && clicked != Blocks.obsidian && clicked != Blocks.stone && clicked != bonePile) return false;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"hades".equals(data.cult) || !HadesCrook.canInvoke(world, player)) return false;
        if (clicked == bonePile) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (!(tile instanceof Core)) return false;
            Core core = (Core) tile;
            if (!player.getUniqueID().equals(core.owner)) {
                CultStatue.tell(player, "hades.core_owner");
            } else if (data.faith >= 200) {
                core.active = !core.active;
                core.markDirty();
                if (core.active) world.scheduleBlockUpdate(x, y, z, bonePile, 600);
                CultStatue.tell(player, core.active ? "hades.core_on" : "hades.core_off");
            }
            return true;
        }
        if (clicked == Blocks.skull && data.faith >= 140 && data.hasMana(player, 5)
                && player.inventory.hasItem(Items.nether_wart)) {
            TileEntity skull = world.getTileEntity(x, y, z);
            if (!(skull instanceof TileEntitySkull)) return false;
            int type = ((TileEntitySkull) skull).func_145904_a();
            if (type != 0 && type != 2) return false;
            if (!world.isAirBlock(x, y + 1, z) || !world.isAirBlock(x, y + 2, z)) return true;
            OccultRaisedDead servant = new OccultRaisedDead(world, player, type == 0);
            servant.setPosition(x + 0.5, y + 1, z + 0.5);
            if (world.spawnEntityInWorld(servant)) {
                data.spendMana(player, 5);
                data.faith -= 2;
                if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(Items.nether_wart);
                world.playSoundAtEntity(servant, "mob.zombie.say", 0.9F, 0.5F);
            }
            return true;
        }
        if (clicked == Blocks.obsidian && data.faith >= 200 && data.hasMana(player, 10)
                && player.inventory.hasItem(soulCharm) && player.inventory.hasItem(Items.nether_wart)
                && matches(world, x, y, z, Blocks.skull, CROSS)
                && BaphometStatue.isLoadedBlock(world, x, y + 1, z, Blocks.skull)
                && circles.hasTinyMarks(world, x, y, z) && soulFoundation(world, x, y, z)) {
            OccultGhost spirit = OccultGhost.bound(world, player, 0, 5);
            spirit.setPosition(x + 0.5, y + 2, z + 0.5);
            if (world.getCollidingBoundingBoxes(spirit, spirit.boundingBox).isEmpty() && world.spawnEntityInWorld(spirit)) {
                spendOffering(player, soulCharm, Items.nether_wart);
                data.faith -= 4;
                data.spendMana(player, 10);
                world.playSoundAtEntity(spirit, "random.fizz", 0.8F, 0.6F);
            }
            return true;
        }
        if (clicked == Blocks.stone && data.faith >= 260 && data.hasMana(player, 20)
                && BaphometStatue.isLoadedBlock(world, x, y + 1, z, Blocks.skull)
                && OccultSatanism.hasBlackCandles(world, x, y, z)) {
            if (!mayReplace(world, player, x, y, z, side, Blocks.stone)
                    || !mayReplace(world, player, x, y + 1, z, side, Blocks.skull)
                    || !world.setBlock(x, y, z, bonePile)) return true;
            if (!world.setBlockToAir(x, y + 1, z)) {
                world.setBlock(x, y, z, Blocks.stone);
                return true;
            }
            Core core = (Core) world.getTileEntity(x, y, z);
            core.owner = player.getUniqueID();
            core.markDirty();
            data.faith -= 30;
            data.spendMana(player, 20);
            CultStatue.tell(player, "hades.core_created");
            return true;
        }
        return false;
    }

    private static boolean soulFoundation(World world, int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if ((dx != 0 || dz != 0) && !BaphometStatue.isLoadedBlock(world, x + dx, y - 1, z + dz, Blocks.soul_sand)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean mayReplace(World world, EntityPlayer player, int x, int y, int z, int side, Block block) {
        return world.canMineBlock(player, x, y, z) && player.canPlayerEdit(x, y, z, side, player.getHeldItem())
                && !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, block,
                        world.getBlockMetadata(x, y, z), player)) && world.getBlock(x, y, z) == block;
    }

    static boolean canOpenGate(EntityPlayer player, OccultWhispersPlayerData data) {
        return "hades".equals(data.cult) && data.faith >= 430 && data.hasMana(player, 20)
                && player.inventory.hasItem(soulCharm) && player.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
    }

    static void openGate(EntityPlayerMP player, OccultWhispersPlayerData data) {
        World world = player.worldObj;
        int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY);
        int z = MathHelper.floor_double(player.posZ);
        if (!world.isAirBlock(x, y, z) || !world.isAirBlock(x, y + 1, z)) return;
        OccultGhostGate gate = new OccultGhostGate(world, data.faith);
        gate.setPosition(x + 0.5, y, z + 0.5);
        if (world.spawnEntityInWorld(gate)) {
            spendOffering(player, soulCharm, null);
            data.faith -= 10;
            data.spendMana(player, 20);
            world.playSoundAtEntity(player, "mob.enderdragon.growl", 0.9F, 0.7F);
        }
    }

    private static void spendOffering(EntityPlayer player, Item charm, Item other) {
        if (!player.capabilities.isCreativeMode) {
            player.inventory.consumeInventoryItem(charm);
            if (other != null) player.inventory.consumeInventoryItem(other);
            OccultSteam.give(player, new ItemStack(Items.glass_bottle));
        }
    }

    @SuppressWarnings("unchecked")
    static void invokePrayer(EntityPlayerMP player, OccultWhispersPlayerData data) {
        if (data.faith < 100 || !data.hasMana(player, 3)) {
            CultStatue.tell(player, "hades.prayer_requirements");
            return;
        }
        WorldServer world = (WorldServer) player.worldObj;
        EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 30);
        if (player.isSneaking()) {
            if (target == null || !target.isEntityUndead() || target.getMaxHealth() >= 50 || target instanceof OccultGhost) return;
            OccultGhost freed = OccultGhost.bound(world, player, Math.min(1000, 400 + data.faith * 3L / 5),
                    Math.min(18, 3 + data.faith * 0.015F));
            freed.setPosition(target.posX, target.posY + 1, target.posZ);
            if (!world.spawnEntityInWorld(freed)) return;
            target.setDead();
            data.spendMana(player, 3);
            world.func_147487_a("witchMagic", freed.posX, freed.posY, freed.posZ, 24, 0.4, 0.4, 0.4, 0.05);
            return;
        }
        MovingObjectPosition block = target == null ? ChthonicKnife.lookedAtBlock(world, player, 30, true) : null;
        if (target == null && block == null) return;
        if (target instanceof EntityPlayer && !player.canAttackPlayer((EntityPlayer) target)) return;
        double x = target != null ? target.posX : block.blockX + 0.5;
        double y = target != null ? target.posY : block.blockY + 1;
        double z = target != null ? target.posZ : block.blockZ + 0.5;
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - 30, y - 12, z - 30, x + 30, y + 12, z + 30);
        List<EntityTameable> servants = world.getEntitiesWithinAABB(EntityTameable.class, area);
        boolean changed = false;
        for (EntityTameable servant : servants) {
            if (servant == target || servant.isSitting() || !servant.func_152114_e(player)
                    || servant.getDistanceSq(x, y, z) > 900) continue;
            if (target != null) {
                servant.setAttackTarget(target);
                changed = true;
            } else {
                changed |= servant.getNavigator().tryMoveToXYZ(x, y, z, 1);
            }
        }
        if (changed) {
            data.spendMana(player, 3);
            world.func_147487_a("largesmoke", x, y + 0.4, z, 24, 0.6, 0.4, 0.6, 0.04);
        }
    }

    private static boolean matches(World world, int x, int y, int z, Block block, int[] offsets) {
        for (int i = 0; i < offsets.length; i += 2) {
            if (!BaphometStatue.isLoadedBlock(world, x + offsets[i], y, z + offsets[i + 1], block)) return false;
        }
        return true;
    }

    public static final class Core extends TileEntity {
        private UUID owner;
        private boolean active;
        @Override public boolean canUpdate() { return false; }

        @Override
        public void writeToNBT(NBTTagCompound data) {
            super.writeToNBT(data);
            data.setBoolean("Active", active);
            if (owner != null) {
                data.setLong("OwnerMost", owner.getMostSignificantBits());
                data.setLong("OwnerLeast", owner.getLeastSignificantBits());
            }
        }

        @Override
        public void readFromNBT(NBTTagCompound data) {
            super.readFromNBT(data);
            active = data.getBoolean("Active");
            if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
                owner = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
            }
        }
    }

    private static final class BonePile extends BlockContainer {
        BonePile() {
            super(Material.rock);
            setBlockName("riftflux.occultwhispers.bone_pile");
            setBlockTextureName("riftflux:occultwhispers/bone_pile");
            setHardness(3.5F);
            setHarvestLevel("pickaxe", 1);
        }

        @Override public TileEntity createNewTileEntity(World world, int metadata) { return new Core(); }

        @Override
        @SuppressWarnings("unchecked")
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote) return;
            TileEntity tile = world.getTileEntity(x, y, z);
            if (!(tile instanceof Core) || !((Core) tile).active) return;
            world.scheduleBlockUpdate(x, y, z, this, 600);
            Core core = (Core) tile;
            EntityPlayerMP owner = core.owner == null ? null : OccultWhispersPlayerData.onlinePlayer(core.owner);
            if (owner == null || owner.worldObj != world || owner.getDistanceSq(x + 0.5, y, z + 0.5) > 1024
                    || !matches(world, x, y, z, Blocks.stone, CROSS)
                    || !matches(world, x, y + 1, z, Blocks.skull, CROSS)
                    || !matches(world, x, y, z, Blocks.skull, OUTER_SKULLS)
                    || !BaphometStatue.isLoadedBlock(world, x, y + 1, z, Blocks.stone)
                    || !BaphometStatue.isLoadedBlock(world, x, y + 2, z, Blocks.skull)
                    || !world.isAirBlock(x, y + 3, z) || !world.isAirBlock(x, y + 4, z)) return;
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x - 10, y - 2, z - 10, x + 11, y + 5, z + 11);
            List<EntityMob> enemies = world.getEntitiesWithinAABB(EntityMob.class, area);
            double best = 100;
            EntityMob nearest = null;
            for (EntityMob enemy : enemies) {
                double distance = enemy.getDistanceSq(x + 0.5, y, z + 0.5);
                if (enemy.isEntityAlive() && distance < best) {
                    best = distance;
                    nearest = enemy;
                }
            }
            if (nearest == null) return;
            OccultRaisedDead guardian = new OccultRaisedDead(world, owner, true);
            guardian.setPosition(x + 0.5, y + 3, z + 0.5);
            guardian.expireAt(world.getTotalWorldTime() + 600);
            guardian.setAttackTarget(nearest);
            world.spawnEntityInWorld(guardian);
        }
    }
}
