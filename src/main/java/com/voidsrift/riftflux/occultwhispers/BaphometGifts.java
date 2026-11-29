package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class BaphometGifts {
    private static final int EYE_RANGE = 12;
    private static final int CHANNEL_TIME = 60;
    private static final int LIGHT_PULSE = 10;
    private static final int LIGHT_MANA_UNITS = 100;
    private static final int[] GIANT_SITES = {4, 0, 4, 4, 0, 4, -4, 4, -4, 0, -4, -4, 0, -4, 4, -4};
    final Item eye = new OtherEye();
    final Item crozius = new Crozius();

    BaphometGifts() {
        GameRegistry.registerItem(eye, "occultwhispers_other_eye");
        GameRegistry.registerItem(crozius, "occultwhispers_moloch_crozius");
    }

    private static final class OtherEye extends Item {
        OtherEye() {
            setUnlocalizedName("riftflux.occultwhispers.other_eye");
            setTextureName("riftflux:occultwhispers/other_eye");
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(16);
        }

        @Override
        public int getMaxItemUseDuration(ItemStack stack) {
            return CHANNEL_TIME;
        }

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.bow;
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            player.setItemInUse(stack, CHANNEL_TIME);
            return stack;
        }

        @Override
        public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
            if (world.isRemote) {
                return stack;
            }
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (data.soulTaint() < 100 || !data.hasMana(player, 10)) {
                CultStatue.tell(player, "baphomet.eye_requirements");
                return stack;
            }
            MovingObjectPosition hit = ChthonicKnife.lookedAtBlock(world, player, EYE_RANGE, true);
            if (hit == null) {
                return stack;
            }
            int x = MathHelper.floor_double(player.posX);
            int y = MathHelper.floor_double(player.boundingBox.minY);
            int z = MathHelper.floor_double(player.posZ);
            OccultFomorian giant = new OccultFomorian(world);
            int start = world.rand.nextInt(GIANT_SITES.length / 2);
            for (int i = 0; i < GIANT_SITES.length / 2; i++) {
                int index = 2 * ((start + i) % (GIANT_SITES.length / 2));
                double spawnX = x + GIANT_SITES[index] + 0.5;
                double spawnZ = z + GIANT_SITES[index + 1] + 0.5;
                if (!ChthonicKnife.isSafeDestination(world, giant, spawnX, y, spawnZ)) {
                    continue;
                }
                giant.setLocationAndAngles(spawnX, y, spawnZ, player.rotationYaw, 0);
                if (!world.checkNoEntityCollision(giant.boundingBox)) {
                    continue;
                }
                if (world.spawnEntityInWorld(giant)) {
                    giant.getNavigator().tryMoveToXYZ(hit.blockX, hit.blockY + 1, hit.blockZ, 0.3);
                    data.spendMana(player, 10);
                    data.changeSoulTaint(player, -25);
                    world.playSoundAtEntity(giant, "mob.enderdragon.growl", 1.0F, 0.5F);
                    CultStatue.consume(player, stack, 1);
                }
                break;
            }
            return stack.stackSize > 0 ? stack : null;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.other_eye"));
        }
    }

    static final class Crozius extends ItemSword {
        Crozius() {
            super(ToolMaterial.IRON);
            setUnlocalizedName("riftflux.occultwhispers.moloch_crozius");
            setTextureName("riftflux:occultwhispers/molochCrozius");
            setCreativeTab(CreativeTabs.tabCombat);
            setMaxDamage(500);
            setNoRepair();
        }

        @Override
        public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase bearer) {
            if (!bearer.worldObj.isRemote && bearer instanceof EntityPlayer) {
                int taint = OccultWhispersPlayerData.get((EntityPlayer) bearer).soulTaint();
                int duration = Math.min(30, (int) (taint * 0.03F) * 2);
                if (duration > 0) {
                    target.setFire(duration);
                }
            }
            return super.hitEntity(stack, target, bearer);
        }

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.bow;
        }

        @Override
        public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
            int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
            boolean blast = player.isSneaking();
            if (player.worldObj.isRemote || elapsed % (blast ? CHANNEL_TIME : LIGHT_PULSE) != 0) {
                return;
            }
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            int taint = data.soulTaint();
            if (taint < 200) {
                return;
            }
            WorldServer world = (WorldServer) player.worldObj;
            if (blast) {
                explode(world, player, data, taint);
            } else if (data.hasManaUnits(player, LIGHT_MANA_UNITS)) {
                castEvilLight(world, player, taint);
                data.spendManaUnits(player, LIGHT_MANA_UNITS);
            }
        }

        private static void explode(WorldServer world, EntityPlayer player, OccultWhispersPlayerData data, int taint) {
            if (!data.hasMana(player, 3)) {
                return;
            }
            MovingObjectPosition hit = ChthonicKnife.lookedAtBlock(world, player, EYE_RANGE, true);
            if (hit == null) {
                return;
            }
            int face = hit.sideHit;
            int x = hit.blockX + Facing.offsetsXForSide[face];
            int y = hit.blockY + Facing.offsetsYForSide[face];
            int z = hit.blockZ + Facing.offsetsZForSide[face];
            if (!world.blockExists(x, y, z) || world.getBlock(x, y, z).getMaterial().blocksMovement()) {
                return;
            }
            world.newExplosion(player, x + 0.5, y + 0.5, z + 0.5, Math.min(8.0F, taint * 0.01F), true, true);
            data.spendMana(player, 3);
            data.changeSoulTaint(player, -2);
        }

        @SuppressWarnings("unchecked")
        private static void castEvilLight(WorldServer world, EntityPlayer player, int taint) {
            double x = player.posX, y = player.posY, z = player.posZ;
            List<EntityPlayer> targets = world.getEntitiesWithinAABB(EntityPlayer.class,
                    AxisAlignedBB.getBoundingBox(x - 10, y - 10, z - 10, x + 10, y + 10, z + 10));
            for (EntityPlayer target : targets) {
                if (target == player || player.getDistanceSqToEntity(target) >= 100 || !target.isEntityAlive()) {
                    continue;
                }
                OccultWhispersPlayerData data = OccultWhispersPlayerData.get(target);
                if (!"lord".equals(data.cult) || data.faith <= 0
                        || !target.attackEntityFrom(DamageSource.causePlayerDamage(player), taint * 0.005F)) {
                    continue;
                }
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20, 3));
                if (!target.isImmuneToFire() && !target.isPotionActive(Potion.fireResistance)) {
                    target.setFire(Math.min(20, Math.max(1, (int) (taint * 0.015F))));
                } else {
                    target.addPotionEffect(new PotionEffect(Potion.wither.id, 20, 0));
                }
            }
            world.func_147487_a("reddust", x, y + 0.6, z, 10, 0.4, 0.4, 0.4, 0.06);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.moloch_crozius"));
        }
    }
}
