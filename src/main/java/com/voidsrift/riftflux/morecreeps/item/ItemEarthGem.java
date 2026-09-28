package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemEarthGem}: tills random dirt and grass around the player, plants wheat on it and grows
 * wheat that is already planted. 32 uses.
 */
public class ItemEarthGem extends CreepsItem {
    public ItemEarthGem() {
        super("earth_gem", "gem2");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.EARTH_GEM_DURABILITY);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.playSound(CreepsSounds.earthGemSound, 1.0F, 1.0F);
        player.swingItem();
        stack.damageItem(1, player);

        // Block edits are server-authoritative (1.12.2 also rolled them on the client with a different random).
        if (world.isRemote) {
            return stack;
        }

        double feetY = player.boundingBox.minY;
        for (int i = -2; i < 4; i++) {
            for (int k = -3; k < 3; k++) {
                for (int j = -3; j < 3; j++) {
                    int x = MathHelper.floor_double(player.posX + k);
                    int z = MathHelper.floor_double(player.posZ + j);
                    int y1 = MathHelper.floor_double((feetY - 2.0D) + i);
                    int y2 = y1 + 1;

                    Block block = world.getBlock(x, y1, z);
                    if ((block == Blocks.dirt || block == Blocks.grass) && itemRand.nextInt(5) == 0 && world.isAirBlock(x, y2, z)) {
                        // 1.2.5 CREEPSFxDirt burst (texture index 12) at the new crop.
                        CreepsEffects.spawn(world, CreepsEffects.Effect.DIRT, x + 0.5D, feetY + 1.62D + i, z + 0.5D,
                                0.0D, 0.0D, 0.0D, 12, 1.0F, 15, 0.02F, 0.02F);
                        world.setBlock(x, y1, z, Blocks.farmland, 0, 3);
                        world.setBlock(x, y2, z, Blocks.wheat, 0, 3);
                        block = Blocks.farmland;
                    }

                    // 1.2.5 advanced the crop standing on farmland by one stage.
                    if (block == Blocks.farmland && world.getBlock(x, y2, z) == Blocks.wheat) {
                        int meta = world.getBlockMetadata(x, y2, z);
                        if (meta < 7) {
                            world.setBlockMetadataWithNotify(x, y2, z, meta + 1, 3);
                        }
                    }
                }
            }
        }
        return stack;
    }
}
