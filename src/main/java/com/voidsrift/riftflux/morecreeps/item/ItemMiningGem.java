package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemMiningGem extends CreepsItem {
    public ItemMiningGem() {
        super("mining_gem", "gem3");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.MINING_GEM_DURABILITY);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();

        // 1.12.2 traced 5 blocks from the eye position, stopping on liquids; the vanilla helper does the same.
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }

        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        Block block = world.getBlock(x, y, z);

        if (block == Blocks.stone || block == Blocks.cobblestone || block == Blocks.mossy_cobblestone || block == Blocks.gravel) {
            if (!world.isRemote) {
                stack.damageItem(1, player);
            }
            player.playSound(CreepsSounds.miningGemSound, 1.0F, 1.0F);
            if (world.isRemote) {
                spawnParticles(world, "explode", x, y, z);
            } else {
                switch (itemRand.nextInt(7)) {
                    case 1:
                        if (itemRand.nextInt(7) == 0) {
                            world.setBlock(x, y, z, Blocks.gold_ore);
                        }
                        break;
                    case 2:
                        if (itemRand.nextInt(5) == 0) {
                            world.setBlock(x, y, z, Blocks.iron_ore);
                        }
                        break;
                    case 3:
                        world.setBlock(x, y, z, Blocks.coal_ore);
                        break;
                    case 4:
                        if (itemRand.nextInt(5) == 0) {
                            world.setBlock(x, y, z, Blocks.lapis_ore);
                        }
                        break;
                    case 5:
                        if (itemRand.nextInt(10) == 0) {
                            world.setBlock(x, y, z, Blocks.diamond_ore);
                        }
                        break;
                    case 6:
                        if (itemRand.nextInt(3) == 0) {
                            world.setBlock(x, y, z, Blocks.redstone_ore);
                        }
                        break;
                    default:
                        world.setBlockToAir(x, y, z);
                        break;
                }
            }
        } else {
            player.playSound(CreepsSounds.miningGemBadSound, 1.0F, 1.0F);
            if (world.isRemote) {
                spawnParticles(world, "smoke", x, y, z);
            }
        }
        return stack;
    }

    private static void spawnParticles(World world, String particle, int x, int y, int z) {
        for (int i = 0; i < 20; i++) {
            double d = itemRand.nextGaussian() * 0.02D;
            double d1 = itemRand.nextGaussian() * 0.02D;
            double d2 = itemRand.nextGaussian() * 0.02D;
            world.spawnParticle(particle, x + itemRand.nextFloat() * 1.5F, (y + 0.5F) + itemRand.nextFloat() * 2.5F,
                    z + itemRand.nextFloat() * 1.5F, d, d1, d2);
        }
    }
}
