package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

final class OccultSacredRites {
    private OccultSacredRites() {}

    static void register() {
        OccultEntityRegistry.registerModEntity(OccultSacredGuardian.class, "occultwhispers.sacred_guardian",
                riftflux.instance, 80, 3, true);
    }

    @SuppressWarnings("unchecked")
    static boolean tryRite(World world, EntityPlayer player, ItemStack offered, OccultWhispersPlayerData data,
            int x, int y, int z, BaphometStatue circles, boolean candles, boolean foundation) {
        if (!player.isSneaking() || offered == null) return false;
        Item offering = offered.getItem();
        int faith, required, mana;
        if (offering == Items.iron_helmet) {
            if (candles) return false;
            required = 240;
            faith = 40;
            mana = 10;
        } else if (offering == Items.golden_apple) {
            required = 300;
            faith = 10;
            mana = 20;
        } else if (offering == Items.gold_ingot) {
            // The original lower trigger charged players before this actual recipient requirement.
            required = 670;
            faith = 30;
            mana = 27;
        } else if (offering == Items.nether_star) {
            required = 777;
            faith = 700;
            mana = 100;
        } else return false;
        if (!data.hasSoul() || data.faith < required || !data.hasMana(player, mana)
                || (offering != Items.iron_helmet && (!candles || !foundation))) {
            CultStatue.tell(player, "altar.late_requirements", required, mana);
            return true;
        }
        double cx = x + 0.5, cy = y + 1, cz = z + 0.5;
        if (offering == Items.iron_helmet) {
            OccultElementalField protection = new OccultElementalField(world, player, OccultElementalField.SACRED_BARRIER, data.faith);
            protection.setPosition(cx, cy, cz);
            if (!world.spawnEntityInWorld(protection)) return true;
        } else if (offering == Items.golden_apple) {
            AxisAlignedBB area = AxisAlignedBB.getBoundingBox(cx - 5, cy - 5, cz - 5, cx + 5, cy + 5, cz + 5);
            List<EntityPlayerMP> targets = world.getEntitiesWithinAABB(EntityPlayerMP.class, area);
            boolean changed = cleanse(player);
            for (EntityPlayerMP target : targets) {
                if (target != player && target.isEntityAlive() && target.getDistanceSq(cx, cy, cz) < 25) changed |= cleanse(target);
            }
            if (!changed) return true;
        } else if (offering == Items.gold_ingot) {
            if (!circles.hasMarks(world, x, y - 1, z) || !world.isAirBlock(x, y + 1, z) || !world.isAirBlock(x, y + 2, z)) {
                CultStatue.tell(player, "altar.late_circle");
                return true;
            }
            OccultSacredGuardian angel = new OccultSacredGuardian(world);
            angel.bind(player, false);
            angel.setPosition(cx, cy, cz);
            if (!world.checkNoEntityCollision(angel.boundingBox) || !world.spawnEntityInWorld(angel)) return true;
        } else {
            if (!circles.hasLargeMarks(world, x, y - 1, z)) {
                CultStatue.tell(player, "altar.late_circle");
                return true;
            }
            List<EntityVillager> villagers = world.getEntitiesWithinAABB(EntityVillager.class,
                    AxisAlignedBB.getBoundingBox(cx - 5, cy - 5, cz - 5, cx + 5, cy + 5, cz + 5));
            EntityVillager priest = null;
            for (EntityVillager candidate : villagers) {
                if (candidate.getProfession() == 2 && candidate.isEntityAlive() && !candidate.isChild() && !candidate.isTrading()
                        && candidate.ridingEntity == null && candidate.getDistanceSq(cx, cy, cz) < 25) {
                    priest = candidate;
                    break;
                }
            }
            if (priest == null) return true;
            OccultSacredGuardian host = new OccultSacredGuardian(world);
            host.bind(player, true);
            host.setLocationAndAngles(priest.posX, priest.posY, priest.posZ, priest.rotationYaw, 0);
            if (!world.getCollidingBoundingBoxes(host, host.boundingBox).isEmpty() || !world.spawnEntityInWorld(host)) return true;
            priest.setDead();
        }
        CultStatue.consume(player, offered, 1);
        data.faith -= faith;
        data.spendMana(player, mana);
        world.playSoundAtEntity(player, "mob.zombie.remedy", 0.8F, 1.25F);
        ((WorldServer) world).func_147487_a("happyVillager", cx, cy, cz, 22, 0.85, 0.85, 0.85, 0.08);
        return true;
    }

    private static boolean cleanse(EntityPlayer target) {
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(target);
        if (data.soulTaint() == 0) return false;
        data.changeSoulTaint(target, -30);
        return true;
    }
}
