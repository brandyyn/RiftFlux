package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

final class OccultCultCatalysts {
    private OccultCultCatalysts() {}

    static void register(BaphometStatue circles) {
        Item lightning = new Catalyst(true, circles.chalkMark());
        Item fire = new Catalyst(false, circles.chalkMark());
        GameRegistry.registerItem(lightning, "occultwhispers_zeus_scepter");
        GameRegistry.registerItem(fire, "occultwhispers_moleks_conch");
        GameRegistry.addRecipe(new ItemStack(lightning), "  S", " S ", "W  ", 'S', Items.stick, 'W', Items.wooden_sword);
        GameRegistry.addRecipe(new ItemStack(fire), "IBI", " S ", " S ",
                'I', Items.iron_ingot, 'B', Items.blaze_powder, 'S', Items.stick);
        OccultEntityRegistry.registerModEntity(OccultElementalField.class, "occultwhispers.elemental_field",
                riftflux.instance, 64, 20, false);
        OccultEntityRegistry.registerModEntity(OccultFireFamiliar.class, "occultwhispers.fire_familiar",
                riftflux.instance, 64, 3, true);
    }

    private static final class Catalyst extends Item {
        private final boolean lightning;
        private final Block chalk;
        private final String id;
        private final String cult;

        Catalyst(boolean lightning, Block chalk) {
            this.lightning = lightning;
            this.chalk = chalk;
            id = lightning ? "zeus_scepter" : "moleks_conch";
            cult = lightning ? "zeus" : "moloch";
            setUnlocalizedName("riftflux.occultwhispers." + id);
            setTextureName("riftflux:occultwhispers/" + (lightning ? "zeuscat" : "moleksconch"));
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(1);
            setFull3D();
        }

        @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.bow; }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote || cult.equals(OccultWhispersPlayerData.get(player).cult)) {
                player.setItemInUse(stack, getMaxItemUseDuration(stack));
            }
            return stack;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            if (player.worldObj.isRemote) return;
            int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
            boolean sneaking = player.isSneaking();
            int interval = lightning ? sneaking ? 60 : 20 : sneaking ? 100 : 40;
            if (elapsed % interval != 0) return;
            WorldServer world = (WorldServer) player.worldObj;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!cult.equals(data.cult) || !conditions(world, player)) return;
            if (lightning) {
                if (sneaking) {
                    castAtFeet(world, player, data, OccultElementalField.SHOCK_WAVE, 150, 7, 3);
                } else if (data.faith >= 100 && data.hasManaUnits(player, 80)) {
                    EntityLivingBase target = ChthonicKnife.lookedAt(world, player, 40);
                    if (target != null && OccultElementalField.eligible(player, target)
                            && target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player),
                                    Math.min(12, 2 + data.faith * 0.01F))) {
                        data.spendManaUnits(player, 80);
                        world.func_147487_a("magicCrit", target.posX, target.posY + 0.65, target.posZ, 18,
                                0.45, 0.9, 0.45, 0.12);
                        world.playSoundAtEntity(target, "ambient.weather.thunder", 0.35F, 1.4F);
                    }
                }
            } else if (!sneaking && data.faith >= 310 && data.hasMana(player, 3)) {
                MovingObjectPosition target = ChthonicKnife.lookedAtBlock(world, player, 24, false);
                if (target != null && OccultElementalField.explode(world, player, target.hitVec.xCoord, target.hitVec.yCoord,
                        target.hitVec.zCoord, data.faith)) {
                    data.spendMana(player, 3);
                    data.faith -= 2;
                }
            } else if (sneaking && data.faith >= 140 && data.hasMana(player, 10)) {
                int x = MathHelper.floor_double(player.posX);
                int y = MathHelper.floor_double(player.boundingBox.minY);
                int z = MathHelper.floor_double(player.posZ);
                if (world.getBlock(x, y - 1, z) == Blocks.netherrack && summonFamiliars(world, player, x, y, z)) {
                    data.spendMana(player, 10);
                    data.faith -= 10;
                }
            }
        }

        @Override
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
            if (lightning || world.isRemote || !player.isSneaking()
                    || getMaxItemUseDuration(stack) - remaining < 5 || !conditions(world, player)) return;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (cult.equals(data.cult)) {
                castAtFeet(world, player, data, OccultElementalField.FIRE_RING, 100, 3, 0);
            }
        }

        @Override
        public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                int side, float hitX, float hitY, float hitZ) {
            if (world.isRemote || side != 1 || !player.isSneaking()) return false;
            Block block = world.getBlock(x, y, z);
            if (lightning ? block != Blocks.glass || world.getBlock(x, y + 1, z) != chalk : block != chalk) return false;
            int cy = lightning ? y + 1 : y;
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            Item offering = lightning ? Items.beef : Items.iron_sword;
            int cost = lightning ? 10 : 3;
            if (!cult.equals(data.cult) || data.faith < (lightning ? 210 : 430) || !data.hasMana(player, cost)
                    || !conditions(world, player) || !player.inventory.hasItem(offering)) {
                CultStatue.tell(player, lightning ? "zeus.orb_requirements" : "moloch.cyclone_requirements");
                return true;
            }
            if (!world.canMineBlock(player, x, cy, z) || !player.canPlayerEdit(x, cy, z, side, stack)
                    || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, cy, z, world, chalk,
                            world.getBlockMetadata(x, cy, z), player)) || world.getBlock(x, cy, z) != chalk) return true;
            OccultElementalField field = new OccultElementalField(world, player, lightning
                    ? OccultElementalField.SHOCK_ORB : OccultElementalField.FIRE_CYCLONE, data.faith);
            field.setPosition(x + 0.5, cy + 1.0, z + 0.5);
            if (world.spawnEntityInWorld(field)) {
                if (!world.setBlockToAir(x, cy, z)) {
                    field.setDead();
                    return true;
                }
                if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(offering);
                data.faith -= 3;
                data.spendMana(player, cost);
                world.playSoundAtEntity(player, lightning ? "ambient.weather.thunder" : "fire.ignite", 0.65F, 1);
            }
            return true;
        }

        private boolean conditions(World world, EntityPlayer player) {
            if (lightning) {
                return !player.onGround || world.isRaining() || world.isThundering() || player.isPotionActive(Potion.damageBoost);
            }
            return player.isBurning() || player.isPotionActive(OccultWhispersConfig.eternalFirePotionId)
                    || world.provider.dimensionId == -1 || world.provider instanceof OccultUnderworld.Tartarus
                    || world.getBiomeGenForCoords(MathHelper.floor_double(player.posX),
                            MathHelper.floor_double(player.posZ)).temperature >= 1;
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers." + id));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers." + id + ".field"));
        }
    }

    private static void castAtFeet(World world, EntityPlayer player, OccultWhispersPlayerData data, int kind,
            int threshold, int mana, int faith) {
        if (data.faith < threshold || !data.hasMana(player, mana)) return;
        OccultElementalField field = new OccultElementalField(world, player, kind, data.faith);
        field.setPosition(player.posX, player.boundingBox.minY, player.posZ);
        if (world.spawnEntityInWorld(field)) {
            data.spendMana(player, mana);
            data.faith -= faith;
        }
    }

    private static boolean summonFamiliars(World world, EntityPlayer player, int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx += 2) {
            if (!world.blockExists(x + dx, y, z) || !world.isAirBlock(x + dx, y, z)
                    || !world.isAirBlock(x + dx, y + 1, z)) return false;
        }
        OccultFireFamiliar first = new OccultFireFamiliar(world, player);
        OccultFireFamiliar second = new OccultFireFamiliar(world, player);
        first.setPosition(x - 0.5, y, z + 0.5);
        second.setPosition(x + 1.5, y, z + 0.5);
        if (!world.spawnEntityInWorld(first) || !world.spawnEntityInWorld(second)) {
            first.setDead();
            second.setDead();
            return false;
        }
        return true;
    }
}
