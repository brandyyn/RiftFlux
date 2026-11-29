package com.voidsrift.riftflux.foxes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Fox spawn egg, kept out of the vanilla EntityList egg table like the other RiftFlux eggs. */
public class ItemFoxSpawnEgg extends Item {
    private static final int PRIMARY_COLOR = 14005919;
    private static final int SECONDARY_COLOR = 13396256;

    public ItemFoxSpawnEgg() {
        setMaxStackSize(64);
        setCreativeTab(CreativeTabs.tabMisc);
        setTextureName("minecraft:spawn_egg");
        setUnlocalizedName("riftflux.fox_spawn_egg");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        EntityFox fox = new EntityFox(world);
        fox.setLocationAndAngles(x + direction.offsetX + 0.5D, y + direction.offsetY, z + direction.offsetZ + 0.5D,
                world.rand.nextFloat() * 360.0F, 0.0F);
        fox.onSpawnWithEgg(null);
        if (stack.hasDisplayName()) {
            fox.setCustomNameTag(stack.getDisplayName());
        }
        world.spawnEntityInWorld(fox);
        fox.playLivingSound();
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
