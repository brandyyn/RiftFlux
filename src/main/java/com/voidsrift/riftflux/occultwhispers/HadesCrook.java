package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

final class HadesCrook extends Item {
    private final BaphometStatue circles;

    private HadesCrook(BaphometStatue circles) {
        this.circles = circles;
        setUnlocalizedName("riftflux.occultwhispers.hades_crook");
        setTextureName("riftflux:occultwhispers/hadescrook");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
    }

    static void register(BaphometStatue circles) {
        HadesRites.register();
        HadesCrook crook = new HadesCrook(circles);
        GameRegistry.registerItem(crook, "occultwhispers_hades_crook");
        GameRegistry.addRecipe(new ItemStack(crook), "SHS", " W ", " W ",
                'S', Items.iron_sword, 'H', Items.golden_hoe, 'W', Items.stick);
        OccultEntityRegistry.registerModEntity(OccultSoulWell.class, "occultwhispers.soul_well",
                riftflux.instance, 64, 20, false);
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote || !(player instanceof EntityPlayerMP)) return false;
        EntityPlayerMP caster = (EntityPlayerMP) player;
        if (HadesRites.useOn(world, caster, circles, x, y, z, side)) return true;
        if (!OccultWhispersConfig.underworldEnabled || !player.isSneaking()
                || side != 1 || world.provider.dimensionId != 0
                || world.getBlock(x, y, z) != Blocks.obsidian) {
            return false;
        }
        OccultUnderworld.enter(caster, circles, x, y + 1, z);
        return true;
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (!(player instanceof EntityPlayerMP) || remaining != getMaxItemUseDuration(stack) - 99) return;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (player.isSneaking() && HadesRites.canOpenGate(player, data)) HadesRites.openGate((EntityPlayerMP) player, data);
        player.stopUsingItem();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        boolean wheat = player.inventory.hasItem(Items.wheat);
        boolean tryingGate = !wheat && player.isSneaking() && player.inventory.hasItem(HadesRites.soulCharm);
        if (world.isRemote) {
            if (tryingGate) player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }
        if (!(player instanceof EntityPlayerMP)) {
            return stack;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (tryingGate) {
            if (HadesRites.canOpenGate(player, data)) player.setItemInUse(stack, getMaxItemUseDuration(stack));
            else CultStatue.tell(player, "hades.ghost_gate_requirements");
            return stack;
        }
        if (!"hades".equals(data.cult) || !canInvoke(world, player)) {
            CultStatue.tell(player, "hades.soul_well_requirements");
            return stack;
        }
        if (!wheat) {
            HadesRites.invokePrayer((EntityPlayerMP) player, data);
            return stack;
        }
        if (data.faith < 140 || !data.hasMana(player, 6)) {
            CultStatue.tell(player, "hades.soul_well_requirements");
            return stack;
        }
        int parchmentSlot = -1;
        WorldServer destination = (WorldServer) world;
        double x = player.posX, y = player.boundingBox.minY, z = player.posZ;
        if (player.isSneaking()) {
            parchmentSlot = WaystoneParchment.firstBoundSlot(player);
            if (parchmentSlot < 0) {
                CultStatue.tell(player, "hades.soul_well_no_waystone");
                return stack;
            }
            NBTTagCompound bound = player.inventory.mainInventory[parchmentSlot].getTagCompound();
            destination = DimensionManager.getWorld(bound.getInteger("PosD"));
            x = bound.getInteger("PosX") + 0.5;
            y = bound.getInteger("PosY") + 1.0;
            z = bound.getInteger("PosZ") + 0.5;
        }
        if (destination == null || !destination.blockExists(MathHelper.floor_double(x),
                MathHelper.floor_double(y), MathHelper.floor_double(z))) {
            CultStatue.tell(player, "hades.soul_well_unloaded");
            return stack;
        }
        OccultSoulWell well = new OccultSoulWell(destination, (EntityPlayerMP) player, data.faith);
        well.setPosition(x, y, z);
        if (destination.spawnEntityInWorld(well)) {
            if (!player.capabilities.isCreativeMode) {
                player.inventory.consumeInventoryItem(Items.wheat);
                if (parchmentSlot >= 0) {
                    player.inventory.decrStackSize(parchmentSlot, 1);
                }
            }
            data.faith -= 3;
            data.spendMana(player, 6);
            world.playSoundAtEntity(player, "mob.enderdragon.growl", 1.0F, 0.5F);
        }
        return stack;
    }

    static boolean canInvoke(World world, EntityPlayer player) {
        return !world.isDaytime() || world.isRaining() || player.getHealth() < player.getMaxHealth()
                || player.isPotionActive(Potion.moveSlowdown) || player.isPotionActive(Potion.weakness)
                || world.getBlockLightValue(MathHelper.floor_double(player.posX),
                        MathHelper.floor_double(player.boundingBox.minY), MathHelper.floor_double(player.posZ)) < 4;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades_crook"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades_crook.waystone"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades_crook.minions"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades_crook.ghost_gate"));
        if (OccultWhispersConfig.underworldEnabled) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades_crook.underworld"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades_crook.underworld_offerings"));
        }
    }
}
