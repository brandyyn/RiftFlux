package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public final class AbrahamicAltar extends OccultModelBlock {
    private static final int RESTORE_FAITH_REQUIRED = 420;
    private static final int RESTORE_FAITH_COST = 40;
    private static final int RESTORE_MANA_COST = 15;
    private final BaphometStatue rituals;
    private final Block whiteCandle;
    private final Item goldCross;
    private final Item baptismalWater;
    private final Item communionWine;
    private final Item communionBread;
    private final Block holyGround;
    private final Item bible;
    private final Item holyWater;

    private AbrahamicAltar(BaphometStatue rituals) {
        super(Material.rock);
        this.rituals = rituals;
        setBlockName("riftflux.occultwhispers.abrahamic_altar");
        setBlockTextureName("riftflux:occultwhispers/altar");
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(1.5F);
        whiteCandle = OccultModelBlock.candle("white");
        goldCross = new OccultCross("gold_cross", "goldcruc", 150, 3, 28, false);
        baptismalWater = new Item() {
            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.baptismal_water"));
            }
        }.setUnlocalizedName("riftflux.occultwhispers.baptismal_water")
                .setTextureName("riftflux:occultwhispers/baptisewater").setCreativeTab(CreativeTabs.tabMaterials);
        communionWine = new CommunionFood("communion_wine", "christblood");
        communionBread = new CommunionFood("communion_bread", "fleshchrist");
        holyGround = new OccultBible.HolyGround();
        bible = new OccultBible(holyGround);
        holyWater = RitualFlask.register(true);
    }

    static Block register(BaphometStatue rituals, Item wax) {
        AbrahamicAltar altar = new AbrahamicAltar(rituals);
        GameRegistry.registerBlock(altar, AltarItem.class, "occultwhispers_abrahamic_altar");
        GameRegistry.registerBlock(altar.whiteCandle, "occultwhispers_white_candle");
        GameRegistry.registerBlock(altar.holyGround, "occultwhispers_holy_ground");
        GameRegistry.registerItem(altar.goldCross, "occultwhispers_gold_cross");
        OccultCross.register(altar.goldCross);
        GameRegistry.registerItem(altar.baptismalWater, "occultwhispers_baptismal_water");
        GameRegistry.registerItem(altar.communionWine, "occultwhispers_communion_wine");
        GameRegistry.registerItem(altar.communionBread, "occultwhispers_communion_bread");
        GameRegistry.registerItem(altar.bible, "occultwhispers_bible");
        OccultSacredRites.register();
        GameRegistry.addRecipe(new ItemStack(altar), " C ", "CSC", " S ", 'C', Items.compass, 'S', Blocks.stonebrick);
        GameRegistry.addRecipe(new ItemStack(altar.goldCross), " G ", "GEG", " G ",
                'G', Items.gold_ingot, 'E', Items.emerald);
        GameRegistry.addShapelessRecipe(new ItemStack(altar.whiteCandle, 2), Items.string, wax, Items.bone);
        GameRegistry.addRecipe(new ItemStack(altar.bible), " G ", "GBG", " G ",
                'G', Items.gold_ingot, 'B', Items.book);
        return altar.whiteCandle;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int face,
            float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        ItemStack held = player.getHeldItem();
        Item offering = held == null ? null : held.getItem();
        OccultStatueRewards rewards = OccultStatueRewards.forShrine("lord");
        if (rewards != null && "lord".equals(data.cult)) rewards.milestones("lord", data.faith, player, data);
        if (!"lord".equals(data.cult)) {
            if (offering == Items.glass_bottle && data.hasSoul() && data.soulTaint() <= 300) {
                exchange(player, held, baptismalWater);
            } else if (offering == baptismalWater && data.hasSoul() && data.soulTaint() < 50) {
                CultStatue.consume(player, held, 1);
                data.cult = "lord";
                data.faith = 6;
                data.changeSoulTaint(player, -data.soulTaint());
                data.cultShrine = null;
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 400, 2));
                CultStatue.tell(player, "altar.baptized", data.faith);
                if (rewards != null) rewards.milestones("lord", data.faith, player, data);
            } else {
                CultStatue.tell(player, "altar.join");
            }
        } else if (offering == bible) {
            if (data.faith < 50 || !hasStoneFoundation(world, x, y - 1, z)
                    || !player.inventory.hasItem(Items.potionitem)) {
                CultStatue.tell(player, "altar.holy_water.requirements");
            } else {
                if (!player.capabilities.isCreativeMode) {
                    player.inventory.consumeInventoryItem(Items.potionitem);
                }
                award(player, holyWater);
                data.faith -= 2;
            }
        } else if (offering == goldCross) {
            restoreSouls(world, x, y, z, player, held, data);
        } else if (OccultSacredRites.tryRite(world, player, held, data, x, y, z, rituals,
                hasCandles(world, x, y, z), hasStoneFoundation(world, x, y - 1, z))) {
            return true;
        } else if (offering == Item.getItemFromBlock(Blocks.gold_block) && data.faith <= Integer.MAX_VALUE - 10) {
            CultStatue.consume(player, held, 1);
            data.faith += 10;
            if (rewards != null) {
                rewards.offered("lord", player, data);
                rewards.milestones("lord", data.faith, player, data);
            }
            CultStatue.tell(player, "faith", data.faith);
        } else if (data.faith >= 20 && (offering == Items.potionitem || offering == Items.bread)) {
            exchange(player, held, offering == Items.bread ? communionBread : communionWine);
            data.faith -= 2;
        } else if (rewards == null || !rewards.exchange("lord", data.faith, player, held, data)) {
            CultStatue.tell(player, "faith", data.faith);
        }
        return true;
    }

    private void restoreSouls(World world, int x, int y, int z, EntityPlayer priest,
            ItemStack held, OccultWhispersPlayerData data) {
        if (data.faith < RESTORE_FAITH_REQUIRED || !data.hasMana(priest, RESTORE_MANA_COST)) {
            CultStatue.tell(priest, "soul.restore.requirements", RESTORE_FAITH_REQUIRED, RESTORE_MANA_COST);
            return;
        }
        if (!hasCandles(world, x, y, z) || !rituals.hasMarks(world, x, y, z)) {
            CultStatue.tell(priest, "soul.restore.layout");
            return;
        }

        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1).expand(7, 7, 7);
        boolean restored = false;
        for (Object candidate : world.getEntitiesWithinAABB(EntityPlayerMP.class, area)) {
            EntityPlayerMP target = (EntityPlayerMP) candidate;
            if (target.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) >= 49 || !target.isEntityAlive()) {
                continue;
            }
            OccultWhispersPlayerData targetData = OccultWhispersPlayerData.get(target);
            if (!targetData.hasSoul()) {
                targetData.setSoulless(false);
                CultStatue.tell(target, "soul.restored");
                restored = true;
            }
        }
        for (Object candidate : world.getEntitiesWithinAABB(OccultCorpse.class, area)) {
            OccultCorpse corpse = (OccultCorpse) candidate;
            if (corpse.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) < 49 && corpse.restoreVillager()) restored = true;
        }
        if (restored) {
            CultStatue.consume(priest, held, 1);
            data.faith -= RESTORE_FAITH_COST;
            data.spendMana(priest, RESTORE_MANA_COST);
        } else {
            CultStatue.tell(priest, "soul.restore.no_target");
        }
    }

    private boolean hasCandles(World world, int x, int y, int z) {
        return (BaphometStatue.isLoadedBlock(world, x - 1, y, z, whiteCandle)
                && BaphometStatue.isLoadedBlock(world, x + 1, y, z, whiteCandle))
                || (BaphometStatue.isLoadedBlock(world, x, y, z - 1, whiteCandle)
                && BaphometStatue.isLoadedBlock(world, x, y, z + 1, whiteCandle));
    }

    private static void exchange(EntityPlayer player, ItemStack held, Item reward) {
        CultStatue.consume(player, held, 1);
        award(player, reward);
    }

    static void award(EntityPlayer player, Item reward) {
        ItemStack output = new ItemStack(reward);
        if (!player.inventory.addItemStackToInventory(output)) {
            player.dropPlayerItemWithRandomChoice(output, false);
        }
    }

    private static boolean hasStoneFoundation(World world, int x, int y, int z) {
        if (!isRock(world, x, y, z)) {
            return false;
        }
        return (isRock(world, x - 1, y, z) && isRock(world, x + 1, y, z)
                    && (hasRockRow(world, x, y, z - 1, 1, 0) || hasRockRow(world, x, y, z + 1, 1, 0)))
                || (isRock(world, x, y, z - 1) && isRock(world, x, y, z + 1)
                    && (hasRockRow(world, x - 1, y, z, 0, 1) || hasRockRow(world, x + 1, y, z, 0, 1)));
    }

    private static boolean hasRockRow(World world, int x, int y, int z, int dx, int dz) {
        return isRock(world, x - dx, y, z - dz) && isRock(world, x, y, z) && isRock(world, x + dx, y, z + dz);
    }

    private static boolean isRock(World world, int x, int y, int z) {
        return world.blockExists(x, y, z) && world.getBlock(x, y, z).getMaterial() == Material.rock;
    }

    public static final class AltarItem extends ItemBlock {
        public AltarItem(Block block) {
            super(block);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.altar.late"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.abrahamic_altar"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.abrahamic_altar.tribute"));
            lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.abrahamic_altar.soul",
                    RESTORE_FAITH_REQUIRED, RESTORE_MANA_COST));
        }
    }

    private static final class CommunionFood extends ItemFood {
        CommunionFood(String id, String texture) {
            super(5, 4.0F, false);
            setAlwaysEdible();
            setUnlocalizedName("riftflux.occultwhispers." + id);
            setTextureName("riftflux:occultwhispers/" + texture);
        }

        @Override
        protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
                data.changeSoulTaint(player, -5);
                player.heal(6.0F);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.communion"));
        }
    }

}
