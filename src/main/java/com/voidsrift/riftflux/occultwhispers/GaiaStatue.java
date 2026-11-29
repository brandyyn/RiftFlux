package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

final class GaiaStatue extends CultStatue {
    private final BaphometStatue rituals;

    GaiaStatue(BaphometStatue rituals) {
        super("gaia", "mossy_cobblestone", 1, Items.carrot, Items.potato, Items.wheat, Items.apple);
        this.rituals = rituals;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int face, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        ItemStack held = player.getHeldItem();
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (held == null || held.getItem() != Items.iron_ingot || !id.equals(data.cult)
                || !(player instanceof EntityPlayerMP)) {
            activate(world, player, held, data);
            return true;
        }
        if (data.faith < 230 || !data.hasMana(player, 10) || !rituals.hasMediumMarks(world, x, y, z)) {
            tell(player, "gaia.ore_requirements");
            return true;
        }
        if (!GaiaOreRite.start(world, (EntityPlayerMP) player, this, x, y, z)) {
            tell(player, "gaia.ore_busy");
            return true;
        }
        consume(player, held, 1);
        data.faith -= 10;
        data.spendMana(player, 10);
        tell(player, "gaia.ore_started");
        return true;
    }
}
