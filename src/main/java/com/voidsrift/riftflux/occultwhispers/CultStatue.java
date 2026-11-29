package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldInfo;

class CultStatue extends OccultModelBlock {
    final String id;
    private final Item[] tributes;
    private final int tributeCost;
    private final boolean animalTribute;

    CultStatue(String id, String texture, int tributeCost, Item... tributes) {
        super(Material.rock);
        this.id = id;
        this.tributeCost = tributeCost;
        animalTribute = "hades".equals(id) || "poseidon".equals(id) || "moloch".equals(id)
                || "amun_ra".equals(id) || "zeus".equals(id);
        this.tributes = tributes;
        setBlockName("riftflux.occultwhispers." + id + "_statue");
        setBlockTextureName(texture);
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(1.5F);
        setStepSound(soundTypeStone);
        setHarvestLevel("pickaxe", 0);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            activate(world, player, player.getHeldItem(), data);
            if (animalTribute && id.equals(data.cult)) {
                data.cultShrine = new StatueSite(this, world, x, y, z);
            }
        }
        return true;
    }

    void activate(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        OccultStatueRewards rewards = OccultStatueRewards.forShrine(id);
        boolean member = id.equals(data.cult);
        if (!member) {
            if (held == null || held.getItem() != OccultWhispersContent.NETHER_STAR_FRAGMENT) {
                tell(player, "join");
            } else if (!data.hasSoul() || data.soulTaint() > 300) {
                tell(player, "tainted");
            } else {
                consume(player, held, 1);
                data.cult = id;
                data.faith = 3;
                data.cultShrine = null;
                tell(player, "joined", data.faith);
                if (rewards != null) rewards.milestones(id, data.faith, player, data);
            }
            return;
        }

        if (rewards != null) rewards.milestones(id, data.faith, player, data);
        if (held != null && useRite(world, player, held, data)) {
            return;
        }
        if (rewards != null && rewards.exchange(id, data.faith, player, held, data)) return;
        if (held != null) {
            for (Item tribute : tributes) {
                if (held.getItem() == tribute) {
                    if (held.stackSize < tributeCost) {
                        tell(player, "tribute_count", tributeCost);
                        return;
                    }
                    if (data.faith < Integer.MAX_VALUE) {
                        consume(player, held, tributeCost);
                        ++data.faith;
                        if (rewards != null) {
                            rewards.offered(id, player, data);
                            rewards.milestones(id, data.faith, player, data);
                        }
                    }
                    break;
                }
            }
        }
        tell(player, "faith", data.faith);
    }

    boolean useRite(World world, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        return false;
    }

    static void consume(EntityPlayer player, ItemStack stack, int count) {
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize -= count;
            if (stack.stackSize == 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
    }

    static void tell(EntityPlayer player, String key, Object... args) {
        player.addChatMessage(new ChatComponentTranslation("message.riftflux.occultwhispers." + key, args));
    }

    static void setWeather(World world, boolean thunder) {
        int duration = (300 + world.rand.nextInt(600)) * 20;
        WorldInfo weather = world.getWorldInfo();
        weather.setRainTime(duration);
        weather.setThunderTime(thunder ? duration : 0);
        weather.setRaining(true);
        weather.setThundering(thunder);
    }
}
