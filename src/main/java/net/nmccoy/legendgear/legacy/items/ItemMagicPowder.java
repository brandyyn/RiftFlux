package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.mixinhooks.IAgeLockable;
import gravestone.block.BlockGSCandle;
import gravestone.block.BlockGSSkullCandle;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import gravestone.core.GSBlock;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.nmccoy.legendgear.legacy.LegendGear;

public class ItemMagicPowder extends Item {
    public ItemMagicPowder() {
        this.setUnlocalizedName("itemMagicPowder");
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setMaxStackSize(16);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:" + this.getUnlocalizedName().substring(5));
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        // Crystal Bow uses MoreBows' rare (aqua) name colour.
        return EnumChatFormatting.AQUA + super.getItemStackDisplayName(stack);
    }

    @Override
    public boolean onItemUse(ItemStack item, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        boolean success = false;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);

        if (block == LegendGear.mysticShrub && meta == 2) {
            success = true;
            world.setBlockMetadataWithNotify(x, y, z, 0, 2);
            world.markBlockForUpdate(x, y, z);
        } else if (block == Blocks.tallgrass && (meta == 1 || meta == 2)
                && LegendGear.mysticShrub.canBlockStay(world, x, y, z)) {
            // Tall grass or fern becomes a Mystic Shrub where one could grow (open sky, plantable soil).
            world.setBlock(x, y, z, LegendGear.mysticShrub, 0, 3);
            success = true;
        }

        if (block == GSBlock.candle) {
            int newMetadata = (meta & BlockGSCandle.NIGHT_GREEN_METADATA) == 0
                    ? BlockGSCandle.NIGHT_GREEN_METADATA : 0;
            world.setBlockMetadataWithNotify(x, y, z, newMetadata, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        } else if (block == GSBlock.skullCandle) {
            int newMetadata = BlockGSSkullCandle.isNightGreenMetadata(meta)
                    ? BlockGSSkullCandle.removeNightGreenMetadata(meta)
                    : BlockGSSkullCandle.makeNightGreenMetadata(meta);
            world.setBlockMetadataWithNotify(x, y, z, newMetadata, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.pumpkin) {
            world.setBlock(x, y, z, Blocks.melon_block, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        } else if (block == Blocks.melon_block) {
            world.setBlock(x, y, z, Blocks.pumpkin, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.brown_mushroom) {
            world.setBlock(x, y, z, Blocks.red_mushroom, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        } else if (block == Blocks.red_mushroom) {
            world.setBlock(x, y, z, Blocks.brown_mushroom, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.red_flower) {
            world.setBlock(x, y, z, Blocks.yellow_flower, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        } else if (block == Blocks.yellow_flower) {
            world.setBlock(x, y, z, Blocks.red_flower, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.stonebrick) {
            world.setBlockMetadataWithNotify(x, y, z, (meta + 1) % 4, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.sandstone) {
            world.setBlockMetadataWithNotify(x, y, z, (meta + 1) % 3, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.cobblestone) {
            world.setBlock(x, y, z, Blocks.mossy_cobblestone, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        } else if (block == Blocks.mossy_cobblestone) {
            world.setBlock(x, y, z, Blocks.cobblestone, 0, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.sapling) {
            world.setBlockMetadataWithNotify(x, y, z, (meta + 1) % 4, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (block == Blocks.wool) {
            world.setBlockMetadataWithNotify(x, y, z, (meta + 1) % 16, 2);
            world.markBlockForUpdate(x, y, z);
            success = true;
        }

        if (success) {
            if (world.isRemote) {
                world.spawnParticle("largeexplode", x + 0.5D, y + 0.5D, z + 0.5D, 0.0D, 0.0D, 0.0D);
                for (int i = 0; i < 20; i++) {
                    LegendGear.proxy.addSparkleParticle(world, x + 0.5D + itemRand.nextGaussian() * 0.5D, y + 0.5D + itemRand.nextGaussian() * 0.5D, z + 0.5D + itemRand.nextGaussian() * 0.5D, 0.0D, -0.02D, 0.0D, 1.0F);
                }
            } else {
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:sprinkle", 0.2F, 1.0F);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:transform", 1.0F, 0.7F + itemRand.nextFloat() * 0.5F);
            }

            if (!player.capabilities.isCreativeMode) {
                --item.stackSize;
            }
        }

        return success;
    }

    @SubscribeEvent
    public void handleSprinkleOnEntity(EntityInteractEvent event) {
        if (event.isCanceled()) {
            return;
        }
        ItemStack item = event.entityPlayer.getCurrentEquippedItem();
        if (item == null || item.getItem() != this) {
            return;
        }

        boolean success = false;
        if (event.target instanceof EntityAgeable) {
            EntityAgeable ageable = (EntityAgeable) event.target;
            if (!ageable.worldObj.isRemote) {
                if (ageable instanceof IAgeLockable && ((IAgeLockable) ageable).riftflux$isAgeLocked()) {
                    ((IAgeLockable) ageable).riftflux$setAgeLocked(false);
                } else if (ageable instanceof IAgeLockable && ageable.isChild()) {
                    // MagicPowderLocksBabyAge: the mixin is only applied when enabled.
                    ((IAgeLockable) ageable).riftflux$setAgeLocked(true);
                } else if (ageable.isChild()) {
                    ageable.setGrowingAge(0);
                } else {
                    ageable.setGrowingAge(-20 * 300);
                }
            } else {
                ageable.worldObj.spawnParticle("largeexplode", ageable.posX, ageable.posY + ageable.height / 2.0F, ageable.posZ, 0.0D, 0.0D, 0.0D);
            }
            success = true;
        }

        if (event.target instanceof EntitySheep) {
            EntitySheep sheep = (EntitySheep) event.target;
            if (!sheep.worldObj.isRemote) {
                sheep.setFleeceColor((int) (Math.random() * 16.0D));
            }
            success = true;
        }

        if (event.target instanceof EntityCreeper) {
            EntityCreeper creeper = (EntityCreeper) event.target;
            if (!creeper.worldObj.isRemote) {
                creeper.getDataWatcher().updateObject(17, Byte.valueOf((byte) 1));
            }
            success = true;
        }

        if (event.target instanceof EntityZombie) {
            EntityZombie zombie = (EntityZombie) event.target;

            if (zombie.getEquipmentInSlot(4) == null) {
                zombie.setCurrentItemOrArmor(4, new ItemStack(Blocks.pumpkin));
                zombie.getEntityData().setBoolean("pumpkined", true);
                success = true;
            } else if (zombie.getEntityData().getBoolean("pumpkined") && !zombie.getEntityData().getBoolean("meloned")) {
                zombie.setCurrentItemOrArmor(4, new ItemStack(Blocks.melon_block));
                zombie.getEntityData().setBoolean("meloned", true);
                zombie.getEntityData().setBoolean("pumpkined", false);
                success = true;
            } else if (zombie.getEntityData().getBoolean("meloned") && !zombie.getEntityData().getBoolean("pumpkined")) {
                zombie.setCurrentItemOrArmor(4, new ItemStack(Blocks.pumpkin));
                zombie.getEntityData().setBoolean("meloned", false);
                zombie.getEntityData().setBoolean("pumpkined", true);
                success = true;
            }
        }

        if (!success) {
            return;
        }

        if (event.target.worldObj.isRemote) {
            event.target.worldObj.spawnParticle("largeexplode", event.target.posX, event.target.posY + event.target.height / 2.0F, event.target.posZ, 0.0D, 0.0D, 0.0D);
            for (int i = 0; i < 20; i++) {
                LegendGear.proxy.addSparkleParticle(event.target.worldObj, event.target.posX + itemRand.nextGaussian() * 0.5D, event.target.posY + 0.5D + itemRand.nextGaussian() * 0.5D, event.target.posZ + itemRand.nextGaussian() * 0.5D, 0.0D, -0.02D, 0.0D, 1.0F);
            }
        } else {
            event.target.worldObj.playSoundAtEntity(event.target, "legendgear:sprinkle", 0.2F, 1.0F);
            event.target.worldObj.playSoundAtEntity(event.target, "legendgear:transform", 1.0F, 0.7F + itemRand.nextFloat() * 0.5F);
        }

        if (!event.entityPlayer.capabilities.isCreativeMode) {
            --item.stackSize;
        }
    }
}
