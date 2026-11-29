package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldServer;

final class OccultSoullessOmens {
    private OccultSoullessOmens() {}

    static void register() {
        OccultEntityRegistry.registerModEntity(OccultDjinn.class, "occultwhispers.friendly_djinn",
                riftflux.instance, 64, 3, true);
    }

    static void advance(EntityPlayerMP player, OccultWhispersPlayerData data) {
        int before = data.omenTicks;
        data.omenTicks = before + 20;
        WorldServer world = (WorldServer) player.worldObj;
        if (before < 24000 && data.omenTicks >= 24000) {
            int choice = data.omenChoice = world.rand.nextInt(11);
            if (choice <= 1) {
                world.playSoundAtEntity(player, "ambient.weather.thunder", 0.7F, 0.8F);
                world.func_147487_a("fireworksSpark", player.posX + (choice == 0 ? 15 : -15), player.posY + 1,
                        player.posZ, 30, 0.3, 1.1, 0.3, 0.12);
            } else if (choice <= 5 || choice == 8) {
                OccultElementalField warning = new OccultElementalField(world, player, choice == 8
                        ? OccultElementalField.EARTHQUAKE : OccultElementalField.SMALL_SPIKES, 250);
                double x = player.posX + (choice == 2 ? 7 : choice == 3 ? -7 : 0);
                double z = player.posZ + (choice == 4 ? -7 : choice == 5 ? 7 : 0);
                if (world.blockExists(net.minecraft.util.MathHelper.floor_double(x), (int) player.posY,
                        net.minecraft.util.MathHelper.floor_double(z))) {
                    warning.setPosition(x, player.boundingBox.minY, z);
                    world.spawnEntityInWorld(warning);
                }
            } else if (choice == 6 && player.dimension == 0) {
                CultStatue.setWeather(world, false);
            } else if (choice == 7 && world.difficultySetting != EnumDifficulty.PEACEFUL) {
                spawnNear(player, new EntityZombie(world));
            } else if (choice == 9) {
                OccultFireFamiliar flame = new OccultFireFamiliar(world, player);
                flame.setPosition(player.posX, player.posY + 1, player.posZ);
                world.spawnEntityInWorld(flame);
            } else if (choice == 10) {
                player.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 0));
            }
        }
        // The original put the payoff inside an earlier equality check, making it unreachable.
        if (data.omenTicks < 26400) return;
        data.omenTicks = 0;
        switch (data.omenChoice) {
            case 0:
                OccultSteam.give(player, new ItemStack(Items.emerald, 3));
                OccultSteam.give(player, new ItemStack(Items.gold_ingot, 5));
                OccultSteam.give(player, new ItemStack(Items.diamond, 4));
                CultStatue.tell(player, "omen.treasure");
                break;
            case 1:
                data.knowledge = (int) Math.min(Integer.MAX_VALUE, (long) data.knowledge + 6);
                data.increaseMaximumMana(player, 4);
                break;
            case 2:
                player.dropOneItem(true);
                break;
            case 4:
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 400, 1));
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 400, 1));
                break;
            case 5:
                player.attackEntityFrom(DamageSource.cactus, 3);
                break;
            case 6:
                player.attackEntityFrom(DamageSource.magic, 6);
                world.playSoundAtEntity(player, "ambient.weather.thunder", 0.85F, 1);
                break;
            case 7:
                OccultGhost ghost = new OccultGhost(world);
                ghost.setLife(1200);
                if (spawnNear(player, ghost)) ghost.setAttackTarget(player);
                break;
            case 8:
                player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 140, 4));
                player.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 140, 2));
                break;
            case 9:
                OccultDjinn djinn = new OccultDjinn(world);
                djinn.setTamed(true);
                djinn.func_152115_b(player.getUniqueID().toString());
                spawnNear(player, djinn);
                break;
            case 10:
                player.addPotionEffect(new PotionEffect(Potion.wither.id, 400, 1));
                player.addPotionEffect(new PotionEffect(Potion.blindness.id, 400, 1));
                break;
            default:
                break;
        }
    }

    private static boolean spawnNear(EntityPlayerMP player, EntityLiving entity) {
        for (int i = 0; i < 4; i++) {
            double x = player.posX + (i == 0 ? 2 : i == 1 ? -2 : 0);
            double y = player.boundingBox.minY;
            double z = player.posZ + (i == 2 ? 2 : i == 3 ? -2 : 0);
            if (!ChthonicKnife.isSafeDestination(player.worldObj, entity, x, y, z)) continue;
            entity.setPosition(x, y, z);
            if (player.worldObj.checkNoEntityCollision(entity.boundingBox) && player.worldObj.spawnEntityInWorld(entity)) return true;
        }
        return false;
    }
}
