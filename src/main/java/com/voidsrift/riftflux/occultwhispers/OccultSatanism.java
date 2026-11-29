package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

final class OccultSatanism {
    static final int[] CANDLES = {-3, 0, 3, 0, 0, -3, 0, 3, -2, -2, -2, 2, 2, -2, 2, 2};
    private static Block blackCandle;

    private OccultSatanism() {}

    static void register(net.minecraft.item.Item wax) {
        blackCandle = OccultModelBlock.candle("black");
        GameRegistry.registerBlock(blackCandle, "occultwhispers_black_candle");
        GameRegistry.addShapelessRecipe(new ItemStack(blackCandle, 2), Items.string, wax, new ItemStack(Items.dye, 1, 0));
        OccultEntityRegistry.registerModEntity(OccultSatanBoss.class, "occultwhispers.satan_boss",
                riftflux.instance, 96, 3, true);
        OccultEntityRegistry.registerModEntity(OccultDamnedSoul.class, "occultwhispers.damned_soul",
                riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(OccultGiantSatan.class, "occultwhispers.giant_satan",
                riftflux.instance, 96, 20, false);
    }

    @SuppressWarnings("unchecked")
    static boolean offerFragment(World world, EntityPlayer player, ItemStack held, int x, int y, int z) {
        if (held == null || held.getItem() != OccultWhispersContent.NETHER_STAR_FRAGMENT) return false;
        if (world.isRemote) return true;
        if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
            CultStatue.tell(player, "munich.peaceful");
            return true;
        }
        if (!hasBlackCandles(world, x, y, z) || !BaphometStatue.isLoadedBlock(world, x - 1, y, z, Blocks.fire)
                || !BaphometStatue.isLoadedBlock(world, x + 1, y, z, Blocks.fire)
                || !BaphometStatue.isLoadedBlock(world, x, y, z - 1, OccultMunich.redCandle)
                || !BaphometStatue.isLoadedBlock(world, x, y, z + 1, OccultMunich.redCandle)) {
            CultStatue.tell(player, "satan.circle");
            return true;
        }
        AxisAlignedBB nearby = AxisAlignedBB.getBoundingBox(x - 12, y - 6, z - 12, x + 13, y + 8, z + 13);
        List<OccultSatanBoss> fights = world.getEntitiesWithinAABB(OccultSatanBoss.class, nearby);
        for (OccultSatanBoss fight : fights) {
            if (fight.isEntityAlive()) {
                CultStatue.tell(player, "satan.active");
                return true;
            }
        }
        if (!world.isAirBlock(x, y + 1, z) || !world.isAirBlock(x, y + 2, z) || !world.isAirBlock(x, y + 3, z)) {
            CultStatue.tell(player, "satan.no_room");
            return true;
        }
        OccultSatanBoss boss = new OccultSatanBoss(world);
        boss.setLocationAndAngles(x + 0.5, y + 1.0, z + 0.5, player.rotationYaw, 0);
        boss.setAttackTarget(player);
        if (world.spawnEntityInWorld(boss)) {
            CultStatue.consume(player, held, 1);
            world.playSoundAtEntity(boss, "mob.wither.spawn", 1, 0.7F);
            CultStatue.tell(player, "satan.summoned");
        }
        return true;
    }

    static boolean hasBlackCandles(World world, int x, int y, int z) {
        for (int i = 0; i < CANDLES.length; i += 2) {
            if (!BaphometStatue.isLoadedBlock(world, x + CANDLES[i], y, z + CANDLES[i + 1], blackCandle)) return false;
        }
        return true;
    }

    static Block blackCandle() { return blackCandle; }

    static boolean generateArena(World world, int x, int z, Block brick) {
        int centerY = world.getTopSolidOrLiquidBlock(x, z);
        if (centerY < 4 || centerY >= world.getActualHeight() - 12) return false;
        int y = centerY;
        for (int dz = -5; dz <= 5; dz++) {
            for (int dx = -5; dx <= 5; dx++) {
                if (dx * dx + dz * dz > 29) continue;
                int surface = world.getTopSolidOrLiquidBlock(x + dx, z + dz);
                if (surface < 1 || Math.abs(surface - centerY) > 4
                        || !world.getBlock(x + dx, surface - 1, z + dz).getMaterial().isSolid()) {
                    return false;
                }
                y = Math.max(y, surface);
            }
        }
        if (y >= world.getActualHeight() - 12) return false;
        for (int dz = -5; dz <= 5; dz++) {
            for (int dx = -5; dx <= 5; dx++) {
                if (dx * dx + dz * dz <= 29
                        && (!world.isAirBlock(x + dx, y, z + dz) || !world.isAirBlock(x + dx, y + 1, z + dz))) {
                    return false;
                }
            }
        }
        for (int dz = -5; dz <= 5; dz++) {
            for (int dx = -5; dx <= 5; dx++) {
                int distance = dx * dx + dz * dz;
                if (distance <= 29) {
                    Block floor = distance >= 19 ? brick : Blocks.nether_brick;
                    int surface = world.getTopSolidOrLiquidBlock(x + dx, z + dz);
                    for (int support = surface; support < y - 1; support++) {
                        world.setBlock(x + dx, support, z + dz, brick, 0, 2);
                    }
                    world.setBlock(x + dx, y - 1, z + dz, floor, 0, 2);
                }
            }
        }
        world.setBlock(x - 5, y, z, OccultMunich.redCandle, 0, 2);
        world.setBlock(x + 5, y, z, OccultMunich.redCandle, 0, 2);
        world.setBlock(x, y, z - 5, OccultMunich.redCandle, 0, 2);
        world.setBlock(x, y, z + 5, OccultMunich.redCandle, 0, 2);
        OccultGiantSatan giant = new OccultGiantSatan(world);
        giant.setLocationAndAngles(x + 0.5, y, z + 0.5, 0, 0);
        world.spawnEntityInWorld(giant);
        return true;
    }
}
