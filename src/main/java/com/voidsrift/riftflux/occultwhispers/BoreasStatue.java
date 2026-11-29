package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

final class BoreasStatue extends CultStatue {
    private static final String RUNIC_POWER = "WinterRune";
    private static final int GROUNDS = 1;
    private static final int FORTITUDE = 2;
    private static final int WRATH = 3;
    private static final int[] ATTUNE_FAITH = {0, 235, 160, 350};
    private static final int[] ATTUNE_MANA = {0, 15, 12, 20};
    private static final int[] ATTUNE_COST = {0, 30, 20, 40};
    private static final int[] CAST_FAITH = {0, 200, 100, 180};
    private static final int[] CAST_MANA = {0, 7, 3, 5};
    private static final int[] CAST_COST = {0, 3, 6, 3};
    private static final String[] RUNE_NAMES = {"", "grounds", "fortitude", "wrath"};
    private final Item catalyst;
    private final Item rod;
    private final BaphometStatue rituals;

    BoreasStatue(BaphometStatue rituals) {
        super("boreas", "snow", 1);
        this.rituals = rituals;
        catalyst = new WinterCatalyst("ice_catalyst", "icecat", rituals);
        rod = new WinterCatalyst("ice_rod", "icerod", rituals);
        GameRegistry.registerItem(catalyst, "occultwhispers_ice_catalyst");
        GameRegistry.registerItem(rod, "occultwhispers_ice_rod");
        GameRegistry.addShapelessRecipe(new ItemStack(rod), Items.flint, rituals.chalkMark(), Items.iron_hoe);
        OccultEntityRegistry.registerModEntity(OccultSnowGuard.class, "occultwhispers.snow_guard",
                riftflux.instance, 64, 3, true);
    }

    @Override
    boolean useRite(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        if (held.getItem() != Items.snowball) {
            return false;
        }
        if (data.faith < 120) {
            tell(player, "boreas.catalyst_requirements");
            return true;
        }
        consume(player, held, 1);
        data.faith -= 10;
        AbrahamicAltar.award(player, catalyst);
        world.playSoundAtEntity(player, "mob.zombie.remedy", 1.0F, 1.0F);
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int face, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        ItemStack held = player.getHeldItem();
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (held == null || !(held.getItem() instanceof WinterCatalyst) || !id.equals(data.cult)) {
            return super.onBlockActivated(world, x, y, z, player, face, hitX, hitY, hitZ);
        }
        if (data.faith < ATTUNE_FAITH[FORTITUDE] || !rituals.hasKnife(player) || !isWinter(world, player)) {
            tell(player, "boreas.rune_requirements");
            return true;
        }
        int rune = pickRune(world, player, x, y, z);
        if (rune == 0 || data.faith < ATTUNE_FAITH[rune] || !data.hasMana(player, ATTUNE_MANA[rune])) {
            tell(player, "boreas.rune_requirements");
            return true;
        }
        if (rune(held) == rune) {
            tell(player, "boreas.fortitude_already");
            return true;
        }
        if (!player.capabilities.isCreativeMode) {
            player.inventory.consumeInventoryItem(rune == GROUNDS ? Items.diamond_pickaxe
                    : rune == FORTITUDE ? Items.diamond_chestplate : Items.diamond_sword);
        }
        data.faith -= ATTUNE_COST[rune];
        data.spendMana(player, ATTUNE_MANA[rune]);
        if (!held.hasTagCompound()) {
            held.setTagCompound(new NBTTagCompound());
        }
        held.getTagCompound().setInteger(RUNIC_POWER, rune);
        world.playSoundAtEntity(player, "random.fizz", 1.0F, 1.0F);
        tell(player, "boreas." + RUNE_NAMES[rune] + "_learned");
        return true;
    }

    private int pickRune(World world, EntityPlayer player, int x, int y, int z) {
        boolean small = rituals.hasMarks(world, x, y, z);
        if (small && player.inventory.hasItem(Items.diamond_sword) && rituals.hasLargeMarks(world, x, y, z)) {
            return WRATH;
        }
        if (player.inventory.hasItem(Items.diamond_pickaxe) && rituals.hasTinyMarks(world, x, y, z)
                && rituals.hasMediumMarks(world, x, y, z)) {
            return GROUNDS;
        }
        return small && player.inventory.hasItem(Items.diamond_chestplate) ? FORTITUDE : 0;
    }

    private static int rune(ItemStack stack) {
        if (stack.hasTagCompound()) {
            int id = stack.getTagCompound().getInteger(RUNIC_POWER);
            if (id >= GROUNDS && id <= WRATH) {
                return id;
            }
        }
        return 0;
    }

    static boolean isWinter(World world, EntityPlayer player) {
        if (!world.isDaytime() || world.isRaining() || player.isWet() || player.isPotionActive(Potion.moveSlowdown)
                || player.isPotionActive(Potion.digSlowdown) || player.isPotionActive(Potion.weakness)) {
            return true;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(net.minecraft.util.MathHelper.floor_double(player.posX),
                net.minecraft.util.MathHelper.floor_double(player.posZ));
        return biome.getEnableSnow() || biome == BiomeGenBase.frozenOcean || biome == BiomeGenBase.frozenRiver
                || biome.temperature <= 0.0F;
    }

    private static final class WinterCatalyst extends Item {
        private final BaphometStatue circles;
        private final Block altar;

        WinterCatalyst(String id, String texture, BaphometStatue circles) {
            this.circles = circles;
            altar = GameRegistry.findBlock("riftflux", "occultwhispers_ritual_altar");
            setUnlocalizedName("riftflux.occultwhispers." + id);
            setTextureName("riftflux:occultwhispers/" + texture);
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!(player instanceof EntityPlayerMP)) {
                return stack;
            }
            int rune = rune(stack);
            if (rune == 0) {
                OccultWinterRites.prayer((EntityPlayerMP) player, circles);
                return stack;
            }
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!"boreas".equals(data.cult) || data.faith < CAST_FAITH[rune]
                    || !data.hasMana(player, CAST_MANA[rune]) || !isWinter(world, player)) {
                tell(player, "boreas.cast_requirements", CAST_FAITH[rune], CAST_MANA[rune]);
                return stack;
            }
            long now = world.getTotalWorldTime();
            if (data.nextWinterPrayer > now) {
                return stack;
            }
            if (rune == FORTITUDE) {
                fortitude((WorldServer) world, player, data.faith);
            } else {
                MovingObjectPosition hit = ChthonicKnife.lookedAtBlock(world, player, 24, false);
                if (hit == null || !world.blockExists(hit.blockX, hit.blockY + 1, hit.blockZ)) {
                    return stack;
                }
                OccultFrostField frost = new OccultFrostField(world, (EntityPlayerMP) player, data.faith, rune == WRATH);
                frost.setPosition(hit.blockX + 0.5, hit.blockY + 1.0, hit.blockZ + 0.5);
                if (!world.spawnEntityInWorld(frost)) {
                    return stack;
                }
            }
            data.nextWinterPrayer = now + 60;
            data.faith -= CAST_COST[rune];
            data.spendMana(player, CAST_MANA[rune]);
            world.playSoundAtEntity(player, "random.fizz", 1.0F, 1.0F);
            return stack;
        }

        @Override
        public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                int face, float hitX, float hitY, float hitZ) {
            if (world.isRemote || !(player instanceof EntityPlayerMP) || world.getBlock(x, y, z) != altar) return false;
            return OccultWinterRites.altar((EntityPlayerMP) player, circles, x, y, z);
        }

        @SuppressWarnings("unchecked")
        private static void fortitude(WorldServer world, EntityPlayer player, int faith) {
            int amplifier = Math.min(4, faith / 250);
            int duration = (int) Math.min(Integer.MAX_VALUE, faith * 3L);
            double x = player.posX, y = player.posY, z = player.posZ;
            List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    AxisAlignedBB.getBoundingBox(x - 5, y - 5, z - 5, x + 5, y + 5, z + 5));
            for (EntityLivingBase target : targets) {
                if (target.isEntityAlive() && target.getDistanceSqToEntity(player) <= 25) {
                    target.addPotionEffect(new PotionEffect(Potion.resistance.id, duration, amplifier));
                }
            }
            world.func_147487_a("snowshovel", x, y + 1, z, 24, 2, 0.5, 2, 0.1);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public boolean hasEffect(ItemStack stack, int pass) {
            return rune(stack) != 0 || super.hasEffect(stack, pass);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.boreas.altar"));
            int rune = rune(stack);
            if (rune == 0) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.boreas.catalyst"));
            }
            for (int i = GROUNDS; i <= WRATH; i++) {
                if (rune == i || rune == 0) {
                    lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.boreas." + RUNE_NAMES[i]));
                }
            }
        }
    }
}
