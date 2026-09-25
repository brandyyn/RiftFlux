package net.mcft.copy.betterstorage.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.mcft.copy.betterstorage.BetterStorage;
import net.mcft.copy.betterstorage.content.BetterStorageItems;
import net.mcft.copy.betterstorage.entity.EntityFrienderman;
import net.mcft.copy.betterstorage.misc.Constants;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** BetterStorage spawn egg for the friendly Enderman variant. */
public class ItemFriendermanSpawnEgg extends Item {
    private static final int PRIMARY_COLOR = 0x161616;
    private static final int SECONDARY_COLOR = 0xB000B0;

    public ItemFriendermanSpawnEgg() {
        setMaxStackSize(64);
        setCreativeTab(BetterStorage.creativeTab);
        setTextureName("minecraft:spawn_egg");
        setUnlocalizedName(Constants.modId + ".frienderman_spawn_egg");
        GameRegistry.registerItem(this, "frienderman_spawn_egg", Constants.modId);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }

        ForgeDirection direction = ForgeDirection.getOrientation(side);
        EntityFrienderman frienderman = new EntityFrienderman(world);
        frienderman.setLocationAndAngles(
                x + direction.offsetX + 0.5D,
                y + direction.offsetY + 0.2D,
                z + direction.offsetZ + 0.5D,
                world.rand.nextFloat() * 360.0F,
                0.0F
        );
        frienderman.onSpawnWithEgg(null);
        // Natural Friendermen are marked for an Ender Backpack by the
        // backpack-spawn handler. The spawn egg bypasses that path, so mark
        // it here and let the same server tick equip/sync the backpack.
        if (BetterStorageItems.itemEnderBackpack != null) {
            ItemBackpack.getBackpackData(frienderman).spawnsWithBackpack = true;
        }
        if (stack.hasDisplayName()) {
            frienderman.setCustomNameTag(stack.getDisplayName());
        }
        world.spawnEntityInWorld(frienderman);
        frienderman.playLivingSound();

        if (player == null || !player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return Items.spawn_egg.getIconFromDamageForRenderPass(0, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? PRIMARY_COLOR : SECONDARY_COLOR;
    }
}
