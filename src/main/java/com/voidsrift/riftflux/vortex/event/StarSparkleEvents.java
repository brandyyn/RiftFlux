package com.voidsrift.riftflux.vortex.event;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.entity.EntityStarSparkle;
import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.nmccoy.legendgear.LegendGear2;

import java.util.Map;
import java.util.WeakHashMap;

/** Server-side combat and harvest effects supplied by Star Sparkle. */
public final class StarSparkleEvents {
    private static final int MAX_TRACKED_PLACEMENTS = 5;
    private static final Map<EntityPlayer, RecentPlacements> RECENT_PLACEMENTS =
            new WeakHashMap<EntityPlayer, RecentPlacements>();

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.entityLiving == null || event.entityLiving instanceof EntityPlayer
                || event.entityLiving.worldObj.isRemote) {
            return;
        }

        Entity sourceEntity = event.source == null ? null : event.source.getEntity();
        // Player melee attacks are handled from AttackEntityEvent below.  That
        // event is the reliable player-hit hook; keeping this path for non-player
        // attackers preserves Star Sparkle on mobs without double procs.
        if (!(sourceEntity instanceof EntityLivingBase) || sourceEntity instanceof EntityPlayer) {
            return;
        }
        EntityLivingBase attacker = (EntityLivingBase) sourceEntity;
        spawnCombatStar(attacker, event.entityLiving);
    }

    /**
     * Forge fires AttackEntityEvent for a player's direct melee swing before
     * downstream damage handlers.  This makes intrinsic Starmetal tools behave
     * exactly like an NBT-enchanted Starglass Sword.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerAttack(AttackEntityEvent event) {
        if (event == null || event.isCanceled() || event.entityPlayer == null
                || event.target == null || !(event.target instanceof EntityLivingBase)
                || event.target instanceof EntityPlayer || event.entityPlayer.worldObj.isRemote) {
            return;
        }
        spawnCombatStar(event.entityPlayer, (EntityLivingBase) event.target);
    }

    private static void spawnCombatStar(EntityLivingBase attacker, EntityLivingBase target) {
        if (attacker == null || target == null || attacker.worldObj == null
                || attacker.worldObj.isRemote || target instanceof EntityPlayer) {
            return;
        }
        ItemStack held = attacker.getHeldItem();
        if (!StarSparkleContent.has(held)
                || !roll(attacker.worldObj, ModConfig.starSparkleFallingStarChancePercent)) {
            return;
        }
        attacker.worldObj.spawnEntityInWorld(new EntityStarSparkle(attacker.worldObj, target));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onStarSparkleExplosion(ExplosionEvent.Detonate event) {
        if (!(event.explosion.exploder instanceof EntityStarSparkle)) {
            return;
        }
        for (int i = event.getAffectedEntities().size() - 1; i >= 0; --i) {
            if (event.getAffectedEntities().get(i) instanceof EntityPlayer) {
                event.getAffectedEntities().remove(i);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlace(BlockEvent.PlaceEvent event) {
        if (!event.world.isRemote && !event.isCanceled()) {
            rememberPlacement(event.player, event.world, event.x, event.y, event.z);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote || event.harvester == null) {
            return;
        }

        ItemStack held = event.harvester.getHeldItem();
        if (StarSparkleContent.has(held)
                && !wasRecentlyPlaced(event.harvester, event.world, event.x, event.y, event.z)
                && LegendGear2.starDust != null
                && roll(event.world, ModConfig.starSparkleStardustDropChancePercent)) {
            event.drops.add(new ItemStack(LegendGear2.starDust, 1, 0));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onCreativeBreak(BlockEvent.BreakEvent event) {
        if (!event.world.isRemote && !event.isCanceled() && event.getPlayer() != null
                && event.getPlayer().capabilities.isCreativeMode) {
            forgetPlacement(event.getPlayer(), event.world, event.x, event.y, event.z);
        }
    }

    private static void rememberPlacement(EntityPlayer player, World world, int x, int y, int z) {
        if (player == null || world == null) {
            return;
        }
        synchronized (RECENT_PLACEMENTS) {
            RecentPlacements placements = RECENT_PLACEMENTS.get(player);
            if (placements == null) {
                placements = new RecentPlacements();
                RECENT_PLACEMENTS.put(player, placements);
            }
            placements.add(world, x, y, z);
        }
    }

    private static boolean wasRecentlyPlaced(EntityPlayer player, World world, int x, int y, int z) {
        if (player == null || world == null) {
            return false;
        }
        synchronized (RECENT_PLACEMENTS) {
            RecentPlacements placements = RECENT_PLACEMENTS.get(player);
            return placements != null && placements.contains(world, x, y, z);
        }
    }

    private static void forgetPlacement(EntityPlayer player, World world, int x, int y, int z) {
        if (player == null || world == null) {
            return;
        }
        synchronized (RECENT_PLACEMENTS) {
            RecentPlacements placements = RECENT_PLACEMENTS.get(player);
            if (placements != null) {
                placements.remove(world, x, y, z);
            }
        }
    }

    private static boolean roll(World world, float percent) {
        return percent >= 100.0F || percent > 0.0F && world.rand.nextFloat() * 100.0F < percent;
    }

    private static final class RecentPlacements {
        private final Placement[] entries = new Placement[MAX_TRACKED_PLACEMENTS];
        private int nextIndex;

        private void add(World world, int x, int y, int z) {
            entries[nextIndex] = new Placement(dimension(world), x, y, z);
            nextIndex = (nextIndex + 1) % entries.length;
        }

        private boolean contains(World world, int x, int y, int z) {
            int dimension = dimension(world);
            for (int i = 0; i < entries.length; ++i) {
                Placement placement = entries[i];
                if (placement == null) {
                    continue;
                }
                if (placement.dimension == dimension && placement.x == x
                        && placement.y == y && placement.z == z) {
                    return true;
                }
            }
            return false;
        }

        private void remove(World world, int x, int y, int z) {
            int dimension = dimension(world);
            for (int i = 0; i < entries.length; ++i) {
                Placement placement = entries[i];
                if (placement != null && placement.dimension == dimension
                        && placement.x == x && placement.y == y && placement.z == z) {
                    entries[i] = null;
                }
            }
        }

        private static int dimension(World world) {
            return world.provider == null ? Integer.MIN_VALUE : world.provider.dimensionId;
        }
    }

    private static final class Placement {
        private final int dimension;
        private final int x;
        private final int y;
        private final int z;

        private Placement(int dimension, int x, int y, int z) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
