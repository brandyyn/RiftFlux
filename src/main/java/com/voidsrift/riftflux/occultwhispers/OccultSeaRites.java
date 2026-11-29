package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

final class OccultSeaRites {
    private OccultSeaRites() {}

    static void register() {
        OccultEntityRegistry.registerModEntity(OccultKraken.class, "occultwhispers.kraken", riftflux.instance, 80, 3, true);
    }

    static void call(EntityPlayer player, OccultWhispersPlayerData data) {
        World world = player.worldObj;
        if (data.faith < 400 || !data.hasMana(player, 4) || (!player.isWet() && !data.hasTritonBlessing(player))) return;
        if (data.faith >= 480 && data.hasMana(player, 20)) {
            EntityLivingBase visible = ChthonicKnife.lookedAt(world, player, 16);
            if (visible instanceof EntitySquid && !(visible instanceof OccultKraken)) {
                if (makeKraken(world, visible, player)) {
                    data.faith -= 10;
                    data.spendMana(player, 20);
                }
                return;
            }
        }
        if (!player.isInWater()) return;
        int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY);
        int z = MathHelper.floor_double(player.posZ);
        for (int dx = -1; dx <= 1; dx += 2) {
            int bx = x + dx;
            if (!world.blockExists(bx, y, z) || world.getBlock(bx, y, z).getMaterial() != Material.water) continue;
            EntityLivingBase swimmer = world.rand.nextInt(3) == 0 ? new OccultShark(world) : new OccultFish(world);
            swimmer.setLocationAndAngles(bx + 0.5, y + 0.3, z + 0.5, player.rotationYaw, 0);
            if (world.getCollidingBoundingBoxes(swimmer, swimmer.boundingBox).isEmpty() && world.spawnEntityInWorld(swimmer)) {
                data.faith -= 2;
                data.spendMana(player, 4);
                world.playSoundAtEntity(swimmer, "random.splash", 0.75F, 1);
                return;
            }
        }
    }

    private static boolean makeKraken(World world, EntityLivingBase squid, EntityPlayer player) {
        int x = MathHelper.floor_double(squid.posX), y = MathHelper.floor_double(squid.posY), z = MathHelper.floor_double(squid.posZ);
        if (!squid.isInWater() || !world.checkChunksExist(x - 2, y, z - 2, x + 2, y + 2, z + 2)) return false;
        OccultKraken kraken = new OccultKraken(world);
        kraken.setLocationAndAngles(squid.posX, squid.posY, squid.posZ, squid.rotationYaw, 0);
        if (!world.getCollidingBoundingBoxes(kraken, kraken.boundingBox).isEmpty() || !world.spawnEntityInWorld(kraken)) return false;
        squid.setDead();
        world.playSoundAtEntity(player, "mob.enderdragon.growl", 0.7F, 0.5F);
        return true;
    }
}
