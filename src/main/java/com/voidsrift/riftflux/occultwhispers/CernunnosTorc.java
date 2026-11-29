package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class CernunnosTorc extends Item {
    private CernunnosTorc() {
        setUnlocalizedName("riftflux.occultwhispers.cernunnos_torc");
        setTextureName("riftflux:occultwhispers/torc");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
    }

    static void register() {
        Item torc = new CernunnosTorc();
        GameRegistry.registerItem(torc, "occultwhispers_cernunnos_torc");
        GameRegistry.addRecipe(new ItemStack(torc), "E I", "I I", " II", 'I', Items.iron_ingot, 'E', Items.emerald);
        OccultCordyceps.register();
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || "cernunnos".equals(OccultWhispersPlayerData.get(player).cult)) {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
        if (player.worldObj.isRemote || elapsed % 20 != 0) return;
        WorldServer world = (WorldServer) player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"cernunnos".equals(data.cult) || data.faith < 100) return;
        if (player.isSneaking() && elapsed % 60 == 0 && data.faith >= 180 && data.hasMana(player, 5)) {
            int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY);
            int z = MathHelper.floor_double(player.posZ);
            if (OccultCordyceps.plant(world, player, stack, x, y, z)) {
                data.faith -= 6;
                data.spendMana(player, 5);
                return;
            }
        }
        if (!natural(world, player)) return;
        if (!player.isSneaking()) {
            if (elapsed % 40 != 0 || !data.hasMana(player, 4)) return;
            MovingObjectPosition point = ChthonicKnife.lookedAtBlock(world, player, 12, true);
            if (point == null || !world.isAirBlock(point.blockX, point.blockY + 1, point.blockZ)) return;
            OccultSnare snare = new OccultSnare(world);
            snare.bind(player, data.faith);
            snare.setPosition(point.blockX + 0.5, point.blockY + 1, point.blockZ + 0.5);
            if (world.spawnEntityInWorld(snare)) {
                data.spendMana(player, 4);
                world.playSoundAtEntity(snare, "dig.grass", 0.9F, 0.85F);
            }
        } else if (data.faith >= 230 && data.hasManaUnits(player, 80)) {
            EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 20);
            if (target == null || !OccultElementalField.eligible(player, target)) return;
            if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player),
                    Math.min(12, 2 + data.faith * 0.012F))) {
                data.spendManaUnits(player, 80);
                if (elapsed % 60 == 0) data.faith--;
                directOwnedCreatures(world, player, target);
                world.func_147487_a("blockcrack_18_0", target.posX, target.posY + 0.6, target.posZ,
                        16, 0.45, 0.45, 0.45, 0.12);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void directOwnedCreatures(World world, EntityPlayer player, EntityLivingBase target) {
        AxisAlignedBB area = player.boundingBox.expand(8, 5, 8);
        for (EntityCreature animal : (List<EntityCreature>) world.getEntitiesWithinAABB(EntityCreature.class, area)) {
            if (animal == target || animal.getAttackTarget() == target) continue;
            if (animal instanceof EntityTameable && ((EntityTameable) animal).func_152114_e(player)
                    && !((EntityTameable) animal).isSitting() || OccultCordyceps.isOwned(animal, player)) {
                animal.setAttackTarget(target);
            }
        }
    }

    private static boolean natural(World world, EntityPlayer player) {
        if (player.isPotionActive(Potion.regeneration)) return true;
        int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY);
        int z = MathHelper.floor_double(player.posZ);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (!world.blockExists(x + dx, y, z + dz)) continue;
                Block ground = world.getBlock(x + dx, y - 1, z + dz);
                Block top = world.getBlock(x + dx, y, z + dz);
                if (ground == Blocks.grass || ground == Blocks.mycelium || top.isLeaves(world, x + dx, y, z + dz)) return true;
            }
        }
        return false;
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.cernunnos_torc"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.cernunnos_torc.fungus"));
    }
}
