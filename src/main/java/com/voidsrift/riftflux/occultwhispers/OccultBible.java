package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

final class OccultBible extends Item {
    private static final int EXORCISM_FAITH = 300;
    private static final int EXORCISM_MANA = 5;
    private static final int EXORCISM_TIME = 450;
    private static final int CONSECRATION_FAITH = 180;
    private static final int CONSECRATION_MANA = 2;
    private final Block holyGround;

    OccultBible(Block holyGround) {
        this.holyGround = holyGround;
        setUnlocalizedName("riftflux.occultwhispers.bible");
        setTextureName("riftflux:occultwhispers/bible");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
    }

    private static boolean canPray(EntityPlayer player, OccultWhispersPlayerData data, int faith, int mana) {
        return "lord".equals(data.cult) && data.faith >= faith && data.hasSoul()
                && data.soulTaint() == 0 && data.hasMana(player, mana);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return EXORCISM_TIME;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.isSneaking()) {
            if (world.isRemote || canPray(player, OccultWhispersPlayerData.get(player), EXORCISM_FAITH, EXORCISM_MANA)) {
                player.setItemInUse(stack, EXORCISM_TIME);
            } else {
                CultStatue.tell(player, "bible.prayer_requirements", EXORCISM_FAITH, EXORCISM_MANA);
            }
        }
        return stack;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (!player.isSneaking()) {
            player.stopUsingItem();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || !player.isSneaking()) {
            return stack;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!canPray(player, data, EXORCISM_FAITH, EXORCISM_MANA)) {
            return stack;
        }
        double x = player.posX, y = player.posY, z = player.posZ;
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - 8, y - 8, z - 8, x + 8, y + 8, z + 8));
        boolean affected = false;
        for (EntityLivingBase target : targets) {
            if (target == player || !target.isEntityAlive() || target.getDistanceSqToEntity(player) >= 64
                    || !player.canEntityBeSeen(target)) {
                continue;
            }
            float damage = 80.0F;
            if (target instanceof EntityPlayer) {
                int taint = OccultWhispersPlayerData.get((EntityPlayer) target).soulTaint();
                if (taint < 50) {
                    continue;
                }
                damage = taint * 0.3F;
            } else if (!target.isEntityUndead() && !(target instanceof OccultBrownie) && !(target instanceof OccultDemon)) {
                continue;
            }
            if (target.attackEntityFrom(DamageSource.causePlayerDamage(player), damage)) {
                if (target.isEntityAlive()) {
                    target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 3));
                    target.addPotionEffect(new PotionEffect(Potion.weakness.id, 40, 3));
                    target.addPotionEffect(new PotionEffect(Potion.wither.id, 40, 1));
                }
                affected = true;
            }
        }
        if (affected) {
            data.spendMana(player, EXORCISM_MANA);
            data.faith -= 10;
            ((WorldServer) world).func_147487_a("fireworkSpark", x, y + 1, z, 40, 3, 1, 3, 0.1);
            world.playSoundAtEntity(player, "portal.travel", 0.5F, 2.0F);
        } else {
            CultStatue.tell(player, "bible.no_target");
        }
        return stack;
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote || side != 1 || player.isSneaking() || world.getBlock(x, y, z) instanceof AbrahamicAltar
                || !holyGround.canPlaceBlockAt(world, x, y + 1, z)
                || !player.canPlayerEdit(x, y + 1, z, side, stack) || !world.canMineBlock(player, x, y + 1, z)) {
            return false;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!canPray(player, data, CONSECRATION_FAITH, CONSECRATION_MANA)) {
            CultStatue.tell(player, "bible.prayer_requirements", CONSECRATION_FAITH, CONSECRATION_MANA);
            return true;
        }
        // onItemUseFirst runs before Forge's normal block placement snapshot.
        BlockSnapshot snapshot = new BlockSnapshot(world, x, y + 1, z, Blocks.air, 0);
        BlockEvent.PlaceEvent placement = new BlockEvent.PlaceEvent(snapshot, world.getBlock(x, y, z), player);
        if (!MinecraftForge.EVENT_BUS.post(placement) && world.setBlock(x, y + 1, z, holyGround, 0, 3)) {
            data.faith -= 2;
            data.spendMana(player, CONSECRATION_MANA);
            world.playSoundAtEntity(player, "portal.travel", 0.5F, 2.0F);
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.bible"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.bible.consecrate"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.bible.exorcise"));
    }

    static final class HolyGround extends Block {
        HolyGround() {
            super(Material.circuits);
            setBlockName("riftflux.occultwhispers.holy_ground");
            setBlockTextureName("quartz_block_top");
            setBlockBounds(0.07F, 0, 0.07F, 0.93F, 0.015625F, 0.93F);
            setHardness(0.2F);
            setLightOpacity(0);
        }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
            return world.blockExists(x, y, z) && world.isAirBlock(x, y, z)
                    && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            if (!world.isRemote && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
                world.setBlockToAir(x, y, z);
            }
        }

        @Override
        public boolean renderAsNormalBlock() {
            return false;
        }

        @Override
        public boolean isOpaqueCube() {
            return false;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
            return null;
        }

        @Override
        public int quantityDropped(java.util.Random random) {
            return 0;
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (world.isRemote || !(entity instanceof EntityLivingBase)) {
                return;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (living.hurtResistantTime > living.maxHurtResistantTime / 2) {
                return;
            }
            if ((living.isEntityUndead() || living instanceof EntityPlayer
                    && OccultWhispersPlayerData.get((EntityPlayer) living).soulTaint() >= 20)
                    && living.attackEntityFrom(DamageSource.magic, 1.0F)) {
                living.setFire(2);
            }
        }
    }
}
