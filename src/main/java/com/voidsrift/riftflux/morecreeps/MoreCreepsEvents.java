package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.morecreeps.util.CreepsEntityScale;
import com.voidsrift.riftflux.morecreeps.entity.EntityCaveman;
import com.voidsrift.riftflux.morecreeps.entity.EntityFloob;
import com.voidsrift.riftflux.morecreeps.entity.EntityGooGoat;
import com.voidsrift.riftflux.morecreeps.entity.EntityMoney;
import com.voidsrift.riftflux.morecreeps.entity.EntityPreacher;
import com.voidsrift.riftflux.morecreeps.entity.EntityRockMonster;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessagePlayWelcomeSound;
import com.voidsrift.riftflux.morecreeps.network.MessageSetLawyerFine;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/** Forge and FML bus handlers for the More Creeps module (both sides). */
public final class MoreCreepsEvents {
    private static final int INVENTORY_ACHIEVEMENT_INTERVAL = 20;

    private static final int[] FLOOB_TIERS = {1, 20};
    private static final int[] GOO_TIERS = {1, 10, 25};
    private static final int[] CAVEMAN_TIERS = {1, 10, 50};

    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer) {
            CreepsPlayerData.register((EntityPlayer) event.entity);
        }
    }

    /** Creatures switched off in the "mocreeps.mobs" config never enter a world, whatever tried to spawn them. */
    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!MoreCreepsContent.isEntityEnabled(event.entity.getClass())) {
            event.setCanceled(true);
        }
    }

    /** Option category mocreeps.drops: a configured list replaces all of a creature's regular drops. */
    @SubscribeEvent
    public void onLivingDrops(net.minecraftforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.entityLiving instanceof com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase)) {
            return;
        }
        com.voidsrift.riftflux.morecreeps.util.CreepsLootList drops = MoreCreepsContent.getConfiguredDrops(event.entityLiving.getClass());
        if (drops == null) {
            return;
        }
        event.drops.clear();
        net.minecraft.entity.EntityLivingBase entity = event.entityLiving;
        java.util.Random rand = entity.getRNG();
        java.util.List<com.voidsrift.riftflux.morecreeps.util.CreepsLootList.Entry> entries = drops.entries();
        for (int i = 0; i < entries.size(); i++) {
            com.voidsrift.riftflux.morecreeps.util.CreepsLootList.Entry entry = entries.get(i);
            double chance = entry.value > 1.0D ? entry.value / 100.0D : entry.value;
            if (rand.nextDouble() < chance) {
                net.minecraft.entity.item.EntityItem item = new net.minecraft.entity.item.EntityItem(entity.worldObj,
                        entity.posX, entity.posY + 0.5D, entity.posZ, entry.roll(rand));
                item.delayBeforeCanPickup = 10;
                event.drops.add(item);
            }
        }
    }

    /** Achievement counters are progress, so they survive death; the lawyer fine resets as in 1.12.2. */
    @SubscribeEvent
    public void onPlayerClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        CreepsPlayerData.get(event.entityPlayer).copyCountersFrom(CreepsPlayerData.get(event.original));
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;

        if (MoreCreepsConfig.playWelcomeSound) {
            CreepsNetwork.CHANNEL.sendTo(new MessagePlayWelcomeSound(), player);
        }

        CreepsNetwork.CHANNEL.sendTo(new MessageSetLawyerFine(CreepsPlayerData.get(player).getFine()), player);
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.player == null || event.player.worldObj.isRemote || event.crafting == null) {
            return;
        }
        Item item = event.crafting.getItem();
        if (item == CreepsItems.frisbee) {
            MoreCreepsAchievements.grant(event.player, MoreCreepsAchievements.frisbee);
        } else if (item == CreepsItems.guineaPigRadio) {
            MoreCreepsAchievements.grant(event.player, MoreCreepsAchievements.guineaPigRadio);
        } else if (item == CreepsItems.rocket) {
            MoreCreepsAchievements.grant(event.player, MoreCreepsAchievements.craftRocket);
        }
    }

    /** Kill achievements that 1.2.5 awarded from each creature's death code. */
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.entity.worldObj.isRemote || !(event.source.getEntity() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.source.getEntity();

        if (event.entity instanceof EntityFloob) {
            MoreCreepsAchievements.progress(player, MoreCreepsAchievements.COUNT_FLOOB_KILLS, FLOOB_TIERS,
                    MoreCreepsAchievements.floobKill, MoreCreepsAchievements.floobicide);
        } else if (event.entity instanceof EntityGooGoat) {
            MoreCreepsAchievements.progress(player, MoreCreepsAchievements.COUNT_GOO_KILLS, GOO_TIERS,
                    MoreCreepsAchievements.gooKill, MoreCreepsAchievements.gooKill10, MoreCreepsAchievements.gooKill25);
        } else if (event.entity instanceof EntityCaveman) {
            MoreCreepsAchievements.progress(player, MoreCreepsAchievements.COUNT_CAVEMAN_KILLS, CAVEMAN_TIERS,
                    MoreCreepsAchievements.caveman1, MoreCreepsAchievements.caveman10, MoreCreepsAchievements.caveman50);
        } else if (event.entity instanceof EntityPreacher) {
            MoreCreepsAchievements.grant(player, MoreCreepsAchievements.goToHell);
            if (event.source.getSourceOfDamage() instanceof EntityMoney) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.falseIdol);
            }
        } else if (event.entity instanceof EntityRockMonster) {
            MoreCreepsAchievements.grant(player, MoreCreepsAchievements.rockMonster);
        }
    }

    /**
     * Money and RAM totals are checked on an interval instead of on each pickup, which covers every way the items
     * arrive (pickup, crafting, Sneaky Sal, Schlump gifts, satchels).
     */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        EntityPlayer player = event.player;
        if (player.worldObj.isRemote) {
            CreepsSide.updateClientJumpState(player);
            return;
        }

        if (player.ticksExisted % INVENTORY_ACHIEVEMENT_INTERVAL != 0) {
            return;
        }

        if (!MoreCreepsAchievements.hasAchievement(player, MoreCreepsAchievements.bucks1000)) {
            int money = InventoryHelper.getItemCount(player.inventory, CreepsItems.money);
            if (money >= 100) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.bucks100);
            }
            if (money >= 500) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.bucks500);
            }
            if (money >= 1000) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.bucks1000);
            }
        }
        if (!MoreCreepsAchievements.hasAchievement(player, MoreCreepsAchievements.ram1024)) {
            // Each chip is 16K: 128K = 8 chips, 512K = 32, 1024K = 64.
            int ram = InventoryHelper.getItemCount(player.inventory, CreepsItems.ram16k);
            if (ram >= 8) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.ram128);
            }
            if (ram >= 32) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.ram512);
            }
            if (ram >= 64) {
                MoreCreepsAchievements.grant(player, MoreCreepsAchievements.ram1024);
            }
        }
    }
}
