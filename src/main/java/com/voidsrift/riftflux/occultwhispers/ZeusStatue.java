package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

final class ZeusStatue extends CultStatue {
    private static final int FAITH_REQUIRED = 400;
    private static final int FAITH_COST = 40;
    private static final int MANA_COST = 10;
    private final BaphometStatue rituals;

    private ZeusStatue(Item tribute, BaphometStatue rituals) {
        super("zeus", "quartz_block_side", 1, tribute);
        this.rituals = rituals;
    }

    static ZeusStatue create(Item wax, BaphometStatue rituals) {
        Item tribute = new Item().setUnlocalizedName("riftflux.occultwhispers.zeus_tribute")
                .setTextureName("riftflux:occultwhispers/ztrib").setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(tribute, "occultwhispers_zeus_tribute");
        GameRegistry.addShapelessRecipe(new ItemStack(tribute), Items.bone, Items.bone, wax);
        return new ZeusStatue(tribute, rituals);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (!player.isSneaking() || held == null || !(held.getItem() instanceof ChthonicKnife)) {
            return super.onBlockActivated(world, x, y, z, player, face, hitX, hitY, hitZ);
        }
        if (player instanceof EntityPlayerMP) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!id.equals(data.cult) || data.faith < 400 || !data.hasMana(player, 10)
                    || !(world.isRaining() || world.isThundering() || !player.onGround
                            || player.isPotionActive(Potion.damageBoost)) || !rituals.hasMarks(world, x, y, z)) {
                tell(player, "zeus.cloud_requirements");
            } else if (OccultRainCloud.summon(world, x, z, (EntityPlayerMP) player, data.faith, true)) {
                data.faith -= 15;
                data.spendMana(player, 10);
            }
        }
        return true;
    }

    @Override
    boolean useRite(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        if (held.getItem() != Items.golden_sword) {
            return false;
        }
        if (world.provider.dimensionId != 0) {
            tell(player, "zeus.overworld");
        } else if (data.faith < FAITH_REQUIRED || !data.hasMana(player, MANA_COST)) {
            tell(player, "zeus.requirements", FAITH_REQUIRED, MANA_COST);
        } else {
            consume(player, held, 1);
            data.faith -= FAITH_COST;
            data.spendMana(player, MANA_COST);
            setWeather(world, true);
            tell(player, "zeus.storm_started", data.faith);
        }
        return true;
    }
}
