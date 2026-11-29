package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

final class GaiaSickle extends ItemSword {
    private final BaphometStatue circles;
    private final Item gypsum;

    private GaiaSickle(BaphometStatue circles, Item gypsum) {
        super(ToolMaterial.IRON);
        this.circles = circles;
        this.gypsum = gypsum;
        setUnlocalizedName("riftflux.occultwhispers.gaia_sickle");
        setTextureName("riftflux:occultwhispers/gaiasickle");
    }

    static void register(BaphometStatue circles, Item gypsum) {
        Item sickle = new GaiaSickle(circles, gypsum);
        Item scythe = new ItemSword(ToolMaterial.IRON).setUnlocalizedName("riftflux.occultwhispers.gaia_scythe")
                .setTextureName("riftflux:occultwhispers/gaiascythe");
        GameRegistry.registerItem(sickle, "occultwhispers_gaia_sickle");
        GameRegistry.registerItem(scythe, "occultwhispers_gaia_scythe");
        GameRegistry.addRecipe(new ItemStack(sickle), "III", "  I", " S ", 'I', Items.iron_ingot, 'S', Items.stick);
        GameRegistry.addRecipe(new ItemStack(scythe), "  I", " S ", "S  ", 'I', sickle, 'S', Items.stick);
        OccultEntityRegistry.registerModEntity(OccultSailingStone.class, "occultwhispers.sailing_stone",
                riftflux.instance, 64, 3, true);
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || "gaia".equals(OccultWhispersPlayerData.get(player).cult)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (player.worldObj.isRemote || (getMaxItemUseDuration(stack) - remaining + 1) % 60 != 0) return;
        World world = player.worldObj;
        OccultWhispersPlayerData data = gaia(player, 270, 15);
        if (data == null) return;
        MovingObjectPosition focus = ChthonicKnife.lookedAtBlock(world, player, 12, true);
        if (focus != null && cast(world, player, data, focus.blockX, focus.blockY, focus.blockZ,
                OccultElementalField.EARTHQUAKE, 6, 15, null)) {
            world.playSoundAtEntity(player, "mob.zombie.remedy", 0.8F, 0.6F);
        }
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote || side != 1 || !earthAllowed(world, player)) return false;
        Block focus = world.getBlock(x, y, z);
        if (focus == circles.chalkMark() && world.getBlock(x, y - 1, z) == Blocks.coal_block) {
            OccultWhispersPlayerData data = gaia(player, 270, 10);
            if (data != null && canConsume(world, player, x, y, z, focus, stack)
                    && cast(world, player, data, x, y, z, OccultElementalField.SOOT, 4, 10, null)) {
                world.setBlockToAir(x, y, z);
            }
            return true;
        }
        Material material = focus.getMaterial();
        if (material == Material.rock && player.inventory.hasItem(Items.iron_ingot)
                && circles.hasTinyMarks(world, x, y, z)) {
            OccultWhispersPlayerData data = gaia(player, 480, 6);
            if (data != null && world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 2, z)
                    && canConsume(world, player, x, y, z, focus, stack)) {
                OccultSailingStone stone = new OccultSailingStone(world, player, x, y, z);
                if (world.spawnEntityInWorld(stone)) {
                    if (world.setBlockToAir(x, y, z)) spend(player, data, Items.iron_ingot, 3, 6);
                    else stone.setDead();
                }
            }
            return true;
        }
        if (player.isSneaking() && earthen(material)) {
            OccultWhispersPlayerData data = gaia(player, 100, 3);
            if (data != null) cast(world, player, data, x, y, z, OccultElementalField.EARTH_WAVE, 0, 3, null);
            return true;
        }
        if (focus == Blocks.cobblestone || focus == Blocks.obsidian) {
            boolean large = focus == Blocks.obsidian;
            OccultWhispersPlayerData data = gaia(player, large ? 70 : 50, 5);
            if (data != null && canConsume(world, player, x, y, z, focus, stack)
                    && cast(world, player, data, x, y, z, large ? OccultElementalField.LARGE_SPIKES
                    : OccultElementalField.SMALL_SPIKES, large ? 5 : 3, 5, null)) {
                world.setBlock(x, y, z, Blocks.sand);
            }
            return true;
        }
        if (earthen(material) && player.inventory.hasItem(Items.nether_wart)) {
            OccultWhispersPlayerData data = gaia(player, 230, 3);
            if (data != null && buildPillar(world, player, stack, x, y + 1, z)) {
                spend(player, data, Items.nether_wart, 2, 3);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        World world = player.worldObj;
        if (world.isRemote || !earthAllowed(world, player)) return false;
        OccultWhispersPlayerData data = gaia(player, 310, 5);
        if (data == null || !player.inventory.hasItem(Items.gunpowder) || !player.inventory.hasItem(gypsum)) return false;
        Block focus = world.getBlock(x, y, z);
        if (focus.getMaterial() != Material.sand || !canConsume(world, player, x, y, z, focus, stack)) return false;
        if (!cast(world, player, data, x, y, z, OccultElementalField.SAND_CYCLONE, 5, 5, Items.gunpowder)) return false;
        world.setBlockToAir(x, y, z);
        if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(gypsum);
        return true;
    }

    private static boolean earthAllowed(World world, EntityPlayer player) {
        return world.provider.dimensionId == 0 || world.provider.dimensionId == -1 || player.onGround
                || player.isPotionActive(Potion.resistance) || OccultUnderworld.contains(world);
    }

    private static boolean earthen(Material material) {
        return material == Material.rock || material == Material.ground || material == Material.grass || material == Material.sand;
    }

    private static OccultWhispersPlayerData gaia(EntityPlayer player, int faith, int mana) {
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        return "gaia".equals(data.cult) && data.faith >= faith && data.hasMana(player, mana) ? data : null;
    }

    private static boolean canConsume(World world, EntityPlayer player, int x, int y, int z, Block focus, ItemStack held) {
        return world.canMineBlock(player, x, y, z) && player.canPlayerEdit(x, y, z, 1, held)
                && !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, focus,
                        world.getBlockMetadata(x, y, z), player)) && world.getBlock(x, y, z) == focus;
    }

    private static boolean buildPillar(World world, EntityPlayer player, ItemStack held, int x, int y, int z) {
        if (!world.blockExists(x, y + 2, z) || !world.checkNoEntityCollision(
                AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 3, z + 1))) return false;
        Block support = world.getBlock(x, y - 1, z);
        for (int dy = 0; dy < 3; dy++) {
            int by = y + dy;
            if (!world.isAirBlock(x, by, z) || !world.canMineBlock(player, x, by, z) || !player.canPlayerEdit(x, by, z, 1, held)
                    || MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(new BlockSnapshot(world, x, by, z, Blocks.air, 0),
                            support, player))) return false;
        }
        for (int dy = 0; dy < 3; dy++) world.setBlock(x, y + dy, z, Blocks.stone);
        return true;
    }

    private static boolean cast(World world, EntityPlayer player, OccultWhispersPlayerData data, int x, int y, int z,
            int kind, int faith, int mana, Item offering) {
        OccultElementalField field = new OccultElementalField(world, player, kind, data.faith);
        field.setPosition(x + 0.5, y + 1, z + 0.5);
        if (kind == OccultElementalField.EARTH_WAVE) {
            Vec3 look = player.getLookVec();
            field.setDirection((float) look.xCoord, (float) look.zCoord);
        }
        if (!world.spawnEntityInWorld(field)) return false;
        spend(player, data, offering, faith, mana);
        return true;
    }

    private static void spend(EntityPlayer player, OccultWhispersPlayerData data, Item offering, int faith, int mana) {
        if (offering != null && !player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(offering);
        data.faith -= faith;
        data.spendMana(player, mana);
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.gaia_sickle"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.gaia_sickle.terrain"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.gaia_sickle.sailing"));
    }
}
