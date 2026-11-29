package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

final class PoseidonStatue extends CultStatue {
    static final int RAIN_FAITH_REQUIRED = 400;
    static final int RAIN_FAITH_COST = 50;
    private final BaphometStatue rituals;

    PoseidonStatue(BaphometStatue rituals) {
        super("poseidon", "stonebrick", 2, Items.fish);
        this.rituals = rituals;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (!player.isSneaking() || held == null || !(held.getItem() instanceof TritonTrident)) {
            return super.onBlockActivated(world, x, y, z, player, face, hitX, hitY, hitZ);
        }
        if (player instanceof EntityPlayerMP) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (!id.equals(data.cult) || data.faith < 400 || !data.hasMana(player, 10)
                    || !rituals.hasMarks(world, x, y, z) || !TritonTrident.waterConditions(world, player, data)) {
                tell(player, "poseidon.cloud_requirements");
            } else if (OccultRainCloud.summon(world, x, z, (EntityPlayerMP) player, data.faith, false)) {
                data.faith -= 16;
                data.spendMana(player, 10);
            }
        }
        return true;
    }

    @Override
    boolean useRite(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        if (held.getItem() != Items.diamond_sword) {
            return false;
        }
        if (data.faith < RAIN_FAITH_REQUIRED) {
            tell(player, "poseidon.need_faith", RAIN_FAITH_REQUIRED, data.faith);
            return true;
        }
        if (world.provider.dimensionId != 0) {
            tell(player, "poseidon.overworld");
            return true;
        }
        consume(player, held, 1);
        if (world.rand.nextInt(5) != 0) {
            tell(player, "poseidon.rain_failed");
            return true;
        }
        setWeather(world, false);
        data.faith -= RAIN_FAITH_COST;
        tell(player, "poseidon.rain_started", data.faith);
        return true;
    }
}
